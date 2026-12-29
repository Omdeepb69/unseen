---
id: mst
claim: Split the vertices any way you like: the cheapest edge across the split always belongs to a cheapest network.
minutes: 26
---
## say: Power for six villages
Six villages need electricity. You know the price of a cable between each pair. Every village must be connected to every other, directly or through others. What is the cheapest set of cables?

First observation: the best network contains no cycle. In a cycle you can remove any one cable and everything stays connected, for less money. So the answer is connected and has no cycle: a tree with n − 1 edges. It is called a **minimum spanning tree**, or MST.

The second question is harder. Six villages allow 1,296 different trees. Which one?

## quiz: Is cheapest-first safe?
You buy the cheapest cable of all, between P and Q. Could that be a mistake?

- ( ) Yes, a cheap cable may lead into a corner :: That happens with shortest routes, where one path matters. Here every village must be connected anyway.
- (x) No, swapping P-Q in never costs more :: Add P-Q to such a network. It closes a cycle. Remove another cable of that cycle, which costs at least as much. Everything is still connected.
- ( ) Only if P and Q are far from the others :: Position does not enter the argument. Only the prices are compared.

## key: The cut property
Divide the vertices into two groups, any way you like. A cheapest edge between the groups is contained in some minimum spanning tree.

**Why:** a tree without that edge e connects its ends by another way, which must cross between the groups over some edge f. Replace f by e. It is still a spanning tree, and it costs no more.

## say: Two ways to use one property
**Kruskal** goes through all edges from cheap to expensive. If an edge joins two different pieces, take it. Split the graph into "this piece" and "the rest": no cheaper edge crosses, because all cheaper ones have been looked at. If both ends are in the same piece, skip it. It would close a cycle.

**Prim** grows one piece. The split is "inside" and "outside". Take the cheapest edge that leads out, and repeat.

Both take n − 1 edges, and each one is safe by the cut property.

## predict: Kruskal by hand
Edges are sorted by price. `group` tells the piece of each vertex. What does this print?

```python
edges = [(1, "A", "B"), (2, "B", "C"), (3, "A", "C"), (4, "C", "D")]
group = {v: v for v in "ABCD"}
total = 0
for price, a, b in edges:
    if group[a] != group[b]:
        total += price
        old, new = group[a], group[b]
        for v in group:
            if group[v] == old:
                group[v] = new
print(total)
```

- ( ) 6 :: That takes A-C for 3, which closes a circle, and leaves D without power.
- ( ) 10 :: That is the price of all edges. A-C is skipped because A and C are already connected.
- (x) 7 :: 1 + 2 + 4. The edge of price 3 joins two vertices of the same piece.

## watch: Kruskal with union find
Renaming a whole group costs O(n) per merge. [[union-find]] answers "same piece?" in almost constant time. Watch `parent`.

```python
def cheapest_network(n, edges):
    parent = list(range(n))

    def find(v):
        while parent[v] != v:
            parent[v] = parent[parent[v]]
            v = parent[v]
        return v

    total = 0
    for price, a, b in sorted(edges):
        ra, rb = find(a), find(b)
        if ra != rb:            # joins two pieces
            parent[ra] = rb
            total += price
    return total

print(cheapest_network(4, [(4, 2, 3), (1, 0, 1), (3, 0, 2), (2, 1, 2)]))
```

## quiz: What does Kruskal cost?
There are m edges and n vertices. Which step dominates?

- (x) Sorting the edges, O(m log m) :: Afterwards each edge needs two almost constant finds. The sort is the larger part.
- ( ) The union find operations, O(m × n) :: With path compression, a find costs almost constant time on average, not n steps.
- ( ) Choosing the edges, O(n²) :: Only n − 1 edges are chosen, each during the single pass over the list.

## say: Prim, which you nearly know
Prim looks like [[dijkstra]] with one change. The heap holds edges leading out of the piece, ordered by the price of **that edge alone**, not by the distance from the start.

```python
def prim(graph):
    inside = set()
    heap = [(0, 0)]
    total = 0
    while heap:
        price, v = heappop(heap)
        if v in inside:
            continue
        inside.add(v)
        total += price
        for w, cost in graph[v]:
            if w not in inside:
                heappush(heap, (cost, w))
    return total
```

Cost: O(m log n). If every pair has an edge, m is about n²/2. Then use an array with the cheapest way in per outside vertex: O(n²) and no heap.

## quiz: Prim or Dijkstra?
A triangle: S-A costs 3, S-B costs 3, A-B costs 1. Which statement is true?

- ( ) Both build the same tree here :: Dijkstra keeps S-A and S-B, since 3 is less than 3 + 1. Prim takes S-A (or S-B) and then A-B.
- (x) Prim's tree costs 4, but one route in it is longer than necessary :: From S to B it goes through A: 4 instead of 3. A cheapest network does not promise shortest routes.
- ( ) Dijkstra's tree is cheaper, because it uses shortest routes :: Its two edges cost 3 + 3 = 6. Short routes and a cheap network are different goals.

## order: Dense Prim
Every pair of points has a price. `way[v]` is the cheapest edge from the piece to v. Assemble it.

```python
price = [[0, 5, 2, 9], [5, 0, 1, 4], [2, 1, 0, 7], [9, 4, 7, 0]]
way = price[0][:]
outside = {1, 2, 3}
total = 0
while outside:
    v = min(outside, key=lambda u: way[u])
    outside.remove(v)
    total += way[v]
    for u in outside:
        way[u] = min(way[u], price[v][u])
print(total)
```

```distract
        way[u] = min(way[u], way[v] + price[v][u])
    v = min(outside)
```

## say: What it does not solve
The cut property needs every vertex to be connected and every edge to be usable in both directions. It does not cover:

- **Only some vertices must be connected.** You may use others as junctions. This is the Steiner tree problem, and no fast general method is known.
- **Directed edges.** An edge across the split may point the wrong way. That needs a different algorithm.
- **Shortest routes.** Use Dijkstra.
- **A graph in several pieces.** No spanning tree exists. Check that n − 1 edges were taken.

Negative prices are no problem. The argument only compares prices.

## fix: Not everything is connected
This should return the cheapest total, or -1 when the villages cannot all be connected. It returns a total in every case. Repair it.

- hint: How many edges does a tree with n vertices have?
- hint: Count the edges you take.
- hint: After the loop, compare the count with n − 1.

```python
def power(n, edges):
    parent = list(range(n))

    def find(v):
        while parent[v] != v:
            parent[v] = parent[parent[v]]
            v = parent[v]
        return v

    total = 0
    for price, a, b in sorted(edges):
        ra, rb = find(a), find(b)
        if ra != rb:
            parent[ra] = rb
            total += price
    return total
```

```tests
entry = "power"
cases = [((4, [(1, 0, 1), (1, 2, 3)]), -1, "two pieces"), ((3, [(5, 0, 1), (2, 1, 2), (4, 0, 2)]), 6), ((1, []), 0, "one village"), ((2, []), -1, "no cable possible"), ((3, [(-1, 0, 1), (2, 1, 2), (1, 0, 2)]), 0, "a subsidised cable")]
```

```solution
def power(n, edges):
    parent = list(range(n))

    def find(v):
        while parent[v] != v:
            parent[v] = parent[parent[v]]
            v = parent[v]
        return v

    total = taken = 0
    for price, a, b in sorted(edges):
        ra, rb = find(a), find(b)
        if ra != rb:
            parent[ra] = rb
            total += price
            taken += 1
    return total if taken == n - 1 else -1
```

## say: The bottleneck comes free
In a minimum spanning tree, the route between two vertices has another property: its **most expensive edge is as cheap as possible**, compared with all routes in the graph.

The reason is Kruskal's order. Two vertices become connected at the first price where a connection exists at all.

So "minimise the worst step" can be solved with Kruskal: add edges from cheap to expensive and stop when start and goal are in the same piece.

## lab: graph
Run Prim and Kruskal on the same weighted graph. The order of the chosen edges differs. Compare the totals. Then give all edges the same weight and see how many different trees you can get.

## write: Connect with a head start
Some cables already exist and cost nothing. `built` lists pairs `(a, b)`. `offers` lists `(price, a, b)`. Return the smallest additional cost that connects all n villages, or -1.

- hint: The existing cables are pieces that are already joined before the first purchase.
- hint: Merge all pairs in `built` first, then run Kruskal on the offers.
- hint: Count pieces: start with n, subtract 1 for each merge, and check that 1 is left.

```python
def extend_network(n, built, offers):
    pass
```

```tests
entry = "extend_network"
cases = [((4, [(0, 1)], [(3, 1, 2), (1, 0, 1), (2, 2, 3)]), 5), ((3, [(0, 1), (1, 2)], [(9, 0, 2)]), 0, "nothing to buy"), ((3, [], [(1, 0, 1)]), -1, "one village is cut off"), ((1, [], []), 0, "one village"), ((3, [(0, 1), (1, 0)], [(4, 0, 2), (6, 1, 2)]), 4, "a repeated cable")]
def big(rng, n): return (n, [(v, v + 1) for v in range(0, n - 1, 2)], [(rng.randint(1, 999), v, rng.randrange(v)) for v in range(1, n)] + [(rng.randint(1, 999), rng.randrange(n), rng.randrange(n)) for _ in range(n)])
sizes = [1000, 4000, 12000]
```

```solution
def extend_network(n, built, offers):
    parent = list(range(n))

    def find(v):
        while parent[v] != v:
            parent[v] = parent[parent[v]]
            v = parent[v]
        return v

    pieces, total = n, 0
    free = [(0, a, b) for a, b in built]
    for price, a, b in free + sorted(offers):
        ra, rb = find(a), find(b)
        if ra != rb:
            parent[ra] = rb
            pieces -= 1
            total += price
    return total if pieces == 1 else -1
```

## recall: State the cut property and its exchange argument.
For any split into two groups, a cheapest edge across belongs to some MST. A tree without it crosses the split over another edge that costs at least as much. Swap the two and it is still a spanning tree, no more expensive.

## recall: Why may Kruskal skip an edge whose ends are in the same piece?
It would close a cycle, and every other edge of that cycle came earlier in the sorted order, so it is a most expensive one there. Removing it keeps everything connected.

## recall: What is the only difference between Prim and Dijkstra in the heap?
Prim orders by the price of the single edge leading out of the piece. Dijkstra orders by the total distance from the start.

## recall: Why does an MST not give shortest routes?
It minimises the total price of all edges together. A single route in it may make a detour that saves money elsewhere.

## recall: How does an MST answer "the route whose worst edge is as small as possible"?
The route inside the MST has this property. Adding edges from cheap to expensive, two vertices become connected at the lowest possible maximum price.
