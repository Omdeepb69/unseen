---
id: balanced-trees
claim: A rotation makes a tree shorter without changing its sorted order. Balancing is knowing when to do one.
minutes: 28
---
## say: Sorted input ruins the tree
Insert 1,000,000 values into a plain [[bst]] in sorted order. Each one hangs below the previous one. The last insertion walks past 999,999 nodes, and all insertions together make about 500,000,000,000 comparisons.

Sorted input is not exotic. Timestamps, invoice numbers and log entries all arrive that way.

Shuffling the input first would help, but data that arrives live cannot be shuffled. The tree has to repair itself while it grows.

## predict: Same values, different shape
Two trees hold 1, 2, 3. One is a chain, one is bushy. What does this print?

```python
def inorder(n):
    if n is None:
        return []
    return inorder(n.left) + [n.val] + inorder(n.right)

chain = TreeNode(1, None, TreeNode(2, None, TreeNode(3)))
bushy = TreeNode(2, TreeNode(1), TreeNode(3))
print(inorder(chain) == inorder(bushy))
```

- (x) True :: Inorder gives the sorted values for every valid search tree. Many shapes share one order, so we may switch between shapes.
- ( ) False :: The shapes differ, but inorder does not see the shape. It sees only the sorted sequence.
- ( ) AttributeError :: A missing child is None, and the function handles None before reading any field.

## say: The smallest repair
Take a node `y` whose left child `x` is too tall. Let `x` move up and `y` move down to the right.

One subtree must change its parent. The right subtree of `x` holds values larger than `x` and smaller than `y`. After the move, `y` has a free left side, and exactly those values belong there.

```python
def rotate_right(y):
    x = y.left
    y.left = x.right    # the middle values move over
    x.right = y
    return x            # the new top
```

Three assignments, whatever the size of the subtrees. That is O(1).

## watch: One rotation
Watch how the 4 changes its parent. Before and after, inorder gives 2, 3, 4, 6, 8.

```python
def rotate_right(y):
    x = y.left
    y.left = x.right
    x.right = y
    return x

top = TreeNode(6, TreeNode(3, TreeNode(2), TreeNode(4)), TreeNode(8))
top = rotate_right(top)
print(top.val, top.right.val, top.right.left.val)
```

## key: What a rotation keeps
A rotation swaps who is parent and who is child between two neighbours. The left-to-right order of all values stays the same.

So any number of rotations leaves a valid search tree. Only the heights change.

## quiz: When is a tree out of balance?
An AVL tree allows the two subtrees of every node to differ in height by at most 1. Why not demand that they are always equal?

- ( ) Because equal heights would make a search slower :: Equal heights would give the shortest possible tree. Searching would be fine.
- (x) Because most sizes cannot satisfy it :: Two values already fail: the root has one child on one side and nothing on the other. Equal everywhere needs 1, 3, 7, 15, ... values.
- ( ) Because it would not be a search tree any more :: Order and balance are separate rules. A full tree can hold sorted values perfectly well.

## say: The four cases
After an insertion, walk back up. At the first node where the heights differ by 2, look at the path to the tall part:

- **left, left**: rotate the node right.
- **right, right**: rotate the node left.
- **left, right**: rotate the left child left, then the node right.
- **right, left**: rotate the right child right, then the node left.

In the two bent cases the middle value sits lowest, for example 6, then 2, then 4. The first rotation makes the path straight. The second one brings the middle value to the top.

## quiz: Why two rotations?
The node is 6, its left child is 2, and 2 has a right child 4. You rotate 6 to the right once. What is the result?

- ( ) 4 on top with 2 and 6 below it :: That is the goal, and it needs both rotations.
- ( ) An invalid search tree, since 4 ends up on the wrong side :: A rotation never breaks the order. 4 lands left of 6 and right of 2, which is correct.
- (x) 2 on top, then 6, then 4: still three levels :: The middle subtree, which was the tall one, only changed its parent. The bend now points the other way.

## say: Why the height stays small
How few nodes can an AVL tree of height h have? The root, one subtree of height h − 1, and the other as poor as allowed, height h − 2. So `least(h) = 1 + least(h − 1) + least(h − 2)`.

That grows like the Fibonacci numbers, by a factor of about 1.618 per level. Turn it round: with n nodes the height is at most about 1.44 × log₂ n.

For a million nodes, that is 28 levels in the worst case, not 1,000,000.

## predict: The poorest tree
What is the smallest number of nodes in an AVL tree of height 5?

```python
least = [0, 1]
for h in range(2, 6):
    least.append(1 + least[h - 1] + least[h - 2])
print(least[5])
```

- ( ) 31 :: That is the largest number of nodes in five levels, 2⁵ − 1.
- ( ) 5 :: Five nodes in five levels is a chain. The rule forbids that at the third node already.
- (x) 12 :: 1, 2, 4, 7, 12. Each level needs more than 1.6 times as many nodes as the one before.

## run: An AVL tree against sorted input
Each node stores its height, so checking the balance is O(1). Insert 1 to 1,000 in order. The plain tree would have height 1,000.

```python
class Node:
    __slots__ = ("val", "left", "right", "h")
    def __init__(self, val):
        self.val, self.h = val, 1
        self.left = self.right = None

def h(n):
    return n.h if n else 0

def update(n):
    n.h = 1 + max(h(n.left), h(n.right))

def rot_right(y):
    x = y.left
    y.left, x.right = x.right, y
    update(y)
    update(x)
    return x

def rot_left(x):
    y = x.right
    x.right, y.left = y.left, x
    update(x)
    update(y)
    return y

def insert(n, v):
    if n is None:
        return Node(v)
    if v < n.val:
        n.left = insert(n.left, v)
    else:
        n.right = insert(n.right, v)
    update(n)
    tilt = h(n.left) - h(n.right)
    if tilt > 1:
        if h(n.left.left) < h(n.left.right):   # bent
            n.left = rot_left(n.left)
        return rot_right(n)
    if tilt < -1:
        if h(n.right.right) < h(n.right.left):
            n.right = rot_right(n.right)
        return rot_left(n)
    return n

root = None
for v in range(1, 1001):
    root = insert(root, v)
print("height", root.h, "root", root.val)
```

## fix: The subtree that vanished
`rotate_left` should bring the right child to the top. On a tree with a middle subtree, something goes badly wrong. Find out which link is read too late.

- hint: After the first assignment to `y.left`, what is left of the old value of `y.left`?
- hint: Move the middle subtree first, then overwrite the link that held it.

```python
def rotate_left(x):
    y = x.right
    y.left = x
    x.right = y.left
    return y
```

```tests
entry = "rotate_left"
takes = ["tree"]
returns = "tree"
cases = [(([3, 2, 6, None, None, 5, 8],), [6, 3, 8, 2, 5], "middle subtree"), (([1, None, 2, None, 3],), [2, 1, 3], "chain"), (([1, None, 2],), [2, 1], "two nodes")]
```

```solution
def rotate_left(x):
    y = x.right
    x.right = y.left
    y.left = x
    return y
```

## fill: Check the balance in one pass
Return whether every node's subtrees differ in height by at most 1. Measuring the height again at every node repeats work. Instead, let one function return the height, or −1 as soon as something below is out of balance.

- hint: If either side reports −1, the answer for this node is already known.
- hint: Otherwise compare the two heights. Too far apart is also −1.
- hint: In the good case, return an ordinary height.

```python
def balanced(root):
    def measure(node):
        if node is None:
            return 0
        a = measure(node.left)
        b = measure(node.right)
        if a < 0 or b < 0 or ___:
            return -1
        return ___
    return measure(root) >= 0
```

```tests
entry = "balanced"
takes = ["tree"]
cases = [(([3, 1, 5, None, 2],), True), (([1, 2, None, 3],), False, "chain of three"), (([],), True, "empty"), (([1, 2, 3, 4, None, None, 5, 6, None, None, 7],), False, "broken below the root"), (([1],), True, "single")]
```

```solution
def balanced(root):
    def measure(node):
        if node is None:
            return 0
        a = measure(node.left)
        b = measure(node.right)
        if a < 0 or b < 0 or abs(a - b) > 1:
            return -1
        return 1 + max(a, b)
    return measure(root) >= 0
```

## say: The relatives you will meet
**Red-black trees** colour each node red or black. Two rules hold: no red node has a red child, and every path down passes the same number of black nodes. So the longest path is at most twice the shortest. They rebalance less strictly than AVL trees and need fewer rotations per change. The ordered maps in Java and C++ libraries are usually red-black trees.

**B-trees** put hundreds of sorted keys into one node, with hundreds of children. Reading a disk block costs far more than comparing keys inside it, so a wide, flat tree wins. With 500 children per node, three levels reach 125,000,000 entries. Databases and file systems use them.

You will rarely be asked to write either from memory. You should be able to say what each guarantees and why.

## write: Build it balanced from the start
If all values are known in advance, no rotation is needed. You get a sorted list of distinct values. Return the root of a search tree with the smallest possible height. Any such tree is accepted.

- hint: Which value should be the root, so that both sides are nearly equal in size?
- hint: What remains on each side is again a sorted list.
- hint: Pass two positions, `lo` and `hi`, instead of slicing. Every slice copies its items.

```python
def build(values):
    pass
```

```tests
entry = "build"
takes = [None]
returns = "tree"
cases = [(([1, 2, 3, 4, 5, 6, 7],), [4, 2, 6, 1, 3, 5, 7]), (([1, 2],), [2, 1], "two values, two valid answers"), (([],), [], "empty"), (([9],), [9], "single"), ((list(range(100)),), [], "a hundred values")]
def check(args, got):
    def walk(node):
        if node is None:
            return [], 0
        a, x = walk(node.left)
        b, y = walk(node.right)
        return a + [node.val] + b, 1 + max(x, y)
    values, height = walk(to_tree(got))
    return values == args[0] and height == len(args[0]).bit_length()
```

```solution
def build(values):
    def make(lo, hi):              # values[lo:hi]
        if lo == hi:
            return None
        mid = (lo + hi) // 2
        return TreeNode(values[mid], make(lo, mid),
                        make(mid + 1, hi))
    return make(0, len(values))
```

## say: What to use in Python
Python's standard library has no balanced tree. Your options:

- The set of values is fixed: a sorted list and `bisect`.
- It changes a little: `bisect.insort` into a list. The search takes about 17 steps for 100,000 items, and the shift is one fast block move.
- You only ever need the smallest item: a heap, see [[heaps]].
- You need order statistics under many changes: a [[fenwick]] tree over known values, or a randomised tree such as [[treaps]].

In an interview, say which operation you need in O(log n) and name the structure that gives it. That is worth more than a half-finished red-black tree.

## recall: What does a rotation change, and what does it keep?
It changes who is parent and child between two nodes, and with that the heights. It keeps the inorder sequence, so the tree stays a valid search tree. Cost: O(1).

## recall: Why can a rotation move the middle subtree safely?
Its values lie between the two rotated nodes. After a right rotation the old top has a free left side, and values smaller than it but larger than the new top belong exactly there.

## recall: When does rebalancing need two rotations?
When the tall path is bent: left then right, or right then left. One rotation would only turn the bend round. First straighten the lower pair, then rotate the top.

## recall: Why is the height of an AVL tree logarithmic?
A tree of height h needs at least 1 + least(h − 1) + least(h − 2) nodes. That grows by about 1.618 per level, so n nodes allow at most about 1.44 log₂ n levels.

## recall: Why do databases use B-trees instead of binary trees?
Reading a block from disk is the expensive step. A node with hundreds of keys fills one block and gives hundreds of children, so three or four reads reach any entry.
