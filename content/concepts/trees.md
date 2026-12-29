---
id: trees
claim: A tree is a root holding smaller trees, so one question asked of each part answers for the whole.
minutes: 24
---
## say: One link is not enough
In a linked list, each node knows one neighbour. To reach item 1,000,000 you follow almost a million links.

Give every node **two** links instead of one. After one hop you can be in 2 places, after two hops in 4, after three in 8. The number of reachable nodes doubles with every hop.

That is the whole attraction: a lot of data, few hops away.

## predict: How many nodes fit?
Each level holds twice as many nodes as the one above it. What does this print for four levels?

```python
on_level = 1
total = 0
for level in range(4):
    total += on_level
    on_level *= 2
print(total)
```

- ( ) 16 :: That is the size of the *next* level. The four levels together hold one less than that.
- (x) 15 :: 1 + 2 + 4 + 8. All full levels together hold one less than the next level would.
- ( ) 8 :: That is only the last level. The levels above it also hold nodes.

## say: The words you need
The top node is the **root**. The nodes it links to are its **children**, and it is their **parent**. A node without children is a **leaf**. In a **binary** tree each node has at most two children, called left and right.

**Depth** counts downwards from the root. **Height** counts the longest way down from a node. In this app, height counts nodes: an empty tree has height 0 and a single node has height 1. Some texts count links instead, which gives one less. When a problem says "height" or "depth", check its example first.

20 full levels hold 1,048,575 nodes. So a full tree of a million nodes is only 20 levels tall.

## run: Build one by hand
A node is a value and two references. An absent child is `None`. Change the tree so that 9 hangs under 3, then print a path that reaches it.

```python
class Node:
    __slots__ = ("val", "left", "right")

    def __init__(self, val, left=None, right=None):
        self.val = val
        self.left = left
        self.right = right

root = Node(5, Node(3, Node(1), Node(4)), Node(8))

print(root.left.val)         # one hop
print(root.left.right.val)   # two hops
print(root.right.left)       # nothing there
```

## say: What it costs in memory
In CPython, a node with three slots takes 56 bytes. Without `__slots__` the same node takes about 96, because its attributes need a table of their own. A list pays 8 bytes per item for its reference.

So 1,000,000 nodes cost about 56 MB, against 8 MB for a list of the same values. The nodes are also scattered in memory. As you saw in [[arrays-memory]], neighbours in a list sit side by side and are quick to read in a row. Every hop in a tree is a jump.

You pay this price for the shape. If you never use the shape, use a list.

## key: The definition is the algorithm
A tree is either **empty**, or a root with a left tree and a right tree.

So a function on trees answers the empty case, asks both subtrees the same question, and combines two answers with the root.

## watch: Counting nodes
Step through and watch the call stack. Each call waits for two smaller answers.

```python
def size(node):
    if node is None:
        return 0                  # the empty tree
    left = size(node.left)
    right = size(node.right)
    return left + 1 + right       # combine

root = TreeNode(5, TreeNode(3, TreeNode(1)), TreeNode(8))
print(size(root))
```

## quiz: What does counting cost?
A tree has `n` nodes and height `h`. What do time and call stack cost for `size`?

- ( ) O(h) time and O(h) stack :: That is the cost of walking one path down. Counting has to touch every node.
- ( ) O(n log n) time and O(n) stack :: Each node is entered once and does constant work, so no extra log appears.
- (x) O(n) time and O(h) stack :: Every node is entered once. Only the calls on the current path from the root are open at the same time.
- ( ) O(2ⁿ) time, as each call makes two calls :: Two calls do not mean doubling here. Together they share the remaining n − 1 nodes instead of repeating them.

## fill: Height
Fill the blanks. The height of a tree is one more than the height of its taller child.

- hint: What is the height of an empty tree, in nodes?
- hint: The longest way down goes through one child only. Which one?

```python
def height(root):
    if root is None:
        return ___
    left = height(root.left)
    right = height(root.right)
    return 1 + ___
```

```tests
entry = "height"
takes = ["tree"]
cases = [(([5, 3, 8, 1],), 3), (([],), 0, "empty"), (([7],), 1, "single"), (([1, None, 2, None, 3],), 3, "leans right")]
```

```solution
def height(root):
    if root is None:
        return 0
    left = height(root.left)
    right = height(root.right)
    return 1 + max(left, right)
```

## fix: Counting leaves
This should count nodes with no children. Take the root 1 with only a left child 2, where 2 has the children 3 and 4. There are two leaves, but this returns 1. Find the reason.

- hint: At which node does the walk stop, and does that node have children?
- hint: A leaf lacks a left child *and* a right child. Read the condition aloud.
- hint: After correcting the condition, make sure an empty tree still has an answer.

```python
def leaves(root):
    if root is None:
        return 0
    if root.left is None or root.right is None:
        return 1
    return leaves(root.left) + leaves(root.right)
```

```tests
entry = "leaves"
takes = ["tree"]
cases = [(([1, 2, None, 3, 4],), 2, "one child on top"), (([1, 2],), 1, "one child"), (([1, 2, 3],), 2), (([],), 0, "empty"), (([4],), 1, "single"), (([1, 2, 3, None, 5, 6],), 2)]
```

```solution
def leaves(root):
    if root is None:
        return 0
    if root.left is None and root.right is None:
        return 1
    return leaves(root.left) + leaves(root.right)
```

## say: How this app writes a tree
Problems show a tree as a list, level by level from the top, left to right. `None` marks a missing child.

`[5, 3, 8, None, 4]` means: root 5, children 3 and 8, and 3 has no left child but has 4 on its right. A missing node has no children of its own, so nothing is written for them.

Your function receives real nodes, not the list. `TreeNode` is already defined, with `val`, `left` and `right`.

## predict: The shape decides
The same five values, linked badly: each node hangs to the right of the previous one. What is the height?

```python
def height(node):
    if node is None:
        return 0
    return 1 + max(height(node.left), height(node.right))

root = None
for x in [5, 4, 3, 2, 1]:
    root = TreeNode(x, None, root)
print(height(root))
```

- (x) 5 :: Every node has one child, so there is one node per level. This tree is a linked list with an unused field.
- ( ) 3 :: Five nodes *can* fit in three levels, but nothing forces them to.
- ( ) 1 :: That would be a single node. The loop puts a new root on top of the old one five times.

## say: Where recursion breaks
Python stops at about 1,000 nested calls. A tidy tree of a million nodes needs only 20. A chain of 5,000 nodes needs 5,000, and `size` ends in a `RecursionError`.

So before you write a recursive tree function, ask how tall the tree can get, not how many nodes it has. For very tall trees you keep your own stack, which is the subject of [[tree-traversals]].

## lab: tree
Choose the search tree and empty it. Insert 4, 2, 6, 1, 3, 5, 7 and note the height. Empty it again and insert 1 to 7 in order. Same values, different tree.

## write: Are they the same tree?
Return `True` if two trees have the same shape and the same values in the same places.

Before typing, list the cases for a pair of nodes: both missing, one missing, both present.

- hint: Two empty trees are equal. An empty and a non-empty tree are not.
- hint: If both exist, three things must hold: equal values, equal left trees, equal right trees.

```python
def same(a, b):
    pass
```

```tests
entry = "same"
takes = ["tree", "tree"]
cases = [(([1, 2, 3], [1, 2, 3]), True), (([1, 2], [1, None, 2]), False, "same values, other side"), (([], []), True, "both empty"), (([1], []), False, "one empty"), (([1, 2, 3], [1, 3, 2]), False, "swapped"), (([1, 2, 3, 4], [1, 2, 3]), False, "one extra leaf")]
```

```solution
def same(a, b):
    if a is None or b is None:
        return a is b
    return (a.val == b.val and same(a.left, b.left)
            and same(a.right, b.right))
```

## recall: Why does a recursive function on a tree fit so naturally?
A tree is defined as empty, or a root with two smaller trees. The function mirrors that: one base case for empty, one call per subtree, one step to combine.

## recall: What decides whether recursion on a tree is safe in Python?
The height, not the number of nodes. Open calls equal the current depth, and Python stops at about 1,000. A chain of 5,000 nodes fails, a full tree of a million does not.

## recall: Why does a function that calls itself twice per node still run in O(n) on a tree?
The two calls work on separate subtrees that share no nodes. Each node is entered once, so the total work is n times a constant.

## recall: What do you give up when you store values in linked tree nodes instead of a list?
Memory and locality: about 56 bytes per node against 8 per list slot, and every hop jumps to another place in memory. You also lose direct access by index.
