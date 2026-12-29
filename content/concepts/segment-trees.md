---
id: segment-trees
claim: Every range splits into a few prebuilt blocks, whether you ask it for a sum, a minimum or something of your own.
minutes: 30
---
## say: The cheapest seat between here and there
A row of 100,000 seats, each with a price. Prices change all day. In between, people ask: "What is the lowest price from seat 200 to seat 9,000?"

Scanning the range costs thousands of steps per question. [[prefix-sums]] made range sums cheap by subtracting one prefix from another. Can that work for a minimum?

## predict: Can a minimum be subtracted?
Two different lists. The first four numbers have the same minimum, and so do all six. What does this print?

```python
a = [5, 1, 7, 3, 4, 9]
b = [5, 1, 7, 3, 8, 6]
print(min(a[:4]) == min(b[:4]), min(a) == min(b))
print(min(a[4:]) == min(b[4:]))
```

- (x) True True\nFalse :: Equal prefixes, different answers for the rest. So the rest cannot be computed from the two prefixes. The information is gone.
- ( ) True True\nTrue :: The last two numbers are 4, 9 and 8, 6. Their minimums are 4 and 6.
- ( ) True False\nFalse :: Both lists contain the 1, so the overall minimum is 1 in both.

## say: Blocks instead of prefixes
If a range cannot be built by taking away, build it by putting **together**.

Prepare the minimum of every pair of neighbours, then of every four, every eight, up to the whole row. Each block is the combination of two half-size blocks. That is a binary tree: single seats at the bottom, the whole row on top.

How much extra memory? n/2 + n/4 + n/8 + ... stays below n. So the blocks cost no more than the row itself.

## say: Where the blocks live
For a row of n seats, use one list `tree` with 2n places. Place 1 is the root, and place 0 stays empty.

- the children of place `i` are `2 * i` and `2 * i + 1`
- the parent of place `i` is `i // 2`
- seat number `p` lives at place `n + p`

No nodes and no links: the arithmetic replaces them, and the list stays compact. We choose n as a power of two for now, so that every block is a neat half of its parent.

## watch: Build from the bottom
The seats go into the second half. Then each place combines its two children, from the last parent up to the root.

```python
def build(values):
    n = len(values)
    tree = [0] * n + values
    for i in range(n - 1, 0, -1):
        tree[i] = min(tree[2 * i], tree[2 * i + 1])
    return tree

tree = build([5, 2, 7, 3])
print(tree)
```

## quiz: One price changes
The row has 65,536 seats, which is 2¹⁶. One seat gets a new price. How many blocks above it must be recomputed?

- ( ) 65,536, because any block could contain the seat :: A seat lies in exactly one block of each size. All other blocks are untouched.
- (x) 16, one per level :: The parent, its parent, and so on up to the root. Dividing by 2 leads there.
- ( ) 1, because only the root covers all seats :: The root gets its value from its children. If those are stale, the root is too.
- ( ) 2, the two neighbours of the seat :: A block above a seat is not its neighbour. Neighbouring seats keep their own prices.

## key: Few blocks are enough
Any range splits into at most **two blocks per level**, one at its left edge and one at its right edge. Everything between them is already covered by larger blocks further up.

So a question reads at most about 2 × log₂ n blocks, and an update writes about log₂ n.

## watch: Asking for a range
`lo` and `hi` enclose the places still to be covered, with `hi` one place outside. If `lo` is a right child, its parent would reach too far left, so take `lo` alone and step right. The right edge works the same way. Then both move up a level.

```python
def lowest(tree, lo, hi):          # seats lo .. hi - 1
    n = len(tree) // 2
    lo, hi = lo + n, hi + n
    best = float("inf")
    while lo < hi:
        if lo % 2 == 1:            # right child: take it
            best = min(best, tree[lo])
            lo += 1
        if hi % 2 == 1:            # take the one before hi
            hi -= 1
            best = min(best, tree[hi])
        lo, hi = lo // 2, hi // 2
    return best

tree = [0, 1, 2, 1, 5, 2, 3, 1, 5, 9, 2, 7, 4, 3, 8, 1]
print(lowest(tree, 1, 7))
```

## quiz: Why at most two per level?
Could a range need three blocks of the same size?

- ( ) Yes, if it is long enough :: A longer range uses *larger* blocks. It does not use more blocks of one size.
- ( ) No, because each level has only two blocks :: The lower levels have many blocks. The bottom one has n.
- (x) No, two of the three would share a parent :: Three neighbouring blocks always contain a complete pair of siblings, and their parent covers both. So the parent is taken instead.

## order: Changing a price
Set seat `p` to `value`, then repair every block above it.

```python
def update(tree, p, value):
    i = p + len(tree) // 2
    tree[i] = value
    while i > 1:
        i //= 2
        tree[i] = min(tree[2 * i], tree[2 * i + 1])
tree = [0, 2, 2, 3, 5, 2, 7, 3]
update(tree, 1, 9)
print(tree)
```

```distract
        tree[i] = min(tree[i], value)
```

## say: Do not compare with the old block
The tempting shortcut is `tree[i] = min(tree[i], value)`. It works when prices fall. But if the cheapest seat becomes expensive, the block keeps the old low price for ever.

Always recompute a block from its **two children**. They are correct, because you repaired the path from the bottom up.

## fix: The highest temperature below zero
`warmest` should give the highest temperature from position `lo` to `hi - 1`. In winter it returns 0, although no reading is 0.

- hint: What is `best` before the first block is read? Can the result ever get below it?
- hint: The start value must lose against every real reading.

```python
def warmest(temps, lo, hi):
    n = len(temps)
    tree = [0] * n + temps
    for i in range(n - 1, 0, -1):
        tree[i] = max(tree[2 * i], tree[2 * i + 1])
    lo, hi = lo + n, hi + n
    best = 0
    while lo < hi:
        if lo % 2:
            best = max(best, tree[lo])
            lo += 1
        if hi % 2:
            hi -= 1
            best = max(best, tree[hi])
        lo, hi = lo // 2, hi // 2
    return best
```

```tests
entry = "warmest"
cases = [(([-5, -2, -7, -3], 0, 4), -2, "all below zero"), (([-5, -2, -7, -3], 2, 3), -7, "one reading"), (([4, 1, 9, 2], 0, 2), 4), (([4, 1, 9, 2], 1, 4), 9)]
```

```solution
def warmest(temps, lo, hi):
    n = len(temps)
    tree = [0] * n + temps
    for i in range(n - 1, 0, -1):
        tree[i] = max(tree[2 * i], tree[2 * i + 1])
    lo, hi = lo + n, hi + n
    best = float("-inf")
    while lo < hi:
        if lo % 2:
            best = max(best, tree[lo])
            lo += 1
        if hi % 2:
            hi -= 1
            best = max(best, tree[hi])
        lo, hi = lo // 2, hi // 2
    return best
```

## say: What you may combine
Two things must hold for an operation:

1. It is **associative**: grouping does not matter, `(a ∘ b) ∘ c = a ∘ (b ∘ c)`. Sum, minimum, maximum, gcd and matrix products qualify.
2. There is a **neutral element** for the empty range: 0 for sums, infinity for minimums.

An average of averages is not associative. Store the pair (sum, count) instead, and divide at the end. This is the general trick: store enough in a block that two blocks can be merged.

If the order of the operands matters, as for matrices, collect the left-edge and right-edge blocks separately and join them at the end. The short loop above mixes them, which is fine for min, max and sum.

## write: The first table that fits
Tables stand in a row, `tables[i]` is the number of free seats. Groups arrive one by one. Each takes the **first** table with enough free seats, and those seats are gone. Return the table number for each group, or −1 if none fits. Groups may share a table.

Scanning from the left for every group is too slow. Store the maximum of free seats in each block, and use the tree to *walk down* to the answer.

- hint: Pad the tables with zeros up to a power of two. The root holds the most free seats anywhere. If that is too few, the answer is −1.
- hint: At a block that fits the group, go to the left child if its maximum is large enough, otherwise to the right child.
- hint: At the bottom, reduce the seats and repair the blocks above.

```python
def seat(tables, groups):
    pass
```

```tests
entry = "seat"
cases = [(([4, 2, 6], [3, 2, 5, 1]), [0, 1, 2, 0]), (([2, 2], [3]), [-1], "none fits"), (([5], [2, 2, 2]), [0, 0, -1], "one table"), (([3, 8, 8], [8, 8, 8]), [1, 2, -1]), (([1], []), [], "nobody comes")]
def big(rng, n): return ([rng.randint(1, 9) for _ in range(n)], [rng.randint(8, 9) for _ in range(n)])
sizes = [1000, 3000, 9000]
```

```solution
def seat(tables, groups):
    n = 1
    while n < len(tables):
        n *= 2
    tree = [0] * n + tables + [0] * (n - len(tables))
    for i in range(n - 1, 0, -1):
        tree[i] = max(tree[2 * i], tree[2 * i + 1])
    out = []
    for need in groups:
        if tree[1] < need:
            out.append(-1)
            continue
        i = 1
        while i < n:
            i *= 2                  # left child first
            if tree[i] < need:
                i += 1
        out.append(i - n)
        tree[i] -= need
        while i > 1:
            i //= 2
            tree[i] = max(tree[2 * i], tree[2 * i + 1])
    return out
```

## lab: tree
Choose the segment tree. Ask for positions 1 to 6 and count the blocks used. Look for the range that needs the most blocks. Then switch to changing a value and follow the repaired path to the root.

## say: Choosing a range structure
- Nothing changes, and the operation can be undone (sum): [[prefix-sums]].
- Nothing changes, minimum or maximum: [[sparse-tables]] answer in O(1).
- Values change, sum or count: a [[fenwick]] tree is shorter and faster.
- Values change, minimum, maximum or your own merge: a segment tree.
- Whole **ranges** change at once: a segment tree with [[lazy-segment]] updates.

What it costs in Python: one operation on 100,000 values walks about 17 levels of interpreted steps, a few microseconds in all. So 100,000 operations take well under a second on a laptop. For a single question, `min(row[lo:hi])` is faster than building anything.

## recall: Why does a range minimum need blocks instead of prefix minimums?
A prefix minimum cannot be undone: the smallest value of a longer prefix may lie outside the range, and nothing tells you the next smallest. Blocks are only put together, never taken away.

## recall: Why does a query use at most two blocks per level?
Three neighbouring blocks of one size contain two siblings, and their parent covers both. So only the left and right edges leave a single block on each level.

## recall: After a change, why recompute a block from its children instead of comparing it with the new value?
If the old extreme value was the one that changed, the comparison keeps a value that no longer exists. The children are already correct.

## recall: What must an operation satisfy to work in a segment tree?
It must be associative, and there must be a neutral start value for an empty range. For an average, store sum and count.

## recall: When is a segment tree the wrong choice?
When nothing changes (prefix sums or a sparse table are faster), when you need sums with point updates (a Fenwick tree is shorter), or when there are only a few questions.
