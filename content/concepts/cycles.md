---
id: cycles
claim: Meeting a vertex again proves nothing; meeting one you are still inside of proves a cycle.
minutes: 22
---
## say: The spreadsheet that never finishes
Cell A1 is `=B1+1`. Cell B1 is `=C1*2`. Cell C1 is `=A1`. To compute A1 you need B1, for that C1, and for that A1 again. A spreadsheet has to notice this before it starts calculating.

Draw an arrow from each cell to the cells it needs. The question becomes: does this directed graph contain a route that comes back to where it started?

## predict: Is "seen before" enough?
A first idea: walk the graph with DFS and report a cycle whenever a neighbour was seen before. What does it print for this graph?

```python
needs = {"A": ["B", "C"], "B": ["D"], "C": ["D"], "D": []}
seen = set()

def suspicious(v):
    seen.add(v)
    for w in needs[v]:
        if w in seen or suspicious(w):
            return True
    return False

print(suspicious("A"))
```

- (x) True :: The walk reaches D through B, then sees D again through C. Yet no route returns to its start: the alarm is false.
- ( ) False :: That would be the right answer about the graph. The code asks a different question: was D seen before?
- ( ) RecursionError :: `seen` stops repeated visits, so the walk always ends.

## say: Frontier or settled?
In that example D was already **settled** when C looked at it: everything below D had been explored and it did not lead back. Nothing dangerous.

It would be different if D were still **open**, on the path between the start and C. Then the path leads from D down to C, and C points to D. That closes a circle.

So "seen" must be split. The three states you know from [[dfs]] are enough:

- **unseen**: walk into it
- **frontier**: it is on the current path, so this edge closes a cycle
- **settled**: finished without a cycle, so skip it

## key: The back edge
A directed graph has a cycle exactly when DFS meets an edge to a vertex that is still on the **frontier**.

If such an edge v → w exists, the open path runs from w to v, and the edge closes it. If a cycle exists, take its vertex that is entered first. All others are reached below it, so the last edge of the cycle finds it still open.

## watch: Three states at work
0 is unseen, 1 is frontier, 2 is settled. Vertex 3 is met twice: compare what happens at 1 → 3 with what happens at 2 → 1.

```python
graph = {0: [3, 1], 1: [3, 2], 2: [1], 3: []}
state = {v: 0 for v in graph}

def has_cycle(v):
    state[v] = 1                 # frontier
    for w in graph[v]:
        if state[w] == 1:
            return True          # still open: a circle
        if state[w] == 0 and has_cycle(w):
            return True
    state[v] = 2                 # settled
    return False

print(has_cycle(0), state)
```

## quiz: The forgotten line
You leave out `state[v] = 2`. What goes wrong?

- ( ) Real cycles are missed :: Every open vertex is still marked 1, so true back edges are found as before.
- ( ) The walk no longer ends :: Vertices still leave state 0 when entered, so none is entered twice.
- (x) Harmless graphs are reported as cyclic :: Finished vertices look open for ever. The second route to D in the first example raises the alarm again.

## say: Undirected graphs need another test
In an undirected graph, the edge between a and b appears in both lists. You walk from a to b, and b immediately sees a, which is open. That is the same edge, not a circle.

So remember where you came from. An edge from v to a seen vertex that is **not the parent** of v closes a cycle.

There is a shortcut with [[union-find]] too: add the edges one at a time. An edge whose two ends are already in the same group closes a cycle. (This works for undirected graphs only.)

## quiz: Counting instead of walking
An undirected graph is connected, with 10 vertices and 12 edges. What can you say without looking at the edges?

- (x) It contains a cycle :: Connecting 10 vertices takes 9 edges and gives a tree. Each edge beyond that joins two vertices that already have a route, which closes a circle.
- ( ) It contains exactly 3 cycles :: There are 3 extra edges, but cycles can combine, so the number of different cycles can be higher.
- ( ) Nothing, it depends on where the edges are :: The placement decides which cycles exist, not whether one does.

## order: Extra edges
Print the first edge that closes a cycle, using groups. `parent` leads every vertex to the representative of its group, and two vertices share a group when they lead to the same one.

```python
edges = [(0, 1), (1, 2), (3, 4), (2, 0), (2, 3)]
parent = list(range(5))
def find(v):
    while parent[v] != v:
        v = parent[v]
    return v
for a, b in edges:
    ra, rb = find(a), find(b)
    if ra == rb:
        print(a, b)
        break
    parent[ra] = rb
```

```distract
    if a == b:
    parent[a] = b
```

## fix: Starting in one place
This should say whether a directed graph has a cycle anywhere. It misses some. Find out which.

- hint: Try a graph where vertex 0 has no outgoing edge.
- hint: One walk covers only what its start can reach.
- hint: Start from every vertex that is still unseen. The states are shared between the walks.

```python
def cyclic(graph):
    state = [0] * len(graph)

    def visit(v):
        state[v] = 1
        for w in graph[v]:
            if state[w] == 1:
                return True
            if state[w] == 0 and visit(w):
                return True
        state[v] = 2
        return False

    return visit(0)
```

```tests
entry = "cyclic"
cases = [(([[1], [2], [0]],), True), (([[], [2], [1]],), True, "0 cannot reach the cycle"), (([[1, 2], [3], [3], []],), False, "two routes, no cycle"), (([[0,]],), True, "an edge to itself"), (([[], [0]],), False)]
```

```solution
def cyclic(graph):
    state = [0] * len(graph)

    def visit(v):
        state[v] = 1
        for w in graph[v]:
            if state[w] == 1:
                return True
            if state[w] == 0 and visit(w):
                return True
        state[v] = 2
        return False

    return any(state[v] == 0 and visit(v)
               for v in range(len(graph)))
```

## say: Without recursion
A chain of 5,000 cells crashes the recursive version. The stack of iterators from [[dfs]] carries over, because the frontier is exactly the vertices on that stack:

```python
state[s] = 1
stack = [(s, iter(graph[s]))]
while stack:
    v, rest = stack[-1]
    for w in rest:
        if state[w] == 1:
            return True
        if state[w] == 0:
            state[w] = 1
            stack.append((w, iter(graph[w])))
            break
    else:
        state[v] = 2
        stack.pop()
```

A plain stack that pops at once will not do here. It has no moment when v is finished, so it cannot tell frontier from settled.

## lab: graph
Turn on arrows and build a diamond: A → B → D and A → C → D. Run DFS and watch what happens when D is met the second time. Is that a cycle? Then choose Topological, reverse one arrow by removing and redrawing it, and see which change leaves vertices waiting for ever.

## write: Show me the circle
Return the vertices of any directed cycle, in order, such as `[1, 4, 2]` for 1 → 4 → 2 → 1. Return `[]` if there is none. The graph may contain long chains, so do not recurse.

- hint: When you meet a frontier vertex w, the cycle is the part of the current path that starts at w.
- hint: The vertices on the stack, from bottom to top, are the current path.
- hint: Collect `path = [v for v, _ in stack]` and slice it from `path.index(w)`.

```python
def find_cycle(graph):
    pass
```

```tests
entry = "find_cycle"
cases = [(([[1], [2], [0]],), [0, 1, 2]), (([[1, 2], [3], [3], []],), [], "no cycle"), (([[1], [2], [3], [1]],), [1, 2, 3], "a tail leads into it"), (([[], [1]],), [1], "an edge to itself"), (([],), [], "empty")]
def check(args, got, want):
    graph = args[0]
    if not want or not got:
        return got == want
    return len(set(got)) == len(got) and all(b in graph[a] for a, b in zip(got, got[1:] + got[:1]))
def big(rng, n): return ([[v + 1] for v in range(n - 1)] + [[n // 2]],)
sizes = [3000, 10000, 30000]
```

```solution
def find_cycle(graph):
    state = [0] * len(graph)
    for s in range(len(graph)):
        if state[s]:
            continue
        state[s] = 1
        stack = [(s, iter(graph[s]))]
        while stack:
            v, rest = stack[-1]
            for w in rest:
                if state[w] == 1:
                    path = [u for u, _ in stack]
                    return path[path.index(w):]
                if state[w] == 0:
                    state[w] = 1
                    stack.append((w, iter(graph[w])))
                    break
            else:
                state[v] = 2
                stack.pop()
    return []
```

## recall: In a directed graph, why is an edge to a seen vertex not proof of a cycle?
The vertex may be settled: reached by another route and finished. Only an edge to a vertex on the current path closes a circle.

## recall: Why must an undirected cycle check ignore the parent?
Each undirected edge is stored at both ends. Right after walking from a to b, b sees a through the very same edge.

## recall: Why can union find detect cycles only in undirected graphs?
Same group means "joined by some route", without direction. In a directed diamond the last edge joins two vertices of one group although no route returns to its start.

## recall: Why does a stack that pops a vertex at once fail for directed cycle detection?
It has no moment at which a vertex is finished, so it cannot tell a vertex on the current path from one that is settled.
