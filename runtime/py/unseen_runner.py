"""
Unseen's execution engine: run, judge and trace learner code.

The same file runs in three places: the isolated process on the device, the content
validator on the build machine, and the unit tests. It only uses the standard library.

A request is a dict; results are emitted as small event dicts through `emit`.
"""
import _thread
import builtins
import copy
import gc
import io
import json
import linecache
import math
import random
import signal
import sys
import threading
import time
import traceback
import types

from unseen_errors import classify, explain

MAIN = "main.py"
OUTPUT_LIMIT = 200_000
REPR_LIMIT = 1500


class TimeLimit(BaseException):
    """BaseException, so a learner's `except Exception` cannot swallow it."""


class OutputLimit(BaseException):
    pass


# ---------------------------------------------------------------- structures

class ListNode:
    __slots__ = ("val", "next")

    def __init__(self, val=0, next=None):
        self.val, self.next = val, next

    def __repr__(self):
        return "ListNode(%r)" % (self.val,)


class TreeNode:
    __slots__ = ("val", "left", "right")

    def __init__(self, val=0, left=None, right=None):
        self.val, self.left, self.right = val, left, right

    def __repr__(self):
        return "TreeNode(%r)" % (self.val,)


def to_linked(values, cycle=-1):
    head = tail = target = None
    for i, v in enumerate(values):
        node = ListNode(v)
        if tail is None:
            head = node
        else:
            tail.next = node
        tail = node
        if i == cycle:
            target = node
    if tail is not None and cycle >= 0:
        tail.next = target
    return head


def from_linked(head, limit=200_000):
    out = []
    while head is not None:
        out.append(head.val)
        head = head.next
        if len(out) > limit:
            raise ValueError("the returned linked list contains a cycle")
    return out


def to_tree(level):
    if not level or level[0] is None:
        return None
    root = TreeNode(level[0])
    queue, i = [root], 1
    for node in queue:
        if i >= len(level):
            break
        if level[i] is not None:
            node.left = TreeNode(level[i])
            queue.append(node.left)
        i += 1
        if i < len(level) and level[i] is not None:
            node.right = TreeNode(level[i])
            queue.append(node.right)
        i += 1
    return root


def from_tree(root):
    out, queue = [], [root]
    for node in queue:
        if len(out) > 400_000:
            raise ValueError("the returned tree contains a cycle")
        if node is None:
            out.append(None)
        else:
            out.append(node.val)
            queue.append(node.left)
            queue.append(node.right)
    while out and out[-1] is None:
        out.pop()
    return out


_IN = {"linked": to_linked, "tree": to_tree,
       "linked-cycle": lambda pair: to_linked(pair[0], pair[1]),
       "linked-many": lambda lists: [to_linked(x) for x in lists]}
_OUT = {"linked": from_linked, "tree": from_tree,
        "linked-many": lambda lists: [from_linked(x) for x in lists],
        "node-value": lambda n: None if n is None else n.val}


# ---------------------------------------------------------------- execution

class _Out(io.TextIOBase):
    def __init__(self, sink, kind, limit=OUTPUT_LIMIT):
        self.sink, self.kind, self.left = sink, kind, limit
        self.length = 0
        self.buf, self.held, self.last = [], 0, time.monotonic()

    def writable(self):
        return True

    def write(self, s):
        if not isinstance(s, str):
            raise TypeError("write() argument must be str, not " + type(s).__name__)
        if self.left <= 0:
            raise OutputLimit("output limit reached")
        s2 = s[: self.left]
        self.left -= len(s2)
        self.length += len(s2)
        self.buf.append(s2)
        self.held += len(s2)
        now = time.monotonic()
        if self.held > 2000 or now - self.last > 0.1:
            self.flush()
        if len(s2) < len(s):
            raise OutputLimit("output limit reached")
        return len(s)

    def flush(self):
        if self.buf:
            text = "".join(self.buf)
            self.buf, self.held, self.last = [], 0, time.monotonic()
            self.sink(self.kind, text)


class Deadline:
    """Raises TimeLimit in the main thread when time runs out."""

    def __init__(self, seconds):
        self.seconds, self.timer = seconds, None
        self.live = False

    def _fire(self):
        if self.live:
            _thread.interrupt_main()

    def __enter__(self):
        def handler(signum, frame):
            if self.live:
                self.live = False
                raise TimeLimit("time limit")
        try:
            self.previous = signal.signal(signal.SIGINT, handler)
        except ValueError:
            self.previous = None
        self.live = True
        self.timer = threading.Timer(self.seconds, self._fire)
        self.timer.daemon = True
        self.timer.start()
        return self

    def __exit__(self, *exc):
        self.live = False
        self.timer.cancel()
        if self.previous is not None:
            signal.signal(signal.SIGINT, self.previous)
        return False


class _Files:
    """Lets main.py import the learner's other files from memory."""

    def __init__(self, files):
        self.files = {k[:-3]: v for k, v in files.items() if k.endswith(".py") and k != MAIN}

    def find_spec(self, name, path=None, target=None):
        if name in self.files:
            from importlib.machinery import ModuleSpec
            return ModuleSpec(name, self, origin=name + ".py")
        return None

    def create_module(self, spec):
        return None

    def exec_module(self, module):
        name = module.__spec__.name
        source = self.files[name]
        _remember(name + ".py", source)
        exec(compile(source, name + ".py", "exec"), module.__dict__)


def _remember(filename, source):
    linecache.cache[filename] = (len(source), None, source.splitlines(True), filename)


def _namespace(name="__main__"):
    module = types.ModuleType(name)
    ns = module.__dict__
    ns["ListNode"], ns["TreeNode"] = ListNode, TreeNode
    ns["__builtins__"] = builtins
    return module, ns


def _failure(exc, files):
    kind = type(exc).__name__
    message = str(exc)
    line, where, trace = None, None, []
    if isinstance(exc, SyntaxError):
        line, where = exc.lineno, exc.filename
        message = exc.msg
    else:
        frames = [f for f in traceback.extract_tb(exc.__traceback__) if f.filename in files]
        if frames:
            line, where = frames[-1].lineno, frames[-1].filename
        shown = frames if len(frames) <= 8 else frames[:4] + frames[-4:]
        for f in shown:
            source = files.get(f.filename, "").splitlines()
            text = source[f.lineno - 1].strip() if f.lineno and f.lineno <= len(source) else ""
            trace.append({"fn": f.name, "line": f.lineno, "file": f.filename, "src": text})
    if kind == "TimeLimit":
        message = "Stopped: the time limit was reached"
    elif kind == "OutputLimit":
        message = "Stopped: too much output"
    return {"type": kind, "msg": message[:600], "line": line, "file": where, "trace": trace,
            "col": getattr(exc, "offset", None) if isinstance(exc, SyntaxError) else None,
            "why": explain(kind, message), "habit": classify(kind)}


def _status(exc):
    return {"TimeLimit": "timeout", "OutputLimit": "output", "MemoryError": "memory"}.get(
        type(exc).__name__, "error")


class _Session:
    """Redirects stdio and imports for the duration of one execution."""

    def __init__(self, files, stdin, sink):
        self.files, self.stdin, self.sink = files, stdin, sink

    def __enter__(self):
        self.saved = (sys.stdin, sys.stdout, sys.stderr, sys.argv, sys.getrecursionlimit(),
                      set(sys.modules), sys.modules.get("__main__"))
        self.out, self.err = _Out(self.sink, "out"), _Out(self.sink, "err")
        sys.stdin, sys.stdout, sys.stderr = io.StringIO(self.stdin or ""), self.out, self.err
        sys.argv = [MAIN]
        self.finder = _Files(self.files)
        sys.meta_path.insert(0, self.finder)
        random.seed()
        return self

    def __exit__(self, *exc):
        for s in (self.out, self.err):
            try:
                s.flush()
            except BaseException:
                pass
        sys.stdin, sys.stdout, sys.stderr, sys.argv = self.saved[:4]
        sys.setrecursionlimit(self.saved[4])
        if self.finder in sys.meta_path:
            sys.meta_path.remove(self.finder)
        for name in self.finder.files:
            sys.modules.pop(name, None)
        if self.saved[6] is not None:
            sys.modules["__main__"] = self.saved[6]
        return False


def _exec(files, ns):
    source = files[MAIN]
    _remember(MAIN, source)
    exec(compile(source, MAIN, "exec"), ns)


def op_run(req, emit):
    files = req["files"]
    limit = req.get("timeout_ms", 10_000) / 1000

    def sink(kind, text):
        emit({"t": kind, "s": text})

    status, error = "ok", None
    with _Session(files, req.get("stdin", ""), sink):
        module, ns = _namespace()
        sys.modules["__main__"] = module
        start = time.perf_counter()
        try:
            with Deadline(limit):
                _exec(files, ns)
        except SystemExit:
            pass
        except BaseException as exc:
            status, error = _status(exc), _failure(exc, files)
        elapsed = (time.perf_counter() - start) * 1000
        ns.clear()
    emit({"t": "done", "status": status, "ms": round(elapsed, 2), "error": error})


# ---------------------------------------------------------------- judging

def _short(value):
    try:
        text = repr(value)
    except BaseException as exc:
        text = "<unprintable %s: %s>" % (type(value).__name__, type(exc).__name__)
    return text if len(text) <= REPR_LIMIT else text[:REPR_LIMIT] + " … (%d characters)" % len(text)


def _canon(value):
    if isinstance(value, (list, tuple)):
        return sorted((_canon(v) for v in value), key=repr)
    if isinstance(value, (set, frozenset)):
        return sorted((_canon(v) for v in value), key=repr)
    return value


def _norm(value):
    """Tuples and lists of the same items are the same answer."""
    if isinstance(value, (list, tuple)):
        return [_norm(v) for v in value]
    return value


def _close(a, b):
    if isinstance(a, (list, tuple)) and isinstance(b, (list, tuple)):
        return len(a) == len(b) and all(_close(x, y) for x, y in zip(a, b))
    if isinstance(a, (int, float)) and isinstance(b, (int, float)):
        return math.isclose(a, b, rel_tol=1e-6, abs_tol=1e-6)
    return a == b


def _same(mode, got, want):
    try:
        if mode == "unordered":            # outer order free, inner order matters
            if not isinstance(got, (list, tuple, set)):
                return False
            return sorted(map(repr, _norm(list(got)))) == sorted(map(repr, _norm(list(want))))
        if mode == "unordered-deep":       # order free at every level
            return _canon(got) == _canon(want)
        if mode == "float":
            return _close(got, want)
        if isinstance(want, bool) or isinstance(got, bool):
            return got is want or (isinstance(got, bool) and got == want)
        return bool(_norm(got) == _norm(want))
    except Exception:
        return False


class Harness:
    """A problem's tests, compiled from its authored `tests` source."""

    def __init__(self, source, compare="exact"):
        ns = {"random": random, "math": math, "ListNode": ListNode, "TreeNode": TreeNode,
              "to_tree": to_tree, "from_tree": from_tree, "to_linked": to_linked, "from_linked": from_linked}
        exec(compile(source, "tests.py", "exec"), ns)
        self.ns = ns
        self.entry = ns.get("entry")
        self.kind = ns.get("kind", "function")     # function | class | program
        self.takes = ns.get("takes")               # per-argument adapters
        self.returns = ns.get("returns")
        self.inplace = ns.get("inplace")           # judge this argument instead of the return value
        self.compare = ns.get("compare", compare)
        self.check = ns.get("check")
        self.gen, self.big = ns.get("gen"), ns.get("big")
        self.sizes = ns.get("sizes", [])
        self.examples = [self._case(c, "example") for c in ns.get("examples", ns.get("cases", []))]
        self.edges = ns.get("edges", [])

    @staticmethod
    def _case(c, tag):
        c = tuple(c)
        return (c[0], c[1], c[2] if len(c) > 2 else tag)

    def bind(self, ns):
        if self.kind == "program":
            return None
        fn = ns.get(self.entry)
        if fn is None:
            raise NameError("name '%s' is not defined" % self.entry)
        return fn

    def call(self, fn, args):
        """Returns (result, seconds). Adapters and copies stay outside the timing."""
        if self.kind == "class":
            ops, params = args
            out, obj = [], None
            params = copy.deepcopy(params)
            start = time.perf_counter()
            for op, p in zip(ops, params):
                if obj is None:
                    obj = fn(*p)
                    out.append(None)
                else:
                    out.append(getattr(obj, op)(*p))
            return out, time.perf_counter() - start
        args = [copy.deepcopy(a) for a in args]
        if self.takes:
            kinds = list(self.takes) + [None] * (len(args) - len(self.takes))
            args = [_IN[k](a) if k else a for k, a in zip(kinds, args)]
        start = time.perf_counter()
        result = fn(*args)
        seconds = time.perf_counter() - start
        if self.inplace is not None:
            result = args[self.inplace]
            k = self.takes[self.inplace] if self.takes else None
            if k:
                result = _OUT[k](result)
        elif isinstance(result, types.GeneratorType):
            result = list(result)
            seconds = time.perf_counter() - start
        if self.returns:
            result = _OUT[self.returns](result)
        return result, seconds

    def ok(self, args, got, want):
        if self.check:
            try:
                n = self.check.__code__.co_argcount
                return bool(self.check(args, got) if n == 2 else self.check(args, got, want))
            except Exception:
                return False
        return _same(self.compare, got, want)

    def show_args(self, args):
        if self.kind == "class":
            return ", ".join("%s(%s)" % (o, ", ".join(map(repr, p))) for o, p in zip(*args))[:REPR_LIMIT]
        names = self.arg_names or ["arg%d" % i for i in range(len(args))]
        return "\n".join("%s = %s" % (n, _short(a)) for n, a in zip(names, args))

    arg_names = None


def _load(source, harness):
    module, ns = _namespace("solution")
    exec(compile(source, MAIN, "exec"), ns)
    return harness.bind(ns)


def _slope(points):
    """Growth exponent from (n, ms) pairs, ignoring timings too small to trust."""
    pts = [(math.log(n), math.log(ms)) for n, ms in points if ms > 1.0 and n > 1]
    if len(pts) < 2:
        return None
    mx, my = sum(p[0] for p in pts) / len(pts), sum(p[1] for p in pts) / len(pts)
    den = sum((x - mx) ** 2 for x, _ in pts)
    return round(sum((x - mx) * (y - my) for x, y in pts) / den, 2) if den else None


def _program(files, stdin, limit):
    """Runs a whole program and returns (stdout, status, error, ms)."""
    chunks, result = [], {}

    def grab(e):
        if e["t"] == "out":
            chunks.append(e["s"])
        elif e["t"] == "done":
            result.update(e)

    op_run({"files": files, "stdin": stdin, "timeout_ms": limit * 1000}, grab)
    return "".join(chunks), result["status"], result["error"], result["ms"]


def _lines(text):
    return "\n".join(l.rstrip() for l in text.strip().splitlines())


SLOW_FLOOR = 0.8      # seconds: nothing faster than this is ever called slow
SLOW_FACTOR = 10      # times the reference, measured on the same device


def op_judge(req, emit):
    """mode: samples (visible cases), submit (everything), custom (learner's own arguments)."""
    files = req.get("files") or {MAIN: req["src"]}
    mode = req.get("mode", "submit")
    h = Harness(req["tests"], req.get("compare", "exact"))
    if req.get("arg_names"):
        h.arg_names = req["arg_names"]
    per_case = req.get("timeout_ms", 4000) / 1000

    def verdict(v, **kw):
        kw.update({"t": "verdict", "v": v})
        emit(kw)

    if h.kind == "program":
        passed = 0
        for i, (stdin, want, tag) in enumerate(h.examples):
            if mode == "samples" and i >= 3:
                break
            got, status, error, ms = _program(files, stdin, per_case)
            good = status == "ok" and _lines(got) == _lines(want)
            passed += good
            emit({"t": "case", "i": i, "tag": tag, "ok": good, "args": stdin, "want": want, "got": got[:REPR_LIMIT],
                  "ms": ms, "error": error, "visible": True})
            if not good:
                return verdict(status if status != "ok" else "wrong", passed=passed, total=len(h.examples), tag=tag, error=error)
        return verdict("accepted", passed=passed, total=passed)

    reference = _load(req["reference"], h) if req.get("reference") else None
    printed = []

    def sink(kind, text):
        if sum(map(len, printed)) < 4000:
            printed.append(text)

    with _Session(files, "", sink) as session:
        try:
            with Deadline(per_case):
                module, ns = _namespace("solution")
                _exec(files, ns)
                fn = h.bind(ns)
        except BaseException as exc:
            error = _failure(exc, files)
            if isinstance(exc, NameError) and h.entry and h.entry in str(exc):
                error["why"] = "The judge calls %s. Keep that exact name for your %s." % (h.entry, h.kind)
            return verdict(_status(exc) if not isinstance(exc, SystemExit) else "error", passed=0, total=0, error=error)

        cases = []
        if mode == "custom":
            args = eval(req["custom"], {"__builtins__": builtins})
            args = args if isinstance(args, tuple) else (args,)
            cases.append((args, None, "custom", True))
        else:
            cases += [(a, w, t, True) for a, w, t in h.examples]
            if mode == "submit":
                cases += [(e[0], None, e[1] if len(e) > 1 else "edge", False) for e in h.edges]
                if h.gen and reference:
                    rng = random.Random(20260)
                    cases += [(tuple(h.gen(rng)), None, "random", False) for _ in range(req.get("random", 30))]
        passed, slowest = 0, 0.0
        for i, (args, want, tag, visible) in enumerate(cases):
            if want is None and reference:
                sys.stdout = io.StringIO()
                want, _ = h.call(reference, args)
                sys.stdout = session.out
            printed.clear()
            session.out.left = OUTPUT_LIMIT
            got = error = None
            status, seconds = "ok", 0.0
            try:
                with Deadline(per_case):
                    got, seconds = h.call(fn, args)
            except BaseException as exc:
                status, error = _status(exc), _failure(exc, files)
            session.out.flush()
            session.err.flush()
            good = status == "ok" and (h.ok(args, got, want) if (want is not None or h.check or reference) else True)
            passed += good
            slowest = max(slowest, seconds)
            if visible or not good:
                emit({"t": "case", "i": i, "tag": tag, "ok": good, "args": h.show_args(args), "want": _short(want),
                      "got": None if status != "ok" else _short(got), "ms": round(seconds * 1000, 3), "error": error,
                      "visible": visible, "printed": "".join(printed)[:2000],
                      "call": repr(tuple(args)) if not good and len(repr(args)) < 4000 else None})
            if not good and (mode == "submit" or status == "timeout"):
                return verdict(status if status != "ok" else "wrong", passed=passed, total=len(cases), tag=tag, error=error)
        if mode != "submit":
            return verdict("accepted" if passed == len(cases) else "wrong", passed=passed, total=len(cases))

        scale = _scale(h, fn, reference, files, session, emit) if h.big and reference else {}
        verdict("slow" if scale.get("slow") else "accepted", passed=passed, total=len(cases),
                ms=round(slowest * 1000, 3), **scale)


def _scale(h, fn, reference, files, session, emit):
    """Runs both solutions on growing inputs. Time limits come from the reference on this same device."""
    mine, theirs, slow, error = [], [], False, None
    rng = random.Random(7)
    for n in h.sizes:
        args = h.big(rng, n)
        args = args if isinstance(args, tuple) else tuple(args)
        sys.stdout = io.StringIO()
        gc.collect()
        gc.disable()
        try:
            want, ref_s = h.call(reference, args)
            limit = max(SLOW_FLOOR, ref_s * SLOW_FACTOR)
            t0 = time.perf_counter()
            try:
                with Deadline(limit * 1.25 + 0.3):
                    got, s = h.call(fn, args)
                if not h.ok(args, got, want):
                    error = {"type": "WrongAnswer", "msg": "Wrong result on a large input (n = %d)" % n, "line": None,
                             "trace": [], "why": "Small cases pass but a large one does not. Look for overflowed assumptions: "
                             "a sentinel that is too small, a recursion that stops early, or a modulus applied late.",
                             "habit": "large"}
                    slow = True
            except BaseException as exc:
                s = time.perf_counter() - t0
                if type(exc).__name__ != "TimeLimit":
                    error = _failure(exc, files)
                slow = True
        finally:
            gc.enable()
            sys.stdout = session.out
        theirs.append((n, round(ref_s * 1000, 3)))
        mine.append((n, round(s * 1000, 3)))
        slow = slow or s > limit
        emit({"t": "scale", "n": n, "mine": mine[-1][1], "ref": theirs[-1][1], "over": slow})
        if slow:
            break
    # A fast phone can finish a quadratic scan inside the floor. Growth gives it away.
    a, b = _slope(mine), _slope(theirs)
    if not slow and len(mine) >= 3 and a is not None and mine[-1][1] > 120 and mine[-1][1] > 25 * theirs[-1][1]:
        slow = a > 1.6 and a > (b if b is not None else 1.0) + 0.5
    # A hundredfold gap is never the price of plain loops over built-ins (that is 10 to 30 times).
    if not slow and mine and mine[-1][1] > 100 * max(theirs[-1][1], 2.5):
        slow = True
    return {"slow": slow, "slope": a, "ref_slope": b, "limit_n": mine[-1][0] if slow else None,
            "error": error}


def op_measure(req, emit):
    """Times several named implementations of one problem side by side (the comparison screen)."""
    h = Harness(req["tests"])
    fns = {}
    for name, source in req["impls"].items():
        try:
            fns[name] = _load(source, h)
        except BaseException as exc:
            emit({"t": "skip", "name": name, "why": str(exc)[:200]})
    alive, rng = set(fns), random.Random(7)
    sys_out = sys.stdout
    base = h.sizes or []
    sizes = sorted({max(2, base[0] // 16), max(2, base[0] // 4), *base}) if base else []
    for n in sizes:
        args = tuple(h.big(rng, n))
        for name in list(fns):
            if name not in alive:
                continue
            sys.stdout = io.StringIO()
            try:
                with Deadline(1.2):
                    _, s = h.call(fns[name], args)
                emit({"t": "point", "name": name, "n": n, "ms": round(s * 1000, 3)})
                if s > 0.6:
                    alive.discard(name)
            except BaseException as exc:
                alive.discard(name)
                emit({"t": "stop", "name": name, "n": n, "why": type(exc).__name__})
            finally:
                sys.stdout = sys_out
    emit({"t": "done", "status": "ok"})


# ---------------------------------------------------------------- tracing

class _Tracer:
    """Records every executed line of the learner's file so the UI can move through time freely."""

    def __init__(self, files, max_steps, out):
        self.files, self.max, self.out = files, max_steps, out
        self.steps, self.table, self.index = [], [], {}
        self.stack = []
        self.truncated = False
        self.ids = {}

    def _put(self, value):
        key = json.dumps(value, ensure_ascii=False)
        at = self.index.get(key)
        if at is None:
            at = self.index[key] = len(self.table)
            self.table.append(value)
        return at

    def _id(self, v):
        return self.ids.setdefault(id(v), len(self.ids) + 1)

    def enc(self, v, depth=0, seen=()):
        if v is None or isinstance(v, (bool, int, float, str, complex)):
            r = repr(v)
            return {"k": type(v).__name__, "s": r if len(r) <= 80 else r[:77] + "…"}
        if id(v) in seen:
            return {"k": "ref", "id": self._id(v)}
        seen = seen + (id(v),)
        name = type(v).__name__
        if isinstance(v, (list, tuple, set, frozenset)) or name == "deque":
            if depth > 3:
                return {"k": name, "s": "…", "id": self._id(v)}
            items = list(v)
            if isinstance(v, (set, frozenset)):
                items.sort(key=repr)
            cap = 64 if depth == 0 else 24
            return {"k": name, "id": self._id(v), "n": len(items), "v": [self.enc(x, depth + 1, seen) for x in items[:cap]]}
        if isinstance(v, dict):
            if depth > 3:
                return {"k": "dict", "s": "…", "id": self._id(v)}
            return {"k": "dict", "id": self._id(v), "n": len(v), "t": name,
                    "e": [[self.enc(a, depth + 1, seen), self.enc(b, depth + 1, seen)] for a, b in list(v.items())[:32]]}
        if isinstance(v, types.GeneratorType):
            return {"k": "generator", "s": "generator"}
        if isinstance(v, range):
            return {"k": "range", "s": repr(v)}
        attrs = {}
        if hasattr(v, "__dict__"):
            attrs = dict(vars(v))
        for slot in getattr(type(v), "__slots__", ()):
            if hasattr(v, slot):
                attrs[slot] = getattr(v, slot)
        attrs = {k: x for k, x in attrs.items() if not k.startswith("__") and not callable(x)}
        if attrs and depth < 14:
            return {"k": "obj", "c": name, "id": self._id(v), "a": {k: self.enc(x, depth + 1, seen) for k, x in list(attrs.items())[:10]}}
        return {"k": "obj", "c": name, "id": self._id(v), "a": {}}

    def _hide(self, name, v):
        return (name.startswith("__") or isinstance(v, (types.ModuleType, type, types.FunctionType, types.BuiltinFunctionType))
                or v is ListNode or v is TreeNode or type(v).__module__ == "typing" or name in (".0",))

    def snap(self, frame, event, value=None):
        if len(self.steps) >= self.max:
            self.truncated = True
            raise TimeLimit("trace limit")
        frames, f = [], frame
        while f is not None:
            if f.f_code.co_filename in self.files:
                names = {}
                for k, v in list(f.f_locals.items()):
                    if not self._hide(k, v):
                        try:
                            names[k] = self._put(self.enc(v))
                        except TimeLimit:
                            raise
                        except Exception:
                            names[k] = self._put({"k": "?", "s": "?"})
                frames.append({"n": f.f_code.co_name, "l": f.f_lineno, "v": names, "f": f.f_code.co_filename})
            f = f.f_back
        frames.reverse()
        depth = len(frames)
        if depth > 14:
            frames = frames[:3] + frames[-10:]
        step = {"l": frame.f_lineno, "e": event, "d": depth, "f": frames, "o": self.out()}
        if value is not None:
            step["r"] = self._put(value)
        self.steps.append(step)

    def local(self, frame, event, arg):
        if event == "line":
            self.snap(frame, "line")
        elif event == "return":
            self.snap(frame, "return", self.enc(arg))
        elif event == "exception":
            self.snap(frame, "exception", {"k": "str", "s": "%s: %s" % (arg[0].__name__, arg[1])})
        return self.local

    def __call__(self, frame, event, arg):
        if event == "call" and frame.f_code.co_filename in self.files:
            if frame.f_code.co_name in ("<genexpr>", "<listcomp>", "<setcomp>", "<dictcomp>", "<lambda>"):
                return None
            if frame.f_code.co_name != "<module>":
                self.snap(frame, "call")
            return self.local
        return None


def op_trace(req, emit):
    files = req.get("files") or {MAIN: req["src"]}
    printed = []
    status, error = "ok", None
    length = [0]

    def sink(kind, text):
        printed.append(text)
        length[0] += len(text)

    with _Session(files, req.get("stdin", ""), sink) as session:
        tracer = _Tracer(files, req.get("max_steps", 1200), lambda: session.out.length + session.err.length)
        module, ns = _namespace()
        try:
            source = files[MAIN]
            _remember(MAIN, source)
            code = compile(source, MAIN, "exec")
            call = req.get("call")
            with Deadline(req.get("timeout_ms", 8000) / 1000):
                if call:
                    h = Harness(req["tests"])
                    exec(code, ns)
                    fn = h.bind(ns)
                    args = eval(call, {"__builtins__": builtins})
                    sys.settrace(tracer)
                    h.call(fn, args)
                else:
                    sys.settrace(tracer)
                    exec(code, ns)
        except SystemExit:
            pass
        except BaseException as exc:
            sys.settrace(None)
            if not tracer.truncated:
                status, error = _status(exc), _failure(exc, files)
        finally:
            sys.settrace(None)
        ns.clear()
    emit({"t": "trace", "steps": tracer.steps, "values": tracer.table, "out": "".join(printed),
          "truncated": tracer.truncated, "status": status, "error": error})


# ---------------------------------------------------------------- completion

def op_complete(req, emit):
    """Names that could continue `prefix`: the learner's own first, then attributes, keywords, built-ins."""
    import ast
    import keyword
    import re
    before = req["before"]
    m = re.search(r"([A-Za-z_]\w*)\.(\w*)$", before)
    found = []
    if m:
        owner, prefix = m.groups()
        module = {"math", "heapq", "bisect", "collections", "itertools", "functools", "random", "string", "operator"}
        if owner in module:
            found = [n for n in dir(__import__(owner)) if not n.startswith("_")]
        else:
            kinds = []
            assigned = re.findall(r"(?m)^\s*%s\s*(?::[^=\n]+)?=\s*(.+)$" % re.escape(owner), req["src"])
            for a in assigned:
                a = a.strip()
                kinds += ([list] if a.startswith("[") or a.startswith(("list(", "sorted(")) else
                          [dict] if a.startswith(("{", "dict(", "defaultdict(", "Counter(")) and (":" in a or "(" in a or a == "{}") else
                          [set] if a.startswith(("set(", "{")) else
                          [str] if a[:1] in "\"'" or a.startswith(("input(", "str(")) else [])
                if a.startswith("deque("):
                    from collections import deque
                    kinds.append(deque)
            names = []
            for k in kinds or [list, dict, str, set]:
                names += [n for n in dir(k) if not n.startswith("_")]
            names += re.findall(r"self\.(\w+)", req["src"])
            found = names
    else:
        m = re.search(r"([A-Za-z_]\w*)$", before)
        prefix = m.group(1) if m else ""
        if prefix:
            own = re.findall(r"[A-Za-z_]\w*", req["src"])
            found = [w for w in own if w != prefix] + keyword.kwlist + [n for n in dir(builtins) if not n.startswith("_")]
    out, seen = [], set()
    for w in found:
        if w.startswith(prefix) and w != prefix and w not in seen:
            seen.add(w)
            out.append(w)
    emit({"t": "names", "prefix": prefix, "names": out[:12]})


def op_ping(req, emit):
    emit({"t": "pong", "version": sys.version.split()[0]})


OPS = {"run": op_run, "judge": op_judge, "trace": op_trace, "measure": op_measure, "complete": op_complete, "ping": op_ping}


def handle(req, emit):
    try:
        OPS[req["op"]](req, emit)
    except MemoryError:
        gc.collect()
        emit({"t": "verdict" if req["op"] == "judge" else "done", "v": "memory", "status": "memory", "ms": 0,
              "error": {"type": "MemoryError", "msg": "Out of memory", "line": None, "trace": [], "why": explain("MemoryError", ""), "habit": "space"}})
    except BaseException as exc:
        emit({"t": "fatal", "msg": "%s: %s" % (type(exc).__name__, exc), "trace": traceback.format_exc()[-2000:]})
    finally:
        sys.settrace(None)
        emit({"t": "end"})


def serve(fd_in, fd_out, memory_mb):
    """Device entry point. One JSON request per line in, one JSON event per line out."""
    limit_memory(memory_mb)
    # Imported now so that the first real request does not pay for them.
    import bisect, collections, functools, heapq, itertools  # noqa: F401
    source, target = open(fd_in, "r", encoding="utf-8", newline="\n"), open(fd_out, "w", encoding="utf-8", newline="\n")
    dumps, write, flush = json.dumps, target.write, target.flush

    def emit(event):
        write(dumps(event, ensure_ascii=True) + "\n")
        flush()

    emit({"t": "ready", "version": sys.version.split()[0]})
    for line in source:
        if line.strip():
            handle(json.loads(line), emit)


def limit_memory(megabytes):
    try:
        import resource
        with open("/proc/self/statm") as f:
            used = int(f.read().split()[0]) * resource.getpagesize()
        resource.setrlimit(resource.RLIMIT_AS, (used + megabytes * 2 ** 20, resource.RLIM_INFINITY))
    except Exception as exc:
        print("memory limit not applied:", exc, file=sys.stderr)
