---
id: euler-tour
claim: Number nodes as a walk enters them, and every subtree becomes one block of an array.
minutes: 26
---
## say: A tree is a bad shape for sums
A company tree has 100,000 people. Each has a sales figure, and the boss of any branch may ask for the total of the branch. Figures change all day.

Answering a question means walking the branch: up to 100,000 steps. For an **array**, you have fast tools for "change one value" and "sum of a range", such as [[segment-trees]].

So the question is whether the nodes can be put in a line in which **every** branch is one unbroken piece.

## say: Is this for you?
Interviews ask for subtree sums without updates, and one bottom-up walk solves that. Entry and exit numbers are useful there now and then, to test "is u above v?" in O(1).

The full method, subtree questions with updates, is contest material. It is also the base for the lessons on common ancestors and on tree paths that follow.

## predict: The order of entering
A walk visits a node, then each child's branch completely, before the next child. What does this print?

```python
kids = {"A": ["B", "C"], "B": ["D", "E"],
        "C": ["F"], "D": [], "E": [], "F": []}
order = []

def visit(u):
    order.append(u)
    for v in kids[u]:
        visit(v)

visit("A")
print("".join(order))
```

- ( ) ABCDEF :: That is level by level. Then the branch of B, which is B, D, E, would be torn apart.
- (x) ABDECF :: B's branch is `BDE` and C's branch is `CF`. Both are unbroken pieces.
- ( ) DEBFCA :: That appends a node after its children. It also keeps branches together, but the code appends first.

## say: Why the pieces never break
When the walk enters u, it visits everything below u before it leaves u. Nothing outside the branch can come in between. So the branch of u takes consecutive positions, starting with u itself.

Two numbers describe it:

- `tin[u]`: the position of u, the time of entering
- `tout[u]`: the first position after the branch, `tin[u]` + size of the branch

The branch of u is the slice `order[tin[u]:tout[u]]`. Half open, like every Python slice.

## watch: Without recursion
A tree can be a chain of 100,000 nodes, and Python's recursion limit is 1,000. Use a stack. The sizes are added up in reverse order, because children always come after their parent.

```python
def flatten(kids, root=0):
    order, stack = [], [root]
    while stack:
        u = stack.pop()
        order.append(u)
        stack.extend(reversed(kids[u]))
    tin = [0] * len(kids)
    size = [1] * len(kids)
    for i in range(len(order) - 1, -1, -1):
        u = order[i]
        tin[u] = i
        for v in kids[u]:         # already finished
            size[u] += size[v]
    tout = [tin[u] + size[u] for u in range(len(kids))]
    return order, tin, tout

print(flatten([[1, 2], [3, 4], [5], [], [], []]))
```

## quiz: Above or not?
With `tin` and `tout` ready, how do you test whether u is an ancestor of v, or v itself?

- ( ) tin[u] ≤ tin[v] :: True for every node visited later, also for those in other branches.
- ( ) tout[v] ≤ tout[u] :: True for every branch that ended earlier, also for those left of u.
- (x) tin[u] ≤ tin[v] < tout[u] :: v is in the branch of u exactly when its position lies in u's slice.

## key: What the order guarantees
A depth-first walk finishes a branch before it leaves. So each branch is a contiguous slice `[tin, tout)`, and two slices are either nested or separate.

Every subtree question becomes a range question on an array.

## order: Subtree sums without updates
If nothing changes, running totals are enough. Order the lines of the function that answers "total of u's branch". The check supplies the tree.

```python
def branch_totals(order, tin, tout, value):
    run = [0]
    for u in order:
        run.append(run[-1] + value[u])
    n = len(value)
    return [run[tout[u]] - run[tin[u]] for u in range(n)]
```

```distract
    for u in range(len(value)):
    return [run[tout[u]] - run[tin[u] + 1] for u in range(n)]
```

```check
got = branch_totals([0, 1, 3, 4, 2, 5], [0, 1, 4, 2, 3, 5], [6, 4, 6, 3, 4, 6], [1, 2, 3, 4, 5, 6])
assert got == [21, 11, 9, 4, 5, 6]
```

## say: With updates
Put the values into an array in tour order: `line[tin[u]] = value[u]`. Build a range-sum structure over `line`.

- Change the value of u: point update at `tin[u]`.
- Total of u's branch: range sum over `[tin[u], tout[u])`.

Both cost O(log n). The tree is no longer needed after the walk. The same works for the branch maximum, or for "add x to everyone in the branch", if the structure supports range updates.

## run: Payroll with updates
A bottom-up segment tree over the tour. Change a value and compare the totals.

```python
kids = [[1, 2], [3, 4], [5], [], [], []]
value = [10, 20, 30, 1, 2, 3]
n = len(kids)
order, stack = [], [0]
while stack:
    u = stack.pop()
    order.append(u)
    stack.extend(reversed(kids[u]))
tin, size = [0] * n, [1] * n
for i in reversed(range(n)):
    u = order[i]
    tin[u] = i
    size[u] += sum(size[v] for v in kids[u])

tree = [0] * n + [value[u] for u in order]
for i in range(n - 1, 0, -1):
    tree[i] = tree[2 * i] + tree[2 * i + 1]

def update(u, x):
    i = tin[u] + n
    tree[i] = x
    while i > 1:
        i //= 2
        tree[i] = tree[2 * i] + tree[2 * i + 1]

def branch(u):
    lo, hi, total = tin[u] + n, tin[u] + size[u] + n, 0
    while lo < hi:
        if lo % 2:
            total += tree[lo]
            lo += 1
        if hi % 2:
            hi -= 1
            total += tree[hi]
        lo, hi = lo // 2, hi // 2
    return total

print(branch(1), branch(0))
update(4, 100)
print(branch(1), branch(0))
```

## quiz: Turned around: root to node
Now you add x to a node, and ask for the sum on the path **from the root to v**. Which array trick works?

- (x) Add x to the whole slice of the changed node, then read position tin[v] :: The node lies on the path to v exactly when v is in its branch. So its whole branch must feel the change.
- ( ) Sum the positions 0 to tin[v] :: These are all nodes entered before v, including finished branches that are not above v.
- ( ) Sum the slice of v :: Those are the nodes below v, not above it.

## fix: The branch that is one short
`below(parent)` should return, for each node, how many nodes are in its branch **without** the node itself. Node 0 is the root and has parent -1. Other parents come in any order. The result is wrong for deep trees.

- hint: Try the chain where 0 is the parent of 1 and 1 is the parent of 2.
- hint: When 1 gives its size to 0, has 1 already received the size of 2?
- hint: Children must be finished before their parents: go through the visiting order backwards.

```python
def below(parent):
    n = len(parent)
    kids = [[] for _ in range(n)]
    for v in range(1, n):
        kids[parent[v]].append(v)
    order, stack = [], [0]
    while stack:
        u = stack.pop()
        order.append(u)
        stack.extend(kids[u])
    size = [1] * n
    for u in order:
        for v in kids[u]:
            size[u] += size[v]
    return [s - 1 for s in size]
```

```tests
entry = "below"
cases = [(([-1, 0, 1],), [2, 1, 0], "chain"), (([-1, 0, 0, 1, 1, 2],), [5, 2, 1, 0, 0, 0]), (([-1],), [0], "single"), (([-1, 3, 3, 0],), [3, 0, 0, 2], "parent has a larger number")]
```

```solution
def below(parent):
    n = len(parent)
    kids = [[] for _ in range(n)]
    for v in range(1, n):
        kids[parent[v]].append(v)
    order, stack = [], [0]
    while stack:
        u = stack.pop()
        order.append(u)
        stack.extend(kids[u])
    size = [1] * n
    for u in reversed(order):
        for v in kids[u]:
            size[u] += size[v]
    return [s - 1 for s in size]
```

## write: Who reports to whom?
`parent[v]` is the boss of v, the root 0 has -1. For each pair `(u, v)` in `queries`, return True if u is above v, at any distance. Nobody is above themselves.

Climbing from v for every query is too slow when the tree is a long chain.

- hint: Compute the entry position and the branch size of every node once.
- hint: v is strictly below u when its position is after tin[u] and before tin[u] + size[u].
- hint: Avoid recursion: a chain of 30,000 bosses would exceed the limit.

```python
def is_above(parent, queries):
    pass
```

```tests
entry = "is_above"
cases = [(([-1, 0, 0, 1, 1, 2], [(0, 5), (1, 5), (2, 5), (5, 2), (3, 3)]), [True, False, True, False, False]), (([-1], [(0, 0)]), [False], "single"), (([-1, 2, 0], [(2, 1), (1, 2), (0, 1)]), [True, False, True])]
def big(rng, n): return ([-1] + list(range(n - 1)), [(rng.randrange(n // 2), n - 1 - rng.randrange(n // 4)) for _ in range(n)])
sizes = [2000, 8000, 30000]
```

```solution
def is_above(parent, queries):
    n = len(parent)
    kids = [[] for _ in range(n)]
    for v in range(1, n):
        kids[parent[v]].append(v)
    order, stack = [], [0]
    while stack:
        u = stack.pop()
        order.append(u)
        stack.extend(kids[u])
    tin, size = [0] * n, [1] * n
    for i in range(n - 1, -1, -1):
        u = order[i]
        tin[u] = i
        if u:
            size[parent[u]] += size[u]
    return [tin[u] < tin[v] < tin[u] + size[u]
            for u, v in queries]
```

## say: Where it stops working
The slice belongs to a **branch**, all the way down. A path between two arbitrary nodes is not one slice, and "everyone within 3 levels of u" is not one either. Paths need other tools.

The numbering is fixed. If branches move to other parents, all positions may change and the walk must be repeated.

There is also a longer tour that writes a node down each time the walk passes it. That one has 2n − 1 entries and is used for common ancestors.

## recall: Why does a depth-first order place every subtree in one contiguous block?
After entering u, the walk visits every node below u before it leaves u. No node from outside can be entered in between.

## recall: How do you test in O(1) whether u is an ancestor of v?
Check that tin[u] ≤ tin[v] < tout[u]. The position of v must lie in the slice of u's branch.

## recall: How do subtree sums with updates become O(log n)?
Store values in tour order in a segment tree or similar. An update changes one position, and a branch total is a range sum over [tin, tout).

## recall: You add to a node and ask for sums from the root to a node. How do you use the tour?
Add the value to the whole slice of the changed node, and read the single position of the queried node. A node is on the root path of v exactly when v is in its branch.

## recall: Why are subtree sizes added up in reverse visiting order?
In the visiting order every parent comes before its children. Going backwards, a node has received all its children's sizes before it passes its own on.
