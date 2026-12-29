---
id: max-flow-matching
title: Maximum flow and bipartite matching
group: Graphs
when: Limited capacities, routes that share nothing, a cheapest separation, or pairs between two groups.
concepts: [max-flow, matching]
tier: cs
time: O(n × m²) in the worst case; matching O(n × m)
space: O(n + m)
---
# Signals
- "How much can pass from A to B at most", with a limit on each connection
- "How many routes without a shared road"
- "Remove as little as possible so that A and B are separated"
- "Assign as many people as possible, one task each"
- Two kinds of things, and a list of which pairs fit

# Reasoning
Sending along any free path is right as long as it can be undone. For each unit sent from u to v, one unit of capacity from v to u appears. A new path may then redirect an old one. When no path is left, the vertices still reachable form a cut whose edges are all full, and no flow can be larger than a cut.

Matching is the special case with capacity 1 everywhere. The backward edge is the request: "Can you move over?"

# Invariant
At each vertex except source and sink, as much flows in as out. `cap[u][v] + cap[v][u]` never changes.

# Python
```python
from collections import deque

def max_flow(n, edges, s, t):
    cap = [{} for _ in range(n)]
    for u, v, c in edges:
        cap[u][v] = cap[u].get(v, 0) + c
        cap[v].setdefault(u, 0)
    total = 0
    while True:
        parent = {s: None}               # 1. shortest free path
        queue = deque([s])
        while queue and t not in parent:
            u = queue.popleft()
            for v, c in cap[u].items():
                if c > 0 and v not in parent:
                    parent[v] = u
                    queue.append(v)
        if t not in parent:
            return total, set(parent)    # source side of the cut
        path, v = [], t
        while parent[v] is not None:
            path.append((parent[v], v))
            v = parent[v]
        amount = min(cap[u][v] for u, v in path)
        for u, v in path:                # 2. send, allow undo
            cap[u][v] -= amount
            cap[v][u] += amount
        total += amount

def max_matching(can, right):
    partner = [-1] * right

    def place(p, asked):
        for t in can[p]:
            if t not in asked:
                asked.add(t)
                if partner[t] == -1 or place(partner[t], asked):
                    partner[t] = p
                    return True
        return False

    return sum(place(p, set()) for p in range(len(can)))
```

# Java
```java
static int maxFlow(int[][] cap, int s, int t) {   // cap is changed
    int n = cap.length, total = 0;
    while (true) {
        int[] parent = new int[n];
        Arrays.fill(parent, -1);
        parent[s] = s;
        Deque<Integer> queue = new ArrayDeque<>(List.of(s));
        while (!queue.isEmpty() && parent[t] == -1) {
            int u = queue.poll();
            for (int v = 0; v < n; v++) {
                if (cap[u][v] > 0 && parent[v] == -1) {
                    parent[v] = u;
                    queue.add(v);
                }
            }
        }
        if (parent[t] == -1) return total;
        int amount = Integer.MAX_VALUE;
        for (int v = t; v != s; v = parent[v])
            amount = Math.min(amount, cap[parent[v]][v]);
        for (int v = t; v != s; v = parent[v]) {
            cap[parent[v]][v] -= amount;
            cap[v][parent[v]] += amount;
        }
        total += amount;
    }
}

static boolean place(int p, List<List<Integer>> can,
                     int[] partner, boolean[] asked) {
    for (int t : can.get(p)) {
        if (asked[t]) continue;
        asked[t] = true;
        if (partner[t] == -1 || place(partner[t], can, partner, asked)) {
            partner[t] = p;
            return true;
        }
    }
    return false;
}

static int maxMatching(List<List<Integer>> can, int right) {
    int[] partner = new int[right];
    Arrays.fill(partner, -1);
    int pairs = 0;
    for (int p = 0; p < can.size(); p++)
        if (place(p, can, partner, new boolean[right])) pairs++;
    return pairs;
}
```

# C++
```cpp
int maxFlow(vector<vector<int>> cap, int s, int t) {
    int n = cap.size(), total = 0;
    while (true) {
        vector<int> parent(n, -1);
        parent[s] = s;
        queue<int> q;
        q.push(s);
        while (!q.empty() && parent[t] == -1) {
            int u = q.front(); q.pop();
            for (int v = 0; v < n; v++)
                if (cap[u][v] > 0 && parent[v] == -1) {
                    parent[v] = u;
                    q.push(v);
                }
        }
        if (parent[t] == -1) return total;
        int amount = INT_MAX;
        for (int v = t; v != s; v = parent[v])
            amount = min(amount, cap[parent[v]][v]);
        for (int v = t; v != s; v = parent[v]) {
            cap[parent[v]][v] -= amount;
            cap[v][parent[v]] += amount;
        }
        total += amount;
    }
}

int maxMatching(const vector<vector<int>>& can, int right) {
    vector<int> partner(right, -1);
    vector<char> asked;
    function<bool(int)> place = [&](int p) {
        for (int t : can[p]) {
            if (asked[t]) continue;
            asked[t] = 1;
            if (partner[t] == -1 || place(partner[t])) {
                partner[t] = p;
                return true;
            }
        }
        return false;
    };
    int pairs = 0;
    for (int p = 0; p < (int)can.size(); p++) {
        asked.assign(right, 0);
        pairs += place(p);
    }
    return pairs;
}
```

# Check
```python
diamond = [(0, 1, 1), (0, 2, 1), (1, 2, 1), (1, 3, 1), (2, 3, 1)]
assert max_flow(4, diamond, 0, 3)[0] == 2
assert max_flow(3, [(0, 1, 5), (1, 2, 3)], 0, 2) == (3, {0, 1})
assert max_flow(2, [], 0, 1) == (0, {0})
assert max_matching([[0, 1], [0], [1, 2]], 3) == 3
assert max_matching([[0], [0]], 1) == 1
assert max_matching([], 4) == 0
```

# Variations
- **Several sources or sinks**: a super source and a super sink with large capacities.
- **Limit at a vertex**: split it into an entrance and an exit.
- **Which edges form the cut**: those from the source side to the other side.
- **A task needs k people**: capacity k from the task to the sink.
- **Smallest vertex cover in a bipartite graph** = largest matching. Largest independent set = n − matching.
- **Fewest vertex-disjoint paths that cover a DAG** = n − matching, with each vertex once on the left and once on the right.
- **Large inputs**: Dinic for flow, Hopcroft-Karp for matching, O(m × √n).

# Mistakes
- Forgetting the backward edge. The flow is then too small on some inputs.
- Overwriting parallel edges instead of adding their capacities.
- One shared `asked` set for all people in the matching.
- Undirected edges entered in one direction only.

# Edge cases
- No route from source to sink: 0
- A person who fits nothing
- Parallel edges
- Source equals sink: the question makes no sense, so exclude it

# Fails when
- Pairs may form within one group. General matching needs the blossom algorithm.
- Pairs have values and the total counts. Use the Hungarian method or a flow with costs.
- Routes must be short, not numerous. That is a shortest path.
- Chains get longer than about 1,000 people: the recursive search exceeds Python's limit.
