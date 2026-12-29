---
id: bipartite
claim: A graph splits into two sides exactly when no cycle in it has an odd length.
minutes: 18
---
## say: Two buses
A class goes on a trip in two buses. Some pairs of pupils must not share a bus. Is there an arrangement, and what is it?

Trying all splits of 30 pupils means 2³⁰, about 1,000,000,000 of them. But try placing one pupil by hand. Put Ana in bus 0. Everyone she must avoid **has to** go in bus 1. Everyone *they* must avoid has to go in bus 0. After the first pupil there are no decisions left.

## predict: Forced all the way
Conflicts: Ana-Bo, Bo-Cy, Cy-Di. Ana sits in bus 0. What does this print?

```python
avoid = {"Ana": ["Bo"], "Bo": ["Ana", "Cy"],
         "Cy": ["Bo", "Di"], "Di": ["Cy"]}
bus = {"Ana": 0}
line = ["Ana"]
for p in line:                 # the list grows as we go
    for q in avoid[p]:
        if q not in bus:
            bus[q] = 1 - bus[p]
            line.append(q)
print(bus["Cy"], bus["Di"])
```

- (x) 0 1 :: Each step along a conflict switches the bus: Bo 1, Cy 0, Di 1.
- ( ) 1 0 :: Cy is two switches away from Ana, which brings him back to bus 0.
- ( ) 0 0 :: Cy and Di avoid each other, so they cannot share a bus.

## say: When it goes wrong
Add a conflict between Ana and Cy. Now Ana, Bo and Cy all avoid each other, and there are two buses for three people. The walk notices: it looks at the edge Ana-Cy and finds both ends in bus 0.

Could you repair it by starting with Ana in bus 1? No. That swaps every 0 and 1, and the two ends of that edge are still equal. Every placement was forced, so a clash is final. No backtracking is needed.

A graph that can be split like this is **bipartite**. "Two-colourable" means the same.

## key: Odd cycles are the only obstacle
Walking along an edge switches the side. Going once around a cycle must bring you back to your own side, so the number of switches must be **even**.

An odd cycle makes a split impossible. Without odd cycles, two routes to the same vertex always agree on its side, so the walk never clashes.

## quiz: Which of these can be split?
Which graph is **not** bipartite?

- ( ) A tree with 1,000 vertices :: A tree has no cycle at all, so nothing can clash. Colour by depth: even or odd.
- ( ) A grid where cells touch at their sides :: Colour it like a chessboard. Every side step changes the colour, and every cycle is even.
- (x) A ring of 7 vertices :: Going round takes 7 switches and ends on the wrong side.
- ( ) A ring of 8 vertices :: Eight switches bring you back to your own side: alternate around the ring.

## watch: Colouring with a queue
Watch `side` fill up and find the step where the clash is discovered.

```python
from collections import deque

def split(graph):
    side = {0: 0}
    queue = deque([0])
    while queue:
        v = queue.popleft()
        for w in graph[v]:
            if w not in side:
                side[w] = 1 - side[v]    # forced
                queue.append(w)
            elif side[w] == side[v]:
                return None              # odd cycle
    return side

print(split([[1, 3], [0, 2], [1, 3], [2, 0]]))
print(split([[1, 2], [0, 2], [1, 0]]))
```

## quiz: Which walk?
Does the colouring have to be a BFS, as in the code above?

- ( ) Yes, because only BFS knows the true distance :: The side depends on whether a route is even or odd. If there is no odd cycle, all routes to a vertex agree on that, short or long.
- (x) No, any walk that covers every edge works :: Each vertex gets the opposite side of whoever found it, and each edge is checked. DFS does that too.
- ( ) No, but DFS needs a second pass :: DFS can compare the sides at every edge during the same pass.

## fix: The pupils without conflicts
This should return a list of bus numbers, or `[]` when it is impossible. It gives wrong results when the conflicts form more than one piece. Repair it.

- hint: Try `n = 4` with the conflicts `(0, 1)` and `(2, 3)`.
- hint: One walk covers one component, as in the lesson on connected components.
- hint: Start a new walk from every vertex that has no side yet.

```python
def buses(n, conflicts):
    graph = [[] for _ in range(n)]
    for a, b in conflicts:
        graph[a].append(b)
        graph[b].append(a)
    side = [-1] * n
    for s in range(1):
        side[s] = 0
        stack = [s]
        while stack:
            v = stack.pop()
            for w in graph[v]:
                if side[w] == -1:
                    side[w] = 1 - side[v]
                    stack.append(w)
                elif side[w] == side[v]:
                    return []
    return side
```

```tests
entry = "buses"
cases = [((4, [(0, 1), (2, 3)]), [0, 1, 0, 1], "two pieces"), ((3, [(0, 1), (1, 2), (2, 0)]), [], "odd cycle"), ((5, [(1, 2), (2, 3), (3, 1)]), [], "clash away from 0"), ((2, []), [0, 0], "no conflicts")]
def check(args, got, want):
    n, conflicts = args
    if not want:
        return got == []
    return len(got) == n and set(got) <= {0, 1} and all(got[a] != got[b] for a, b in conflicts)
```

```solution
def buses(n, conflicts):
    graph = [[] for _ in range(n)]
    for a, b in conflicts:
        graph[a].append(b)
        graph[b].append(a)
    side = [-1] * n
    for s in range(n):
        if side[s] != -1:
            continue
        side[s] = 0
        stack = [s]
        while stack:
            v = stack.pop()
            for w in graph[v]:
                if side[w] == -1:
                    side[w] = 1 - side[v]
                    stack.append(w)
                elif side[w] == side[v]:
                    return []
    return side
```

## say: Three buses
With three buses the method stops working. Ana in bus 0 leaves **two** options for everyone she avoids. Choices return, and a clash may mean an earlier guess was wrong.

Nobody knows a fast method for deciding whether three colours are enough in general. In practice you try with backtracking, for small inputs only.

So the number two is not a detail. Two sides mean "not here" is the same as "there". That is what makes the walk forced.

## quiz: Hidden sides
Which question is **not** a bipartite check in disguise?

- ( ) Statements "x and y are opposites": can all be true? :: "Opposite" is an edge that switches the side. This is exactly two colours.
- ( ) Can pipes be painted red and blue so that touching pipes differ? :: Pipes are vertices, touching is an edge, and there are two colours.
- (x) Can people be put into two rooms so that friends stay together? :: "Must be equal" is not a switch. This asks about connected components, and everyone in one room always works.

## order: Is it two-sided?
Assemble a check on one connected piece.

```python
graph = [[1, 2], [0, 3], [0, 3], [1, 2]]
side = {0: 0}
stack = [0]
fine = True
while stack:
    v = stack.pop()
    for w in graph[v]:
        if w not in side:
            side[w] = 1 - side[v]
            stack.append(w)
        elif side[w] == side[v]:
            fine = False
print(fine)
```

```distract
            side[w] = side[v]
        elif w in side:
```

## lab: graph
Draw a ring of five and colour it by hand while BFS runs. Then insert one vertex into an edge so that the ring has six.

## write: How unfair can the split be?
The conflicts can be satisfied (you may rely on that). But pupils without any connection leave freedom: each separate piece can be flipped. Return the **largest** number of pupils that can ride in bus 0.

- hint: Within one piece the split is fixed up to swapping. You may choose which side goes to bus 0.
- hint: Pieces do not influence each other, so take the larger side of each.
- hint: Count sides during the walk: `count[side[v]] += 1`.

```python
def fullest_bus(n, conflicts):
    pass
```

```tests
entry = "fullest_bus"
cases = [((4, [(0, 1), (0, 2), (0, 3)]), 3, "a star"), ((3, []), 3, "no conflicts"), ((5, [(0, 1), (2, 3), (3, 4)]), 3, "two pieces"), ((0, []), 0, "nobody"), ((2, [(0, 1)]), 1)]
def big(rng, n): return (n, [(v, rng.randrange(v)) for v in range(1, n)])
sizes = [3000, 10000, 30000]
```

```solution
def fullest_bus(n, conflicts):
    graph = [[] for _ in range(n)]
    for a, b in conflicts:
        graph[a].append(b)
        graph[b].append(a)
    side = [-1] * n
    total = 0
    for s in range(n):
        if side[s] != -1:
            continue
        side[s] = 0
        count = [0, 0]
        stack = [s]
        while stack:
            v = stack.pop()
            count[side[v]] += 1
            for w in graph[v]:
                if side[w] == -1:
                    side[w] = 1 - side[v]
                    stack.append(w)
        total += max(count)
    return total
```

## recall: Why does two-colouring need no backtracking?
After the first vertex of a component is placed, every other side is forced. The other start gives the same split with the sides swapped, so a clash cannot be repaired.

## recall: Why does an odd cycle make a two-way split impossible?
Each edge switches the side. After an odd number of switches you arrive at your starting vertex on the opposite side.

## recall: Why does the method not extend to three colours?
With three colours a neighbour has two possible colours, so choices are no longer forced. No fast general method is known.

## recall: What must the outer loop do in a bipartite check, and why?
Start a walk from every vertex without a side. A clash can sit in a component the first walk never reaches.
