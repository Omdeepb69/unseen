---
id: union-find
claim: To know whether two things are connected, ask each for its group's representative and compare the two.
minutes: 26
---
## say: Groups that keep merging
A city lays cables between buildings, one after another. In between, people ask: "Can building 4 reach building 90 by now?"

You could follow the cables each time, which may lead through the whole city. Yet nobody asked for the route. The question is only whether both buildings belong to the same group.

And groups change in one way only: two of them merge into one. That is a narrow job, and a narrow job allows a very cheap tool.

## predict: Give each group a label
A first idea: store a group label per building. To merge, rewrite one label. What does this print?

```python
label = [0, 1, 2, 3, 4]

def merge(a, b):
    old, new = label[a], label[b]
    for i in range(len(label)):
        if label[i] == old:
            label[i] = new

merge(0, 1)
merge(1, 2)
print(label)
```

- ( ) [1, 2, 2, 3, 4] :: The second merge relabels *everyone* with label 1, and building 0 has that label too.
- (x) [2, 2, 2, 3, 4] :: All three share one label. Asking is instant, but each merge scans all buildings.
- ( ) [0, 0, 0, 3, 4] :: That would be the result if the first building's label won. Here the label of `b` wins.

## say: Do not rewrite, redirect
Merging 100,000 buildings that way takes 100,000 scans of 100,000 labels. The waste: when two groups join, every member of one is rewritten, although all of them receive the same news.

So tell only one of them. Each group elects a **representative**, called its root. Every item stores one reference: its `parent`. The root is its own parent.

To merge two groups, let one **root** point to the other root. One write, and everybody below follows automatically.

These are the trees from [[trees]], turned round: links point upwards, and a whole forest fits into one list.

## watch: Find and union
Watch the list `parent` change, and `x` climb to its root.

```python
def find(parent, x):
    while parent[x] != x:
        x = parent[x]
    return x

def union(parent, a, b):
    ra, rb = find(parent, a), find(parent, b)
    if ra != rb:
        parent[ra] = rb        # root under root

parent = [0, 1, 2, 3, 4]
union(parent, 0, 1)
union(parent, 2, 3)
union(parent, 0, 2)
print(parent, find(parent, 0) == find(parent, 3))
```

## key: Same root, same group
Two items are connected **exactly when** `find` returns the same root for both.

A union must join root to root. Then every member of both groups gets the same new root, and no member is left behind.

## quiz: Linking the items directly
Someone writes `parent[a] = b` instead of linking the roots. Groups are {0, 1} with 0 pointing to 1, and {2}. What does `union(0, 2)` do?

- ( ) Nothing different, because 0 and 2 end up connected :: They do, but look at who was connected to 0 before.
- (x) It cuts 0 away from 1 :: The link from 0 to 1 is overwritten. 0 now belongs to 2, and 1 is alone again.
- ( ) It creates a cycle, so find runs for ever :: Not here: 0 points to 2 and 2 is a root. Direct links *can* create cycles in other cases.

## quiz: The new weakness
Every union writes one link. What can go wrong with the cost of `find`?

- ( ) Nothing, find is O(1) as there is one parent per item :: One parent each, but the climb may pass through many of them.
- ( ) It may loop, because parents can point in a circle :: Only a root ever gets a new parent, and that parent is the root of a different tree. No circle can form.
- (x) The tree can become a chain, so find takes O(n) :: Merge 0 into 1, then 1 into 2, and so on. The deepest item then climbs through all others.

## say: Two repairs
**Union by size.** Put the smaller tree under the root of the larger one. An item gets one step deeper only when its group merges into one at least as large. So its group at least doubles each time. A group cannot double more than log₂ n times, so no item is ever deeper than about 20 for a million items.

**Path compression.** Whoever climbs to the root has learned the answer. Write it down: point the visited items closer to the root, so nobody climbs that way again. The version used here is path **halving**: each step makes an item point to its grandparent.

Either one alone gives O(log n) per operation, averaged over the sequence. With both, the average is so close to constant that it stays below 5 for any input that fits in a computer. This is the kind of total you met in [[amortized]].

## order: Find with path halving
Put the lines in order. The program compresses a chain of five.

```python
def find(parent, x):
    while parent[x] != x:
        parent[x] = parent[parent[x]]
        x = parent[x]
    return x
parent = [1, 2, 3, 4, 4]
print(find(parent, 0))
print(parent)
```

```distract
    while parent[x] == x:
        x = parent[parent[parent[x]]]
```

## run: Count the steps
Merge neighbours in the worst order, then look up every item. Switch the two repairs on and off and compare.

```python
def experiment(n, by_size, halving):
    parent, size = list(range(n)), [1] * n
    steps = 0

    def find(x):
        nonlocal steps
        while parent[x] != x:
            steps += 1
            if halving:
                parent[x] = parent[parent[x]]
            x = parent[x]
        return x

    for i in range(n - 1):
        a, b = find(0), find(i + 1)
        if by_size and size[a] > size[b]:
            a, b = b, a
        parent[a] = b
        size[b] += size[a]
    for i in range(n):
        find(i)
    return steps

for s in (False, True):
    for h in (False, True):
        print("size", s, "halving", h, experiment(600, s, h))
```

## fix: Counting the groups
Return how many separate groups remain after laying all cables. The count comes out too low when a cable joins buildings that were connected already.

- hint: How many groups disappear when both ends already share a root?
- hint: The return value or an `if` can tell whether a merge really happened.

```python
def groups(n, cables):
    parent = list(range(n))

    def find(x):
        while parent[x] != x:
            parent[x] = parent[parent[x]]
            x = parent[x]
        return x

    count = n
    for a, b in cables:
        parent[find(a)] = find(b)
        count -= 1
    return count
```

```tests
entry = "groups"
cases = [((4, [(0, 1), (1, 2), (0, 2)]), 2, "a ring"), ((3, []), 3, "no cables"), ((3, [(0, 1), (0, 1)]), 2, "same cable twice"), ((1, []), 1, "single"), ((5, [(0, 1), (2, 3), (3, 4), (1, 4)]), 1)]
```

```solution
def groups(n, cables):
    parent = list(range(n))

    def find(x):
        while parent[x] != x:
            parent[x] = parent[parent[x]]
            x = parent[x]
        return x

    count = n
    for a, b in cables:
        ra, rb = find(a), find(b)
        if ra != rb:
            parent[ra] = rb
            count -= 1
    return count
```

## lab: tree
Choose union find. Tap pairs to join 0 to 7 so that the tree gets as deep as possible: allow any order and leave the paths. Then switch to flattening, tap the deepest item twice, and watch which links move.

## write: Do the statements fit together?
There are `n` people. `same` lists pairs who are in the same team, `different` lists pairs who are not. Return whether both lists can be true together.

Decide first: does the order in which you treat the two lists matter?

- hint: "Same team" carries on: if a is with b and b with c, then a is with c. "Different" does not carry on.
- hint: Build all groups from `same` first. Then test every pair in `different`.

```python
def consistent(n, same, different):
    pass
```

```tests
entry = "consistent"
cases = [((3, [(0, 1), (1, 2)], [(0, 2)]), False, "indirect"), ((3, [(0, 1)], [(1, 2)]), True), ((2, [], [(0, 1)]), True, "nothing known"), ((1, [], [(0, 0)]), False, "different from oneself"), ((4, [(0, 1), (2, 3)], [(0, 2), (1, 3)]), True)]
def big(rng, n):
    return (n, [(i, i + 1) for i in range(n - 2)], [(i, n - 1) for i in range(n - 1)])
sizes = [1000, 4000, 16000]
```

```solution
def consistent(n, same, different):
    parent = list(range(n))

    def find(x):
        while parent[x] != x:
            parent[x] = parent[parent[x]]
            x = parent[x]
        return x

    for a, b in same:
        parent[find(a)] = find(b)
    return all(find(a) != find(b) for a, b in different)
```

## say: Where it stops working
Union find remembers *that* things are connected and forgets *how*.

- **Removing** a connection is impossible, because the merged groups are gone. If all removals are known in advance, run time backwards: then removals become additions.
- It gives no **route** and no distance. Use [[bfs]].
- **One-way** links do not fit. "a reaches b" does not imply "b reaches a", so there are no simple groups.

If all connections are known before the first question, a single walk through the network does the job as well, see [[components]]. Union find wins when links and questions are **mixed**.

Items that are not numbers, such as names, work with a dictionary: `parent.setdefault(name, name)`.

## recall: Why must union link the two roots and not the two items?
Overwriting an item's parent cuts it off from its old group. Linking root to root brings every member of both groups under one root.

## recall: Why does union by size keep trees at most log₂ n deep?
An item gets deeper only when its group is merged into one at least as large. Then its group at least doubles, which can happen at most log₂ n times.

## recall: How do you detect that a new edge closes a ring?
Before merging, both ends already have the same root. They were connected, so the edge adds a second route.

## recall: What three things can union find not do?
Remove a connection, give a route or distance, and handle one-way links.

## recall: When is union find better than one graph walk?
When connections arrive over time and questions come in between. If everything is known at the start, one walk that labels the groups is as good.
