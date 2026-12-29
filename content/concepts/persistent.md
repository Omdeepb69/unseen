---
id: persistent
claim: Never change a node. Copy the few on the path, and every old version stays alive for free.
minutes: 26
---
## say: Keeping every yesterday
A table with 100,000 entries changes 100,000 times. Later someone asks: what was entry 512 after change 40,000?

Copying the whole table after each change needs 10,000,000,000 places. Yet two neighbouring versions differ in **one** entry. All the rest is stored twice.

Can two versions share what they have in common?

## say: Where this idea lives
Persistent segment trees are contest material. No interviewer will expect one.

The idea underneath is everywhere, and worth knowing. Version control stores each commit as a new tree that shares unchanged folders with the last one. Databases let readers use an old version while writers build a new one. Immutable data in many languages works like this.

If you need the history of **single** entries only, there is an easier way: keep, per entry, a list of (time, value) and binary search it. That does come up in interviews.

## predict: The simplest persistent structure
A stack made of pairs (top, rest). What does this print?

```python
empty = None
a = (1, empty)
b = (2, a)
c = (3, a)
print(b[1] is c[1], a)
```

- (x) True (1, None) :: b and c both rest on the very same a. Nothing was copied, and a itself never changed.
- ( ) False (1, None) :: That would mean a was copied. A tuple stores a reference to it.
- ( ) True (3, (2, (1, None))) :: That is a mutable stack. Here c was built on a, not on b.

## say: Sharing in a tree
In a chain, a change near the end forces a copy of everything in front of it. A balanced tree is kinder.

Change one leaf of a segment tree. Which nodes become different? Only those **above** the leaf, one per level: 17 for 100,000 entries. Everything else is the same as before.

So copy these 17 nodes. Each copy points to one new child and one old child. The top copy is the root of the new version. The old root still leads to the old tree, untouched.

This is called **path copying**.

## watch: One new path
Nodes are tuples `(sum, left, right)`. A leaf has no children. `set_at` returns a new root and changes nothing.

```python
def build(a, lo, hi):
    if hi - lo == 1:
        return (a[lo], None, None)
    mid = (lo + hi) // 2
    L, R = build(a, lo, mid), build(a, mid, hi)
    return (L[0] + R[0], L, R)

def set_at(node, lo, hi, i, x):
    if hi - lo == 1:
        return (x, None, None)
    mid = (lo + hi) // 2
    total, L, R = node
    if i < mid:
        L = set_at(L, lo, mid, i, x)
    else:
        R = set_at(R, mid, hi, i, x)
    return (L[0] + R[0], L, R)

v0 = build([5, 1, 4, 2], 0, 4)
v1 = set_at(v0, 0, 4, 1, 9)
print(v0[0], v1[0], v0[2] is v1[2])
```

## quiz: What does a version cost?
A tree over n entries gets m updates, and all versions are kept. How much memory is needed?

- ( ) O(n · m) :: That is copying the whole table each time.
- ( ) O(n + m) :: One changed leaf is not enough. All nodes above it hold a different sum, or a different child.
- (x) O(n + m · log n) :: The first tree, and one path of about log₂ n nodes per update.

## key: The rule
A node is never changed after it has been created. An update creates new nodes from the leaf to the root and shares the rest.

Then a root **is** a version. Keeping a version costs one reference, and reading it costs the same as in an ordinary tree.

## fix: The past that changes
`history(a, updates)` should return the total after each update, **computed at the end** from the stored roots. This version stores roots, but every version shows the latest total.

- hint: How many different root objects are in `roots` at the end?
- hint: `node[0] = ...` changes a node that older versions use as well.
- hint: Build a new node from the two children and return it.

```python
def history(a, updates):
    def build(lo, hi):
        if hi - lo == 1:
            return [a[lo], None, None]
        mid = (lo + hi) // 2
        L, R = build(lo, mid), build(mid, hi)
        return [L[0] + R[0], L, R]

    def set_at(node, lo, hi, i, x):
        if hi - lo == 1:
            node[0] = x
            return node
        mid = (lo + hi) // 2
        if i < mid:
            node[1] = set_at(node[1], lo, mid, i, x)
        else:
            node[2] = set_at(node[2], mid, hi, i, x)
        node[0] = node[1][0] + node[2][0]
        return node

    roots = [build(0, len(a))]
    for i, x in updates:
        roots.append(set_at(roots[-1], 0, len(a), i, x))
    return [r[0] for r in roots]
```

```tests
entry = "history"
cases = [(([5, 1, 4, 2], [(1, 9), (3, 0)]), [12, 20, 18]), (([7], [(0, 1), (0, 2)]), [7, 1, 2], "single"), (([1, 2, 3], []), [6], "no updates")]
```

```solution
def history(a, updates):
    def build(lo, hi):
        if hi - lo == 1:
            return (a[lo], None, None)
        mid = (lo + hi) // 2
        L, R = build(lo, mid), build(mid, hi)
        return (L[0] + R[0], L, R)

    def set_at(node, lo, hi, i, x):
        if hi - lo == 1:
            return (x, None, None)
        mid = (lo + hi) // 2
        _, L, R = node
        if i < mid:
            L = set_at(L, lo, mid, i, x)
        else:
            R = set_at(R, mid, hi, i, x)
        return (L[0] + R[0], L, R)

    roots = [build(0, len(a))]
    for i, x in updates:
        roots.append(set_at(roots[-1], 0, len(a), i, x))
    return [r[0] for r in roots]
```

## say: Versions as prefixes
The classic use has nothing to do with time. Question: what is the k-th smallest value among a[l], ..., a[r − 1]?

Count values in a tree indexed by **value**: each node knows how many entries fall into its value range. Insert the array from left to right and keep every version. Version r describes the first r elements.

Counts can be subtracted, as with [[prefix-sums]]: version r minus version l describes exactly the slice a[l:r]. And both versions have the same shape, so you can walk down them **side by side**.

## say: Walking two versions
You look for the k-th smallest, with k starting at 1. In both versions stand at the root. Let

`left = count(R.left) - count(L.left)`

This is how many elements of the slice lie in the lower half of the values.

- If k ≤ left, the answer is in the lower half. Go left in both.
- Otherwise skip those elements: k = k − left, and go right in both.

After log₂(number of values) steps you stand on one value. No version was built for this slice. It exists only as a difference.

## quiz: Why must both trees have the same shape?
What would break if version l and version r split the values at different points?

- (x) The two counts would refer to different value ranges :: Then the difference counts nothing meaningful. Fixing the ranges in advance makes every node comparable.
- ( ) Sharing nodes would no longer be possible :: Partly true for some structures, but even without sharing the subtraction needs equal ranges.
- ( ) Nothing, only the running time would change :: The result itself would be wrong.

## write: k-th smallest in a slice
For each query `(l, r, k)` return the k-th smallest element of `a[l:r]`, with k from 1. All queries are valid.

Work with ranks: sort the different values, and use the position of a value as its index in the tree.

- hint: An empty tree can be a node that is its own child: count 0, and both children are itself. Then no build is needed.
- hint: Insert returns a new node with count + 1 and one replaced child. Store the root after each element.
- hint: Walk down roots[l] and roots[r] together and compare k with the difference of the left counts.

```python
def slice_kth(a, queries):
    pass
```

```tests
entry = "slice_kth"
cases = [(([5, 1, 4, 1, 3], [(0, 5, 1), (0, 5, 3), (1, 3, 2), (2, 5, 2), (3, 4, 1)]), [1, 3, 4, 3, 1]), (([7], [(0, 1, 1)]), [7], "single"), (([2, 2, 2], [(0, 3, 2), (1, 3, 1)]), [2, 2], "all equal"), (([-5, 10, 0], [(0, 3, 1), (0, 3, 3)]), [-5, 10], "negative")]
def big(rng, n):
    a = [rng.randint(0, 10**9) for _ in range(n)]
    return (a, [(rng.randint(0, n // 4), rng.randint(3 * n // 4, n), rng.randint(1, n // 2)) for _ in range(n // 2)])
sizes = [500, 1500, 5000]
```

```solution
def slice_kth(a, queries):
    values = sorted(set(a))
    rank = {x: i for i, x in enumerate(values)}
    empty = [0, None, None]
    empty[1] = empty[2] = empty

    def insert(node, lo, hi, i):
        if hi - lo == 1:
            return (node[0] + 1, empty, empty)
        mid = (lo + hi) // 2
        if i < mid:
            return (node[0] + 1, insert(node[1], lo, mid, i), node[2])
        return (node[0] + 1, node[1], insert(node[2], mid, hi, i))

    roots = [empty]
    for x in a:
        roots.append(insert(roots[-1], 0, len(values), rank[x]))
    out = []
    for l, r, k in queries:
        L, R, lo, hi = roots[l], roots[r], 0, len(values)
        while hi - lo > 1:
            mid = (lo + hi) // 2
            left = R[1][0] - L[1][0]
            if k <= left:
                L, R, hi = L[1], R[1], mid
            else:
                k -= left
                L, R, lo = L[2], R[2], mid
        out.append(values[lo])
    return out
```

## say: Costs in Python
A node as a tuple of three takes about 64 bytes, plus the numbers. With 100,000 versions and 17 nodes each, that is more than 100 MB. On a phone that is too much. In contests people store the children in flat arrays of small integers.

`sorted(a[l:r])[k - 1]` runs in C. For slices up to a few thousand elements it is quick enough and one line long.

If all queries are known in advance, you can often sort them and use **one** changing structure instead of many versions. Ask for that first.

## recall: Why does one update of a persistent tree create only about log n nodes?
Only the nodes on the path from the changed leaf to the root differ. All other subtrees are identical, so the new nodes point to the old ones.

## recall: What single rule must every operation follow, and what breaks otherwise?
Never modify an existing node. Older versions share it, so a change in place rewrites the past.

## recall: How do prefix versions answer "k-th smallest in a[l:r]"?
Version r minus version l counts exactly the slice. Walk down both trees together, compare k with the difference of the left counts, and go left or right.

## recall: When is a persistent tree unnecessary?
If only single entries are looked up in the past, a sorted list of (time, value) per entry is enough. If all queries are known in advance, process them sorted with one ordinary structure.
