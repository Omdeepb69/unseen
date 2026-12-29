---
id: graph-basics
claim: Store who touches whom once, and every question about neighbours becomes a lookup.
minutes: 20
---
## say: Things and pairs
You have a list of friendships:

```python
pairs = [("Ana", "Bo"), ("Bo", "Cy"),
         ("Cy", "Ana"), ("Cy", "Di")]
```

Who are Cy's friends? You read every pair and keep the ones that mention Cy. Then someone asks about Bo, and you read every pair again.

There is no first friend and no root. A list has an order and a tree has a parent at the top. This data has neither, only things and the pairs that connect them.

## predict: The cost of asking everyone
Each question rescans all the pairs. What does this print?

```python
people = ["Ana", "Bo", "Cy", "Di"]
pairs = [("Ana", "Bo"), ("Bo", "Cy"),
         ("Cy", "Ana"), ("Cy", "Di")]
looks = 0
for person in people:
    for a, b in pairs:
        looks += 1
print(looks)
```

- ( ) 4 :: That is the cost of one question. The outer loop asks four.
- ( ) 8 :: Each friendship has two ends, so 8 would be the ideal cost. This code does not reach it.
- (x) 16 :: Four people times four pairs. With 1,000 people and 5,000 friendships it is 5,000,000 looks.

## say: The words you need
The things are **vertices**. The pairs are **edges**. Together they form a **graph**. The usual letters are `n` for the number of vertices and `m` for the number of edges.

Two vertices joined by an edge are **neighbours**. A vertex's **degree** is how many edges touch it.

Two questions to ask about any graph:

- Is an edge one-way? A friendship goes both ways: the graph is **undirected**. "Ana follows Bo" goes one way: it is **directed**.
- Does an edge carry a number, such as a distance or a price? Then the graph is **weighted**.

## run: Build it once, ask for free
An **adjacency list** gives every vertex its own list of neighbours. One pass over the edges fills it.

Run it, then add an edge from "Di" to someone new.

```python
from collections import defaultdict

pairs = [("Ana", "Bo"), ("Bo", "Cy"),
         ("Cy", "Ana"), ("Cy", "Di")]

friends = defaultdict(list)
for a, b in pairs:
    friends[a].append(b)     # a sees b
    friends[b].append(a)     # b sees a

for person in friends:
    print(person, friends[person])
```

## quiz: One line goes missing
You delete the line `friends[b].append(a)`. Nothing crashes. What goes wrong?

- ( ) Every friendship is now lost :: Half of the information is still there: each pair is recorded at its first person.
- ( ) Looking up a person is slower :: Lookups are as fast as before. They are fast and wrong.
- (x) Di appears to have no friends :: Di is only ever the second name in a pair, so nothing is stored under Di. The graph has silently become one-way.

## say: Numbered vertices
Most problems name the vertices 0 to n − 1. Then a list of lists is enough, and it is faster than a dictionary:

```python
graph = [[] for _ in range(n)]
for a, b in edges:
    graph[a].append(b)
```

Do not write `[[]] * n`. That makes n references to **one** list, so adding a neighbour to one vertex adds it to all of them.

For a weighted graph, store pairs: `graph[a].append((b, weight))`.

## predict: The shared list
What does this print?

```python
graph = [[]] * 3
graph[0].append(1)
print(graph)
```

- ( ) [[1], [], []] :: This is what `[[] for _ in range(3)]` would give.
- (x) [[1], [1], [1]] :: There is one inner list with three references to it. Changing it through one changes what all three show.
- ( ) [[], [], []] :: `append` does change the list in place, so the 1 has to appear somewhere.

## say: The other way to store it
An **adjacency matrix** is an n × n grid. `m[a][b]` is 1 if there is an edge from a to b.

It answers "are a and b connected?" in one step. It pays for that with n² cells, even when most of them are 0, and listing the neighbours of one vertex means reading a whole row of n cells.

If you need both fast listing and fast "is there an edge?", use a dictionary of **sets**.

## quiz: Choose the storage
A road map has 100,000 junctions and 250,000 roads. You will repeatedly list the roads leaving a junction. Which storage fits?

- (x) An adjacency list :: It holds 500,000 entries, one per road end, and lists a junction's roads without reading anything else.
- ( ) An adjacency matrix, because lookups are O(1) :: It needs 10,000,000,000 cells. The O(1) lookup is real but memory runs out first.
- ( ) The plain list of roads :: Fine for storing, but each question would read all 250,000 roads.

## key: Work follows the edges
Visiting every vertex and reading each one's neighbour list costs **O(n + m)**, not O(n × m).

Each vertex is opened once. Each edge appears in the lists once if it is directed, twice if it is not. That total is the budget of almost every graph algorithm.

## order: Count both directions
In a directed graph, the **out-degree** counts edges leaving a vertex and the **in-degree** counts edges arriving. Build a program that prints both lists.

```python
edges = [(0, 1), (0, 2), (1, 2), (3, 2)]
n = 4
outgoing = [0] * n
incoming = [0] * n
for a, b in edges:
    outgoing[a] += 1
    incoming[b] += 1
print(outgoing)
print(incoming)
```

```distract
    outgoing[b] += 1
for a in range(n):
```

## say: What a tree never had to worry about
A tree is a special graph: connected, with no way back to where you came from. That is why walking a tree in [[trees]] needed no memory.

A graph may contain a **cycle**, a route that returns to its start. Walk one carelessly and you go round for ever.

So every graph walk tracks a state for each vertex:

- **unseen**: not reached yet
- **frontier**: reached, waiting to be explored
- **settled**: finished, never opened again

The next two lessons differ in one decision only: which frontier vertex to take next.

## lab: graph
Build a small graph and run a walk on it. Watch each vertex go from unseen to frontier to settled. Then add an edge that closes a cycle and check that no vertex is settled twice.

## fill: Neighbour lists with prices
Each road is `(a, b, km)` and goes both ways. Return a list where entry `v` holds the `(neighbour, km)` pairs of junction `v`, in the order the roads are given.

- hint: Each road must be recorded twice, once at each end.
- hint: At junction `b`, the neighbour is `a`. The distance is the same.

```python
def road_map(n, roads):
    graph = ___
    for a, b, km in roads:
        graph[a].append((b, km))
        graph[b].append(___)
    return graph
```

```tests
entry = "road_map"
cases = [((3, [(0, 1, 5), (1, 2, 7)]), [[(1, 5)], [(0, 5), (2, 7)], [(1, 7)]]), ((2, []), [[], []], "no roads"), ((3, [(2, 0, 4)]), [[(2, 4)], [], [(0, 4)]], "a junction with no road")]
```

```solution
def road_map(n, roads):
    graph = [[] for _ in range(n)]
    for a, b, km in roads:
        graph[a].append((b, km))
        graph[b].append((a, km))
    return graph
```

## write: Dead ends
Flights are one-way pairs `(a, b)` between airports 0 to n − 1. A **trap** is an airport where at least one flight arrives and none leaves. Return the traps in increasing order.

Do not rescan the flights for every airport.

- hint: What two facts per airport are enough to decide?
- hint: One pass over the flights fills an "arrives" set and a "leaves" set.
- hint: The answer is the first set minus the second, sorted.

```python
def traps(n, flights):
    pass
```

```tests
entry = "traps"
cases = [((4, [(0, 1), (0, 2), (1, 2)]), [2]), ((3, [(0, 1), (1, 0)]), [], "every airport has a way out"), ((3, []), [], "no flights"), ((5, [(0, 4), (1, 3), (1, 4)]), [3, 4], "two traps")]
def big(rng, n): return (n, [(rng.randrange(n // 2), rng.randrange(n)) for _ in range(n)])
sizes = [2000, 8000, 32000]
```

```solution
def traps(n, flights):
    leaves = {a for a, b in flights}
    arrives = {b for a, b in flights}
    return sorted(arrives - leaves)
```

## recall: Why does visiting every vertex and scanning its neighbour list cost O(n + m), not O(n × m)?
Each vertex is opened once, and each edge appears in the lists at most twice. You add those costs; you never read all edges per vertex.

## recall: When is an adjacency matrix the right choice?
When the graph is small or dense, so that n² cells are affordable, and you often ask whether one particular edge exists. For sparse graphs it wastes memory and makes listing neighbours cost O(n).

## recall: What goes wrong with `graph = [[]] * n`?
All n entries refer to the same inner list, so appending a neighbour to one vertex appends it to every vertex. Use `[[] for _ in range(n)]`.

## recall: Why must a graph walk remember visited vertices when a tree walk does not?
A graph can contain cycles and several routes to one vertex. Without memory the walk repeats work, possibly for ever. In a tree there is exactly one route down to each node.
