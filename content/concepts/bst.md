---
id: bst
claim: Smaller values left, larger values right, at every node. Then one comparison rules out an entire subtree.
minutes: 26
---
## say: Sorted, but still growing
A sorted list of 1,000,000 prices answers "is 419 here?" in about 20 comparisons, by halving. That is the logarithm from [[logarithms]].

Now prices keep arriving. To insert one into a sorted list, everything behind it must shift by one place. That can be a million moves for one price.

A linked structure can insert without shifting. The question is whether it can still halve.

## say: Build the halving into the links
When you halve a sorted list you compare with the middle, then continue in the left or right part. Those decisions form a tree: the middle value on top, the smaller values under its left link, the larger ones under its right link.

Store the values that way from the start. This is a **binary search tree**. Searching means: compare, go left or right, repeat. Inserting means: search, and hang the new node where the search fell off the tree.

## predict: Follow one search
How many values are compared before 6 is found?

```python
root = TreeNode(8, TreeNode(4, TreeNode(2), TreeNode(6)), TreeNode(12))
node, seen = root, []
while node.val != 6:
    seen.append(node.val)
    node = node.left if 6 < node.val else node.right
seen.append(node.val)
print(seen)
```

- ( ) [8, 4, 2, 6] :: The value 2 is on the left of 4. Since 6 is larger than 4, that side is skipped.
- (x) [8, 4, 6] :: 6 is below 8, so go left. 6 is above 4, so go right. The 12 and the 2 were never looked at.
- ( ) [2, 4, 6] :: That is the sorted order. A search starts at the root, not at the smallest value.

## key: The rule covers whole subtrees
For every node: **all** values in its left subtree are smaller, and **all** values in its right subtree are larger.

Comparing a node only with its two children is not enough.

## quiz: Is this a search tree?
Root 5, left child 3, and 3 has a right child 8. Every child is on the correct side of its own parent. Is it a binary search tree?

- (x) No, 8 sits in the left subtree of 5 :: Everything left of 5 must be below 5. A search for 8 would go right at the root and never find it.
- ( ) Yes, because 3 < 5 and 8 > 3 :: Each link looks fine alone, but the rule is about whole subtrees.
- ( ) Only if the right child of 5 is larger than 8 :: Nothing on the right can repair a value that is misplaced on the left.

## watch: Insertion
Watch `node` move down until the free place is found.

```python
def insert(root, x):
    new = TreeNode(x)
    if root is None:
        return new
    node = root
    while True:
        side = "left" if x < node.val else "right"
        child = getattr(node, side)
        if child is None:
            setattr(node, side, new)   # the search fell off here
            return root
        node = child

root = None
for x in [5, 2, 8, 6]:
    root = insert(root, x)
print(root.right.left.val)
```

## order: Search
Return whether `x` is in the tree. No recursion and no stack are needed: a search never comes back up.

```python
def contains(root, x):
    node = root
    while node is not None:
        if x == node.val:
            return True
        elif x < node.val:
            node = node.left
        else:
            node = node.right
    return False
root = TreeNode(5, TreeNode(2), TreeNode(8))
print(contains(root, 8), contains(root, 6))
```

```distract
    while node.val != x:
```

## say: Sorted output for free
Take the inorder walk from [[tree-traversals]]: left subtree, node, right subtree. In a search tree, everything on the left is smaller and everything on the right is larger. So inorder writes the values in **sorted order**.

This gives you two tools. To check a search tree, walk it inorder and require each value to be larger than the previous one. To find the k-th smallest, walk inorder and stop after k values.

## fix: The value that never arrives
`insert` should return the root of the tree with `x` added. After inserting, the new value is nowhere to be found. Why?

- hint: What does `node = TreeNode(x)` change: the tree, or a name inside this call?
- hint: The recursive call returns a subtree. Does anybody attach it?
- hint: Write `node.left = insert(node.left, x)` and think about what the call must return in each case.

```python
def insert(node, x):
    if node is None:
        node = TreeNode(x)
        return node
    if x < node.val:
        insert(node.left, x)
    else:
        insert(node.right, x)
    return node
```

```tests
entry = "insert"
takes = ["tree", None]
returns = "tree"
cases = [(([5, 2, 8], 6), [5, 2, 8, None, None, 6]), (([], 4), [4], "empty tree"), (([5], 2), [5, 2]), (([5, 2, 8], 3), [5, 2, 8, None, 3])]
```

```solution
def insert(node, x):
    if node is None:
        return TreeNode(x)
    if x < node.val:
        node.left = insert(node.left, x)
    else:
        node.right = insert(node.right, x)
    return node
```

## say: Deleting has three cases
Find the node. Then:

1. It has **no child**: remove the link to it.
2. It has **one child**: the parent adopts that child.
3. It has **two children**: something must take its place without breaking the order. The smallest value in the right subtree fits: it is larger than everything on the left and smaller than everything else on the right.

Copy that value up, then delete its old node. That second deletion is always case 1 or 2, because the smallest node has no left child.

## run: Deletion in code
Try deleting a leaf, then a node with one child, then the root.

```python
def delete(node, x):
    if node is None:
        return None
    if x < node.val:
        node.left = delete(node.left, x)
    elif x > node.val:
        node.right = delete(node.right, x)
    elif node.left is None:
        return node.right            # no child, or right only
    elif node.right is None:
        return node.left
    else:
        heir = node.right
        while heir.left:             # smallest on the right
            heir = heir.left
        node.val = heir.val
        node.right = delete(node.right, heir.val)
    return node

def inorder(n):
    return inorder(n.left) + [n.val] + inorder(n.right) if n else []

root = TreeNode(5, TreeNode(2), TreeNode(8, TreeNode(6), TreeNode(9)))
root = delete(root, 5)
print(root.val, inorder(root))
```

## quiz: The catch
You insert 1, 2, 3, ..., 100,000 in this order into an empty search tree. What does one search for 100,000 cost afterwards?

- ( ) About 17 comparisons, as log₂ of 100,000 is 17 :: That needs a tree 17 levels tall. The insertion order decides the shape, and here every value goes to the far right.
- ( ) About 50,000, because half of the tree can be skipped :: Skipping needs two filled sides. Here every left side is empty.
- (x) About 100,000 comparisons :: Each new value is the largest so far, so it hangs on the right of the last one. The tree is a chain.

## lab: tree
Choose the search tree and empty it. Insert 8, 4, 12, 2, 6 and search for 6. Then find an insertion order of the same five values that gives height 5. There are several.

## fill: The next larger value
Return the smallest value that is **greater than** `x`, or `None`. Every node on the way down is either too small, or a candidate that a smaller one may replace.

- hint: If `node.val` is greater than `x`, it is a candidate. On which side could a better candidate be?
- hint: If `node.val` is not greater than `x`, its whole left subtree is useless too.

```python
def next_larger(root, x):
    best = None
    node = root
    while node:
        if node.val > x:
            best = ___
            node = ___
        else:
            node = ___
    return best
```

```tests
entry = "next_larger"
takes = ["tree", None]
cases = [(([8, 4, 12, 2, 6], 4), 6), (([8, 4, 12, 2, 6], 6), 8, "answer is above"), (([8, 4, 12, 2, 6], 12), None, "nothing larger"), (([8, 4, 12, 2, 6], 0), 2, "below all"), (([], 3), None, "empty")]
```

```solution
def next_larger(root, x):
    best = None
    node = root
    while node:
        if node.val > x:
            best = node.val
            node = node.left
        else:
            node = node.right
    return best
```

## write: Sum of a range
Return the sum of all values between `low` and `high`, both included. A plain walk over all nodes gives the right sum, but the order lets you skip whole subtrees. Decide at each node which sides can still hold values in the range.

- hint: If `node.val` is below `low`, can anything in its left subtree be in the range?
- hint: Three cases: too small (go right only), too large (go left only), inside (take it and go both ways).

```python
def range_sum(root, low, high):
    pass
```

```tests
entry = "range_sum"
takes = ["tree", None, None]
cases = [(([8, 4, 12, 2, 6, 10, 14], 5, 10), 24), (([8, 4, 12], 20, 30), 0, "nothing inside"), (([], 1, 9), 0, "empty"), (([8, 4, 12], 4, 12), 24, "limits included"), (([8, 4, 12, 2, 6], 6, 6), 6, "a single value")]
```

```solution
def range_sum(root, low, high):
    if root is None:
        return 0
    if root.val < low:
        return range_sum(root.right, low, high)
    if root.val > high:
        return range_sum(root.left, low, high)
    return (root.val + range_sum(root.left, low, high)
            + range_sum(root.right, low, high))
```

## say: Do you need one?
All basic operations cost O(h), where h is the height. That is about log n for a bushy tree and n for a chain. [[balanced-trees]] is about guaranteeing the first.

In Python, choose by question:

- Only "is it in there?": a `set`. O(1) on average, no order kept.
- Order matters, few insertions: a sorted list with `bisect`. An insertion shifts items, but a shift moves about 8 bytes per item in one fast block. Up to some 100,000 items this often beats hand-written nodes.
- Many insertions, deletions *and* order queries: a balanced tree earns its place.

## recall: Why is it not enough to compare each node with its two children when checking a search tree?
The rule covers whole subtrees. In 5 with left child 3 whose right child is 8, every link looks fine, but 8 lies left of 5 and can never be found.

## recall: Why does an inorder walk of a search tree give sorted values?
It writes everything in the left subtree, then the node, then everything on the right. By the rule the left values are all smaller and the right values all larger, and the same holds inside each subtree.

## recall: When you delete a node with two children, which value replaces it and why is that safe?
The smallest value of the right subtree. It is larger than everything on the left and smaller than the rest of the right side. It has no left child, so removing its old node is easy.

## recall: What input makes a plain search tree slow, and how slow?
Values arriving in sorted or reverse order. Every node has one child, the height is n, and each operation costs O(n).

## recall: When is a set better than a search tree, and when is it not enough?
A set is better for pure membership: O(1) on average. It cannot answer order questions such as next larger value, range or k-th smallest.
