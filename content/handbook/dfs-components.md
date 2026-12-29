---
id: dfs-components
title: Depth-first search and components
group: Graphs
when: You need to know what hangs together, or results that depend on everything below a vertex.
concepts: [dfs, components, cycles]
tier: core
time: O(n + m)
space: O(n)
---
# Signals
- "How many groups / regions / islands", "the largest region", "are these connected"
- "Can everything be reached", "fill the area"
- A result per vertex that needs the finished results of its successors
- "Is there a cycle"

# Reasoning
One walk finds everything connected to its start. Whatever is still unseen belongs to another piece, so start again there. All walks share one record of seen vertices, so the total cost is one pass over the graph and not one per start.

# Invariant
When a walk ends, exactly the component of its start has been marked. When DFS leaves a vertex, everything newly reachable from it is settled.

# Python
```python
def components(graph):
    label = [-1] * len(graph)
    count = 0
    for s in range(len(graph)):
        if label[s] != -1:
            continue
        label[s] = count             # 1. a new piece
        stack = [s]
        while stack:                 # 2. mark all of it
            v = stack.pop()
            for w in graph[v]:
                if label[w] == -1:
                    label[w] = count
                    stack.append(w)
        count += 1
    return count, label

def settle_order(graph):
    seen, order = [False] * len(graph), []
    for s in range(len(graph)):
        if seen[s]:
            continue
        seen[s] = True
        stack = [(s, iter(graph[s]))]
        while stack:
            v, rest = stack[-1]
            for w in rest:
                if not seen[w]:
                    seen[w] = True
                    stack.append((w, iter(graph[w])))
                    break
            else:                    # 3. leaving v
                stack.pop()
                order.append(v)
    return order
```

# Java
```java
static int[] componentLabels(List<List<Integer>> graph) {
    int[] label = new int[graph.size()];
    Arrays.fill(label, -1);
    int count = 0;
    Deque<Integer> stack = new ArrayDeque<>();
    for (int s = 0; s < graph.size(); s++) {
        if (label[s] != -1) continue;
        label[s] = count;
        stack.push(s);
        while (!stack.isEmpty()) {
            int v = stack.pop();
            for (int w : graph.get(v)) {
                if (label[w] == -1) {
                    label[w] = count;
                    stack.push(w);
                }
            }
        }
        count++;
    }
    return label;
}
```

# C++
```cpp
vector<int> componentLabels(const vector<vector<int>>& graph) {
    vector<int> label(graph.size(), -1);
    int count = 0;
    for (int s = 0; s < (int)graph.size(); s++) {
        if (label[s] != -1) continue;
        label[s] = count;
        vector<int> st{s};
        while (!st.empty()) {
            int v = st.back(); st.pop_back();
            for (int w : graph[v])
                if (label[w] == -1) {
                    label[w] = count;
                    st.push_back(w);
                }
        }
        count++;
    }
    return label;
}
```

# Check
```python
assert components([[1], [0], [3], [2], []]) == (3, [0, 0, 1, 1, 2])
assert components([]) == (0, [])
assert settle_order([[1, 2], [3], [3], []]) == [3, 1, 2, 0]
chain = [[v + 1] for v in range(4999)] + [[]]
assert settle_order(chain)[0] == 4999
```

# Variations
- **Grid**: cells are vertices. Compute the four neighbours and mark cells in the grid itself.
- **From the border inwards**: start the walk at all border cells to find what is not enclosed.
- **Directed cycle**: keep three states. An edge to a frontier vertex closes a cycle.
- **Undirected cycle**: an edge to a seen vertex that is not the parent.
- **Two colours**: give each neighbour the opposite colour and compare on every edge.
- **Edges arrive over time**: union find.

# Mistakes
- Recursing on a chain of more than about 1,000 vertices.
- Marking on pop: cells are pushed several times.
- Starting only at vertex 0 and missing other pieces.
- Treating "seen" as proof of a cycle in a directed graph. It may be settled.
- Expecting the plain stack version to give a leaving order.

# Edge cases
- No vertices, or no edges
- A single huge component
- Self-loops and repeated edges
- One row or one column in a grid

# Fails when
- You need the fewest edges. DFS returns some route, not a shortest one. Use BFS.
- Reachability must be mutual in a directed graph. Use strongly connected components.
- Edges are removed over time. Process the removals backwards with union find.
