---
id: nearest-common-boss
title: The nearest common boss
level: 3
concepts: [tree-traversals, recursion]
lookalikes: [union-find, bst, bfs]
tier: interview
minutes: 25
signature: def common_boss(root: TreeNode | None, a: int, b: int) -> int:
tell: Two nodes are given and the answer is the place where their ways up to the root first meet.
transfer: false
related: [honest-index, longest-cable-run]
---
# Statement
In a company every person has at most two direct reports, drawn as a left and a right branch. All staff numbers are different. The numbers follow no order.

Two people, `a` and `b`, disagree. The case goes to the **lowest** person in the tree who is in charge of both. A person counts as being in charge of themselves: if `a` is somewhere above `b`, then `a` decides.

Return the staff number of that person. Both `a` and `b` are in the tree, and they are different.

The examples list the tree level by level, with `None` for a missing report.

# Constraints
- 2 ≤ number of people ≤ 100,000
- No chain of command is longer than 500 people
- 0 ≤ staff number ≤ 1,000,000,000, all different

# Hints
1. Write down all bosses of `a`, from bottom to top, and all bosses of `b`. What do the two lists have in common?
2. Stand at the top. If both people are in the left branch, can the top person be the answer?
3. Let a function report upwards what it found in its part: nobody, one of the two, or the finished answer.
4. If the left branch reports somebody and the right branch does too, the current person is where the ways meet.

# Coach
## At some person, `a` is found in the left branch and `b` in the right one. What follows?
- ( ) The answer lies further down, in one of the branches :: Nobody in the left branch is in charge of `b`, and nobody in the right branch of `a`.
- (x) This person is the answer :: They are in charge of both, and nobody below them is.
- ( ) The answer might be further up, as the boss of this person is in charge of both too :: That boss is a common one, but not the lowest.

## Both are found in the left branch, and nothing in the right one. What should be reported upwards?
- ( ) The current person, who is in charge of both :: True, but somebody inside the left branch is lower and also in charge of both.
- (x) Whatever the left branch has reported :: The left branch has already settled where the ways meet. Pass it on unchanged.
- ( ) Nobody, since the search on the right failed :: That would throw away the answer.

## The numbers are in no order. What does that change compared with a search tree?
- (x) You cannot tell from a number which branch it is in :: In a search tree one comparison picks the side, giving O(h). Here both branches have to be searched, giving O(n).
- ( ) Nothing, comparing with `a` and `b` still picks a branch :: That needs smaller numbers left and larger ones right, which is not promised.
- ( ) The common boss is no longer unique :: The lowest common boss is unique in every tree, whatever the numbers are.

# Brute
time: O(n · h)
space: O(h)
Start at the top. As long as one of the direct reports is in charge of both people, move to that report. To test it, search the report's whole branch. The lower branches are searched again at every step down.

```python
def common_boss(root, a, b):
    def in_charge_of_both(top):
        found, stack = 0, [top]
        while stack:
            node = stack.pop()
            if node:
                found += node.val == a or node.val == b
                stack.append(node.left)
                stack.append(node.right)
        return found == 2

    node = root
    while True:
        if in_charge_of_both(node.left):
            node = node.left
        elif in_charge_of_both(node.right):
            node = node.right
        else:
            return node.val
```

# Optimal
time: O(n)
space: O(h)
One walk, from the bottom up. Each call reports `None`, or one of the two people, or the meeting point. If both branches report something, the current person joins them. Otherwise pass on whichever report exists. If the current person is `a` or `b`, there is no need to look further down.

```python
def common_boss(root, a, b):
    def search(node):
        if node is None or node.val == a or node.val == b:
            return node
        left = search(node.left)
        right = search(node.right)
        if left and right:           # the ways meet here
            return node
        return left or right

    return search(root).val
```

# Idiomatic
time: O(n)
space: O(n)
Record everybody's boss in a dictionary, then climb. Collect all bosses of `a`, itself included, and climb from `b` until you hit one of them. It needs more memory but no recursion, and it answers further questions about the same tree in O(h).

```python
def common_boss(root, a, b):
    boss = {root.val: None}
    stack = [root]
    while stack:
        node = stack.pop()
        for child in (node.left, node.right):
            if child:
                boss[child.val] = node.val
                stack.append(child)

    above_a = set()
    while a is not None:
        above_a.add(a)
        a = boss[a]
    while b not in above_a:
        b = boss[b]
    return b
```

# Correctness
Claim: `search(node)` returns the meeting point if both people are in this part, the one person if only one is, and `None` if neither is. By induction on the height.

An empty part contains nobody. If the node is `a` or `b`, it is the right report: either the other one is not below it, or it is, and then this node is the meeting point itself.

Otherwise the people lie in the branches. If each branch reports one, this node is in charge of both and no node below is. If one branch reports and the other does not, that branch contains everything that is here, and by assumption its report is right.

At the root both people are present, so the result is the meeting point.

# Wrong turns
- Choosing the branch by comparing numbers. That works only in a search tree. In `[1, 5, 2, 4, 3]` with a = 4 and b = 3 the answer is 5.
- Taking the first person who is in charge of both when walking from the top. That is always the root.
- Forgetting that a person may decide their own case. For a boss and their direct report, the answer is the boss.

# Interview
- What if the tree is a search tree? => Start at the top. While both numbers are smaller go left, while both are larger go right. The first node between them is the answer. O(h), no extra memory.
- What if `a` or `b` may be missing? => The search above would report a single person as if it were the answer. Count how many were found, without stopping at the first one, and check for two.
- And for many questions on one large tree? => Prepare jumps to the 1st, 2nd, 4th, 8th boss, or reduce it to range minimums over a walk. Then each question takes O(log n) or O(1). See [[lca]].

# Edge cases
- One of the two is the root.
- One is directly above the other.
- The two are siblings.
- They sit at very different depths.

# Bug
tag: stale-state
If a branch reports something, it is returned at once, and the other branch is never searched. The two people are then never seen to be in different branches, and the function returns one of them.

```python
def common_boss(root, a, b):
    def search(node):
        if node is None or node.val == a or node.val == b:
            return node
        left = search(node.left)
        if left:
            return left
        return search(node.right)

    return search(root).val
```

# Tests
```tests
entry = "common_boss"
takes = ["tree", None, None]
examples = [
    (([6, 9, 2, 4, 7, None, 8], 4, 7), 9, "both report to 9"),
    (([6, 9, 2, 4, 7, None, 8], 4, 8), 6, "they are on different sides of the top"),
    (([6, 9, 2, 4, 7, None, 8], 2, 8), 2, "2 is in charge of 8 and of themselves"),
]
edges = [(([1, 2], 1, 2), "root-involved"), (([1, 2, 3], 3, 2), "siblings"), (([1, 2, None, 3, None, 4], 4, 2), "chain"), (([1, 5, 2, 4, 3], 3, 4), "no-order"), (([1, 2, 3, 4, None, None, None, 5], 5, 3), "different-depths")]
def gen(rng):
    n = rng.randint(2, 9)
    values = rng.sample(range(20), n)
    root = None
    for v in values:
        new = TreeNode(v)
        if root is None:
            root = new
            continue
        node = root
        while True:
            side = rng.choice(["left", "right"])
            if getattr(node, side) is None:
                setattr(node, side, new)
                break
            node = getattr(node, side)
    a, b = rng.sample(values, 2)
    return (from_tree(root), a, b)
def big(rng, n):
    out, label = [0], 1             # a chain of 400, then a bushy part
    for _ in range(400):
        out += [label, None]
        label += 1
    out += list(range(label, label + n))
    return (out, label + n - 1, label + n // 2 - 1)
sizes = [3000, 12000, 48000]
```
