"""Style and test-design audit. Validation proves the code works; this looks for give-aways and voice slips."""
import re, pathlib, collections, json, sys
sys.path.insert(0, str(pathlib.Path(__file__).parent))
C = pathlib.Path(__file__).parent.parent / "content"
long_right = total = 0; per = collections.Counter(); words = collections.Counter(); where = collections.defaultdict(list); wide = 0
cur = {c["id"]: c for c in json.loads((C / "curriculum.json").read_text())["concepts"]}
def anc(x, s=None):
    s = set() if s is None else s
    for n in cur[x]["needs"]:
        if n not in s: s.add(n); anc(n, s)
    return s
BAD = {"em dash": "—", "simply": r"\bsimply\b", "obviously": r"\bobviously\b", "just": r"\bjust\b", "let's": r"\b[Ll]et's\b", "leetcode": r"(?i)leetcode|hackerrank|codeforces|google|amazon|facebook|microsoft", "exclaim": r"[a-z]!(\s|$)"}
for p in sorted(C.glob("*/*.md")):
    t = p.read_text(); prose = re.sub(r"```.*?```", "", t, flags=re.S)
    for k, r in BAD.items():
        n = len(re.findall(r, prose))
        if n: words[k] += n; where[k].append("%s/%s×%d" % (p.parent.name, p.stem, n))
    wide += sum(len(l) > 76 for f in re.findall(r"```python\n(.*?)```", t, re.S) for l in f.splitlines())
    group = []
    for line in t.splitlines() + [""]:
        m = re.match(r"- \((x| )\) (.*?)\s+::", line)
        if m: group.append((m.group(1) == "x", len(m.group(2))))
        elif group:
            total += 1; r = next((l for ok, l in group if ok), 0); o = [l for ok, l in group if not ok]
            if o and r > max(o) * 1.25 and r - max(o) > 8: long_right += 1; per[p.stem] += 1
            group = []
print("questions %d, correct answer clearly longest in %d (%.0f%%)" % (total, long_right, 100 * long_right / total))
print("worst:", per.most_common(12)); print("code lines over 76:", wide)
for k in words: print(k, words[k], where[k][:14])
