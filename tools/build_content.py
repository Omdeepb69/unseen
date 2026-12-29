#!/usr/bin/env python3
"""
Compiles content/ into app assets and refuses anything it has not executed.

  build_content.py --check FILE...   validate files (authors run this)
  build_content.py                   validate everything, write app/src/main/assets/content
  build_content.py --report          curriculum coverage

Results are cached by content hash, so repeated runs only re-execute what changed.
"""
import collections, concurrent.futures as cf, hashlib, json, os, pathlib, random, re, shutil, subprocess, sys, tempfile, textwrap, time
ROOT = pathlib.Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "runtime/py"))
import unseen_runner as R

C = ROOT / "content"
CUR = json.loads((C / "curriculum.json").read_text())
CONCEPTS = {c["id"]: c for c in CUR["concepts"]}
LABS = {"sorting", "binary-search", "recursion", "dp", "graph", "memory", "growth", "window", "stack", "tree", "hash"}
KINDS = {"say", "run", "predict", "quiz", "order", "fill", "fix", "write", "optimise", "watch", "lab", "key", "recall"}
EXERCISES = {"fill", "fix", "write", "optimise"}


class Bad(Exception):
    pass


def need(cond, msg):
    if not cond:
        raise Bad(msg)


# ------------------------------------------------------------------ parsing

def front(text):
    m = re.match(r"---\n(.*?)\n---\n(.*)", text, re.S)
    need(m, "missing front matter")
    meta = {}
    for line in m.group(1).splitlines():
        if line.strip():
            need(":" in line, "bad front matter line: " + line)
            k, v = line.split(":", 1)
            v = v.strip()
            if v.startswith("[") and v.endswith("]"):
                v = [x.strip() for x in v[1:-1].split(",") if x.strip()]
            meta[k.strip()] = v
    return meta, m.group(2)


def split_heads(body, mark):
    """Splits on headings outside code fences. Yields (heading, text)."""
    parts, head, buf, fence = [], None, [], False
    for line in body.splitlines():
        if line.startswith("```"):
            fence = not fence
        if not fence and line.startswith(mark + " "):
            if head is not None:
                parts.append((head, "\n".join(buf).strip("\n")))
            head, buf = line[len(mark) + 1:].strip(), []
        else:
            buf.append(line)
    need(not fence, "unclosed code fence")
    if head is not None:
        parts.append((head, "\n".join(buf).strip("\n")))
    return parts


def fences(text):
    found = collections.OrderedDict()
    def take(m):
        found[m.group(1)] = m.group(2).rstrip("\n")
        return ""
    rest = re.sub(r"^```([\w+]+)\n(.*?)^```[ \t]*$", take, text, flags=re.S | re.M)
    return found, rest.strip()


def options(text):
    opts, rest = [], []
    for line in text.splitlines():
        m = re.match(r"- \((x| )\) (.*?)(?:\s+::\s+(.*))?$", line)
        if m:
            opts.append({"text": m.group(2).strip().replace("\\n", "\n"), "ok": m.group(1) == "x", "why": (m.group(3) or "").strip()})
        else:
            rest.append(line)
    return opts, "\n".join(rest).strip()


def bullets(text):
    items = []
    for line in text.splitlines():
        m = re.match(r"(?:-|\*|\d+\.) (.*)", line)
        if m:
            items.append(m.group(1).strip())
        elif line.strip() and items:
            items[-1] += " " + line.strip()
    return items


def check_opts(opts, where):
    need(3 <= len(opts) <= 5, where + ": give 3 to 5 options")
    need(sum(o["ok"] for o in opts) == 1, where + ": exactly one option must be (x)")
    need(all(o["why"] for o in opts), where + ": every option needs ':: why' feedback")


def links(text, where):
    text = re.sub(r"^```.*?^```", "", text, flags=re.S | re.M)   # [[7]] in code is a list, not a link
    text = re.sub(r"`[^`\n]*`", "", text)
    for m in re.findall(r"\[\[([\w-]+)\]\]", text):
        need(m in CONCEPTS, "%s: unknown concept link [[%s]]" % (where, m))


# ------------------------------------------------------------------ executing

def run(src, stdin="", ms=6000):
    ev = []
    R.handle({"op": "run", "files": {"main.py": src}, "stdin": stdin, "timeout_ms": ms}, ev.append)
    out = "".join(e["s"] for e in ev if e["t"] in ("out",))
    done = next((e for e in ev if e["t"] in ("done", "fatal")))
    return out, done


def judge(src, tests, reference=None, mode="submit", n=30):
    ev = []
    R.handle({"op": "judge", "src": src, "tests": tests, "reference": reference, "mode": mode, "random": n, "timeout_ms": 5000}, ev.append)
    v = next((e for e in ev if e["t"] == "verdict"), None) or {"v": "fatal", "error": next(e for e in ev if e["t"] == "fatal")}
    v["cases"] = [e for e in ev if e["t"] == "case"]
    v["scale"] = [e for e in ev if e["t"] == "scale"]
    return v


def why(v):
    bad = [c for c in v["cases"] if not c["ok"]]
    text = v["v"]
    if bad:
        c = bad[0]
        text += " on [%s] %s\n      wanted %s\n      got    %s" % (c["tag"], str(c["args"])[:300], c.get("want"), c.get("got"))
    if v.get("error"):
        e = v["error"]
        text += "\n      %s: %s (line %s)" % (e.get("type", ""), e.get("msg"), e.get("line"))
    if v["scale"]:
        text += "\n      timing " + ", ".join("n=%d %.0fms/ref %.0fms" % (s["n"], s["mine"], s["ref"]) for s in v["scale"])
    return text


# ------------------------------------------------------------------ lessons

def lesson(path):
    meta, body = front(path.read_text())
    cid = meta.get("id")
    need(cid in CONCEPTS, "id %r is not in curriculum.json" % cid)
    need(path.stem == cid, "file name must be the id")
    info = CONCEPTS[cid]
    need(meta.get("claim"), "claim: one sentence stating the idea")
    need(len(meta["claim"]) <= 130, "claim too long (130 characters at most)")
    blocks, cards, kinds = [], [], collections.Counter()
    for i, (head, text) in enumerate(split_heads(body, "##")):
        kind, _, title = head.partition(":")
        kind, title = kind.strip(), title.strip()
        where = "block %d (%s)" % (i + 1, head[:40])
        need(kind in KINDS, where + ": unknown kind")
        kinds[kind] += 1
        links(text, where)
        b = {"kind": kind, "title": title}
        if kind == "say" or kind == "key":
            need(text, where + ": empty")
            words = len(re.sub(r"```.*?```", "", text, flags=re.S).split())
            need(words <= (190 if kind == "say" else 70), "%s: %d words; split it or cut it" % (where, words))
            b["text"] = text
        elif kind == "recall":
            need(title and text, where + ": needs a question and an answer")
            cards.append({"q": title, "a": text})
            continue
        elif kind == "lab":
            need(title in LABS, where + ": labs are " + ", ".join(sorted(LABS)))
            b["text"] = text
        elif kind == "quiz":
            opts, rest = options(text)
            f, rest = fences(rest)
            check_opts(opts, where)
            b.update(text=rest, options=opts, code=f.get("python"))
        elif kind == "predict":
            f, rest = fences(text)
            opts, rest = options(rest)
            need("python" in f, where + ": needs a python fence")
            out, done = run(f["python"])
            shown = out.strip() if done["status"] == "ok" else done["error"]["type"]
            if opts:
                check_opts(opts, where)
                right = next(o for o in opts if o["ok"])["text"].strip().strip("`")
                need(right == shown, "%s: real output is %r but the marked option says %r" % (where, shown, right))
            b.update(code=f["python"], options=opts, answer=shown, text=rest)
        elif kind in ("run", "watch"):
            f, rest = fences(text)
            need("python" in f, where + ": needs a python fence")
            out, done = run(f["python"], f.get("stdin", ""))
            need(done["status"] == "ok" or "raises" in f, "%s: %s" % (where, done.get("error")))
            if kind == "watch":
                ev = []
                R.handle({"op": "trace", "src": f["python"], "stdin": f.get("stdin", ""), "max_steps": 900}, ev.append)
                need(not ev[0]["truncated"], where + ": more than 900 steps; use a smaller input")
            b.update(code=f["python"], text=rest, stdin=f.get("stdin", ""))
        elif kind == "order":
            f, rest = fences(text)
            need("python" in f, where + ": needs the correct program in a python fence")
            lines = [l for l in f["python"].splitlines() if l.strip()]
            need(4 <= len(lines) <= 14, where + ": 4 to 14 lines work best")
            out, done = run("\n".join(lines) + "\n" + f.get("check", ""))
            need(done["status"] == "ok", "%s: %s" % (where, done.get("error")))
            need(out.strip() or f.get("check"), where + ": the program must print something, or add a ```check fence with asserts")
            b.update(text=rest, lines=lines, extra=[l for l in f.get("distract", "").splitlines() if l.strip()], check=f.get("check", ""), answer=out)
        elif kind in EXERCISES:
            f, rest = fences(text)
            for k in ("python", "tests", "solution"):
                need(k in f, "%s: needs a %s fence" % (where, k))
            hints = [h[5:].strip() for h in bullets(rest) if h.startswith("hint:")]
            rest = "\n".join(l for l in rest.splitlines() if not l.startswith("- hint:")).strip()
            need(rest, where + ": say what to do")
            if kind == "fill":
                need("___" in f["python"], where + ": mark blanks with ___")
            v = judge(f["solution"], f["tests"], f["solution"])
            need(v["v"] == "accepted", where + ": solution " + why(v))
            v = judge(f["python"], f["tests"], f["solution"])
            need(v["v"] != "accepted", where + ": the starter already passes")
            if kind == "optimise":
                need(v["v"] in ("slow", "timeout"), where + ": the starter must be correct but slow, it was " + why(v))
            b.update(text=rest, code=f["python"], tests=f["tests"], solution=f["solution"], hints=hints)
        blocks.append(b)
    need(len(cards) >= 3, "at least 3 recall cards")
    if info["stage"] < 7:
        need(kinds["key"] >= 1, "needs a key block")
        need(kinds["predict"] + kinds["quiz"] >= 2, "needs at least 2 predict/quiz blocks")
        need(kinds["run"] + kinds["watch"] >= 1, "needs a run or watch block")
        need(kinds["write"] + kinds["optimise"] >= 1, "needs a write or optimise exercise")
        need(kinds["fill"] + kinds["fix"] + kinds["order"] >= 1, "needs a scaffolded exercise (order, fill or fix)")
        need(len(blocks) >= 8, "too thin: %d blocks" % len(blocks))
    else:
        need(kinds["quiz"] + kinds["predict"] >= 2, "needs at least 2 quizzes")
        need(len(blocks) >= 6, "too thin: %d blocks" % len(blocks))
    return {**info, "claim": meta["claim"], "minutes": int(meta.get("minutes", 15)), "blocks": blocks, "cards": cards}


# ------------------------------------------------------------------ problems

SECTIONS = {"Statement", "Constraints", "Hints", "Coach", "Brute", "Optimal", "Idiomatic", "Correctness", "Wrong turns", "Interview", "Edge cases", "Bug", "Tests"}


def approach(text, where):
    f, rest = fences(text)
    need("python" in f, where + ": needs a python fence")
    out = {"code": f["python"]}
    keep = []
    for line in rest.splitlines():
        m = re.match(r"(time|space|tag): (.*)", line)
        if m:
            out[m.group(1)] = m.group(2).strip()
        else:
            keep.append(line)
    out["text"] = "\n".join(keep).strip()
    return out


def problem(path):
    meta, body = front(path.read_text())
    need(path.stem == meta.get("id"), "file name must be the id")
    for k in ("title", "level", "concepts", "tier", "minutes", "signature", "tell"):
        need(meta.get(k), "front matter needs " + k)
    need(meta["level"] in "12345", "level is 1 to 5")
    need(meta["tier"] in ("core", "interview", "cs", "contest"), "bad tier")
    for c in meta["concepts"] + meta.get("lookalikes", []):
        need(c in CONCEPTS, "unknown concept " + c)
    need(len(meta.get("lookalikes", [])) >= 3 or meta["level"] == "1", "give 3 lookalikes: concepts a learner might wrongly reach for")
    sec = dict(split_heads(body, "#"))
    need(not set(sec) - SECTIONS, "unknown sections %s" % (set(sec) - SECTIONS))
    for k in SECTIONS - {"Idiomatic", "Bug"}:
        need(k in sec, "missing section # " + k)
    links(body, "text")
    tests = fences(sec["Tests"])[0].get("tests")
    need(tests, "# Tests needs a ```tests fence")
    h = R.Harness(tests)
    brute, best = approach(sec["Brute"], "Brute"), approach(sec["Optimal"], "Optimal")
    for a, n in ((brute, "Brute"), (best, "Optimal")):
        need("time" in a and "space" in a, n + ": needs 'time:' and 'space:' lines")
        need(a["text"], n + ": explain the approach in prose")
    need(len(h.examples) >= 2, "at least 2 examples")
    if h.kind != "program":
        need(len(h.edges) >= 3, "at least 3 tagged edges")
        need(h.gen, "gen(rng) is required")
        if h.kind == "function":
            args = re.search(r"\((.*)\)", meta["signature"], re.S).group(1)
            names = [a.split(":")[0].split("=")[0].strip() for a in re.split(r",(?![^\[]*\])", args) if a.strip()]
            need(len(names) == len(h.examples[0][0]), "signature has %d parameters, examples have %d" % (len(names), len(h.examples[0][0])))
            meta["args"] = names
    v = judge(best["code"], tests, best["code"])
    need(v["v"] == "accepted", "Optimal: " + why(v))
    if v["scale"]:
        need(sum(s["ref"] for s in v["scale"]) < 1500, "Optimal is too heavy for phones: " + why(v))
    b = judge(brute["code"], tests, best["code"], n=150)
    need(b["v"] in ("accepted", "slow"), "Brute disagrees with Optimal: " + why(b))
    if h.big and meta.get("brute_ok") != "true":
        need(b["v"] == "slow", "Brute was not judged slow. Raise sizes, or set 'brute_ok: true' if it has the same complexity. " + why(b))
    if h.kind != "program" and meta["level"] != "1":
        need(h.big or meta.get("brute_ok") == "true", "give big(rng, n) and sizes so slow solutions can be told apart")
    idiom = None
    if "Idiomatic" in sec:
        idiom = approach(sec["Idiomatic"], "Idiomatic")
        i = judge(idiom["code"], tests, best["code"])
        need(i["v"] == "accepted", "Idiomatic: " + why(i))
    bug = None
    if "Bug" in sec:
        bug = approach(sec["Bug"], "Bug")
        need(bug.get("tag") and bug["text"], "Bug: needs 'tag:' and an explanation")
        g = judge(bug["code"], tests, best["code"], n=150)
        need(g["v"] not in ("accepted", "slow"), "Bug: this code passes, so it is not a bug the learner can find")
        bad = next((c for c in g["cases"] if not c["ok"]), None)
        bug["fails"] = bad["args"] if bad else ""
    coach = []
    for head, text in split_heads(sec["Coach"], "##"):
        opts, rest = options(text)
        check_opts(opts, "Coach '%s'" % head[:40])
        coach.append({"q": head, "text": rest, "options": opts})
    need(len(coach) >= 3, "at least 3 coach questions")
    hints = bullets(sec["Hints"])
    need(len(hints) >= 3, "at least 3 hints, from nudge to near-solution")
    follow = []
    for item in bullets(sec["Interview"]):
        q, _, a = item.partition(" => ")
        need(a, "Interview: write follow-ups as '- question => answer'")
        follow.append({"q": q, "a": a})
    # The examples shown in the statement come from the tests, so they cannot drift apart.
    shown = []
    for args, want, tag in h.examples[:3]:
        shown.append({"in": args if h.kind == "program" else (h.show_args(args) if h.kind == "class" else "\n".join("%s = %r" % (n, a) for n, a in zip(meta["args"], args))),
                      "out": want if isinstance(want, str) and h.kind == "program" else repr(want), "why": "" if tag == "example" else tag})
    sig = meta["signature"].replace("\\n", "\n")
    starter = sig if h.kind == "class" else ("# Read with input(), answer with print()\n" if h.kind == "program" else sig.rstrip(":") + ":\n    pass\n")
    return {"id": meta["id"], "title": meta["title"], "level": int(meta["level"]), "tier": meta["tier"], "minutes": int(meta["minutes"]),
            "concepts": meta["concepts"], "lookalikes": meta.get("lookalikes", []), "tell": meta["tell"], "transfer": meta.get("transfer") == "true",
            "stage": CONCEPTS[meta["concepts"][0]]["stage"], "kind": h.kind, "args": meta.get("args", []), "starter": starter,
            "statement": sec["Statement"], "constraints": bullets(sec["Constraints"]), "examples": shown, "hints": hints, "coach": coach,
            "brute": brute, "optimal": best, "idiomatic": idiom, "correctness": sec["Correctness"], "wrong": bullets(sec["Wrong turns"]),
            "followups": follow, "edges": bullets(sec["Edge cases"]), "bug": bug, "tests": tests, "slow_brute": b["v"] == "slow", "related": meta.get("related", [])}


# ------------------------------------------------------------------ handbook

def handbook(path):
    meta, body = front(path.read_text())
    need(path.stem == meta.get("id"), "file name must be the id")
    for k in ("title", "group", "when", "concepts", "tier", "time", "space"):
        need(meta.get(k), "front matter needs " + k)
    for c in meta["concepts"]:
        need(c in CONCEPTS, "unknown concept " + c)
    sec = dict(split_heads(body, "#"))
    for k in ("Signals", "Reasoning", "Invariant", "Python", "Java", "C++", "Check", "Variations", "Mistakes", "Edge cases", "Fails when"):
        need(k in sec, "missing section # " + k)
    links(body, "text")
    py = fences(sec["Python"])[0]["python"]
    java, cpp = fences(sec["Java"])[0]["java"], fences(sec["C++"])[0]["cpp"]
    out, done = run(py + "\n" + fences(sec["Check"])[0]["python"])
    need(done["status"] == "ok", "Check failed: %s" % done.get("error"))
    with tempfile.TemporaryDirectory() as d:
        d = pathlib.Path(d)
        src = "#include <bits/stdc++.h>\nusing namespace std;\n" + cpp
        r = subprocess.run(["g++", "-std=c++17", "-fsyntax-only", "-x", "c++", "-"], input=src, text=True, capture_output=True)
        need(r.returncode == 0, "C++: " + r.stderr[:600])
        (d / "Template.java").write_text("import java.util.*;\nimport java.util.function.*;\nclass Template {\n" + java + "\n}\n")
        r = subprocess.run(["javac", "-J-Xmx128m", "-d", str(d), str(d / "Template.java")], capture_output=True, text=True)
        need(r.returncode == 0, "Java: " + r.stderr[:600])
    return {"id": meta["id"], "title": meta["title"], "group": meta["group"], "when": meta["when"], "concepts": meta["concepts"], "tier": meta["tier"],
            "time": meta["time"], "space": meta["space"], "signals": bullets(sec["Signals"]), "reasoning": sec["Reasoning"], "invariant": sec["Invariant"],
            "python": py, "java": java, "cpp": cpp, "variations": bullets(sec["Variations"]), "mistakes": bullets(sec["Mistakes"]),
            "edges": bullets(sec["Edge cases"]), "fails": bullets(sec["Fails when"])}


# ------------------------------------------------------------------ driver

READERS = {"concepts": lesson, "interview": lesson, "problems": problem, "handbook": handbook}
CACHE = pathlib.Path(os.environ.get("UNSEEN_CACHE", ROOT / "tools/.cache"))
STAMP = hashlib.sha1((ROOT / "runtime/py/unseen_runner.py").read_bytes() + pathlib.Path(__file__).read_bytes()).hexdigest()


def one(path):
    path = pathlib.Path(path).resolve()
    key = hashlib.sha1(STAMP.encode() + path.read_bytes()).hexdigest()
    hit = CACHE / (key + ".json")
    if hit.exists():
        return str(path), json.loads(hit.read_text()), None
    try:
        data = READERS[path.parent.name](path)
    except Bad as e:
        return str(path), None, str(e)
    except Exception as e:
        return str(path), None, "%s: %s" % (type(e).__name__, e)
    CACHE.mkdir(parents=True, exist_ok=True)
    hit.write_text(json.dumps(data))
    return str(path), data, None


def main():
    args = sys.argv[1:]
    report = "--report" in args
    chosen = [a for a in args if not a.startswith("--")]
    paths = chosen or [str(p) for d in READERS for p in sorted((C / d).glob("*.md"))]
    built, failed = collections.defaultdict(dict), 0
    with cf.ProcessPoolExecutor(max_workers=int(os.environ.get("JOBS", 3))) as pool:
        for path, data, err in pool.map(one, paths):
            kind = pathlib.Path(path).parent.name
            if err:
                failed += 1
                print("FAIL %s/%s\n    %s" % (kind, pathlib.Path(path).name, err))
            else:
                built["concepts" if kind == "interview" else kind][data["id"]] = data
                if chosen:
                    print("ok   %s/%s" % (kind, pathlib.Path(path).name))
    if chosen:
        sys.exit(1 if failed else 0)
    lessons, problems, book = built["concepts"], built["problems"], built["handbook"]
    missing = [c for c in CONCEPTS if c not in lessons]
    print("%d/%d lessons, %d problems, %d patterns, %d failed" % (len(lessons), len(CONCEPTS), len(problems), len(book), failed))
    if missing:
        print("missing lessons:", " ".join(missing))
    for p in problems.values():
        bad = [r for r in p["related"] if r not in problems]
        if bad:
            print("note: %s relates to unknown %s" % (p["id"], bad))
        p["related"] = [r for r in p["related"] if r in problems]
    if report:
        write_report(lessons, problems, book)
    if not failed or "--partial" in args:
        emit(lessons, problems, book)
    sys.exit(1 if failed and "--partial" not in args else 0)


def emit(lessons, problems, book):
    out = ROOT / "app/src/main/assets/content"
    shutil.rmtree(out, ignore_errors=True)
    for d in ("concepts", "problems"):
        (out / d).mkdir(parents=True)
    dump = lambda p, x: p.write_text(json.dumps(x, ensure_ascii=False, separators=(",", ":")))
    index = {"stages": CUR["stages"], "concepts": [], "problems": []}
    for c in CUR["concepts"]:
        l = lessons.get(c["id"])
        row = dict(c)
        if l:
            row.update(claim=l["claim"], minutes=l["minutes"], cards=len(l["cards"]))
            dump(out / "concepts" / (c["id"] + ".json"), l)
        index["concepts"].append(row)
    for p in sorted(problems.values(), key=lambda p: (p["stage"], p["level"], p["id"])):
        index["problems"].append({k: p[k] for k in ("id", "title", "level", "tier", "minutes", "concepts", "lookalikes", "tell", "transfer", "stage")}
                                 | {"bug": bool(p["bug"]), "bugtag": (p["bug"] or {}).get("tag", "")})
        dump(out / "problems" / (p["id"] + ".json"), p)
    dump(out / "index.json", index)
    dump(out / "handbook.json", sorted(book.values(), key=lambda b: (b["group"], b["title"])))
    # Every retrieval card, in one file, so a review never opens a hundred lessons.
    dump(out / "cards.json", [{"id": "%s#%d" % (l["id"], i), "c": l["id"], "q": k["q"], "a": k["a"]} for l in lessons.values() for i, k in enumerate(l["cards"])])
    words = lambda s: " ".join(re.findall(r"[a-z0-9]+", s.lower()))
    search = [{"k": "concept", "id": l["id"], "t": l["title"], "x": words(l["claim"] + " " + " ".join(b.get("title", "") + " " + b.get("text", "") for b in l["blocks"]))} for l in lessons.values()]
    search += [{"k": "problem", "id": p["id"], "t": p["title"], "x": words(p["statement"] + " " + " ".join(p["concepts"]))} for p in problems.values()]
    search += [{"k": "pattern", "id": b["id"], "t": b["title"], "x": words(" ".join([b["when"], b["reasoning"], b["invariant"]] + b["signals"]))} for b in book.values()]
    for s in search:
        s["x"] = " ".join(sorted(set(s["x"].split())))
    dump(out / "search.json", search)
    print("assets: %.1f MB" % (sum(f.stat().st_size for f in out.rglob("*") if f.is_file()) / 1e6))


def write_report(lessons, problems, book):
    rows = ["# Curriculum coverage", "", "Generated by `tools/build_content.py --report`. Every snippet, solution and test below was executed to produce it.", ""]
    ex = collections.Counter(b["kind"] for l in lessons.values() for b in l["blocks"])
    rows += ["- Lessons: **%d of %d**" % (len(lessons), len(CONCEPTS)), "- Problems: **%d**" % len(problems), "- Handbook patterns (Python, Java, C++): **%d**" % len(book),
             "- Coding exercises inside lessons: **%d**" % (ex["fill"] + ex["fix"] + ex["write"] + ex["optimise"] + ex["order"]),
             "- Prediction and quiz questions: **%d**" % (ex["predict"] + ex["quiz"]), "- Step-through traces and labs in lessons: **%d**" % (ex["watch"] + ex["lab"]),
             "- Recall cards: **%d**" % sum(len(l["cards"]) for l in lessons.values()),
             "- Debugging challenges: **%d**" % sum(bool(p["bug"]) for p in problems.values()), "- Transfer (disguised) problems: **%d**" % sum(p["transfer"] for p in problems.values()), ""]
    uses = collections.Counter(c for p in problems.values() for c in p["concepts"])
    names = {"core": "essential", "interview": "interview", "cs": "general CS", "contest": "competitive"}
    for s, stage in enumerate(CUR["stages"]):
        rows += ["## Stage %d: %s" % (s, stage["title"]), "", "| Concept | Purpose | Lesson | Blocks | Problems using it |", "|---|---|---|---|---|"]
        for c in CUR["concepts"]:
            if c["stage"] == s:
                l = lessons.get(c["id"])
                rows.append("| %s | %s | %s | %s | %d |" % (c["title"], names[c["tier"]], "yes" if l else "**missing**", len(l["blocks"]) if l else 0, uses[c["id"]]))
        rows.append("")
    (ROOT / "docs/COVERAGE.md").write_text("\n".join(rows))


if __name__ == "__main__":
    main()
