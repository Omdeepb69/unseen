---
id: bfs
title: Breadth-first search
group: Graphs
when: You need the fewest moves between situations and every move costs the same.
concepts: [bfs, graph-modelling]
tier: core
time: O(n + m)
space: O(n)
---
# Signals
- "Fewest steps / moves / changes", "minimum number of operations"
- A grid with walls, a puzzle that changes by one move, words that change by one letter
- "How long until everything is reached" from one or several starting points
- All moves cost the same

# Reasoning
Routes can be exponentially many, but a situation needs to be explored only once: the first arrival uses the fewest moves. A queue takes situations out in the order they were discovered, which is the order of distance. So each vertex is settled once and each edge is read once.

# Invariant
The queue holds vertices at distance d followed by vertices at distance d + 1. `dist[v]` is final from the moment v enters the queue.

# Python
```python
from collections import deque

def fewest_moves(starts, is_goal, moves):
    dist = {s: 0 for s in starts}       # 1. all sources at 0
    queue = deque(dist)
    while queue:
        v = queue.popleft()             # 2. settle the oldest
        if is_goal(v):
            return dist[v]
        for w in moves(v):
            if w not in dist:           # 3. mark on entry
                dist[w] = dist[v] + 1
                queue.append(w)
    return -1
```

# Java
```java
static int[] distances(List<List<Integer>> graph, int... starts) {
    int[] dist = new int[graph.size()];
    Arrays.fill(dist, -1);
    Deque<Integer> queue = new ArrayDeque<>();
    for (int s : starts) {
        if (dist[s] == -1) {
            dist[s] = 0;
            queue.add(s);
        }
    }
    while (!queue.isEmpty()) {
        int v = queue.poll();
        for (int w : graph.get(v)) {
            if (dist[w] == -1) {
                dist[w] = dist[v] + 1;
                queue.add(w);
            }
        }
    }
    return dist;
}
```

# C++
```cpp
vector<int> distances(const vector<vector<int>>& graph,
                      const vector<int>& starts) {
    vector<int> dist(graph.size(), -1);
    queue<int> q;
    for (int s : starts)
        if (dist[s] == -1) { dist[s] = 0; q.push(s); }
    while (!q.empty()) {
        int v = q.front(); q.pop();
        for (int w : graph[v])
            if (dist[w] == -1) {
                dist[w] = dist[v] + 1;
                q.push(w);
            }
    }
    return dist;
}
```

# Check
```python
graph = {0: [1, 2], 1: [3], 2: [3], 3: [4], 4: [], 5: [4]}
assert fewest_moves([0], lambda v: v == 4, graph.get) == 3
assert fewest_moves([0, 3], lambda v: v == 4, graph.get) == 1
assert fewest_moves([0], lambda v: v == 0, graph.get) == 0
assert fewest_moves([4], lambda v: v == 0, graph.get) == -1
```

# Variations
- **Several sources**: put all of them into the queue at distance 0.
- **Recover the route**: store the vertex that discovered each one, walk back from the goal and reverse.
- **Layers**: process `len(queue)` vertices per round when you need the round number.
- **State with extras**: position plus keys held, walls broken or parity.
- **Edges of cost 0 and 1**: use a deque, cost 0 to the front and cost 1 to the back, and compare distances.
- **From both ends**: run two searches and always expand the smaller frontier. Useful when the goal is a single known state.

# Mistakes
- Marking a vertex when it leaves the queue. It is then added once per neighbour.
- `list.pop(0)` instead of `deque.popleft()`: O(n) per step.
- A state that omits something which decides the possible moves.
- Forgetting `0 <= x` in a grid. Python accepts -1 and wraps around.

# Edge cases
- Start equals goal: 0 moves
- The start cell is blocked
- The goal cannot be reached
- No source at all

# Fails when
- Moves have different costs. Use Dijkstra, or a deque if the costs are only 0 and 1.
- The number of states is too large. Count them first: a few million is the limit in Python.
- You need the longest route, or the number of all routes in a graph with cycles.
