---
id: topological
claim: Whatever waits for nothing can go first; remove it, and something else stops waiting.
minutes: 24
---
## say: Getting dressed
Socks before shoes. Trousers before shoes and before the belt. Shirt before the belt. In which order do you get dressed?

You could try orders until one respects every rule. With 10 pieces there are 3,628,800 orders.

Ask a smaller question: what can go **first**? Whatever waits for nothing: socks, trousers, shirt. Put one on. Now cross out the rules that mention it as the "before" side, and ask the same question again.

## predict: One round by hand
`waiting` counts how many things must come before each piece. Trousers go on first. What does this print?

```python
rules = [("socks", "shoes"), ("trousers", "shoes"),
         ("trousers", "belt"), ("shirt", "belt")]
waiting = {p: 0 for rule in rules for p in rule}
for before, after in rules:
    waiting[after] += 1

for before, after in rules:      # trousers are on
    if before == "trousers":
        waiting[after] -= 1
print(waiting["shoes"], waiting["belt"])
```

- ( ) 0 0 :: Shoes still wait for the socks, and the belt for the shirt.
- ( ) 2 2 :: That is the count before the trousers are on.
- (x) 1 1 :: Each waited for two things, and trousers were one of them.

## say: Never recount
Searching all pieces for one with count 0 after every step costs O(n²). But a count becomes 0 only at the moment you subtract from it. So look exactly there, and keep the ready vertices in a queue.

- Count the incoming edges of every vertex: its **in-degree**.
- Put every vertex with in-degree 0 on the frontier.
- Take one, settle it, subtract 1 from each vertex it points to. A count that reaches 0 joins the frontier.

The result is a **topological order**: every edge points from an earlier vertex to a later one. This method is known as Kahn's algorithm.

## watch: Counts falling to zero
Watch `waiting` and `ready`. Each edge is used once, at the moment its start is settled.

```python
from collections import deque

def order(n, edges):
    graph = [[] for _ in range(n)]
    waiting = [0] * n
    for a, b in edges:
        graph[a].append(b)
        waiting[b] += 1
    ready = deque(v for v in range(n) if waiting[v] == 0)
    result = []
    while ready:
        v = ready.popleft()
        result.append(v)
        for w in graph[v]:
            waiting[w] -= 1
            if waiting[w] == 0:
                ready.append(w)
    return result

print(order(5, [(0, 2), (1, 2), (1, 3), (2, 4), (3, 4)]))
```

## key: Why something is always ready
If every remaining vertex waited for another remaining vertex, you could walk backwards for ever. There are finitely many vertices, so the walk would repeat one: a **cycle**.

So without cycles, something is always ready. And if the frontier runs empty early, the vertices left over are blocked by a cycle.

## quiz: Too short
`order` is called with 6 vertices and returns a list of 4. What does it mean?

- ( ) The two missing vertices have no edges :: Vertices without edges have in-degree 0 and are ready from the start. They appear in the result.
- (x) The two missing vertices are on a cycle or behind one :: Their counts never reach 0, because something they wait for never gets settled.
- ( ) The queue should have been a stack :: Order of taking ready vertices changes the result, never its length.

## say: One order of many
Socks, trousers, shirt and shirt, trousers, socks are both fine. A topological order is usually not unique.

If a problem demands a special one, change how you pick from the ready set. For the smallest vertex first, replace the queue by a heap from [[heaps]]: O(m + n log n).

The order is **unique** exactly when there is never more than one ready vertex.

A graph without directed cycles is called a **DAG**, a directed acyclic graph. Only DAGs have a topological order: on a cycle, each vertex would have to come before itself.

## order: Only the counts
Print an order for a small DAG, using a list as a growing queue.

```python
graph = {0: [1], 1: [3], 2: [1, 3], 3: []}
waiting = {v: 0 for v in graph}
for v in graph:
    for w in graph[v]:
        waiting[w] += 1
ready = [v for v in graph if waiting[v] == 0]
for v in ready:
    for w in graph[v]:
        waiting[w] -= 1
        if waiting[w] == 0:
            ready.append(w)
print(ready)
```

```distract
        waiting[v] += 1
        if waiting[w] >= 0:
```

## say: The other way: read DFS backwards
In [[dfs]] a vertex is settled after everything reachable from it is settled. So if v has an edge to w, then w is settled **before** v, provided there is no cycle.

Write down the vertices as you leave them and reverse the list. Every edge now points forwards.

Both methods cost O(n + m). Kahn's needs no recursion and reports a cycle by itself: compare lengths. The DFS version fits when you are writing a DFS anyway, but then you must check for frontier vertices to notice cycles.

## quiz: Entering or leaving?
You record vertices when you **enter** them, without reversing. Edges: 0 → 1, 0 → 2, 2 → 1. DFS visits neighbours in list order from 0. Is the record a valid order?

- ( ) Yes, a parent is always entered before its children :: Only before those it discovers. Vertex 1 was discovered by 0, and 2 also has to come before it.
- (x) No, it gives 0, 1, 2, but 2 must come before 1 :: 1 is entered from 0 before 2 is touched. Recording on leaving gives 1, 2, 0, reversed 0, 2, 1.
- ( ) Yes, if the graph has no cycle :: This graph has none, and the order is still wrong.

## fix: Direction of the arrows
Each pair `(task, needs)` says that `task` can start only after `needs` is done. Return an order of all tasks, or `[]` if it is impossible. The result comes out backwards. Repair it.

- hint: For the pair `(1, 0)`, which task must come first?
- hint: An edge should point from what is done first to what waits for it.
- hint: `needs` unlocks `task`, and `task` is the one that waits.

```python
from collections import deque

def plan(n, pairs):
    graph = [[] for _ in range(n)]
    waiting = [0] * n
    for task, needs in pairs:
        graph[task].append(needs)
        waiting[needs] += 1
    ready = deque(v for v in range(n) if waiting[v] == 0)
    result = []
    while ready:
        v = ready.popleft()
        result.append(v)
        for w in graph[v]:
            waiting[w] -= 1
            if waiting[w] == 0:
                ready.append(w)
    return result if len(result) == n else []
```

```tests
entry = "plan"
cases = [((2, [(1, 0)]), [0, 1]), ((4, [(1, 0), (2, 0), (3, 1), (3, 2)]), [0, 1, 2, 3]), ((2, [(0, 1), (1, 0)]), [], "each waits for the other"), ((3, []), [0, 1, 2], "no rules")]
def check(args, got, want):
    n, pairs = args
    if not want:
        return got == []
    at = {v: i for i, v in enumerate(got)}
    return sorted(got) == list(range(n)) and all(at[b] < at[a] for a, b in pairs)
```

```solution
from collections import deque

def plan(n, pairs):
    graph = [[] for _ in range(n)]
    waiting = [0] * n
    for task, needs in pairs:
        graph[needs].append(task)
        waiting[task] += 1
    ready = deque(v for v in range(n) if waiting[v] == 0)
    result = []
    while ready:
        v = ready.popleft()
        result.append(v)
        for w in graph[v]:
            waiting[w] -= 1
            if waiting[w] == 0:
                ready.append(w)
    return result if len(result) == n else []
```

## lab: graph
Draw a DAG with two starting points and run a topological sort. Then add one edge that creates a cycle, and predict which vertices never get settled before you run it.

## write: How many rounds?
Every pair `(a, b)` means a before b. You have unlimited helpers and each task takes one day, so all ready tasks run on the same day. Return the number of days until everything is done, or -1 if it is impossible.

- hint: Day 1 handles everything with in-degree 0. What handles day 2?
- hint: Process the frontier one whole layer at a time, and count the layers.
- hint: Count the settled tasks too. Fewer than n at the end means a cycle.

```python
def days(n, pairs):
    pass
```

```tests
entry = "days"
cases = [((4, [(0, 1), (1, 2), (0, 3)]), 3), ((3, []), 1, "all at once"), ((3, [(0, 1), (1, 2), (2, 1)]), -1, "a cycle"), ((0, []), 0, "nothing to do"), ((5, [(0, 4), (1, 4), (2, 4), (3, 4)]), 2)]
def big(rng, n): return (n, [(v, v + 1) for v in range(n - 1)])
sizes = [3000, 10000, 30000]
```

```solution
def days(n, pairs):
    graph = [[] for _ in range(n)]
    waiting = [0] * n
    for a, b in pairs:
        graph[a].append(b)
        waiting[b] += 1
    layer = [v for v in range(n) if waiting[v] == 0]
    done = rounds = 0
    while layer:
        rounds += 1
        done += len(layer)
        later = []
        for v in layer:
            for w in graph[v]:
                waiting[w] -= 1
                if waiting[w] == 0:
                    later.append(w)
        layer = later
    return rounds if done == n else -1
```

## recall: Why is there always a vertex with in-degree 0 in a DAG?
Otherwise you could walk backwards along incoming edges for ever. With finitely many vertices some vertex repeats, which is a cycle.

## recall: How does Kahn's algorithm report a cycle?
The result has fewer than n vertices. Vertices on a cycle, and everything behind it, never reach in-degree 0.

## recall: Why does reversing the DFS leaving order give a topological order?
Without cycles, for an edge v → w the vertex w is always settled before v. Reversed, v comes before w for every edge.

## recall: When is a topological order unique?
When there is exactly one ready vertex at every step. Then each vertex has an edge to the next one in the order.

## recall: What do you check first when a topological order comes out backwards?
The direction of the edges. "a needs b" means the edge runs from b to a, and a is the one whose count goes up.
