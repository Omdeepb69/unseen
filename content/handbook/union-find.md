---
id: union-find
title: Union find
group: Graphs
when: Connections are added one by one, and you must know whether two things belong together, not how.
concepts: [union-find, components]
tier: interview
time: O(α(n)) per operation on average, below 5 in practice
space: O(n)
---
# Signals
- "Same group", "connected", "belongs to the same person"
- Edges arrive over time, with questions in between
- "Which edge closes a ring?"
- "How many groups remain?"
- Cheapest network that connects everything
- A relation that carries over: a with b and b with c means a with c

# Reasoning
Walking through the network for each question finds the same groups again and again. Yet only membership is asked for. So give each group a representative and store one link per item that leads towards it. Two items are connected when they lead to the same representative. Merging groups changes one link, whatever their size.

# Invariant
Two items have the same root exactly when the connections added so far join them. The size stored at a root is the size of its group.

# Python
```python
class UnionFind:
    def __init__(self, n):
        self.parent = list(range(n))
        self.size = [1] * n
        self.groups = n

    def find(self, x):
        parent = self.parent
        while parent[x] != x:
            parent[x] = parent[parent[x]]    # path halving
            x = parent[x]
        return x

    def union(self, a, b):
        a, b = self.find(a), self.find(b)
        if a == b:
            return False                     # already together
        if self.size[a] < self.size[b]:
            a, b = b, a
        self.parent[b] = a                   # smaller under larger
        self.size[a] += self.size[b]
        self.groups -= 1
        return True
```

# Java
```java
static class UnionFind {
    final int[] parent, size;
    int groups;

    UnionFind(int n) {
        parent = new int[n];
        size = new int[n];
        groups = n;
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }
    }

    int find(int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    boolean union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) return false;
        if (size[a] < size[b]) { int t = a; a = b; b = t; }
        parent[b] = a;
        size[a] += size[b];
        groups--;
        return true;
    }
}
```

# C++
```cpp
struct UnionFind {
    vector<int> parent, size;
    int groups;

    explicit UnionFind(int n) : parent(n), size(n, 1), groups(n) {
        iota(parent.begin(), parent.end(), 0);
    }

    int find(int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    bool unite(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) return false;
        if (size[a] < size[b]) swap(a, b);
        parent[b] = a;
        size[a] += size[b];
        groups--;
        return true;
    }
};
```

# Check
```python
u = UnionFind(6)
assert u.union(0, 1) and u.union(2, 3) and u.union(1, 3)
assert not u.union(0, 2)
assert u.find(0) == u.find(3) and u.find(0) != u.find(4)
assert u.groups == 3 and u.size[u.find(2)] == 4
assert not u.union(5, 5)
```

# Variations
- **Names instead of numbers**: a dictionary, with `parent.setdefault(x, x)` in find.
- **Records with shared attributes**: remember for each attribute the first record that had it, and merge with that one.
- **Grid cells**: number the cell as `row * width + column`.
- **Only deletions**: process the events backwards, so they become additions.
- **Extra data per group**: keep sum, minimum or maximum at the root and combine them in union.
- **Relations such as "different"**: store the parity to the parent, or use two items for each person.

# Mistakes
- Linking `parent[a] = b` instead of root to root. That tears a out of its group.
- Comparing `parent[a] == parent[b]` instead of the roots.
- Lowering the group count although both ends were together already.
- Using stored roots later, after further merges. Call find again.
- Leaving out both repairs. A chain then makes each find O(n).

# Edge cases
- An edge from an item to itself
- The same edge twice
- Items without any edge are groups of their own
- n = 1

# Fails when
- Connections are removed in unknown order. A merge cannot be undone.
- You need the route or its length. Use BFS or Dijkstra.
- Links go one way only. Use strongly connected components.
