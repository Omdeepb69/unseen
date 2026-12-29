---
id: topological-sort
title: Topological sort
group: Graphs
when: Some things must come before others and you need an order, a check that one exists, or values that depend on predecessors.
concepts: [topological, dag-paths, cycles]
tier: interview
time: O(n + m)
space: O(n + m)
---
# Signals
- "Must be done before", "depends on", "requires"
- "Is there a valid order", "can everything be finished"
- "The least time with unlimited parallel work", "the longest chain"
- A DP whose fill order is not visible at first sight

# Reasoning
In a graph without cycles, some vertex waits for nothing: walking backwards could otherwise go on for ever. That vertex can go first. Removing it lowers the counts of its successors, and only there can a new free vertex appear. So one pass over the edges is enough.

# Invariant
`waiting[v]` is the number of predecessors of v that are not settled yet. The frontier holds exactly the unsettled vertices with count 0.

# Python
```python
from collections import deque

def topological_order(n, edges):
    graph = [[] for _ in range(n)]
    waiting = [0] * n
    for before, after in edges:
        graph[before].append(after)
        waiting[after] += 1
    ready = deque(v for v in range(n) if waiting[v] == 0)
    order = []
    while ready:
        v = ready.popleft()              # 1. settle a free one
        order.append(v)
        for w in graph[v]:               # 2. release successors
            waiting[w] -= 1
            if waiting[w] == 0:
                ready.append(w)
    return order if len(order) == n else None   # 3. cycle?
```

# Java
```java
static int[] topologicalOrder(int n, int[][] edges) {
    List<List<Integer>> graph = new ArrayList<>();
    for (int v = 0; v < n; v++) graph.add(new ArrayList<>());
    int[] waiting = new int[n];
    for (int[] e : edges) {
        graph.get(e[0]).add(e[1]);
        waiting[e[1]]++;
    }
    int[] order = new int[n];
    int head = 0, tail = 0;              // order doubles as the queue
    for (int v = 0; v < n; v++) if (waiting[v] == 0) order[tail++] = v;
    while (head < tail) {
        int v = order[head++];
        for (int w : graph.get(v)) if (--waiting[w] == 0) order[tail++] = w;
    }
    return tail == n ? order : null;
}
```

# C++
```cpp
vector<int> topologicalOrder(int n, const vector<pair<int, int>>& edges) {
    vector<vector<int>> graph(n);
    vector<int> waiting(n, 0), order;
    for (auto [before, after] : edges) {
        graph[before].push_back(after);
        waiting[after]++;
    }
    for (int v = 0; v < n; v++)
        if (waiting[v] == 0) order.push_back(v);
    for (size_t head = 0; head < order.size(); head++)
        for (int w : graph[order[head]])
            if (--waiting[w] == 0) order.push_back(w);
    if ((int)order.size() < n) order.clear();   // cycle
    return order;
}
```

# Check
```python
order = topological_order(5, [(0, 2), (1, 2), (2, 3), (2, 4)])
at = {v: i for i, v in enumerate(order)}
assert at[0] < at[2] and at[1] < at[2] < at[3] and at[2] < at[4]
assert topological_order(3, [(0, 1), (1, 2), (2, 1)]) is None
assert topological_order(0, []) == []
assert topological_order(2, []) == [0, 1]
```

# Variations
- **Smallest order**: a heap instead of the queue, O(m + n log n).
- **Rounds or minimum time**: process layer by layer, or pass on `max(start[w], end[v])`.
- **Longest or shortest path in a DAG, number of routes**: update successors in this order.
- **By DFS**: reverse the order in which vertices are settled.
- **Is the order unique?** Yes if the frontier never holds more than one vertex.
- **`graphlib.TopologicalSorter`** in the standard library does this too and raises `CycleError`.

# Mistakes
- Reversed edges. "a needs b" is the edge b → a.
- Forgetting vertices without any edge.
- Not comparing the length of the result with n, so a cycle goes unnoticed.
- Recording DFS vertices on entry instead of on leaving.

# Edge cases
- No edges: every order is valid
- The same edge twice: counted twice and released twice, so it works
- A vertex that requires itself
- Several separate pieces

# Fails when
- The graph has a cycle. Shrink strongly connected components first if groups may be handled together.
- The edges have no direction. "Before" has no meaning there.
- Workers are limited and tasks take different times. That is a scheduling problem and hard in general.
