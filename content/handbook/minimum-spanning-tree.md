---
id: minimum-spanning-tree
title: Minimum spanning tree
group: Graphs
when: Everything must be connected and the total price of the connections should be as small as possible.
concepts: [mst, union-find]
tier: interview
time: O(m log m)
space: O(n + m)
---
# Signals
- "Connect all ... at the lowest total cost"
- "Which connections can be saved while everything stays connected"
- "Smallest maximum edge so that everything is connected"
- "Divide into k groups that are as far apart as possible"

# Reasoning
The best network has no cycle, since any edge of a cycle could be removed. Divide the vertices into two groups in any way: a cheapest edge between them can always be part of a best tree, because it can replace whichever edge crosses there. Kruskal applies this to pieces, Prim to one growing piece.

# Invariant
The edges chosen so far are contained in some minimum spanning tree.

# Python
```python
from heapq import heappush, heappop

def kruskal(n, edges):               # edges: (price, a, b)
    parent = list(range(n))

    def find(v):
        while parent[v] != v:
            parent[v] = parent[parent[v]]
            v = parent[v]
        return v

    total, taken = 0, []
    for price, a, b in sorted(edges):
        ra, rb = find(a), find(b)
        if ra != rb:                 # joins two pieces
            parent[ra] = rb
            total += price
            taken.append((a, b))
    return (total, taken) if len(taken) == n - 1 else None

def prim(graph):                     # graph[v]: (w, price)
    inside, total = set(), 0
    heap = [(0, 0)]
    while heap:
        price, v = heappop(heap)
        if v in inside:
            continue
        inside.add(v)
        total += price
        for w, cost in graph[v]:
            if w not in inside:
                heappush(heap, (cost, w))   # the edge alone
    return total if len(inside) == len(graph) else None
```

# Java
```java
static int find(int[] parent, int v) {
    while (parent[v] != v) {
        parent[v] = parent[parent[v]];
        v = parent[v];
    }
    return v;
}

// edges: {price, a, b}. Returns -1 if not connected.
static long kruskal(int n, int[][] edges) {
    int[][] sorted = edges.clone();
    Arrays.sort(sorted, (x, y) -> Integer.compare(x[0], y[0]));
    int[] parent = new int[n];
    for (int v = 0; v < n; v++) parent[v] = v;
    long total = 0;
    int taken = 0;
    for (int[] e : sorted) {
        int a = find(parent, e[1]), b = find(parent, e[2]);
        if (a != b) {
            parent[a] = b;
            total += e[0];
            taken++;
        }
    }
    return taken == n - 1 ? total : -1;
}
```

# C++
```cpp
// edges: {price, a, b}. Returns -1 if not connected.
long long kruskal(int n, vector<array<int, 3>> edges) {
    sort(edges.begin(), edges.end());
    vector<int> parent(n);
    iota(parent.begin(), parent.end(), 0);
    auto find = [&](int v) {
        while (parent[v] != v) v = parent[v] = parent[parent[v]];
        return v;
    };
    long long total = 0;
    int taken = 0;
    for (auto [price, a, b] : edges) {
        int ra = find(a), rb = find(b);
        if (ra != rb) {
            parent[ra] = rb;
            total += price;
            taken++;
        }
    }
    return taken == n - 1 ? total : -1;
}
```

# Check
```python
edges = [(4, 2, 3), (1, 0, 1), (3, 0, 2), (2, 1, 2)]
assert kruskal(4, edges)[0] == 7
assert kruskal(3, [(1, 0, 1)]) is None
assert kruskal(1, []) == (0, [])
graph = [[] for _ in range(4)]
for price, a, b in edges:
    graph[a].append((b, price))
    graph[b].append((a, price))
assert prim(graph) == 7
assert prim([[], []]) is None
```

# Variations
- **Every pair has a price** (points in the plane): Prim with an array, O(n²), no heap and no edge list.
- **Some connections exist already**: merge them first, at price 0.
- **k groups as far apart as possible**: stop Kruskal when k pieces are left.
- **Smallest worst edge on a route**: Kruskal until start and goal are in one piece.
- **Maximum spanning tree**: sort in descending order.
- **Something can be built at each vertex** (a well, a power plant): an extra vertex with an edge of that price to each one.

# Mistakes
- In Prim, pushing the distance from the start instead of the price of the edge. That is Dijkstra.
- Not checking that n − 1 edges were taken.
- Comparing `parent[a] != parent[b]` instead of the roots.
- Expecting short routes in the tree.

# Edge cases
- One vertex: price 0
- The graph is not connected
- Equal prices: several trees, one total
- Negative prices are fine

# Fails when
- Only some of the vertices must be connected. That is the Steiner tree problem, and hard.
- The edges are directed.
- You want the shortest route between two vertices. Use Dijkstra.
