"""The concept dependency graph. Run to regenerate content/curriculum.json after editing."""
import json, pathlib
STAGES = [
 ("Foundations", "Python from nothing, and the habit of turning words into exact steps"),
 ("Cost and proof", "Predicting how code scales, and knowing why it is right"),
 ("Structures", "What each container really does in memory, and what it charges for"),
 ("Patterns", "The small set of ideas behind most interview problems"),
 ("Dynamic programming", "Deriving states instead of remembering tables"),
 ("Graphs", "Reachability, order, distance and flow"),
 ("Specialist", "Contest and advanced material, optional for interviews"),
 ("Interview", "Performing what you know, out loud, on a clock"),
]
# id | title | needs | tier   (tier: core = everyone, interview, cs = general CS, contest = competitive)
RAW = {
0: """
algorithms|What an algorithm is||core
values|Values, names and types|algorithms|core
conditions|Making decisions|values|core
loops|Repeating work|conditions|core
functions|Functions|loops|core
lists|Lists and positions|loops|core
strings|Text as a sequence|lists|core
grids|Loops inside loops, and grids|lists,functions|core
dicts-sets|Dictionaries and sets|lists,functions|core
pythonic|Tuples, unpacking and comprehensions|dicts-sets|core
sort-keys|Sorting with keys|pythonic|core
words-to-steps|From words to steps|dicts-sets,strings|core
debugging|Reading errors, finding bugs|words-to-steps|core
recursion|Functions that call themselves|functions,lists|core
iterators|Iterators, generators and closures|pythonic,functions|core
classes|Classes and objects|functions,dicts-sets|core
""",
1: """
counting-steps|Counting steps|grids,functions|core
big-o|Big O, Omega and Theta|counting-steps|core
cases|Best, worst and average|big-o|core
space|Memory is a cost too|big-o,recursion|core
python-costs|What Python operations really cost|big-o,dicts-sets,sort-keys|core
logarithms|Logarithms: how often can you halve?|big-o|core
constraints|Reading the constraints|python-costs,logarithms|interview
invariants|Invariants: proving a loop right|counting-steps,words-to-steps|core
amortized|Amortized cost|cases|cs
recurrences|Recurrences and the master theorem|recursion,logarithms|cs
combinatorics|Counting without listing|recursion|interview
number-theory|Divisors, primes and remainders|loops,big-o|interview
bits|Bits and bitwise operations|number-theory|interview
""",
2: """
arrays-memory|Arrays in memory|space,python-costs|core
dynamic-arrays|How a list grows|arrays-memory,amortized|cs
string-building|Building strings without waste|dynamic-arrays,strings|interview
linked-lists|Linked lists|arrays-memory,classes|interview
stacks|Stacks|dynamic-arrays|core
queues|Queues and deques|linked-lists,stacks|core
hash-tables|Inside a hash table|arrays-memory,dicts-sets|core
trees|Trees and binary trees|linked-lists,recursion|core
tree-traversals|Walking a tree|trees,stacks,queues|interview
bst|Binary search trees|tree-traversals,logarithms|interview
balanced-trees|Keeping trees balanced|bst|cs
heaps|Heaps and priority queues|trees,logarithms|core
tries|Tries|trees,dicts-sets|interview
union-find|Union find|trees,amortized|interview
fenwick|Fenwick trees|prefix-sums,bits|contest
segment-trees|Segment trees|trees,prefix-sums,recurrences|contest
sparse-tables|Sparse tables|logarithms,prefix-sums|contest
""",
3: """
method|A method for unfamiliar problems|constraints,invariants|core
frequency|Counting and hashing|hash-tables,method|core
two-pointers|Two pointers|method,sort-keys|core
fast-slow|Fast and slow pointers|linked-lists,two-pointers|interview
sliding-window|Sliding window|two-pointers,frequency|core
prefix-sums|Prefix sums|frequency|core
difference-arrays|Difference arrays|prefix-sums|interview
binary-search|Binary search|logarithms,invariants|core
search-answer|Binary search on the answer|binary-search|interview
sorting|How sorting works|recurrences,invariants|core
sort-patterns|Sort first, then think|sorting,two-pointers|interview
intervals|Intervals|sort-patterns|interview
divide-conquer|Divide and conquer|sorting,recurrences|cs
monotonic-stack|Monotonic stacks|stacks,method|interview
monotonic-queue|Monotonic queues|monotonic-stack,queues,sliding-window|interview
heap-patterns|Top k, merging and two heaps|heaps,sort-patterns|interview
greedy|Greedy choices and why they are safe|sort-patterns,invariants|interview
backtracking|Backtracking|recursion,method|interview
subsets-permutations|Subsets, combinations, permutations|backtracking,combinatorics|interview
bitmasks|Sets as numbers|bits,subsets-permutations|interview
memoization|Memoization|recursion,hash-tables,method|core
sweep-line|Sweep line|intervals,difference-arrays|interview
compression|Coordinate compression|sorting,hash-tables,difference-arrays|contest
connections|How the patterns connect|sliding-window,search-answer,monotonic-stack,greedy,memoization|core
""",
4: """
dp-recognise|Recognising dynamic programming|memoization|core
dp-state|Designing the state|dp-recognise|core
dp-transitions|Transitions and base cases|dp-state|core
dp-tabulation|From recursion to a table|dp-transitions|core
dp-1d|One dimension|dp-tabulation|interview
dp-grid|Grids and paths|dp-1d|interview
dp-space|Forgetting on purpose: less memory|dp-grid|interview
dp-reconstruct|Recovering the choices|dp-grid|interview
dp-knapsack|Knapsacks|dp-space|interview
dp-lis|Longest increasing subsequence|dp-1d,binary-search|interview
dp-subsequence|Two sequences|dp-grid|interview
dp-strings|Edit distance and palindromes|dp-subsequence|interview
dp-interval|Interval DP|dp-strings|interview
dp-partition|Partition DP|dp-1d,prefix-sums|interview
dp-tree|DP on trees|dp-transitions,tree-traversals|interview
dp-bitmask|DP over subsets|dp-tabulation,bitmasks|contest
dp-digit|Digit DP|dp-transitions,number-theory|contest
dp-optimisation|Speeding up transitions|dp-partition,monotonic-queue,divide-conquer|contest
""",
5: """
graph-basics|Graphs and how to store them|hash-tables,trees|core
bfs|Breadth-first search|graph-basics,queues|core
dfs|Depth-first search|graph-basics,stacks,recursion|core
components|Connected components|dfs,bfs,union-find|interview
graph-modelling|Finding the hidden graph|bfs,method|interview
cycles|Finding cycles|dfs|interview
bipartite|Two colours|bfs,cycles|interview
topological|Topological order|cycles|interview
dag-paths|Shortest and longest paths in a DAG|topological,dp-recognise|interview
dijkstra|Dijkstra|bfs,heaps,greedy|interview
bellman-ford|Bellman-Ford and negative edges|dijkstra|cs
floyd-warshall|All pairs: Floyd-Warshall|dijkstra,dp-transitions|cs
mst|Minimum spanning trees|union-find,greedy,dijkstra|interview
scc|Strongly connected components|topological|cs
bridges|Bridges and articulation points|dfs|cs
euler-paths|Euler paths|dfs,components|contest
max-flow|Maximum flow|bfs,graph-modelling|cs
matching|Bipartite matching|bipartite,max-flow|contest
""",
6: """
modular|Modular arithmetic|number-theory|contest
sieve|Sieves|number-theory,big-o|contest
kmp|KMP: never re-read a character|strings,invariants|cs
z-function|The Z function|kmp|contest
rolling-hash|Rolling hashes|modular,sliding-window|interview
aho-corasick|Aho-Corasick|tries,kmp,bfs|contest
manacher|Manacher's palindromes|dp-strings|contest
advanced-search|Ternary and parallel search|search-answer|contest
matrix-power|Matrix exponentiation|modular,dp-tabulation|contest
euler-tour|Flattening a tree|tree-traversals,segment-trees|contest
lca|Lowest common ancestor|euler-tour,sparse-tables|contest
heavy-light|Heavy-light decomposition|lca|contest
centroid|Centroid decomposition|lca,divide-conquer|contest
lazy-segment|Lazy propagation|segment-trees|contest
persistent|Persistent structures|segment-trees|contest
treaps|Treaps|balanced-trees|contest
sqrt-decomposition|Square root decomposition|prefix-sums,big-o|contest
mo|Mo's algorithm|sqrt-decomposition,two-pointers|contest
advanced-number-theory|Extended Euclid, CRT and primality|modular,sieve|contest
fft|FFT and NTT|modular,divide-conquer|contest
game-theory|Games and Grundy numbers|memoization,bits|contest
geometry|Computational geometry|sort-patterns|contest
""",
7: """
iv-shape|What an interview measures|method|interview
iv-clarify|Clarifying an ambiguous problem|iv-shape|interview
iv-aloud|Thinking out loud|iv-shape|interview
iv-brute|Say the brute force first|iv-aloud,constraints|interview
iv-tradeoffs|Trade-offs and justifying complexity|iv-brute|interview
iv-stuck|What to do when you are stuck|iv-brute|interview
iv-hints|Using an interviewer's hints|iv-stuck|interview
iv-time|Spending 45 minutes|iv-shape|interview
iv-testing|Testing without a computer|iv-aloud,debugging|interview
iv-followups|Follow-up questions|iv-tradeoffs|interview
iv-python|Python under pressure|python-costs,iv-shape|interview
iv-traps|Traps that catch prepared people|iv-testing|interview
iv-tracks|Preparing for different interview styles|iv-time|interview
""",
}
out, seen = [], set()
for stage, raw in RAW.items():
    for i, line in enumerate(raw.strip().splitlines()):
        cid, title, needs, tier = line.split("|")
        out.append({"id": cid, "title": title, "stage": stage, "order": i, "needs": [n for n in needs.split(",") if n], "tier": tier})
        assert cid not in seen; seen.add(cid)
by = {c["id"]: c for c in out}
state = {}
def visit(c, path):
    assert c in by, "unknown need %s in %s" % (c, path)
    if state.get(c) == 1: raise SystemExit("cycle: " + " > ".join(path + [c]))
    if state.get(c) == 2: return
    state[c] = 1
    for n in by[c]["needs"]: visit(n, path + [c])
    state[c] = 2
for c in by: visit(c, [])
p = pathlib.Path(__file__).parent.parent / "content" / "curriculum.json"
p.write_text(json.dumps({"stages": [{"title": a, "about": b} for a, b in STAGES], "concepts": out}, indent=1))
from collections import Counter
print(len(out), "concepts, acyclic", dict(Counter(c["stage"] for c in out)))
