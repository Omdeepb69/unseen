---
id: heavy-light
claim: Leave the largest branch and the rest is at least twice as big. That can happen only log n times.
minutes: 30
---
## say: Paths refuse to be slices
[[euler-tour]] turned every **branch** of a tree into one slice of an array. Now the question is about a **path**: the largest delay on the route from u to v, while delays change.

A path is not a slice. It climbs, turns at the common ancestor and descends. In a chain of 100,000 nodes, a direct walk takes 100,000 steps per question.

But a chain is easy: it is an array. What if every tree could be cut into a few long chains, so that any path touches only a handful of them?

## say: Honest expectations
You will not meet this in an interview. It is a contest technique for hard problems of the form "path query **and** updates".

Its central argument is worth ten minutes to everyone, because it appears in many places: **when you always give way to the larger side, you can give way only log n times.** The second half of this lesson uses it alone, without any chains.

## say: Which child continues the chain?
At each node one child may continue the chain. All others start new ones. Whom should you choose?

Moving down to a child that was not chosen costs you: you enter a new chain. You want this to be rare on **every** path.

Choose the child with the **largest branch**. Call the edge to it heavy, and all others light.

## predict: Going down a light edge
A node has a branch of 100 nodes, itself included. You go down to a child that is **not** the largest one. How large can that child's branch be?

```python
branch = 100
others = branch - 1            # without the node itself
largest_light = others // 2    # the heavy one is at least as big
print(largest_light)
```

- ( ) 99 :: Then no other child exists, so this child would be the largest one.
- ( ) 50 :: 50 for this child and at least 50 for the heavy one make 100, plus the node itself is 101.
- (x) 49 :: The heavy child has at least as many nodes. Both together have at most 99.

## key: Why log n
Every light edge down leads to a branch less than half as large. Starting from n nodes, you can halve at most log₂ n times.

So any path from the root crosses at most log₂ n light edges, and visits at most log₂ n + 1 chains, however the tree is shaped.

## say: Numbering the chains
Store three things per node:

- `heavy[v]`: the child with the largest branch
- `head[v]`: the top node of v's chain
- `pos[v]`: a position, given out so that each chain is **consecutive**

Then a piece of a chain is a slice of one array, and a segment tree over that array can answer "maximum of a slice" and take updates.

## watch: Cutting a tree
Parents have smaller numbers than their children here, so plain loops are enough. Watch `size` fill up from below, then `head` spread from above.

```python
parent = [-1, 0, 0, 1, 1, 3, 5]
n = len(parent)
size, heavy = [1] * n, [-1] * n
for v in range(n - 1, 0, -1):          # from below
    p = parent[v]
    size[p] += size[v]
    if heavy[p] < 0 or size[v] > size[heavy[p]]:
        heavy[p] = v
head, pos, cur = [0] * n, [0] * n, 0
for v in range(n):
    if v == 0 or heavy[parent[v]] != v:    # chain starts
        u = v
        while u != -1:
            head[u], pos[u] = v, cur
            cur += 1
            u = heavy[u]
print(head)
print(pos)
```

## say: Walking a path
To handle the path from u to v:

1. While the two are in different chains, take the one whose chain **head is deeper**. Process its chain from the head down to the node. Then move it to the parent of the head.
2. Now both are in the same chain. Process the piece between them. The higher one is the common ancestor.

Each round of step 1 crosses one light edge, so there are at most 2 log₂ n rounds. With a segment tree per slice, a query costs O(log² n).

## quiz: Which one moves?
Why move the node with the deeper **head**, and not the deeper node?

- ( ) The deeper node is always in the longer chain :: Depth of a node and length of its chain have nothing to do with each other.
- (x) The deeper node may already be in the chain of the meeting point :: Moving it to its head's parent could jump past the common ancestor. A chain with the deeper head cannot contain that ancestor.
- ( ) It makes no difference :: Take u deep in the root's chain and v in a short side chain. Moving u would leave the tree at the root.

## fill: Largest value on a path
`best(lo, hi)` returns the maximum of the slice `lo..hi`, both included. Here it uses a plain `max`, so you can concentrate on the climbing.

- hint: Compare the depths of the two heads. After the swap, u must be the one to move.
- hint: The processed piece runs from the head of u's chain to u.
- hint: After that, u continues above the head.

```python
def path_max(parent, depth, head, pos, line, u, v):
    def best(lo, hi):
        return max(line[lo:hi + 1])

    out = -1
    while head[u] != head[v]:
        if depth[head[u]] < depth[head[v]]:
            u, v = v, u
        out = max(out, best(___, pos[u]))
        u = ___
    lo, hi = sorted((pos[u], pos[v]))
    return max(out, best(lo, hi))
```

```tests
entry = "path_max"
P = [-1, 0, 0, 1, 1, 3, 5]
D = [0, 1, 1, 2, 2, 3, 4]
H = [0, 0, 2, 0, 4, 0, 0]
O = [0, 1, 5, 2, 6, 3, 4]
L = [5, 1, 7, 2, 3, 9, 4]
cases = [((P, D, H, O, L, 6, 4), 7), ((P, D, H, O, L, 4, 2), 9, "through the root"), ((P, D, H, O, L, 5, 6), 3, "one chain"), ((P, D, H, O, L, 2, 2), 9, "one node"), ((P, D, H, O, L, 4, 1), 4)]
```

```solution
def path_max(parent, depth, head, pos, line, u, v):
    def best(lo, hi):
        return max(line[lo:hi + 1])

    out = -1
    while head[u] != head[v]:
        if depth[head[u]] < depth[head[v]]:
            u, v = v, u
        out = max(out, best(pos[head[u]], pos[u]))
        u = parent[head[u]]
    lo, hi = sorted((pos[u], pos[v]))
    return max(out, best(lo, hi))
```

## say: The same argument without chains
Each node has a colour. For every node, how many different colours are in its branch?

Collect a set per node. A parent joins the sets of its children. If you always copy into a new set, a chain of n nodes copies 1 + 2 + 3 + ... colours, which is O(n²).

Instead **keep the largest child's set** and pour the smaller ones into it. When a colour is poured, it lands in a set at least twice as large as the one it left. That can happen to it at most log₂ n times.

So all pouring together is O(n log n). This is called **small to large**.

## optimise: Different colours per branch
Return for each node the number of different colours in its branch. `parent[v] < v`, and node 0 is the root. The starter is correct, but it always pours the child into the parent, whichever is larger.

- hint: In a chain, the child's set is large and the parent's set has one element. Which way should you pour?
- hint: Before pouring, swap the two sets if the child's is larger. Then `sets[p]` refers to the large one.
- hint: The answer of v must be recorded before its set is handed to the parent.

```python
def branch_colours(parent, colour):
    n = len(parent)
    sets = [{c} for c in colour]
    out = [0] * n
    for v in range(n - 1, -1, -1):
        out[v] = len(sets[v])
        if v:
            p = parent[v]
            for c in sets[v]:
                sets[p].add(c)
            sets[v] = None
    return out
```

```tests
entry = "branch_colours"
cases = [(([-1, 0, 0, 1, 1], [1, 2, 1, 2, 3]), [3, 2, 1, 1, 1]), (([-1], [7]), [1], "single"), (([-1, 0, 1, 2], [4, 4, 4, 4]), [1, 1, 1, 1], "one colour"), (([-1, 0, 1, 2], [1, 2, 3, 4]), [4, 3, 2, 1], "chain")]
def big(rng, n): return ([-1] + list(range(n - 1)), list(range(n)))
sizes = [1000, 4000, 12000]
```

```solution
def branch_colours(parent, colour):
    n = len(parent)
    sets = [{c} for c in colour]
    out = [0] * n
    for v in range(n - 1, -1, -1):
        out[v] = len(sets[v])
        if v:
            p = parent[v]
            if len(sets[v]) > len(sets[p]):
                sets[v], sets[p] = sets[p], sets[v]
            for c in sets[v]:
                sets[p].add(c)
            sets[v] = None
    return out
```

## quiz: Which claim about small to large is true?
Exactly one of these is a correct reason for O(n log n).

- ( ) Each merge costs O(log n) :: One merge can move n/2 elements, for example at a root with two equal branches.
- ( ) The tree has only log n levels :: A chain has n levels, and the method is fast there too.
- (x) An element that moves ends in a set at least twice as large :: So one element moves at most log₂ n times. Count per element, not per merge.

## say: Is it worth it in Python?
Heavy-light needs a query structure per chain slice. In pure Python, 100,000 path queries with a segment tree take several seconds, so contest solutions usually need PyPy or another language.

Before you use it, check for something lighter:

- **No updates, sums**: distances from the root and the common ancestor, see [[lca]].
- **No updates, max or min**: a jump table that carries the maximum.
- **Branch queries only**: the Euler tour.

The numbering gives you branches too, if each branch is numbered in one go. Then one array serves paths and branches.

## recall: Why does any root path cross at most log₂ n light edges?
The heavy child's branch is at least as large as the light one's. So going down a light edge leaves less than half of the nodes. n can be halved at most log₂ n times.

## recall: When two nodes are in different chains, which one do you move, and why?
The one whose chain head is deeper. That chain cannot contain the common ancestor, so nothing is skipped by moving above its head.

## recall: Why does pouring the smaller set into the larger one cost O(n log n) in total?
Each time an element is moved, it lands in a set at least twice the size of its old one. This can happen at most log₂ n times per element.

## recall: What do you gain from giving the nodes of a chain consecutive positions?
A piece of a chain becomes one slice of an array, so any range structure can answer it. A path is then at most about 2 log₂ n slices.

## recall: Which simpler tool replaces heavy-light when values never change?
Root distances with the LCA for sums, or a jump table that stores the maximum per jump for max and min.
