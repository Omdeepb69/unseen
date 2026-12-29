---
id: lca
claim: Two nodes meet where their paths to the root join, and jumps of 1, 2, 4, 8 find that place fast.
minutes: 30
---
## say: Where do two paths meet?
Pick two people in a family tree and ask for their closest shared ancestor. That node is the **lowest common ancestor**, LCA for short. A node counts as its own ancestor, so the LCA of a father and his daughter is the father.

It matters because the route between two nodes goes up to the LCA and down again. Know it, and you know the distance.

For one pair, climb and compare: O(n). For 100,000 pairs in a deep tree that is 10,000,000,000 steps. What repeats between the queries?

## say: Two different problems
**One pair, binary tree**: a frequent interview question. A short recursion solves it, and you write it at the end of this lesson.

**Many pairs, or "k levels up"**: contest material, rare in interviews. That is what the jump table in this lesson is for.

Do not bring the second tool to the first problem.

## predict: Climbing together
`parent[0]` is 0, so the root is its own parent. What does the direct method print for nodes 5 and 4?

```python
parent = [0, 0, 0, 1, 1, 3]
depth = [0, 1, 1, 2, 2, 3]

def meet(u, v):
    while depth[u] > depth[v]:
        u = parent[u]
    while depth[v] > depth[u]:
        v = parent[v]
    while u != v:
        u, v = parent[u], parent[v]
    return u

print(meet(5, 4))
```

- ( ) 0 :: The root is a common ancestor, but not the lowest. The paths 5, 3, 1, 0 and 4, 1, 0 already meet at 1.
- (x) 1 :: First 5 climbs to the level of 4 and becomes 3. Then both step to 1.
- ( ) 3 :: 3 is the parent of 5, but it is not above 4.

## say: Two climbs to speed up
The direct method climbs one level at a time, twice:

1. Lift the deeper node to the level of the other.
2. Lift both together until they meet.

Suppose you had prepared, for every node, the ancestor 1, 2, 4, 8, 16 ... levels up. Then a climb of 13 levels takes three jumps: 8, 4, 1. This is how [[sparse-tables]] cover a range with powers of two.

The table is built from itself. Eight levels up is four up, then four up again:

`up[j][v] = up[j - 1][up[j - 1][v]]`

## watch: The k-th ancestor
The tree is a chain, where node v has parent v − 1. Watch which jumps are taken for k = 6.

```python
parent = [0, 0, 1, 2, 3, 4, 5, 6]

up = [parent]
while len(up) < 3:
    prev = up[-1]
    up.append([prev[p] for p in prev])

def ancestor(v, k):
    j = 0
    while k > 0:
        if k % 2 == 1:        # this power is needed
            v = up[j][v]
        k //= 2
        j += 1
    return v

print(ancestor(7, 6))
```

## quiz: The second climb
Both nodes are on the same level. You do not know how far the meeting point is. You try a jump of 8 and **both land on the same node**. What does this tell you?

- ( ) That node is the LCA :: It is a common ancestor, but there may be a lower one. You may have jumped past it.
- (x) The LCA is there or lower, so do not take this jump :: Stay below and try 4, then 2, then 1. You approach the meeting point from below.
- ( ) The nodes are in different trees :: Landing on the same node shows that they share an ancestor.

## say: Stop one step below
So jump only if the two landing nodes **differ**. Go through the powers from large to small.

If the LCA is d levels up, this takes exactly the jumps that add up to d − 1: every total below d keeps the nodes apart, and d itself does not. At the end both nodes sit right below the LCA. One more step up gives the answer.

The case where one node is above the other must be handled first. After levelling they are already equal, and that node is the answer.

## fill: The full query
`up[0]` is the parent list, with the root as its own parent. Fill the blanks.

- hint: The first loop lifts u by the difference of the levels. It uses the binary digits of that number.
- hint: A jump in the last loop is safe only if the nodes stay different.
- hint: At the end both nodes are children of the answer.

```python
def queries(parent, depth, pairs):
    up = [parent]
    while 2 ** len(up) < len(parent):
        prev = up[-1]
        up.append([prev[p] for p in prev])
    out = []
    for u, v in pairs:
        if depth[u] < depth[v]:
            u, v = v, u
        gap, j = depth[u] - depth[v], 0
        while gap:
            if gap % 2:
                u = up[j][u]
            gap //= 2
            j += 1
        if u != v:
            for row in reversed(up):
                if ___:
                    u, v = row[u], row[v]
            u = ___
        out.append(u)
    return out
```

```tests
entry = "queries"
cases = [(([0, 0, 0, 1, 1, 3], [0, 1, 1, 2, 2, 3], [(5, 4), (5, 2), (3, 5), (0, 4), (2, 2)]), [1, 0, 3, 0, 2]), (([0], [0], [(0, 0)]), [0], "single"), (([0, 0, 1, 2, 3, 3], [0, 1, 2, 3, 4, 4], [(4, 5), (5, 1)]), [3, 1], "chain with a fork")]
```

```solution
def queries(parent, depth, pairs):
    up = [parent]
    while 2 ** len(up) < len(parent):
        prev = up[-1]
        up.append([prev[p] for p in prev])
    out = []
    for u, v in pairs:
        if depth[u] < depth[v]:
            u, v = v, u
        gap, j = depth[u] - depth[v], 0
        while gap:
            if gap % 2:
                u = up[j][u]
            gap //= 2
            j += 1
        if u != v:
            for row in reversed(up):
                if row[u] != row[v]:
                    u, v = row[u], row[v]
            u = up[0][u]
        out.append(u)
    return out
```

## key: Approach from below
Equal landing nodes mean "too far or exactly there", and you cannot tell which. Different landing nodes prove that the meeting point is still above.

So take every jump that keeps the nodes apart, largest first. The answer is the parent of where they stop.

## quiz: Distance
Edges have length 1. What is the distance between u and v, with a their LCA?

- (x) depth[u] + depth[v] − 2 · depth[a] :: From u up to a is depth[u] − depth[a] edges, and the same for v. This works for weighted edges too, with distances from the root.
- ( ) depth[u] + depth[v] − depth[a] :: Both root paths contain the stretch from the root to a, so it must be removed twice.
- ( ) |depth[u] − depth[v]| :: That is right only if one node is above the other.

## say: A second way, from the flat tree
[[euler-tour]] puts the nodes in visiting order. Take u before v in that order. Walking from u to v, the walk leaves the branch it is in and enters the LCA's child that leads to v.

That child is the **shallowest** node between position tin[u] + 1 and tin[v]. Its parent is the LCA.

"Smallest depth in a range, no updates" is what a sparse table answers with one comparison. Preparation is O(n log n), and each query is O(1).

## run: One lookup per query
The table stores pairs (depth, parent), so the minimum brings the answer with it.

```python
parent = [0, 0, 0, 1, 1, 3]
kids = [[1, 2], [3, 4], [], [5], [], []]
depth = [0] * 6
order, stack = [], [0]
while stack:
    u = stack.pop()
    order.append(u)
    for v in reversed(kids[u]):
        depth[v] = depth[u] + 1
        stack.append(v)
tin = [0] * 6
for i, u in enumerate(order):
    tin[u] = i

rows = [[(depth[u], parent[u]) for u in order]]
w = 1
while 2 * w <= len(order):
    prev = rows[-1]
    rows.append([min(prev[i], prev[i + w])
                 for i in range(len(prev) - w)])
    w *= 2

def lca(u, v):
    if u == v:
        return u
    lo, hi = sorted((tin[u], tin[v]))
    lo += 1                               # skip u itself
    j = (hi - lo + 1).bit_length() - 1
    row = rows[j]
    return min(row[lo], row[hi - 2 ** j + 1])[1]

print(lca(5, 4), lca(5, 2), lca(3, 5))
```

## write: The interview version
One pair, one binary tree. `p` and `q` are values that both occur in the tree, and all values differ. Return the value of their lowest common ancestor.

Let the recursion report what it found: ask each node, "is p or q in your branch?".

- hint: Return None if a branch contains neither, otherwise a node that stands for what was found.
- hint: If the node itself is p or q, return it. Anything deeper cannot change the answer.
- hint: If both children return something, p and q are on different sides, so this node is the answer. Otherwise pass on the one that is not None.

```python
def lca_value(root, p, q):
    pass
```

```tests
entry = "lca_value"
takes = ["tree", None, None]
cases = [(([3, 5, 1, 6, 2, 0, 8, None, None, 7, 4], 5, 1), 3), (([3, 5, 1, 6, 2, 0, 8, None, None, 7, 4], 5, 4), 5, "one above the other"), (([3, 5, 1, 6, 2, 0, 8, None, None, 7, 4], 7, 6), 5), (([1, 2], 1, 2), 1, "root"), (([1, None, 2, None, 3], 3, 2), 2, "chain")]
```

```solution
def lca_value(root, p, q):
    def find(node):
        if node is None or node.val in (p, q):
            return node
        left, right = find(node.left), find(node.right)
        if left and right:
            return node
        return left or right
    return find(root).val
```

## say: Choosing in practice
- **One or a few pairs**: climb with parent links, or use the recursion.
- **Many pairs, or k-th ancestor**: the jump table. It needs n · log n entries: about 1,700,000 for 100,000 nodes, or 15 MB of list slots in Python.
- **Very many pairs, distances only**: the flat tree with a sparse table.

The jump table can also carry data. Store the largest edge on each jump next to its target, and a query also returns the largest edge on the route.

If the tree gets new leaves, the table can grow with them. If branches move, all methods here have to start over.

## recall: How is the table of 2ʲ-th ancestors built, and why is it cheap?
up[j][v] = up[j − 1][up[j − 1][v]]: two jumps of half the length. Each of the log n rows takes O(n).

## recall: Why do you jump only when the two landing nodes differ?
If they are equal you may have passed the lowest common ancestor. If they differ it is certainly higher. So taking only those jumps ends exactly one level below the answer.

## recall: Why must both nodes be on the same level before the common climb?
Jumps of equal length keep them on equal levels. Then they reach the LCA at the same moment. From different levels they could pass each other.

## recall: What is the distance between u and v in a tree?
depth[u] + depth[v] − 2 · depth[LCA]. The path from the root to the LCA is contained in both depths and belongs to neither side.

## recall: How does the one-pair recursion on a binary tree recognise the LCA?
It is the node where both sides report a find. If a node is p or q itself, it is returned at once, which covers the case of one node above the other.
