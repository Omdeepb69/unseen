---
id: bellman-floyd
title: Bellman-Ford and Floyd-Warshall
group: Graphs
when: Edges can be negative, the number of edges is limited, or you need the distance between every pair.
concepts: [bellman-ford, floyd-warshall]
tier: cs
time: O(n × m) and O(n³)
space: O(n) and O(n²)
---
# Signals
- Costs that can be negative: refunds, gains, differences
- "Can you profit from going round in a circle"
- "At most k edges / flights / changes"
- Distances between **all** pairs with n up to about 300
- Conditions of the form x − y ≤ c

# Reasoning
**Bellman-Ford**: without a negative cycle, some shortest route repeats no vertex, so it has at most n − 1 edges. Each round over all edges makes at least one more edge of it final. If round n still improves something, the route contains a cycle that costs less than nothing.

**Floyd-Warshall**: allow the vertices as stopovers one after another. The best route either ignores the new stopover k or splits at it into two parts that are already known.

# Invariant
Bellman-Ford: after k rounds, `dist[v]` is at most the cost of the best route with at most k edges. Floyd-Warshall: after round k, `d[i][j]` is the best route whose stopovers are all among 0 to k.

# Python
```python
def bellman_ford(n, edges, start):
    inf = float("inf")
    dist = [inf] * n
    dist[start] = 0
    for _ in range(n):
        changed = False
        for a, b, cost in edges:
            if dist[a] + cost < dist[b]:
                dist[b] = dist[a] + cost
                changed = True
        if not changed:
            return dist
    return None                  # reachable negative cycle

def floyd_warshall(n, edges):
    inf = float("inf")
    d = [[inf] * n for _ in range(n)]
    for v in range(n):
        d[v][v] = 0
    for a, b, cost in edges:
        d[a][b] = min(d[a][b], cost)
    for k in range(n):           # stopover: outermost
        through = d[k]
        for i in range(n):
            x = d[i][k]
            if x < inf:
                d[i] = [min(p, x + q) for p, q in zip(d[i], through)]
    return d
```

# Java
```java
static final long INF = Long.MAX_VALUE / 4;

static long[] bellmanFord(int n, int[][] edges, int start) {
    long[] dist = new long[n];
    Arrays.fill(dist, INF);
    dist[start] = 0;
    for (int round = 0; round < n; round++) {
        boolean changed = false;
        for (int[] e : edges) {
            if (dist[e[0]] < INF && dist[e[0]] + e[2] < dist[e[1]]) {
                dist[e[1]] = dist[e[0]] + e[2];
                changed = true;
            }
        }
        if (!changed) return dist;
    }
    return null;                 // reachable negative cycle
}

static void floydWarshall(long[][] d) {
    int n = d.length;
    for (int k = 0; k < n; k++)
        for (int i = 0; i < n; i++)
            if (d[i][k] < INF)
                for (int j = 0; j < n; j++)
                    if (d[k][j] < INF)
                        d[i][j] = Math.min(d[i][j], d[i][k] + d[k][j]);
}
```

# C++
```cpp
const long long INF = LLONG_MAX / 4;

// Empty result: a negative cycle is reachable.
vector<long long> bellmanFord(
        int n, const vector<array<int, 3>>& edges, int start) {
    vector<long long> dist(n, INF);
    dist[start] = 0;
    for (int round = 0; round < n; round++) {
        bool changed = false;
        for (auto [a, b, cost] : edges)
            if (dist[a] < INF && dist[a] + cost < dist[b]) {
                dist[b] = dist[a] + cost;
                changed = true;
            }
        if (!changed) return dist;
    }
    return {};
}

void floydWarshall(vector<vector<long long>>& d) {
    int n = d.size();
    for (int k = 0; k < n; k++)
        for (int i = 0; i < n; i++)
            if (d[i][k] < INF)
                for (int j = 0; j < n; j++)
                    if (d[k][j] < INF)
                        d[i][j] = min(d[i][j], d[i][k] + d[k][j]);
}
```

# Check
```python
edges = [(2, 3, 1), (1, 2, -4), (0, 1, 5)]
assert bellman_ford(4, edges, 0) == [0, 5, 1, 2]
assert bellman_ford(2, [(0, 1, 1), (1, 0, -2)], 0) is None
assert floyd_warshall(4, edges)[0] == [0, 5, 1, 2]
assert floyd_warshall(4, edges)[1][3] == -3
loop = floyd_warshall(2, [(0, 1, 1), (1, 0, -2)])
assert any(loop[v][v] < 0 for v in range(2))
```

# Variations
- **At most k edges**: run k rounds and read from a copy of the previous round.
- **A negative cycle anywhere**: start with all distances 0 instead of one start vertex.
- **Show the cycle**: store the predecessor. From a vertex improved in round n, go back n steps to land on the cycle, then follow it around.
- **Profit from products**: cost = −log(rate), with a small tolerance for rounding.
- **x − y ≤ c**: an edge from y to x with cost c. The distances are a solution, and a negative cycle means there is none.
- **Reachability of all pairs**: Floyd-Warshall with `or` and `and`.
- **Smallest worst step for all pairs**: `min(d[i][j], max(d[i][k], d[k][j]))`.

# Mistakes
- Putting the stopover loop inside. The result is then sometimes too large.
- For "at most k edges", using offers of the same round.
- Adding a cost to an integer "infinity" and overflowing, in Java and C++.
- Overwriting a cheap parallel edge with an expensive one.
- Believing that a vertex improved in round n must itself lie on the cycle.

# Edge cases
- A negative cycle that the start cannot reach
- A cycle with total cost 0: harmless
- A negative self-loop
- One vertex

# Fails when
- All costs are non-negative and there is one start. Dijkstra is much faster.
- n is in the thousands for all pairs: n³ is too much. Run Dijkstra from each vertex on a sparse graph.
- You want the shortest route without repeated vertices despite a negative cycle. No fast method is known.
