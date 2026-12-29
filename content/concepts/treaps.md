---
id: treaps
claim: Give every key a random priority, and the tree balances itself with no rules to maintain.
minutes: 26
---
## say: Bad luck, or an enemy
A search tree without balancing is fast when keys arrive in random order. When they arrive sorted, it becomes a chain. [[balanced-trees]] repairs this with colours, heights and rotations, which are hard to write from memory.

Look at the problem differently. Random order is good. You cannot choose the order in which keys **arrive**. But could you build the tree that *would have* resulted from a random order?

## say: What it is good for
You will not write a treap in an interview. If you need a sorted collection there, say "balanced search tree", state that operations cost O(log n), and use a sorted list or a heap in the code.

Contests use treaps for something ordinary trees and libraries cannot do easily: **cut a sequence into pieces and join the pieces in a new order**, in O(log n).

## predict: Order makes shape
Both lists contain the same keys. How deep do the two trees get?

```python
def depth_of(keys):
    tree, deepest = {}, 0
    root = keys[0]
    for k in keys:
        cur, d = root, 1
        while cur != k:
            side = (cur, k > cur)
            cur = tree.setdefault(side, k)
            d += 1
        deepest = max(deepest, d)
    return deepest

print(depth_of([1, 2, 3, 4, 5, 6, 7]), depth_of([4, 2, 6, 1, 3, 5, 7]))
```

- ( ) 3 3 :: Same keys, but the first list always goes right: a chain.
- ( ) 7 7 :: The second list starts in the middle, and then halves each side.
- (x) 7 3 :: In a plain search tree the arrival order decides the shape. Whoever comes first sits on top.

## say: Pretending to arrive later
Give each key a random number, its **priority**. Now imagine the keys had been inserted in descending priority: the highest first.

The highest priority becomes the root. Smaller keys go left, larger keys go right, and in each side again the highest priority is on top. So for every node:

- **Keys** are ordered as in a search tree.
- **Priorities** are ordered as in a heap: a parent's is higher than its children's.

Tree plus heap gives the name treap. For given priorities there is only **one** such tree, whatever the real order of arrival.

## quiz: Who can make it deep?
Someone knows your code and chooses the keys and their order to make the tree as deep as possible. What can they achieve?

- (x) Nothing beyond bad luck: the expected depth stays O(log n) :: The shape depends on the priorities only, and they are drawn after the keys are chosen. A chain needs sorted priorities, with a chance of about 1 in n factorial.
- ( ) A chain, by inserting sorted keys :: That ruins a plain search tree. Here the arrival order has no influence on the shape.
- ( ) A chain, by inserting equal priorities :: They do not choose the priorities. The program draws them.

## say: Two operations are enough
**Split** a tree at a key x: one tree with all keys below x, one with the rest. Only the path of the search for x is cut.

**Merge** two trees, where every key of the first is smaller than every key of the second. The root with the higher priority stays on top. If it is the left root, its right child is merged with the other tree.

Everything else is made of these:

- Insert x: split at x, then merge left part, new node, right part.
- Delete x: split off exactly x, merge the rest.

No rotations, no cases. Each costs the depth of the tree, O(log n) expected.

## watch: Split
Nodes are lists `[key, priority, left, right]`. The function returns two roots. See how the child that crosses the cut is replaced.

```python
def split(node, x):
    if node is None:
        return None, None
    if node[0] < x:
        # node and its left side stay left
        a, b = split(node[3], x)
        node[3] = a
        return node, b
    a, b = split(node[2], x)
    node[2] = b
    return a, node

one = [1, 40, None, None]
three = [3, 60, one, None]
seven = [7, 50, None, None]
root = [5, 90, three, seven]
low, high = split(root, 4)
print(low)
print(high)
```

## order: Merge
All keys in `a` are smaller than all keys in `b`. The result must keep both orders. Put the lines in order.

```python
def merge(a, b):
    if a is None or b is None:
        return a or b
    if a[1] > b[1]:
        a[3] = merge(a[3], b)
        return a
    b[2] = merge(a, b[2])
    return b
t = merge([1, 40, None, None], [7, 50, None, None])
print(t)
```

```distract
        a[2] = merge(a[2], b)
    b[2] = merge(b[2], a)
```

## key: Why it balances
The shape is that of a search tree built from a **random** arrival order. So the expected depth is O(log n) for every input.

Split and merge follow one path from the root. They keep keys in search order and priorities in heap order.

## say: Positions instead of keys
Now the trick that makes treaps special. Store no key at all. Let each node know the **size** of its subtree. A node's position in the sequence is the number of nodes left of it, and this can be computed on the way down.

"Split at x" becomes "split off the first k elements":

- If the left subtree has at least k nodes, the cut is in there.
- Otherwise the node belongs to the first part, and k − size(left) − 1 more are taken from its right subtree.

Now "take elements 200 to 300 and put them at the front" is two splits and two merges. Nothing is renumbered, because no numbers are stored.

## fix: The lost count
A treap as a sequence. `move_front(values, moves)` takes, for each `(l, r)`, the elements l to r − 1 and puts them at the front. After some moves, elements end up in wrong places.

- hint: Which stored value becomes wrong when a child is replaced?
- hint: `split` updates the size after changing a child. Does `merge` do the same on both ways out?

```python
import random

def move_front(values, moves):
    # node: [value, priority, left, right, size]
    def size(t):
        return t[4] if t else 0

    def fixed(t):
        t[4] = 1 + size(t[2]) + size(t[3])
        return t

    def split(t, k):                 # first k elements
        if t is None:
            return None, None
        if size(t[2]) >= k:
            a, t[2] = split(t[2], k)
            return a, fixed(t)
        t[3], b = split(t[3], k - size(t[2]) - 1)
        return fixed(t), b

    def merge(a, b):
        if a is None or b is None:
            return a or b
        if a[1] > b[1]:
            a[3] = merge(a[3], b)
            return a
        b[2] = merge(a, b[2])
        return fixed(b)

    root = None
    for v in values:
        node = [v, random.random(), None, None, 1]
        root = merge(root, node)
    for l, r in moves:
        front, rest = split(root, l)
        block, tail = split(rest, r - l)
        root = merge(block, merge(front, tail))
    out, stack = [], []
    while root or stack:
        while root:
            stack.append(root)
            root = root[2]
        root = stack.pop()
        out.append(root[0])
        root = root[3]
    return out
```

```tests
entry = "move_front"
cases = [(([1, 2, 3, 4, 5, 6], [(2, 4), (5, 6)]), [6, 3, 4, 1, 2, 5]), ((list(range(30)), [(10, 20), (5, 25), (0, 3)]), [15, 16, 17, 18, 19, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 20, 21, 22, 23, 24, 10, 11, 12, 13, 14, 25, 26, 27, 28, 29]), (([], []), [], "empty"), (([9], [(0, 1)]), [9], "single")]
```

```solution
import random

def move_front(values, moves):
    # node: [value, priority, left, right, size]
    def size(t):
        return t[4] if t else 0

    def fixed(t):
        t[4] = 1 + size(t[2]) + size(t[3])
        return t

    def split(t, k):                 # first k elements
        if t is None:
            return None, None
        if size(t[2]) >= k:
            a, t[2] = split(t[2], k)
            return a, fixed(t)
        t[3], b = split(t[3], k - size(t[2]) - 1)
        return fixed(t), b

    def merge(a, b):
        if a is None or b is None:
            return a or b
        if a[1] > b[1]:
            a[3] = merge(a[3], b)
            return fixed(a)
        b[2] = merge(a, b[2])
        return fixed(b)

    root = None
    for v in values:
        node = [v, random.random(), None, None, 1]
        root = merge(root, node)
    for l, r in moves:
        front, rest = split(root, l)
        block, tail = split(rest, r - l)
        root = merge(block, merge(front, tail))
    out, stack = [], []
    while root or stack:
        while root:
            stack.append(root)
            root = root[2]
        root = stack.pop()
        out.append(root[0])
        root = root[3]
    return out
```

## write: Build it directly
Given `pairs` of (key, priority), sorted by key, all priorities different, return the **depth** of the treap (0 for no pairs). Do it without inserting one by one through the root: a stack holds the right edge of the tree built so far.

Decide what happens when a new key arrives with a higher priority than the last node on the edge.

- hint: The new key is the largest so far, so it belongs on the right edge of the tree.
- hint: Pop all nodes from the edge with lower priority. The last one popped becomes the left child of the new node.
- hint: Then compute the depths from the root down. A loop with a stack avoids deep recursion.

```python
def treap_depth(pairs):
    pass
```

```tests
entry = "treap_depth"
cases = [(([(1, 40), (3, 60), (5, 90), (7, 50)],), 3), (([(1, 1), (2, 2), (3, 3)],), 3, "rising"), (([(1, 3), (2, 2), (3, 1)],), 3, "falling"), (([],), 0, "empty"), (([(1, 5), (2, 9), (3, 6)],), 2, "balanced")]
def big(rng, n): return ([(i, i) for i in range(n)],)
sizes = [3000, 10000, 40000]
```

```solution
def treap_depth(pairs):
    n = len(pairs)
    left, right = [-1] * n, [-1] * n
    edge = []
    for i, (_, priority) in enumerate(pairs):
        last = -1
        while edge and pairs[edge[-1]][1] < priority:
            last = edge.pop()
        left[i] = last
        if edge:
            right[edge[-1]] = i
        edge.append(i)
    deepest = 0
    stack = [(edge[0], 1)] if edge else []
    while stack:
        i, d = stack.pop()
        deepest = max(deepest, d)
        for child in (left[i], right[i]):
            if child >= 0:
                stack.append((child, d + 1))
    return deepest
```

## say: What Python programmers do instead
The standard library has no balanced tree. For a sorted collection, use a sorted list with `bisect.insort`. Inserting shifts the elements behind the position, which is O(n), but it is one block copy in C. Up to about 100,000 elements it beats any tree written in Python.

For moving pieces of a sequence, list slices are also hard to beat at that size: `a[l:r] + a[:l] + a[r:]`.

So in Python a treap pays off only with several hundred thousand elements, or when each node must also hold extra information, such as a sum or a "reversed" mark.

## recall: Why is a treap balanced even when keys arrive sorted?
Its shape depends only on the random priorities. It equals the search tree built by inserting the keys in order of priority, which is a random order.

## recall: What do split and merge require and guarantee?
Merge needs every key in the first tree to be smaller than every key in the second. Both follow one root path and keep the search order of keys and the heap order of priorities.

## recall: How does a treap represent a sequence without storing positions?
Each node stores its subtree size. The position is the number of nodes to its left, computed on the way down, so moving a block renumbers nothing.

## recall: What do you use instead of a treap in everyday Python?
A sorted list with bisect. Inserting is O(n), but the shift is a fast memory copy, so it wins up to around a hundred thousand elements.
