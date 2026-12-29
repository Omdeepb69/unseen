---
id: dp-tree
claim: Each node hands its parent a short report. Design the report so that the parent never has to look deeper.
minutes: 26
---
## say: The longest walk in a tree
A cave system is a binary tree: halls joined by tunnels. What is the longest walk between any two halls, counted in tunnels, without using a tunnel twice?

The direct way: for every hall, measure the depth of its left and right side and add them. Measuring visits everything below, and it is repeated for every hall above. In a long thin tree this is O(n²).

The lower halls are measured again and again by each ancestor. What if each hall were measured once and **reported** the result upwards?

## quiz: What must the report contain?
A hall wants to know the longest walk that has its highest point *here*. What does it need from each child?

- ( ) The longest walk anywhere below the child :: That walk may lie deep inside and not end at the child, so it cannot be extended upwards.
- ( ) The number of halls below the child :: A bushy side and a thin side can have equally many halls and very different depths.
- (x) The longest path straight down from the child :: Add one tunnel on each side and join the two arms here. That is the longest walk with its top in this hall.

## say: A report is a state
A subtree touches the rest of the tree at one place only: its root. So whatever happens inside influences the outside only through what the root reports.

This is the question from [[dp-state]] once more: what must be known about a subtree so that everything above can be decided?

The transitions need no thought about order. Children first, then the parent: that is a postorder walk, known from [[tree-traversals]]. And every node has one parent, so each report is read once. You do not even need a memo.

## watch: Return one thing, record another
`arm` returns the longest path straight down. The best walk is recorded on the side, because it may never pass through the parent.

```python
def longest_walk(root):
    best = 0
    def arm(node):
        nonlocal best
        if node is None:
            return -1                 # so that a leaf gets 0
        left = arm(node.left) + 1
        right = arm(node.right) + 1
        best = max(best, left + right)    # turn here
        return max(left, right)           # go on upwards
    arm(root)
    return best

deep = TreeNode(4, TreeNode(6), TreeNode(7, TreeNode(8)))
print(longest_walk(TreeNode(1, TreeNode(2, None, deep))))
```

## quiz: Why not return left + right?
A walk that uses both arms of a node is longer. Why does the function return only the longer arm?

- (x) A walk with both arms cannot go on upwards :: It would need the node twice. Only a path that ends at the node can be extended.
- ( ) Because the parent adds the other arm itself :: The parent does not know about it, and it could not use it.
- ( ) Returning the sum would be right, only slower :: It gives wrong results. The parent would build a "walk" with a fork in it.

## key: Return and record
**Return** what the parent can continue with.

**Record** what is finished in this node.

If the two are the same, one function value is enough. If they differ, keep them apart and give each a name.

## fix: A walk with a fork
This version reports the wrong quantity to the parent. For a node with two children, below a root, it counts a fork as a walk. Repair one line.

- hint: What could the parent do with the value that is returned?
- hint: The recorded value may use both arms. The returned one may not.

```python
def longest_walk(root):
    best = 0
    def arm(node):
        nonlocal best
        if node is None:
            return 0
        left, right = arm(node.left), arm(node.right)
        best = max(best, left + right)
        return 1 + left + right
    arm(root)
    return best
```

```tests
entry = "longest_walk"
takes = ["tree"]
cases = [(([1, 2, None, 3, 4],), 2, "fork below the root"), (([1, 2, 3, 4, 5],), 3), (([],), 0, "empty"), (([1],), 0, "one hall"), (([1, None, 2, None, 3],), 2, "a chain")]
```

```solution
def longest_walk(root):
    best = 0
    def arm(node):
        nonlocal best
        if node is None:
            return 0
        left, right = arm(node.left), arm(node.right)
        best = max(best, left + right)
        return 1 + max(left, right)
    arm(root)
    return best
```

## say: When the node makes a choice
Lamps are placed in halls, and every **tunnel** must have a lamp in at least one of its two halls. Use as few lamps as possible.

What does a parent need to know? How many lamps its child's side needs, but also **whether the child itself has a lamp**. If not, the parent must have one, or the tunnel between them stays dark.

One number is too small a report. Two numbers are enough:

- `dark`: fewest lamps below, if this hall has no lamp
- `lit`: fewest lamps below, if it has one

This pair is the standard shape of tree DP: one value for each possible state of the node.

## quiz: The two recurrences
Which pair of lines is right for a hall with children c?

- ( ) dark = sum of c.dark, lit = 1 + sum of c.lit :: Two dark neighbours leave the tunnel between them dark. And a lit hall does not force its children to be lit.
- (x) dark = sum of c.lit, lit = 1 + sum of min(c.lit, c.dark) :: A dark hall needs a lamp at the other end of every tunnel. A lit hall leaves its children free to choose the cheaper option.
- ( ) dark = sum of min(c.lit, c.dark), lit = 1 + dark :: This lets a dark hall have dark children.

## fill: Fewest lamps
The function returns a pair (dark, lit). Fill in the reports.

- hint: Below an empty child there is nothing to light. Choose values for `None` that never force anything.
- hint: Take both recurrences from the quiz, for a left and a right child.

```python
def fewest_lamps(root):
    def report(node):
        if node is None:
            return 0, 0
        l_dark, l_lit = report(node.left)
        r_dark, r_lit = report(node.right)
        dark = ___
        lit = ___
        return dark, lit
    return ___
```

```tests
entry = "fewest_lamps"
takes = ["tree"]
cases = [(([1, 2, 3, 4, 5],), 2), (([1],), 0, "no tunnels"), (([],), 0, "empty"), (([1, 2, 3],), 1, "one lamp at the root"), (([1, 2, None, 3, None, 4, None, 5],), 2, "a chain")]
```

```solution
def fewest_lamps(root):
    def report(node):
        if node is None:
            return 0, 0
        l_dark, l_lit = report(node.left)
        r_dark, r_lit = report(node.right)
        dark = l_lit + r_lit
        lit = 1 + min(l_dark, l_lit) + min(r_dark, r_lit)
        return dark, lit
    return min(report(root))
```

## order: Any number of children
A tree given as a dictionary of children. Each node has a weight. `heaviest` returns the largest total weight of a path straight down from the node.

```python
weight = {"a": 1, "b": 7, "c": 2, "d": 4, "e": 9}
children = {"a": ["b", "c"], "c": ["d", "e"]}
def heaviest(node):
    below = 0
    for child in children.get(node, []):
        below = max(below, heaviest(child))
    return weight[node] + below
print(heaviest("a"))
```

```distract
        below += heaviest(child)
    return below
```

## say: Deep trees in Python
A chain of 50,000 nodes needs 50,000 nested calls, far beyond Python's default limit of about 1,000. In that case, split the work:

1. Walk the tree with a stack and write down the nodes in visiting order. Parents always come before their children.
2. Go through that list **backwards**. Now children come before their parents.

The reports live in a dictionary or list instead of return values. The recurrence stays the same.

## run: Without recursion
Change the chain length to 100000. There is no limit to hit.

```python
def depth(children, root):
    order, stack = [], [root]
    while stack:                      # parents first
        node = stack.pop()
        order.append(node)
        stack.extend(children.get(node, []))
    arm = {}
    for node in reversed(order):      # children first
        below = [arm[c] for c in children.get(node, [])]
        arm[node] = 1 + max(below, default=0)
    return arm[root]

chain = {i: [i + 1] for i in range(20000)}
print(depth(chain, 0))
```

## predict: Negative rooms
Each hall has a value, and some are negative. The arm of a hall is the best sum straight down. What should happen to a child whose arm is negative?

```python
value, left, right = 5, -3, 4
print(value + max(left, 0) + max(right, 0),
      value + max(left, right, 0))
```

- ( ) 6 9 :: The first number would include the −3. `max(left, 0)` means: do not go down there.
- (x) 9 9 :: Going into the left arm costs 3, so it is skipped in both cases. The first number is the walk that turns here, the second is the arm that is reported.
- ( ) 9 4 :: The arm starts at this hall, so its own value of 5 is always part of it.

## write: The most valuable walk
Every hall has a value, possibly negative. A walk goes along tunnels, uses each hall at most once, and contains at least one hall. It may start and end anywhere. Return the highest sum of values on a walk.

- hint: What is returned to the parent: the best sum of a path that ends at this hall. What is recorded: the best walk that turns here.
- hint: A negative arm is cut off: use `max(arm, 0)`.
- hint: If all values are negative, the best walk is a single hall. Do not start the record at 0.

```python
def richest(root):
    pass
```

```tests
entry = "richest"
takes = ["tree"]
cases = [(([1, 2, 3],), 6), (([-10, 9, 20, None, None, 15, 7],), 42, "does not use the root"), (([-3],), -3, "one negative hall"), (([-2, -1, -5],), -1, "all negative"), (([2, -1],), 2), (([5, 4, 8, 11, None, 13, 4, 7, 2, None, None, None, 1],), 48)]
def big(rng, n): return ([rng.randint(-50, 50) for _ in range(n)],)
sizes = [500, 4000, 30000]
```

```solution
def richest(root):
    best = root.val
    def arm(node):
        nonlocal best
        if node is None:
            return 0
        left = max(arm(node.left), 0)
        right = max(arm(node.right), 0)
        best = max(best, node.val + left + right)
        return node.val + max(left, right)
    arm(root)
    return best
```

## recall: How do you decide what a node returns in a tree DP?
Ask what the parent needs in order to continue: a value that can be extended upwards, often one value for each possible state of the node.

## recall: In the longest walk problem, why are the returned and the recorded value different?
The recorded walk may use both arms and is finished. The returned path must end at the node, so it can use only one arm.

## recall: When is one number per subtree not enough?
When a choice at the child limits the parent, for example whether the child has a lamp. Then return one value for each choice.

## recall: Why does tree DP usually need no memo?
Every node has exactly one parent, so its report is requested once in a postorder walk.

## recall: How do you run a tree DP on a chain of 50,000 nodes in Python?
Collect the nodes with a stack so that parents come first, then process that list backwards. No deep recursion is needed.
