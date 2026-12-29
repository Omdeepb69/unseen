---
id: sqrt-decomposition
claim: Cut the array into blocks of about √n. A question then opens two blocks and reads the rest from notes.
minutes: 22
---
## say: Two bad extremes
A list of 1,000,000 water readings. Two things happen, mixed: one reading is corrected, or someone asks for the sum of a range.

- **Plain list**: a correction costs 1 step, a sum up to 1,000,000.
- **Running totals** ([[prefix-sums]]): a sum costs 1 step, but a correction must repair up to 1,000,000 totals.

Each extreme makes one operation free and the other terrible. Is there something in between, without building a tree?

## say: What it is for
Interviews ask for "sum of a range with updates" now and then, and this is an honest answer that you can write in five minutes and explain in one sentence. A Fenwick or segment tree is asymptotically better, O(log n) instead of O(√n).

Its real strength: it works for questions where blocks **cannot be joined** cleverly, and its inner loops can be handed to C. That makes it surprisingly good in Python.

## predict: The best block width
With blocks of width B, a sum reads up to n/B block totals and up to 2·B single values at the two ends. For n = 10,000 which width needs the fewest reads?

```python
n = 10_000
costs = {}
for B in (1, 10, 70, 1000, 10_000):
    costs[B] = n // B + 2 * B
print(min(costs, key=costs.get), costs[70])
```

- (x) 70 282 :: 142 blocks plus 140 single values. Smaller blocks are too many, larger ones too expensive to open.
- ( ) 10 1020 :: A thousand block totals must be read. The ends are cheap, but the middle is not.
- ( ) 1000 2010 :: Only 10 block totals, but up to 2,000 single values at the ends.

## say: Why a square root appears
The cost is n/B + 2B. Raising B lowers the first part and raises the second. Their product is always 2n, and the sum of two numbers with a fixed product is smallest when they are **equal**.

So n/B = 2B, which gives B = √(n/2). In practice you take about √n. The constant depends on your computer anyway.

Whenever a cost has the form "something / B + something · B", expect a square root.

## watch: A sum in three parts
Blocks of width 3. `lo` moves to a block border, jumps over whole blocks, then finishes one by one.

```python
def range_sum(a, block, B, lo, hi):
    total = 0
    while lo < hi:
        if lo % B == 0 and lo + B <= hi:
            total += block[lo // B]     # whole block
            lo += B
        else:
            total += a[lo]              # single value
            lo += 1
    return total

a = [4, 1, 3, 2, 2, 5, 1, 7, 6, 2]
B = 3
block = [sum(a[i:i + B]) for i in range(0, len(a), B)]
print(block, range_sum(a, block, B, 2, 10))
```

## key: The balance
Whole blocks are answered from one stored number each. At most two blocks have to be opened, one at each end.

With blocks of width about √n, both parts cost O(√n). An update repairs one value and one block note.

## fill: Highest value with corrections
The note of a block is now its maximum. Fill the blanks. Mind the update: a maximum cannot be repaired from the old and new value alone.

- hint: If the largest value of a block gets smaller, the new maximum may be any other value. Recompute the block.
- hint: The block of index i starts at (i // B) · B.
- hint: The slice for the right end starts at the first index of the last block.

```python
def run(a, ops):
    """ops: ("set", i, x) or ("max", lo, hi) for a[lo:hi]"""
    a = a[:]
    B = max(1, int(len(a) ** 0.5))
    top = [max(a[i:i + B]) for i in range(0, len(a), B)]
    out = []
    for kind, p, q in ops:
        if kind == "set":
            a[p] = q
            b = p // B
            top[b] = ___
        else:
            first, last = p // B, (q - 1) // B
            if first == last:
                out.append(max(a[p:q]))
            else:
                best = max(a[p:(first + 1) * B])
                best = max(best, max(a[___:q]))
                for b in range(first + 1, last):
                    best = max(best, top[b])
                out.append(best)
    return out
```

```tests
entry = "run"
cases = [(([4, 1, 3, 2, 2, 5, 1, 7, 6, 2], [("max", 0, 10), ("set", 7, 0), ("max", 0, 10), ("max", 1, 5), ("max", 3, 4)]), [7, 6, 3, 2]), (([5], [("max", 0, 1), ("set", 0, 2), ("max", 0, 1)]), [5, 2], "single"), (([-3, -1, -2, -5], [("max", 0, 4), ("set", 1, -9), ("max", 0, 2)]), [-1, -3], "negative")]
```

```solution
def run(a, ops):
    """ops: ("set", i, x) or ("max", lo, hi) for a[lo:hi]"""
    a = a[:]
    B = max(1, int(len(a) ** 0.5))
    top = [max(a[i:i + B]) for i in range(0, len(a), B)]
    out = []
    for kind, p, q in ops:
        if kind == "set":
            a[p] = q
            b = p // B
            top[b] = max(a[b * B:(b + 1) * B])
        else:
            first, last = p // B, (q - 1) // B
            if first == last:
                out.append(max(a[p:q]))
            else:
                best = max(a[p:(first + 1) * B])
                best = max(best, max(a[last * B:q]))
                for b in range(first + 1, last):
                    best = max(best, top[b])
                out.append(best)
    return out
```

## quiz: Updates on a whole range
"Add x to all values from lo to hi, then ask for the maximum of a range." How do blocks handle this?

- ( ) They cannot, a tree is required :: Blocks handle it well, as the correct option shows.
- (x) Whole blocks get a note "+x", the two end blocks are changed value by value :: A block's true maximum is its stored maximum plus its note. Again O(√n) per operation.
- ( ) Every block in the range is recomputed :: That touches every value in the range, up to n of them.

## say: The same trick on other things
**On frequencies.** Values that occur more than √n times are called heavy. There are at most √n of them, because their occurrences must fit into n. So you may spend O(n) on each heavy value in advance. For a light value, looking at all its occurrences costs at most √n.

**On queries.** Collect the updates in a small buffer. Every √q operations, rebuild the big structure once and empty the buffer. A question reads the structure and then checks the buffer.

In each case two costs move in opposite directions, and you stop where they meet.

## quiz: Heavy values
A list has 1,000,000 entries. How many different values can occur **more than** 1,000 times each?

- ( ) At most 1,000,000 / 2 :: That bounds values that occur at least twice.
- ( ) No limit, it depends on the data :: The total number of entries is the limit.
- (x) Fewer than 1,000 :: If 1,000 values occurred more than 1,000 times each, they would need more than 1,000,000 entries.

## write: Rank with corrections
Answer two kinds of operation on the list `a`:

- `("set", i, x)`: a[i] becomes x
- `("below", lo, hi, x)`: how many of a[lo:hi] are smaller than x?

Keep each block a second time in **sorted** order. `bisect_left(block, x)` from the module `bisect` returns how many entries of a sorted list are smaller than x, and `insort` inserts into a sorted list.

- hint: For whole blocks add up bisect_left(sorted_block, x). At the ends, look at the values one by one.
- hint: For "set", remove the old value from the sorted block at position bisect_left(block, old), and insert the new one.
- hint: `sum(v < x for v in a[p:q])` counts in a slice.

```python
from bisect import bisect_left, insort

def ranks(a, ops):
    pass
```

```tests
entry = "ranks"
cases = [(([4, 1, 3, 2, 2, 5], [("below", 0, 6, 3), ("set", 0, 0), ("below", 0, 6, 3), ("below", 1, 3, 2), ("below", 0, 6, 100)]), [3, 4, 1, 6]), (([7], [("below", 0, 1, 7), ("set", 0, 6), ("below", 0, 1, 7)]), [0, 1], "single"), (([2, 2, 2, 2], [("below", 0, 4, 2), ("set", 3, 1), ("below", 0, 4, 2)]), [0, 1], "equal values")]
def big(rng, n):
    a = [rng.randint(0, 10**6) for _ in range(n)]
    ops = []
    for i in range(n // 8):
        if i % 2:
            ops.append(("set", rng.randrange(n), rng.randint(0, 10**6)))
        else:
            ops.append(("below", rng.randint(0, n // 4), rng.randint(3 * n // 4, n), rng.randint(0, 10**6)))
    return (a, ops)
sizes = [2000, 6000, 18000]
```

```solution
from bisect import bisect_left, insort

def ranks(a, ops):
    a = a[:]
    B = max(1, int(len(a) ** 0.5))
    blocks = [sorted(a[i:i + B]) for i in range(0, len(a), B)]
    out = []
    for kind, *rest in ops:
        if kind == "set":
            i, x = rest
            block = blocks[i // B]
            block.pop(bisect_left(block, a[i]))
            insort(block, x)
            a[i] = x
            continue
        lo, hi, x = rest
        first, last = lo // B, (hi - 1) // B
        if first == last:
            out.append(sum(v < x for v in a[lo:hi]))
            continue
        count = sum(v < x for v in a[lo:(first + 1) * B])
        count += sum(v < x for v in a[last * B:hi])
        for b in range(first + 1, last):
            count += bisect_left(blocks[b], x)
        out.append(count)
    return out
```

## say: Blocks in Python
`sum(a[p:q])` and `max(a[p:q])` run in C, 10 to 30 times faster per element than a loop in Python. A step over a block note is a Python step. So opening a block is cheap compared with visiting blocks, and the best width is **larger** than √n. Try 2 to 5 times √n and measure.

For n = 100,000 a range maximum takes about 20 microseconds. A recursive segment tree in Python is slower than that.

When n and the number of operations both reach 1,000,000, √n = 1,000 steps per operation are too many. Then you need O(log n), and probably another language.

## recall: Why is a block width of about √n a good choice?
A query costs about n/B for the block notes plus B for the opened ends. One falls and the other rises with B, and the sum is smallest when both are about equal.

## recall: How many blocks must be opened for a range query, and why?
At most two, the ones that contain the ends of the range. All blocks between them lie completely inside and are answered from their note.

## recall: Why can fewer than √n different values occur more than √n times in a list of n?
Together they would need more than √n · √n = n entries.

## recall: When do you prefer blocks over a segment tree?
When results of blocks are hard to join, such as "how many are below x", when you must write it quickly, or in Python, where slices let C do the work inside a block.

## recall: Why does a maximum need its block recomputed after an update, but a sum does not?
From the old and the new value you can repair a sum by the difference. If the old maximum disappears, the next largest is not known without looking.
