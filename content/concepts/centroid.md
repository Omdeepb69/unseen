---
id: centroid
claim: Every tree has a node whose removal leaves no piece larger than half. Cut there, then repeat.
minutes: 28
---
## say: Counting far too many paths
How many pairs of towns in a road tree are exactly 5 roads apart? With 100,000 towns there are about 5,000,000,000 pairs. Even with O(1) per distance ([[lca]]), looking at every pair is too slow.

[[divide-conquer]] handled a similar problem on arrays: split in the middle, solve both halves, then count the pairs that **cross** the middle.

A tree has no middle position. Or does it?

## say: Who needs this
Nobody asks for centroid decomposition in an interview. It is a contest technique for questions about **all paths** or **all pairs** in a tree.

The existence of a balanced cut is a nice small proof, though. "Find the centre of a tree" does appear in interviews in simpler forms.

## say: Every path has a highest cut
Pick any node c. Each path in the tree either goes **through c**, or lies completely inside one of the pieces that remain when c is removed.

Paths through c are easy: both halves start at c, so only the distances to c matter. The other paths are smaller copies of the same problem, one per piece.

If you pick c badly, at the end of a chain, one piece has n − 1 nodes and you get n rounds. You need a node that leaves only small pieces.

## predict: Where to cut
This removes each node in turn and prints the size of the largest remaining piece. The tree is a chain 0-1-2-3-4 with an extra leaf 5 at node 1. What prints?

```python
adj = [[1], [0, 2, 5], [1, 3], [2, 4], [3], [1]]

def piece(v, came_from):
    return 1 + sum(piece(w, v) for w in adj[v] if w != came_from)

worst = [max(piece(w, v) for w in adj[v]) for v in range(6)]
print(worst)
```

- (x) [5, 3, 3, 4, 5, 5] :: Nodes 1 and 2 leave pieces of at most 3, which is half of 6. A tree can have two such nodes.
- ( ) [5, 2, 3, 4, 5, 5] :: Behind node 2, seen from node 1, are the nodes 2, 3 and 4. That is 3.
- ( ) [1, 3, 2, 2, 1, 1] :: These are the numbers of neighbours.

## say: Why such a node must exist
Stand on any node. If a neighbour's piece has more than n/2 nodes, step to that neighbour.

You never step back. The piece ahead has more than n/2 nodes, so everything behind you together has less than n/2. A step back would need the opposite.

A tree has no loops, so a walk that never turns back must end. Where it ends, no piece is larger than n/2. That node is a **centroid**.

The proof is also the algorithm: compute the sizes, then walk towards the large piece.

## watch: Walking to the centroid
The chain 0-1-2-3-4-5-6, rooted at 0. `size` counts the nodes below. Watch `c` move until no child is too large.

```python
kids = [[1], [2], [3], [4], [5], [6], []]
n = len(kids)
size = [1] * n
for v in range(n - 1, -1, -1):
    for w in kids[v]:
        size[v] += size[w]

c = 0
moved = True
while moved:
    moved = False
    for w in kids[c]:
        if size[w] > n // 2:
            c = w
            moved = True
            break
print(c)
```

## quiz: What about the piece above?
The walk only checks the children of c. The piece **above** c, with n − size[c] nodes, is never tested. Why is that safe?

- ( ) The piece above is always empty :: Only at the root.
- (x) We entered c because size[c] was more than n/2 :: So fewer than n/2 nodes are left above. At the starting node there is nothing above.
- ( ) Children always have larger pieces than the parent side :: In general that is false. It holds here because of how c was reached.

## key: Few levels, whole tree per level
Each cut leaves pieces of at most half the size. After log₂ n levels nothing is left.

On one level all pieces together have at most n nodes. So work that is linear in the piece costs O(n) per level and **O(n log n)** in total.

## say: Counting paths through the cut
We want pairs with distance k whose path goes through c. Walk the branches of c **one at a time**. Keep a counter of the distances seen in earlier branches, starting with distance 0 for c itself.

For a branch:

1. For each node at distance d, add the number of earlier nodes at distance k − d.
2. Only then add the branch's own distances to the counter.

## quiz: The order of the two steps
What goes wrong if each node is added to the counter immediately, before the branch is finished?

- ( ) Pairs are counted twice :: Each pair would still be found once, by its later node.
- ( ) Distance 0 is lost :: The centroid is in the counter from the beginning.
- (x) Pairs inside one branch are counted, but their path avoids c :: Their distances to c add up to k, but the true path turns earlier and is shorter.

## fix: Pairs from the same branch
Count pairs with distance exactly `k` whose path passes through node `c`, in the tree given by neighbour lists. This version counts too many.

- hint: Take c with one neighbour a, and a with two leaves. With k = 4 this says 1, but the leaves are 2 apart.
- hint: Which earlier nodes may be partners for a node? Only those from other branches, and c.
- hint: Collect the distances of a branch in a list. Count first, then add the list to `seen`.

```python
from collections import Counter

def through(adj, c, k):
    seen = Counter([0])
    total = 0
    for start in adj[c]:
        stack = [(start, c, 1)]
        while stack:
            v, came_from, d = stack.pop()
            total += seen[k - d]
            seen[d] += 1
            for w in adj[v]:
                if w != came_from:
                    stack.append((w, v, d + 1))
    return total
```

```tests
entry = "through"
cases = [(([[1], [0, 2, 3], [1], [1]], 0, 4), 0, "same branch"), (([[1], [0, 2, 3], [1], [1]], 0, 2), 2), (([[1], [0, 2, 3], [1], [1]], 1, 2), 3, "star"), (([[]], 0, 1), 0, "single"), (([[1, 2], [0, 3], [0, 4], [1], [2]], 0, 3), 2)]
```

```solution
from collections import Counter

def through(adj, c, k):
    seen = Counter([0])
    total = 0
    for start in adj[c]:
        stack = [(start, c, 1)]
        found = []
        while stack:
            v, came_from, d = stack.pop()
            total += seen[k - d]
            found.append(d)
            for w in adj[v]:
                if w != came_from:
                    stack.append((w, v, d + 1))
        seen.update(found)
    return total
```

## write: All pairs at distance k
Now the whole method. Return the number of pairs of nodes that are exactly `k` ≥ 1 edges apart. `edges` holds pairs of nodes 0 to n − 1 forming a tree.

- hint: Keep a stack of pieces, each given by any of its nodes, and a list `removed`.
- hint: For a piece: collect its nodes in visiting order with their parents, add up sizes backwards, walk to the centroid.
- hint: Count the paths through the centroid, mark it as removed, and push its remaining neighbours.

```python
def pairs_at(n, edges, k):
    pass
```

```tests
entry = "pairs_at"
cases = [((5, [(0, 1), (1, 2), (2, 3), (3, 4)], 2), 3, "chain"), ((4, [(0, 1), (0, 2), (0, 3)], 2), 3, "star"), ((1, [], 1), 0, "single"), ((6, [(0, 1), (1, 2), (2, 3), (3, 4), (1, 5)], 3), 3), ((3, [(0, 1), (1, 2)], 5), 0, "too far")]
def big(rng, n): return (n, [(i, i + 1) for i in range(n - 1)], n // 2)
sizes = [1000, 3000, 9000]
```

```solution
from collections import Counter

def pairs_at(n, edges, k):
    adj = [[] for _ in range(n)]
    for a, b in edges:
        adj[a].append(b)
        adj[b].append(a)
    removed = [False] * n
    total, pieces = 0, [0]
    while pieces:
        root = pieces.pop()
        # sizes inside this piece
        up, order = {root: -1}, [root]
        for v in order:
            for w in adj[v]:
                if w != up[v] and not removed[w]:
                    up[w] = v
                    order.append(w)
        size = dict.fromkeys(order, 1)
        for v in reversed(order[1:]):
            size[up[v]] += size[v]
        # walk to the centroid
        c, half = root, len(order) // 2
        while True:
            for w in adj[c]:
                if w != up[c] and not removed[w] and size[w] > half:
                    c = w
                    break
            else:
                break
        # paths through it
        removed[c] = True
        seen = Counter([0])
        for start in adj[c]:
            if removed[start]:
                continue
            pieces.append(start)
            stack, found = [(start, c, 1)], []
            while stack:
                v, came_from, d = stack.pop()
                if d <= k:
                    total += seen[k - d]
                    found.append(d)
                    for w in adj[v]:
                        if w != came_from and not removed[w]:
                            stack.append((w, v, d + 1))
            seen.update(found)
    return total
```

## say: When something simpler wins
- **Small k**, say up to 20: a tree DP that stores, per node, how many nodes are at each depth below. That costs O(n · k) and is much shorter.
- **The longest path**: two walks, or one bottom-up pass.
- **Paths from the root only**: one walk with a counter.

Centroids are for conditions on **all** paths, with values too large for a table. In Python expect about n = 100,000 in several seconds.

The cuts can also be kept as a tree of their own, of depth log₂ n. Then "distance to the nearest marked node" can be answered while marks are being added.

## recall: Why does every tree have a node whose removal leaves pieces of at most half?
Walk towards any piece larger than half. You can never want to turn back, because the part behind you is smaller than half. A tree has no loops, so the walk ends, and there no piece is too large.

## recall: Why is centroid decomposition O(n log n) and not O(n²)?
Pieces halve with each cut, so there are at most log₂ n levels. On each level the pieces do not overlap and contain at most n nodes together.

## recall: When counting paths through the centroid, why must a branch be counted before its distances are added?
Otherwise two nodes of the same branch are paired. Their path does not pass through the centroid, so their distances to it do not add up to the true path length.

## recall: Why is it enough to handle paths through the chosen node?
Every other path lies inside one remaining piece, and is counted when that piece is cut. So each path is counted once, at the first of its nodes to be removed.
