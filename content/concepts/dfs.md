---
id: dfs
claim: Follow one path until it is stuck, then back up; the moment you leave a vertex, everything below it is done.
minutes: 24
---
## say: One string in a maze
You are in a maze with a ball of string. You walk on, always choosing a passage you have not tried. At a dead end you follow the string back to the last junction that still has an untried passage.

You never hold a list of every open junction in the maze. You hold one path: the string.

[[bfs]] spreads in rings. This walk goes deep first. It is **depth-first search**, or DFS, and the string is a stack.

## predict: Which order?
The function visits a vertex, then each unseen neighbour in turn. What does it print?

```python
graph = {0: [1, 2], 1: [3], 2: [3], 3: [4], 4: []}
seen = set()

def visit(v):
    seen.add(v)
    print(v, end=" ")
    for w in graph[v]:
        if w not in seen:
            visit(w)

visit(0)
```

- ( ) 0 1 2 3 4 :: That is the BFS order. DFS does not look at 2 until everything below 1 is finished.
- (x) 0 1 3 4 2 :: From 1 it goes on to 3 and 4. Only after returning to 0 does it try 2, and 3 is no longer unseen.
- ( ) 0 1 3 4 2 3 4 :: This would happen without the `seen` check: 3 and 4 would be explored again from 2.

## watch: The string is the call stack
Step through and watch the frames. The vertices with an open frame are exactly the path from 0 to where you are now.

```python
graph = {0: [1, 2], 1: [3], 2: [3], 3: [0]}
seen = set()
done = []

def visit(v):
    seen.add(v)              # unseen -> frontier
    for w in graph[v]:
        if w not in seen:
            visit(w)
    done.append(v)           # frontier -> settled

visit(0)
print(done)
```

## key: Two moments per vertex
A vertex is on the **frontier** from the moment you enter it until you leave it. It is **settled** when you leave.

When you leave v, every vertex that was unseen on entry and reachable through unseen vertices has been settled. Work done **on leaving** can rely on all of that.

## quiz: What DFS cannot promise
DFS reaches vertex 9 after following 6 edges. What do you know?

- ( ) The shortest route to 9 has 6 edges :: DFS takes the first route it stumbles into. A direct edge from the start might exist and never be tried.
- (x) A route to 9 exists, with at most 6 edges at its shortest :: Reachability is certain. Length is only an upper bound. For fewest edges, use BFS.
- ( ) Every vertex closer than 9 has been visited already :: That is a property of the BFS queue. DFS may have left close vertices for later.

## run: Where recursion breaks
Every step deeper is another Python call, and Python stops you at about 1,000 of them. A graph shaped like a long chain needs one call per vertex.

Run this. Then change 5,000 to 500.

```python
n = 5000
graph = [[v + 1] for v in range(n - 1)] + [[]]
seen = set()

def visit(v):
    seen.add(v)
    for w in graph[v]:
        if w not in seen:
            visit(w)

visit(0)
print(len(seen))
```

```raises
RecursionError
```

## say: Bring your own stack
Raising the limit with `sys.setrecursionlimit` helps for a few tens of thousands of calls, but it uses more memory per level than you need. A list from [[stacks]] has no such limit.

For "which vertices can I reach?", swap the queue of a BFS for a stack:

```python
def reach(graph, start):
    seen = {start}
    stack = [start]
    while stack:
        v = stack.pop()
        for w in graph[v]:
            if w not in seen:
                seen.add(w)
                stack.append(w)
    return seen
```

It visits everything reachable, in O(n + m). But the order is not the order of the recursive version, and there is no moment of "leaving" a vertex.

## say: A stack that knows when you leave
Some later algorithms need the leaving moment. Then each stack entry must remember how far it got in its neighbour list. A Python iterator does exactly that:

```python
def leaving_order(graph, start):
    seen = {start}
    order = []
    stack = [(start, iter(graph[start]))]
    while stack:
        v, rest = stack[-1]        # look, do not pop
        for w in rest:
            if w not in seen:
                seen.add(w)
                stack.append((w, iter(graph[w])))
                break              # go deeper
        else:
            stack.pop()            # no neighbour left
            order.append(v)
    return order
```

The `else` of a `for` runs when the loop ended without `break`. `rest` keeps its position, so when v is on top again, it continues where it stopped.

## order: Assemble the leaving order
The same idea with a list of lists. Build it so that it prints the vertices in the order they are settled.

```python
graph = [[1, 2], [3], [3], []]
seen, order = {0}, []
stack = [(0, iter(graph[0]))]
while stack:
    v, rest = stack[-1]
    for w in rest:
        if w not in seen:
            seen.add(w)
            stack.append((w, iter(graph[w])))
            break
    else:
        stack.pop()
        order.append(v)
print(order)
```

```distract
    v, rest = stack.pop()
            continue
```

## quiz: Popping too early
You write `v, rest = stack.pop()` at the top of the loop instead of `stack[-1]`. What breaks?

- (x) Once the walk goes deeper, v is never resumed :: Its entry is gone, so its remaining neighbours are skipped and it is not recorded as settled.
- ( ) The loop never ends :: Each round removes an entry and vertices are added at most once. It ends too early instead.
- ( ) Vertices are visited twice :: `seen` still prevents that.

## fix: The fill that leaks nowhere
`region` should return how many cells belong to the same region as cell `(r, c)`: cells with the same letter, connected up, down, left or right. It never finishes for a region of two cells. Find out why.

- hint: Take the grid `["aa"]` and write down the stack after each round.
- hint: From the first cell you go to the second. What does the second cell add?
- hint: Something is checked but never updated inside the loop.

```python
def region(grid, r, c):
    rows, cols = len(grid), len(grid[0])
    letter = grid[r][c]
    seen = {(r, c)}
    stack = [(r, c)]
    size = 0
    while stack:
        i, j = stack.pop()
        size += 1
        for x, y in ((i+1, j), (i-1, j), (i, j+1), (i, j-1)):
            if 0 <= x < rows and 0 <= y < cols:
                if grid[x][y] == letter and (x, y) not in seen:
                    stack.append((x, y))
    return size
```

```tests
entry = "region"
cases = [((["b"], 0, 0), 1, "one cell"), ((["aa"], 0, 0), 2, "two cells"), ((["aab", "bab", "bbb"], 0, 0), 3), ((["ab", "ba"], 0, 0), 1, "diagonals do not count"), ((["aaa", "aba", "aaa"], 2, 2), 8, "a ring")]
```

```solution
def region(grid, r, c):
    rows, cols = len(grid), len(grid[0])
    letter = grid[r][c]
    seen = {(r, c)}
    stack = [(r, c)]
    size = 0
    while stack:
        i, j = stack.pop()
        size += 1
        for x, y in ((i+1, j), (i-1, j), (i, j+1), (i, j-1)):
            if 0 <= x < rows and 0 <= y < cols:
                if grid[x][y] == letter and (x, y) not in seen:
                    seen.add((x, y))
                    stack.append((x, y))
    return size
```

## lab: graph
Run DFS and BFS from the same vertex. Compare how large the frontier gets. Then make a long chain and a star, and say in advance which walk needs more memory on each.

## write: Can you get there?
A directed graph is given as a list of neighbour lists. Return `True` if `goal` can be reached from `start`, and `False` otherwise. Chains may have 100,000 vertices, so do not recurse.

- hint: A vertex can reach itself without any edge.
- hint: Keep a stack and a set of seen vertices. Mark a vertex when you push it.
- hint: When the stack is empty, everything reachable is in the set.

```python
def reachable(graph, start, goal):
    pass
```

```tests
entry = "reachable"
cases = [(([[1], [2], [0], [0]], 0, 2), True), (([[1], [2], [0], [0]], 0, 3), False, "wrong direction"), (([[]], 0, 0), True, "already there"), (([[1], [0], []], 1, 2), False, "a cycle without an exit")]
def big(rng, n): return ([[v + 1] for v in range(n - 1)] + [[]], 0, n - 1)
sizes = [5000, 20000, 80000]
```

```solution
def reachable(graph, start, goal):
    seen = {start}
    stack = [start]
    while stack:
        v = stack.pop()
        if v == goal:
            return True
        for w in graph[v]:
            if w not in seen:
                seen.add(w)
                stack.append(w)
    return False
```

## recall: What do you know about the vertices below v at the moment DFS leaves v?
Everything reachable from v through vertices that were unseen when v was entered is already settled. So a result computed on leaving can use the finished results of those vertices.

## recall: Why may DFS not be used for the fewest-edges path?
It commits to the first route it tries. A vertex can be reached by a long route before a direct edge to it has been looked at.

## recall: Recursive DFS works in tests and crashes on a chain of 5,000 vertices. Why, and what is the repair?
Each level is a Python call and the default recursion limit is about 1,000. Use an explicit stack in a list, which is limited only by memory.

## recall: In an iterative DFS that needs the leaving moment, why store an iterator in each stack entry?
When the walk returns to v it must continue with the next neighbour, not start again. The iterator remembers the position, and when it runs out, v is settled.
