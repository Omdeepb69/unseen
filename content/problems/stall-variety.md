---
id: stall-variety
title: Variety on the market street
level: 5
concepts: [mo, sqrt-decomposition, fenwick]
lookalikes: [sliding-window, prefix-sums, sparse-tables]
tier: contest
minutes: 40
signature: def variety(stalls: list[int], walks: list[tuple[int, int]]) -> list[int]:
tell: Distinct values in many arbitrary ranges, all known in advance.
transfer: false
related: [every-kth-seat]
---
# Statement
Along a market street stand stalls in a row. Stall `i` sells goods of kind `stalls[i]`. A tourist guide offers walks: the walk `(a, b)` passes the stalls `a`, `a + 1`, ..., `b - 1`.

For each walk, return how many **different** kinds of goods are on offer along it. All walks are known in advance.

# Constraints
- 1 ≤ len(stalls) ≤ 50,000
- 0 ≤ len(walks) ≤ 50,000
- 0 ≤ a ≤ b ≤ len(stalls)
- 0 ≤ stalls[i] ≤ 1,000,000,000

# Hints
1. If you know the answer for stalls 100 to 900, how much work is it to get the answer for 101 to 905?
2. The walks are known in advance. You may answer them in any order and sort the answers afterwards.
3. Sorted by the left end alone, the right end can still jump back and forth. Group the left ends into blocks, and within a block sort by the right end.
4. Count for each kind how often it is in the current window. A kind is new when its count becomes 1, and gone when it becomes 0.

# Coach
## Two halves have 5 and 7 different kinds. How many does the whole have?
- (x) Somewhere from 7 to 12, more cannot be said :: The halves may share kinds. So answers for parts cannot be added, and running totals do not help.
- ( ) 12 :: Only if no kind appears in both halves.
- ( ) 7, the larger number :: Only if one half's kinds all appear in the other.

## Which freedom does "all walks are known in advance" give you?
- ( ) You can leave out walks that repeat :: That helps only in special cases.
- (x) You can choose the order of the calculations :: Neighbouring calculations can then share most of their window.
- ( ) You can store the answers of all possible walks :: There are over a billion possible ranges.

## Left ends are grouped into blocks of width B, right ends sorted within a block. How far does the right end travel in total?
- ( ) At most n :: That holds within one block. For the next block it starts again.
- ( ) At most n per walk, so n · q :: That is what sorting by the left end alone can lead to.
- (x) At most about n per block, so n · n / B :: With the left end's q · B, the best B is n / √q.

# Brute
time: O(n) per walk
space: O(n)
Collect the kinds of each walk in a set.

```python
def variety(stalls, walks):
    out = []
    for a, b in walks:
        kinds = set()
        for i in range(a, b):
            kinds.add(stalls[i])
        out.append(len(kinds))
    return out
```

# Optimal
time: O(n · √q)
space: O(n + q)
Mo's algorithm. Replace the kinds by small numbers, so that a list can count them. Sort the walks by (block of the left end, right end) and move the two ends of one window from walk to walk. Every second block is sorted the other way round, which saves the jump back.

```python
def variety(stalls, walks):
    code = {}
    a = [code.setdefault(x, len(code)) for x in stalls]
    n, q = len(a), len(walks)
    B = max(1, int(n / max(1, q) ** 0.5))

    def key(i):
        left, right = walks[i]
        block = left // B
        return (block, -right if block % 2 else right)

    count = [0] * len(code)
    out = [0] * q
    l = r = kinds = 0
    for i in sorted(range(q), key=key):
        left, right = walks[i]
        while l > left:                  # grow
            l -= 1
            x = a[l]
            count[x] += 1
            if count[x] == 1:
                kinds += 1
        while r < right:
            x = a[r]
            r += 1
            count[x] += 1
            if count[x] == 1:
                kinds += 1
        while l < left:                  # shrink
            x = a[l]
            l += 1
            count[x] -= 1
            if count[x] == 0:
                kinds -= 1
        while r > right:
            r -= 1
            x = a[r]
            count[x] -= 1
            if count[x] == 0:
                kinds -= 1
        out[i] = kinds
    return out
```

# Idiomatic
time: O((n + q) log n)
space: O(n + q)
For exactly this question there is something better. Go through the street once and mark only the **latest** stall of each kind. The walk (a, b) then has as many kinds as there are marks from a on, when b stalls have been read. A Fenwick tree counts the marks.

```python
def variety(stalls, walks):
    n = len(stalls)
    ending = [[] for _ in range(n + 1)]
    for i, (a, b) in enumerate(walks):
        ending[b].append((a, i))
    tree = [0] * (n + 1)

    def mark(i, by):
        i += 1
        while i <= n:
            tree[i] += by
            i += i & -i

    latest, out = {}, [0] * len(walks)
    for b in range(n + 1):
        if b:
            kind = stalls[b - 1]
            if kind in latest:
                mark(latest[kind], -1)
            latest[kind] = b - 1
            mark(b - 1, 1)
        for a, i in ending[b]:
            before, j = 0, a             # marks before a
            while j:
                before += tree[j]
                j &= j - 1
            out[i] = len(latest) - before
    return out
```

# Correctness
**State.** Between two walks, `count` holds for each kind its number of occurrences in stalls[l:r], and `kinds` the number of kinds with a count above 0. Each single step of an end keeps this true. It holds at the start for the empty window. So when l and r have reached a walk's ends, `kinds` is its answer. The order of the walks does not matter for this, and `out[i]` restores the original order.

**Cost.** Within a block, the left end moves at most B per walk, together q · B. The right end moves in one direction only, at most n per block, together n²/B. With B = n/√q each part is n · √q.

# Wrong turns
- Running totals of "new kinds up to here". For the street 1, 2, 1 and the walk over the last two stalls, the total says 0 new kinds, but there are 2.
- Sorting by (left end, right end). If the right ends alternate between near and far, each walk costs O(n) again.
- Shrinking before growing. The left end can pass the right end, and counts become negative.

# Interview
- What if the walks arrive one by one? => Then the order cannot be chosen. A persistent tree, or a merge sort tree over "previous stall of the same kind", answers each in O(log n) or O(log² n).
- When is a set per walk good enough? => For short walks or a few thousand of them. `len(set(stalls[a:b]))` runs in C.
- What if stalls change their goods in between? => There is a variant of Mo with time as a third coordinate, in about n^(5/3) steps.

# Edge cases
- An empty walk, a = b: 0.
- All stalls sell the same.
- All kinds are different: the length of the walk.
- The same walk is asked for twice.

# Bug
tag: overcounting
When the window grows, `kinds` rises for every stall, not only when the kind was missing before. So repeated kinds are counted more than once.

```python
def variety(stalls, walks):
    B = max(1, int(len(stalls) ** 0.5))
    order = sorted(range(len(walks)),
                   key=lambda i: (walks[i][0] // B, walks[i][1]))
    count, out = {}, [0] * len(walks)
    l = r = kinds = 0
    for i in order:
        left, right = walks[i]
        while l > left or r < right:
            if l > left:
                l -= 1
                x = stalls[l]
            else:
                x = stalls[r]
                r += 1
            count[x] = count.get(x, 0) + 1
            kinds += 1
        while l < left or r > right:
            if l < left:
                x = stalls[l]
                l += 1
            else:
                r -= 1
                x = stalls[r]
            count[x] -= 1
            if count[x] == 0:
                kinds -= 1
        out[i] = kinds
    return out
```

# Tests
```tests
entry = "variety"
examples = [
    (([3, 5, 3, 3, 8], [(0, 3), (2, 4), (1, 5)]), [2, 1, 3], "3 and 5, then only 3, then 5, 3 and 8"),
    (([1, 2, 1], [(1, 3), (0, 3), (2, 2)]), [2, 2, 0], "the last walk passes no stall"),
]
edges = [(([4], [(0, 1), (0, 0)]), "single"), (([4, 5], []), "empty"), (([7, 7, 7, 7], [(0, 4), (1, 3)]), "all-equal"), (([1, 2, 3, 4], [(0, 4), (3, 4), (0, 4)]), "all different")]
def gen(rng):
    n = rng.randint(1, 10)
    walks = []
    for _ in range(rng.randint(0, 6)):
        a = rng.randint(0, n)
        walks.append((a, rng.randint(a, n)))
    return ([rng.randint(1, 5) for _ in range(n)], walks)
def big(rng, n):
    walks = [(rng.randint(0, n // 4), rng.randint(3 * n // 4, n)) for _ in range(n)]
    return ([rng.randint(1, n // 2) for _ in range(n)], walks)
sizes = [1000, 3000, 9000]
```
