"""For each concept: is there a problem a learner can be given right after its lesson, knowing only what the lesson rests on?"""
import json, pathlib
i = json.loads((pathlib.Path(__file__).parent.parent / "app/src/main/assets/content/index.json").read_text())
C = {c["id"]: c for c in i["concepts"]}
def anc(x, s):
    for n in C[x]["needs"]:
        if n not in s: s.add(n); anc(n, s)
    return s
order = {c["id"]: (c["stage"], c["order"]) for c in i["concepts"]}
gap = []
for c in i["concepts"]:
    if c["stage"] == 7: continue
    using = [p for p in i["problems"] if c["id"] in p["concepts"]]
    have = anc(c["id"], {c["id"]}); path = {k for k in C if order[k] <= order[c["id"]]} | have
    ready = [p for p in using if set(p["concepts"]) <= path]
    if using and not ready: gap.append((c["id"], [(p["id"], [x for x in p["concepts"] if x not in path]) for p in using]))
print(len(gap), "concepts have problems but none is ready after the lesson")
for g in gap: print(" ", g[0], g[1])
