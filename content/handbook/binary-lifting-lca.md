---
id: binary-lifting-lca
title: Binary lifting and LCA
group: Trees
when: Many questions about ancestors, distances or paths in one fixed tree that may be very deep.
concepts: [lca, euler-tour, sparse-tables]
tier: contest
time: O(n log n) to build, O(log n) per question
space: O(n log n)
---
# Signals
- "The k-th ancestor", "k steps up", "k steps along a route"
- Distance between many pairs of nodes in a tree
- "The largest edge on the route from u to v", without updates
- Every state has exactly one successor, and k is huge
- n and the number of questions near 100,000, and the tree may be a chain

# Reasoning
Climbing one step at a time costs the depth of the tree. Store for each node the ancestor 1, 2, 4, 8, ... steps up. A jump of 2ʲ is two jumps of 2ʲ⁻¹, so each row comes from the one before. Any number of steps is a sum of powers of two. For the meeting point, take every jump, largest first, after which the two nodes still **differ**. They end right below it.

# Invariant
up[j][v] is the 2ʲ-th ancestor of v, and the root is its own parent. In the last loop both nodes are on the same level and different, so the LCA is still above them.

# Python
```python
class Ancestors:
    def __init__(self, parent):
        """parent[root] == -1; numbers in any order."""
        n = len(parent)
        kids = [[] for _ in range(n)]
        root = 0
        for v, p in enumerate(parent):
            if p < 0:
                root = v
            else:
                kids[p].append(v)
        self.depth, stack = [0] * n, [root]
        while stack:                       # no recursion
            u = stack.pop()
            for v in kids[u]:
                self.depth[v] = self.depth[u] + 1
                stack.append(v)
        row = [p if p >= 0 else v for v, p in enumerate(parent)]
        self.up = [row]
        while 2 ** len(self.up) <= max(self.depth):
            row = [row[p] for p in row]    # double the jump
            self.up.append(row)

    def kth(self, v, k):
        """k-th ancestor of v, or -1 above the root."""
        if k > self.depth[v]:
            return -1
        for row in self.up:
            if k & 1:
                v = row[v]
            k >>= 1
        return v

    def lca(self, u, v):
        if self.depth[u] < self.depth[v]:
            u, v = v, u
        u = self.kth(u, self.depth[u] - self.depth[v])
        if u == v:
            return u
        for row in reversed(self.up):
            if row[u] != row[v]:           # stay below
                u, v = row[u], row[v]
        return self.up[0][u]

    def distance(self, u, v):
        d = self.depth
        return d[u] + d[v] - 2 * d[self.lca(u, v)]
```

# Java
```java
static class Ancestors {
    final int[][] up;
    final int[] depth;

    Ancestors(int[] parent) {
        int n = parent.length, levels = 1, root = 0;
        while ((1 << levels) < n) levels++;
        up = new int[levels][n];
        depth = new int[n];
        List<List<Integer>> kids = new ArrayList<>();
        for (int v = 0; v < n; v++) kids.add(new ArrayList<>());
        for (int v = 0; v < n; v++) {
            up[0][v] = parent[v] < 0 ? v : parent[v];
            if (parent[v] < 0) root = v; else kids.get(parent[v]).add(v);
        }
        Deque<Integer> stack = new ArrayDeque<>(List.of(root));
        while (!stack.isEmpty()) {
            int u = stack.pop();
            for (int v : kids.get(u)) {
                depth[v] = depth[u] + 1;
                stack.push(v);
            }
        }
        for (int j = 1; j < levels; j++)
            for (int v = 0; v < n; v++) up[j][v] = up[j - 1][up[j - 1][v]];
    }

    int kth(int v, int k) {
        if (k > depth[v]) return -1;
        for (int j = 0; k > 0; j++, k >>= 1)
            if ((k & 1) == 1) v = up[j][v];
        return v;
    }

    int lca(int u, int v) {
        if (depth[u] < depth[v]) { int t = u; u = v; v = t; }
        u = kth(u, depth[u] - depth[v]);
        if (u == v) return u;
        for (int j = up.length - 1; j >= 0; j--)
            if (up[j][u] != up[j][v]) { u = up[j][u]; v = up[j][v]; }
        return up[0][u];
    }

    int distance(int u, int v) {
        return depth[u] + depth[v] - 2 * depth[lca(u, v)];
    }
}
```

# C++
```cpp
struct Ancestors {
    vector<vector<int>> up;
    vector<int> depth;

    Ancestors(const vector<int>& parent) : depth(parent.size()) {
        int n = parent.size(), levels = 1, root = 0;
        while ((1 << levels) < n) levels++;
        up.assign(levels, vector<int>(n));
        vector<vector<int>> kids(n);
        for (int v = 0; v < n; v++) {
            up[0][v] = parent[v] < 0 ? v : parent[v];
            if (parent[v] < 0) root = v; else kids[parent[v]].push_back(v);
        }
        vector<int> stack{root};
        while (!stack.empty()) {
            int u = stack.back();
            stack.pop_back();
            for (int v : kids[u]) {
                depth[v] = depth[u] + 1;
                stack.push_back(v);
            }
        }
        for (int j = 1; j < levels; j++)
            for (int v = 0; v < n; v++) up[j][v] = up[j - 1][up[j - 1][v]];
    }

    int kth(int v, int k) const {
        if (k > depth[v]) return -1;
        for (int j = 0; k > 0; j++, k >>= 1)
            if (k & 1) v = up[j][v];
        return v;
    }

    int lca(int u, int v) const {
        if (depth[u] < depth[v]) swap(u, v);
        u = kth(u, depth[u] - depth[v]);
        if (u == v) return u;
        for (int j = (int)up.size() - 1; j >= 0; j--)
            if (up[j][u] != up[j][v]) { u = up[j][u]; v = up[j][v]; }
        return up[0][u];
    }

    int distance(int u, int v) const {
        return depth[u] + depth[v] - 2 * depth[lca(u, v)];
    }
};
```

# Check
```python
t = Ancestors([-1, 0, 0, 1, 1, 3])
assert t.lca(5, 4) == 1
assert t.lca(5, 3) == 3
assert t.lca(5, 2) == 0
assert t.kth(5, 2) == 1
assert t.kth(5, 4) == -1
assert t.distance(5, 2) == 4
for n in range(1, 70):
    chain = Ancestors([-1] + list(range(n - 1)))
    assert chain.kth(n - 1, n - 1) == 0
    assert chain.lca(n - 1, n // 2) == n // 2
assert Ancestors([1, -1]).lca(0, 1) == 1
```

# Variations
- **k-th node on a route**: compare k with the length of the first half, then climb from u or from v.
- **Largest edge on a route**: store the maximum of each jump next to its target, and combine them on the way.
- **Any "one successor" system**: teleporters, repeated functions. The same table answers "where am I after 10¹⁸ steps?".
- **O(1) per question**: number the nodes in depth-first order and use a sparse table on the depths.
- **All questions known in advance**: one walk with union find answers them together.

# Mistakes
- Jumping when both landing nodes are equal. That may be above the LCA.
- Forgetting to bring both nodes to the same level first.
- Leaving out the check for u == v after levelling.
- Computing depths by recursion: a chain breaks Python's recursion limit.
- Too few rows for the depth of the tree.

# Edge cases
- A single node
- u equals v, or one is above the other
- k greater than the depth
- The tree is a chain, or a star

# Fails when
- Only one or a few pairs are asked for. Climb with parent links, or use the recursion for binary trees.
- Values on the route change between questions. Use heavy-light decomposition.
- Branches move to other parents. The table would have to be rebuilt.
- The graph has cycles. A shortest route needs a graph search.
