"""How far is each brute force from being called slow? A thin margin means a flickering verdict on some phones."""
import sys, pathlib, concurrent.futures as cf
sys.path.insert(0, str(pathlib.Path(__file__).parent)); import build_content as B
def one(p):
    meta, body = B.front(p.read_text()); 
    if meta.get("brute_ok") == "true": return None
    s = dict(B.split_heads(body, "#")); t = B.fences(s["Tests"])[0]["tests"]
    if "def big" not in t: return None
    v = B.judge(B.approach(s["Brute"], "")["code"], t, B.approach(s["Optimal"], "")["code"], n=2); sc = v["scale"]
    if not sc: return (0, p.stem, v["v"])
    last = sc[-1]; limit = max(800, 10 * last["ref"]); return (last["mine"] / limit, p.stem, "%s n=%d mine %.0f ref %.1f slope %s" % (v["v"], last["n"], last["mine"], last["ref"], v.get("slope")))
if __name__ == "__main__":
    with cf.ProcessPoolExecutor(3) as x: r = sorted(filter(None, x.map(one, sorted((B.C / "problems").glob("*.md")))))
    print(len(r), "measured; thinnest:"); [print("%.2f %s %s" % a) for a in r[:16]]
