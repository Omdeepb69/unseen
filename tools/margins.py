"""How far is each brute force from being called slow? A thin margin means a flickering verdict on some phones.
With --idiomatic: how close does each alternative solution come to being called slow? Those must stay well below 1."""
import sys, pathlib, concurrent.futures as cf
sys.path.insert(0, str(pathlib.Path(__file__).parent)); import build_content as B
IDIOM = "--idiomatic" in sys.argv
def one(p):
    meta, body = B.front(p.read_text()); 
    s = dict(B.split_heads(body, "#"))
    if IDIOM and "Idiomatic" not in s or not IDIOM and meta.get("brute_ok") == "true": return None
    t = B.fences(s["Tests"])[0]["tests"]
    if "def big" not in t: return None
    v = B.judge(B.approach(s["Idiomatic" if IDIOM else "Brute"], "")["code"], t, B.approach(s["Optimal"], "")["code"], n=2); sc = v["scale"]
    if not sc: return (0, p.stem, v["v"])
    last = sc[-1]; limit = max(800, 10 * last["ref"]); return (last["mine"] / limit, p.stem, "%s n=%d mine %.0f ref %.1f slope %s" % (v["v"], last["n"], last["mine"], last["ref"], v.get("slope")))
if __name__ == "__main__":
    with cf.ProcessPoolExecutor(3) as x: r = sorted(filter(None, x.map(one, sorted((B.C / "problems").glob("*.md")))), reverse=IDIOM)
    print(len(r), "measured; thinnest:"); [print("%.2f %s %s" % a) for a in r[:16]]
