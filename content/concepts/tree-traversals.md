---
id: tree-traversals
claim: The famous tree orders are one single walk. They differ only in the moment you write a node down.
minutes: 26
---
## say: Two jobs, one tree
Your folders form a tree. You want to print an outline: each folder's name first, then what is inside it, indented.

Now you want to delete a folder. The system refuses to remove a folder that still has contents. So the inside must go first and the folder itself last.

Both jobs walk the same tree along the same route. The difference is *when* you act on a folder: on the way in, or on the way out.

## predict: Acting on the way in
`print` comes before both calls. What is the output?

```python
def walk(node):
    if node is None:
        return
    print(node.val, end=" ")
    walk(node.left)
    walk(node.right)

walk(TreeNode(4, TreeNode(2, TreeNode(1), TreeNode(3)), TreeNode(6)))
```

- ( ) 1 2 3 4 6 :: That order appears if `print` stands *between* the two calls.
- ( ) 4 2 6 1 3 :: That is level by level. This function finishes the whole left subtree before it looks at 6.
- (x) 4 2 1 3 6 :: Each node is written before anything below it, and the left subtree is finished before the right one starts.
- ( ) 1 3 2 6 4 :: That order appears if `print` stands after both calls.

## key: Three meetings
A depth-first walk meets every node three times: on the way **in**, **between** its children, and on the way **out**.

Write it down at the first meeting: **preorder**. At the second: **inorder**. At the third: **postorder**.

## watch: Inorder, with the stack visible
Follow the call stack. A node is written only when its left subtree has been finished.

```python
def inorder(node, out):
    if node is None:
        return
    inorder(node.left, out)
    out.append(node.val)       # between the children
    inorder(node.right, out)

out = []
root = TreeNode(4, TreeNode(2, TreeNode(1), TreeNode(3)), TreeNode(6))
inorder(root, out)
print(out)
```

## quiz: Which order for this job?
Each file knows its size. You want the total size of every folder, where a folder's total includes its subfolders. Which order do you need?

- ( ) Preorder, because you start at the top folder :: You start there, but you cannot *finish* it. Its total depends on folders you have not seen.
- (x) Postorder, as children finish first :: A folder's answer is built from its children's answers, so it must come last.
- ( ) Inorder, because it sorts the folders by their size :: Inorder gives sorted output only for a search tree, and folders are not one.
- ( ) Level order, because big folders are near the top :: You would still reach a parent before its children and have no totals to add.

## say: The stack you did not write
Recursion remembers where to return to. You can keep that memory yourself, in a list. Then a tree with 100,000 levels no longer hits Python's recursion limit.

For preorder: pop a node, write it down, push its children. A stack returns the *last* thing pushed, so push the right child first. Then the left one comes out first.

## order: Preorder without recursion
Put the lines in order.

```python
def preorder(root):
    out, stack = [], [root]
    while stack:
        node = stack.pop()
        if node is not None:
            out.append(node.val)
            stack.append(node.right)
            stack.append(node.left)
    return out
print(preorder(TreeNode(4, TreeNode(2), TreeNode(6))))
```

```distract
        node = stack.pop(0)
```

## say: Inorder needs one more idea
Inorder cannot write a node when it is first met, because everything on its left comes first. So walk left and push each node on the way, until there is nothing further left.

Now the top of the stack is the next node to write. Pop it, write it, then move to its right child and do the same there.

What the stack holds at any moment: exactly the nodes whose left side is finished or in progress, and which are not written yet.

## say: Level by level
Sometimes depth matters: the nearest leaf, the widest level, the first node on each level. Then you want all nodes at depth 1 before any at depth 2.

Replace the stack with a queue. The oldest waiting node is always one of the shallowest, so nodes leave in order of depth. To know where a level ends, note the length of the queue *before* you start on it. That many nodes belong to the current level. The ones you add meanwhile belong to the next.

`deque.popleft()` is O(1). `list.pop(0)` shifts every remaining item, as you saw in [[queues]].

## fix: Levels out of order
This should return one list per level, left to right. For `[1, 2, 3, 4]` it returns `[[1], [3, 2], [4]]`. Which line is wrong?

- hint: Within one level, which node should be handled first: the one that has waited longest, or the newest?
- hint: `pop()` takes from the right end of a deque.

```python
from collections import deque

def levels(root):
    out = []
    queue = deque([root] if root else [])
    while queue:
        level = []
        for _ in range(len(queue)):
            node = queue.pop()
            level.append(node.val)
            if node.left:
                queue.append(node.left)
            if node.right:
                queue.append(node.right)
        out.append(level)
    return out
```

```tests
entry = "levels"
takes = ["tree"]
cases = [(([1, 2, 3, 4],), [[1], [2, 3], [4]]), (([],), [], "empty"), (([9],), [[9] ], "single"), (([1, 2, 3, 4, 5, 6, 7],), [[1], [2, 3], [4, 5, 6, 7]]), (([1, None, 2, None, 3],), [[1], [2], [3]], "a chain")]
```

```solution
from collections import deque

def levels(root):
    out = []
    queue = deque([root] if root else [])
    while queue:
        level = []
        for _ in range(len(queue)):
            node = queue.popleft()
            level.append(node.val)
            if node.left:
                queue.append(node.left)
            if node.right:
                queue.append(node.right)
        out.append(level)
    return out
```

## quiz: Which one needs more memory?
A full tree has 1,048,575 nodes on 20 levels. How many nodes wait in memory at the worst moment?

- (x) Depth-first about 20, level order about 500,000 :: Depth-first remembers one path. Level order holds a whole level, and the last level is half the tree.
- ( ) Both hold about 20, because the tree is 20 levels tall :: That is right for the depth-first stack. The queue holds a level, not a path.
- ( ) Depth-first about 500,000, level order about 20 :: This is the wrong way round. It would fit a chain, where the depth is large and each level holds one node.
- ( ) Both hold every node, since every node is visited :: Visiting is not storing. A node is released once it has been handled.

## write: Inorder without recursion
Return the values in inorder. One of the tests is a chain of 3,000 nodes, which recursion does not survive.

Use the idea from above: walk left and push, pop and write, step right.

- hint: You need two things: a stack, and a variable `node` for where you are now.
- hint: The loop continues while there is a current node *or* something on the stack.
- hint: After writing a node, set `node = node.right`, even if that is None.

```python
def inorder(root):
    pass
```

```tests
entry = "inorder"
takes = ["tree"]
chain = [3000] + [v for x in range(2999, 0, -1) for v in (x, None)]
cases = [(([4, 2, 6, 1, 3],), [1, 2, 3, 4, 6]), (([],), [], "empty"), (([1, None, 2, 3],), [1, 3, 2]), (([5],), [5], "single"), ((chain,), list(range(1, 3001)), "a deep chain")]
```

```solution
def inorder(root):
    out, stack = [], []
    node = root
    while node or stack:
        while node:
            stack.append(node)
            node = node.left
        node = stack.pop()
        out.append(node.val)
        node = node.right
    return out
```

## quiz: Can you rebuild the tree?
Someone sends you only the preorder of a tree with distinct values: `[1, 2]`. Can you draw the tree?

- ( ) Yes: 1 is the root and 2 is its left child :: 2 could equally be the right child. Both trees have the preorder [1, 2].
- (x) No: 2 may hang on either side of 1 :: One order loses the shape. Preorder together with inorder is enough, because inorder tells which values lie left of the root.
- ( ) No, because preorder does not say which node is the root :: It does. The first value in preorder is always the root.

## say: Choosing a walk
- A node needs answers **from below** (sizes, heights, "is this subtree fine"): postorder.
- A node needs facts **from above** (the path so far, a limit, its depth): preorder, passing the fact down.
- You want **sorted values** from a search tree: inorder. See [[bst]].
- The question names **levels or nearest**: a queue.

All four are O(n) time. Pick by the direction in which information flows.

## recall: What is the only difference between preorder, inorder and postorder?
The moment a node is recorded: before both subtrees, between them, or after both. The route through the tree is identical.

## recall: When do you need postorder, and why?
When a node's answer is computed from its children's answers, such as height or subtree size. The children must be finished first.

## recall: In an iterative preorder with a stack, why push the right child before the left?
A stack returns the newest item first. Pushing left last makes it come out first, so the left subtree is finished before the right one begins.

## recall: In level order, how do you know where one level ends?
Read the length of the queue before processing the level. Exactly that many nodes belong to it. Nodes added during the loop belong to the next level.

## recall: For which tree shapes is a queue walk expensive in memory, and for which a depth-first walk?
A queue holds a whole level, so wide trees cost up to n/2 entries. Depth-first holds one path, so tall chains cost up to n.
