---
id: dijkstra
title: Dijkstra's shortest paths
group: Graphs
when: You need the cheapest route from one start, and no edge has a negative cost.
concepts: [dijkstra]
tier: interview
time: O((n + m) log n)
space: O(n + m)
---
# Signals
- "Cheapest / fastest / shortest" with different costs per edge
- "When does the last one receive it" with delays
- "Make the worst step as small as possible"
- "Most probable route" with factors between 0 and 1

# Reasoning
Among all vertices on the frontier, take the one with the smallest offer. Any other route to it leaves the settled region through a vertex that is at least as far away, and extending a route never makes it cheaper. So its offer is final. A heap delivers the smallest offer again and again.

# Invariant
Every settled vertex has its true distance. Every other offer is the length of the best route whose inner vertices are all settled.

# Python
```python
from heapq import heappush, heappop

def dijkstra(graph, start):
    dist = [float("inf")] * len(graph)
    dist[start] = 0
    heap = [(0, start)]
    while heap:
        d, v = heappop(heap)             # 1. closest offer
        if d > dist[v]:                  # 2. outdated entry
            continue
        for w, cost in graph[v]:         # 3. relax
            if d + cost < dist[w]:
                dist[w] = d + cost
                heappush(heap, (dist[w], w))
    return dist
```

# Java
```java
static long[] dijkstra(List<List<int[]>> graph, int start) {
    long[] dist = new long[graph.size()];
    Arrays.fill(dist, Long.MAX_VALUE);
    dist[start] = 0;
    PriorityQueue<long[]> heap =
        new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
    heap.add(new long[]{0, start});
    while (!heap.isEmpty()) {
        long[] top = heap.poll();
        int v = (int) top[1];
        if (top[0] > dist[v]) continue;
        for (int[] edge : graph.get(v)) {
            long d = top[0] + edge[1];
            if (d < dist[edge[0]]) {
                dist[edge[0]] = d;
                heap.add(new long[]{d, edge[0]});
            }
        }
    }
    return dist;
}
```

# C++
```cpp
vector<long long> dijkstra(
        const vector<vector<pair<int, int>>>& graph, int start) {
    vector<long long> dist(graph.size(), LLONG_MAX);
    using Entry = pair<long long, int>;
    priority_queue<Entry, vector<Entry>, greater<Entry>> heap;
    dist[start] = 0;
    heap.push({0, start});
    while (!heap.empty()) {
        auto [d, v] = heap.top(); heap.pop();
        if (d > dist[v]) continue;
        for (auto [w, cost] : graph[v])
            if (d + cost < dist[w]) {
                dist[w] = d + cost;
                heap.push({dist[w], w});
            }
    }
    return dist;
}
```

# Check
```python
graph = [[(1, 7), (2, 2)], [], [(1, 3), (3, 8)], [], [(0, 1)]]
assert dijkstra(graph, 0) == [0, 5, 2, 10, float("inf")]
assert dijkstra([[]], 0) == [0]
assert dijkstra([[(1, 0)], [(0, 0)]], 0) == [0, 0]
```

# Variations
- **One goal**: stop when it is popped, not when it is pushed.
- **Smallest worst step**: relax with `max(d, cost)` instead of `d + cost`.
- **Most probable route**: relax with `d * p` and take the largest first (push negative values).
- **Several sources**: push all of them with 0.
- **Extra state**: vertices are pairs such as (town, coupons left).
- **Distance to one goal from everywhere**: reverse the edges and start at the goal.
- **Dense graph**: scan an array for the minimum, O(n²), without a heap.

# Mistakes
- `(vertex, distance)` in the heap instead of `(distance, vertex)`.
- No check for outdated entries, so vertices are expanded again and again.
- Objects in the tuple that cannot be compared: on equal distances Python compares the next item.
- Stopping at the first push of the goal.

# Edge cases
- Start equals goal
- Vertices that cannot be reached keep infinity
- Edges of cost 0
- Parallel edges with different costs

# Fails when
- An edge has a negative cost. Use Bellman-Ford.
- All costs are equal. It works, but BFS is faster and shorter.
- The number of edges on the route is limited. Add that number to the state, or run k rounds of Bellman-Ford.
