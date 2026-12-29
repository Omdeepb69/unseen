---
id: dp-tree
title: DP on trees
group: Trees
when: A best value or count over a tree, where a choice at a node restricts only its parent and its children.
concepts: [dp-tree, tree-traversals]
tier: interview
time: O(n)
space: O(n)
---
# Signals
- Choose nodes so that no two neighbours are chosen, or every edge is covered
- Longest or most valuable path between any two nodes
- Something is measured again and again for every ancestor
- The input is a tree or a graph with n − 1 edges and no cycle

# Reasoning
A subtree touches the rest of the tree only through its root. So everything above needs only a short report from it: one value for each possible state of that root. Children report first, the parent combines. Every edge is used once, which gives O(n).

# Invariant
When a node is processed, the reports of all its children are final and describe their whole subtrees.

# Python
```python
def parents_first(adjacent, root=0):
    """Visiting order and parents, without recursion."""
    parent = {root: None}
    order = [root]
    for node in order:                   # grows while we read it
        for other in adjacent[node]:
            if other not in parent:
                parent[other] = node
                order.append(other)
    return order, parent


def best_independent(adjacent, value):
    """Largest sum of nodes, no two of them neighbours."""
    order, parent = parents_first(adjacent)
    taken = list(value)
    left_out = [0] * len(value)
    for node in reversed(order):         # children first
        p = parent[node]
        if p is not None:
            taken[p] += left_out[node]
            left_out[p] += max(taken[node], left_out[node])
    return max(taken[0], left_out[0])


def longest_path(adjacent):
    """Number of edges on the longest path."""
    order, parent = parents_first(adjacent)
    arm = [0] * len(adjacent)            # longest way down
    best = 0
    for node in reversed(order):
        p = parent[node]
        if p is not None:
            best = max(best, arm[p] + arm[node] + 1)
            arm[p] = max(arm[p], arm[node] + 1)
    return best
```

# Java
```java
static long bestIndependent(List<List<Integer>> adjacent, long[] value) {
    int n = value.length;
    int[] order = new int[n], parent = new int[n];
    parent[0] = -1;
    int size = 1;
    for (int k = 0; k < size; k++)
        for (int other : adjacent.get(order[k]))
            if (other != parent[order[k]]) {
                parent[other] = order[k];
                order[size++] = other;
            }
    long[] taken = value.clone(), leftOut = new long[n];
    for (int k = n - 1; k > 0; k--) {
        int node = order[k], p = parent[node];
        taken[p] += leftOut[node];
        leftOut[p] += Math.max(taken[node], leftOut[node]);
    }
    return Math.max(taken[0], leftOut[0]);
}
```

# C++
```cpp
long long bestIndependent(const vector<vector<int>>& adjacent,
                          const vector<long long>& value) {
    int n = value.size();
    vector<int> order{0}, parent(n, -1);
    order.reserve(n);
    for (int k = 0; k < (int)order.size(); k++) {
        int node = order[k];
        for (int other : adjacent[node])
            if (other != parent[node]) {
                parent[other] = node;
                order.push_back(other);
            }
    }
    vector<long long> taken = value, leftOut(n, 0);
    for (int k = n - 1; k > 0; k--) {
        int node = order[k], p = parent[node];
        taken[p] += leftOut[node];
        leftOut[p] += max(taken[node], leftOut[node]);
    }
    return max(taken[0], leftOut[0]);
}
```

# Check
```python
chain = [[1], [0, 2], [1, 3], [2]]
assert best_independent(chain, [4, 1, 2, 5]) == 9
assert longest_path(chain) == 3
star = [[1, 2, 3], [0], [0], [0]]
assert best_independent(star, [5, 2, 2, 2]) == 6
assert longest_path(star) == 2
assert best_independent([[]], [7]) == 7
assert longest_path([[]]) == 0
long = [[k for k in (i - 1, i + 1) if 0 <= k < 5000] for i in range(5000)]
assert longest_path(long) == 4999
```

# Variations
- **Recursive form on binary trees**: return a tuple with one value per state, such as `(taken, left_out)`.
- **Return and record**: return the arm that can be extended, record the path that turns at the node.
- **Fewest nodes that cover all edges**: a node that is left out forces all its children in.
- **Three states**: for "every node is watched by itself or a neighbour", distinguish watching, watched, not yet watched.
- **Answer for every node as the root**: a second pass from the root downwards passes on what lies outside each subtree.
- **Choosing k nodes**: each report is a list by count, and children are combined like a knapsack.

# Mistakes
- Returning a value with both arms to the parent. The path would then fork.
- Forcing children to be taken when the node is left out.
- Walking back to the parent in an undirected tree because the parent is not excluded.
- Starting the record at 0 when all values can be negative.

# Edge cases
- Empty tree, single node
- A chain with 100,000 nodes: recursion fails in Python
- A star with one centre
- All values negative

# Fails when
- The graph has cycles. A node could then be reached in two ways, and reports are no longer independent.
- The rule links nodes that are far apart, for example two nodes on the same level.
- Values change between many queries. Use heavy-light decomposition or a flattened tree.
