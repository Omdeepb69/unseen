import sys, unittest
sys.path.insert(0, __file__.rsplit("/", 1)[0])
import unseen_runner as R

def do(**req):
    ev = []
    R.handle(req, ev.append)
    return ev
def run(src, **kw):
    ev = do(op="run", files={"main.py": src, **kw.pop("extra", {})}, **kw)
    return "".join(e["s"] for e in ev if e["t"] == "out"), next(e for e in ev if e["t"] == "done")
def judge(src, tests, **kw):
    ev = do(op="judge", src=src, tests=tests, **kw)
    return next(e for e in ev if e["t"] in ("verdict", "fatal")), ev

SUM = "entry='total'\nexamples=[(([1,2],),3)]\nedges=[(([],),'empty')]\ndef gen(r): return ([r.randint(-5,5) for _ in range(r.randint(0,6))],)\ndef big(r,n): return ([1]*n,)\nsizes=[2000,4000,8000]"
REF = "def total(a): return sum(a)"

class T(unittest.TestCase):
    def test_output_and_stdin(self):
        out, d = run("n=int(input())\nprint(n*2)", stdin="21\n")
        self.assertEqual((out, d["status"]), ("42\n", "ok"))
    def test_multi_file(self):
        self.assertEqual(run("import util\nprint(util.f())", extra={"util.py": "def f(): return 7"})[0], "7\n")
    def test_infinite_loop_reports_line(self):
        _, d = run("x=0\nwhile True:\n    x+=1", timeout_ms=300)
        self.assertEqual(d["status"], "timeout"); self.assertIn(d["error"]["line"], (2, 3))
    def test_bare_except_cannot_hide_timeout(self):
        _, d = run("while True:\n    try:\n        x=1\n    except Exception:\n        pass", timeout_ms=300)
        self.assertEqual(d["status"], "timeout")
    def test_output_flood(self):
        _, d = run("while True: print('x'*100)", timeout_ms=5000)
        self.assertEqual(d["status"], "output")
    def test_syntax_error(self):
        _, d = run("if True\n  print(1)")
        self.assertEqual((d["error"]["type"], d["error"]["line"]), ("SyntaxError", 1)); self.assertIn("colon", d["error"]["why"])
    def test_index_error_explained(self):
        _, d = run("a=[1]\nprint(a[1])")
        self.assertEqual((d["error"]["line"], d["error"]["habit"]), (2, "bounds"))
    def test_recursion(self):
        self.assertEqual(run("def f(n): return f(n+1)\nf(0)")[1]["error"]["type"], "RecursionError")
    def test_state_does_not_leak(self):
        run("leak=1"); self.assertEqual(run("print('leak' in globals())")[0], "False\n")
    def test_accepted(self):
        self.assertEqual(judge(REF, SUM, reference=REF)[0]["v"], "accepted")
    def test_wrong_on_empty(self):
        v, ev = judge("def total(a):\n    return sum(a) if a else None", SUM, reference=REF)
        self.assertEqual((v["v"], v["tag"]), ("wrong", "empty"))
        self.assertTrue(any(e["t"] == "case" and not e["ok"] and e["call"] == "([],)" for e in ev))
    def test_slow_is_not_wrong(self):
        # Large enough that the fastest machine cannot finish a quadratic scan under the judge's noise floor.
        big = SUM.replace("[2000,4000,8000]", "[5000,10000,20000]")
        v, _ = judge("def total(a):\n    s=0\n    for i in range(len(a)):\n        s = sum(a[:i+1])\n    return s", big, reference=REF)
        self.assertEqual(v["v"], "slow"); self.assertGreater(v["slope"], 1.5)
    def test_plain_loop_is_not_called_slow(self):
        big = SUM.replace("[2000,4000,8000]", "[20000,80000,240000]")
        self.assertEqual(judge("def total(a):\n    s = 0\n    for x in a:\n        s = s + x\n    return s", big, reference=REF)[0]["v"], "accepted")
    def test_missing_entry(self):
        v, _ = judge("def x(): pass", SUM, reference=REF); self.assertIn("total", v["error"]["why"])
    def test_true_is_not_one(self):
        self.assertEqual(judge("def f(a): return 1", "entry='f'\ncases=[((1,),True)]")[0]["v"], "wrong")
    def test_linked_and_tree(self):
        t = "entry='rev'\ntakes=['linked']\nreturns='linked'\ncases=[(([1,2,3],),[3,2,1])]"
        s = "def rev(h):\n    p=None\n    while h: h.next,p,h=p,h,h.next\n    return p"
        self.assertEqual(judge(s, t)[0]["v"], "accepted")
        self.assertEqual(R.from_tree(R.to_tree([1, None, 2, 3])), [1, None, 2, 3])
    def test_short_takes_keeps_every_argument(self):
        self.assertEqual(judge("def f(h, k): return h.val + k", "entry='f'\ntakes=['linked']\ncases=[(([1],2),3)]")[0]["v"], "accepted")
    def test_class(self):
        t = "entry='S'\nkind='class'\ncases=[((['S','push','top'],[[],[4],[]]),[None,None,4])]"
        self.assertEqual(judge("class S:\n    def __init__(s): s.a=[]\n    def push(s,x): s.a.append(x)\n    def top(s): return s.a[-1]", t)[0]["v"], "accepted")
    def test_program_kind(self):
        self.assertEqual(judge("print(int(input())+1)", "kind='program'\ncases=[('4','5')]")[0]["v"], "accepted")
    def test_trace(self):
        t = do(op="trace", src="def f(n):\n    if n==0: return 0\n    return n+f(n-1)\nprint(f(2))")[0]
        self.assertEqual(max(s["d"] for s in t["steps"]), 4); self.assertEqual(t["out"], "3\n"); self.assertFalse(t["truncated"])
    def test_trace_infinite_loop_truncates(self):
        t = do(op="trace", src="i=0\nwhile True:\n    i+=1", max_steps=50)[0]
        self.assertTrue(t["truncated"]); self.assertEqual(len(t["steps"]), 50)
    def test_trace_of_failing_call(self):
        t = do(op="trace", src=REF, tests=SUM, call="([1,2],)")[0]; self.assertEqual(t["steps"][0]["e"], "call")
    def test_complete(self):
        self.assertIn("heappush", do(op="complete", src="import heapq", before="heapq.heapp")[0]["names"])
        self.assertIn("append", do(op="complete", src="a = []", before="a.app")[0]["names"])

if __name__ == "__main__":
    unittest.main()
