---
id: sparse-tables
claim: A minimum does not mind being counted twice, so two overlapping blocks can answer for any range.
minutes: 22
---
## say: A million questions, no changes
The depth of a river was measured at 100,000 places. The list will never change. Ships ask: "What is the shallowest point between place a and place b?" A million of these questions come in.

Scanning is too slow. Preparing the answer for **every** pair of places would make each question instant, but there are about 5,000,000,000 pairs.

Somewhere between "prepare nothing" and "prepare everything" there is a small set of ranges that is enough.

## predict: Overlap
Two pieces of the list overlap in the middle. Does that spoil the minimum?

```python
depth = [6, 3, 8, 2, 9]
left = depth[0:4]
right = depth[1:5]
print(min(min(left), min(right)), min(depth))
```

- ( ) 3 2 :: The 2 lies in both pieces. Being in both does not hide it.
- (x) 2 2 :: The value 2 is seen twice, and the smaller of 2 and 2 is still 2. Together the pieces cover everything, and nothing outside.
- ( ) 4 2 :: Nothing is added here, so counting the 2 twice does not change it.

## quiz: Which operation tolerates overlap?
You want to answer ranges by combining two overlapping pieces. For which of these does it give a wrong result?

- ( ) Maximum :: The larger of x and x is x. Seeing a value twice is harmless.
- ( ) Greatest common divisor :: gcd(x, x) = x, so repeated values do no harm here either.
- (x) Sum :: Values in the overlap are added twice. For sums over fixed data, use [[prefix-sums]].

## key: Twice is as good as once
An operation with `f(x, x) = x`, which is also associative and does not care about order, may use overlapping blocks. Minimum, maximum, gcd, bitwise AND and OR qualify.

Then every range is covered by **two** blocks whose length is a power of two: one flush with the left end, one flush with the right end.

## say: Which blocks to prepare
Prepare, for every start position, the blocks of length 1, 2, 4, 8, and so on. That is about n blocks per length, and about log₂ n lengths. For 100,000 places: 17 rows, at most 1,700,000 numbers.

Each row comes cheaply from the one before. A block of length 8 is two blocks of length 4 side by side, so it costs one comparison.

`table[k][i]` is the minimum of the 2ᵏ values starting at position `i`.

## watch: Building the rows
Watch each row grow shorter. A block of length 4 cannot start at the last three places.

```python
def build(a):
    table = [a]
    half = 1
    while 2 * half <= len(a):
        prev = table[-1]
        row = []
        for i in range(len(a) - 2 * half + 1):
            row.append(min(prev[i], prev[i + half]))
        table.append(row)
        half *= 2
    return table

for row in build([6, 3, 8, 2, 9]):
    print(row)
```

## quiz: Pick the blocks
A question covers positions 5 to 17, both included: 13 values. Which two blocks answer it?

- (x) Length 8 from 5, and length 8 from 10 :: 8 is the largest power of two up to 13. The second block ends at 17 because 17 − 8 + 1 = 10. They overlap at 10 to 12, which is harmless.
- ( ) Length 8 from 5, and length 5 from 13 :: This covers the range without overlap, but blocks of length 5 were never prepared.
- ( ) Length 16 from 5, and nothing else :: That reaches position 20. A value beyond 17 could be smaller and give a wrong answer.
- ( ) Length 8 from 5, and length 4 from 13 :: This stops at position 16 and misses 17. You would need a third block.

## say: Why two blocks always suffice
Let the range have length L, and let 2ᵏ be the largest power of two that is at most L. Then 2ᵏ⁺¹ is larger than L, so 2 × 2ᵏ > L. Two blocks of length 2ᵏ, one at each end, must meet or overlap. Nothing in the middle is missed, and neither block sticks out.

In Python, `L.bit_length() - 1` gives k exactly. For 13, which is 1101 in binary, the bit length is 4, so k is 3. Avoid `int(math.log2(L))`: floating point can round to the wrong side for large numbers.

## order: Answering a question
Put the lines in order. `lo` and `hi` are both included.

```python
def query(table, lo, hi):
    k = (hi - lo + 1).bit_length() - 1
    row = table[k]
    return min(row[lo], row[hi - 2**k + 1])
table = [[6, 3, 8, 2, 9], [3, 3, 2, 2], [2, 2]]
print(query(table, 0, 2), query(table, 1, 4))
```

```distract
    return min(row[lo], row[hi - 2**k])
```

## fill: The whole structure for a maximum
Fill the blanks. Then check on paper that the first test needs two blocks of length 2.

- hint: The second half of a doubled block starts `half` places later.
- hint: The right block ends at hi. Where does it start, if it is 2ᵏ long?

```python
def peaks(a, queries):
    table, half = [a], 1
    while 2 * half <= len(a):
        prev = table[-1]
        table.append([max(prev[i], prev[___])
                      for i in range(len(a) - 2 * half + 1)])
        half *= 2
    out = []
    for lo, hi in queries:
        k = (hi - lo + 1).bit_length() - 1
        out.append(max(table[k][lo], table[k][___]))
    return out
```

```tests
entry = "peaks"
cases = [(([1, 5, 2, 4], [(1, 3), (0, 0), (2, 3)]), [5, 1, 4]), (([7], [(0, 0)]), [7], "single"), (([3, 1, 2, 9, 4], [(0, 4), (0, 2)]), [9, 3]), (([-4, -2, -9], [(0, 1), (2, 2)]), [-2, -9], "negatives")]
```

```solution
def peaks(a, queries):
    table, half = [a], 1
    while 2 * half <= len(a):
        prev = table[-1]
        table.append([max(prev[i], prev[i + half])
                      for i in range(len(a) - 2 * half + 1)])
        half *= 2
    out = []
    for lo, hi in queries:
        k = (hi - lo + 1).bit_length() - 1
        out.append(max(table[k][lo], table[k][hi - 2**k + 1]))
    return out
```

## quiz: The price in memory
A list has 1,000,000 numbers. Roughly how much do the rows of its sparse table take in Python, at 8 bytes per list slot?

- ( ) 8 MB, the same as the list :: That is one row. There are about 20.
- (x) About 150 MB :: 20 rows of up to 1,000,000 slots, a little less because the rows shrink. The slots refer to existing numbers, so no new integers are created.
- ( ) About 8 TB, as every range is stored :: Only lengths that are powers of two are stored, about 20 per start instead of up to a million.

## optimise: Common step
Measurements were taken on a grid of unknown width. For a range, the greatest common divisor of its values is the widest grid that fits all of them. Answer one gcd per question `(lo, hi)`, both ends included.

This version is correct and reads every range again. Make it fast.

- hint: gcd(x, x) = x. Which structure does that permit?
- hint: Build the rows as for a minimum, with `gcd` in place of `min`.

```python
from math import gcd

def common_steps(a, queries):
    out = []
    for lo, hi in queries:
        g = 0
        for i in range(lo, hi + 1):
            g = gcd(g, a[i])
        out.append(g)
    return out
```

```tests
entry = "common_steps"
cases = [(([12, 18, 6, 9], [(0, 2), (1, 3), (3, 3)]), [6, 3, 9]), (([5], [(0, 0)]), [5], "single"), (([4, 8, 16], [(0, 2), (1, 2)]), [4, 8])]
def big(rng, n):
    a = [6 * rng.randint(1, 10**6) for _ in range(n)]
    q = [(rng.randint(0, n // 4), rng.randint(n // 2, n - 1)) for _ in range(n)]
    return (a, q)
sizes = [600, 2400, 9600]
```

```solution
from math import gcd

def common_steps(a, queries):
    table, half = [a], 1
    while 2 * half <= len(a):
        prev = table[-1]
        table.append([gcd(prev[i], prev[i + half])
                      for i in range(len(a) - 2 * half + 1)])
        half *= 2
    out = []
    for lo, hi in queries:
        k = (hi - lo + 1).bit_length() - 1
        out.append(gcd(table[k][lo], table[k][hi - 2**k + 1]))
    return out
```

## say: The limits
- **One change spoils it.** A single value in the middle sits in roughly n of the blocks. If values change, use [[segment-trees]]: O(log n) per question, but also per change.
- **Sums** need blocks that do not overlap. [[prefix-sums]] do that better.
- **Few questions** do not repay the preparation. Building costs n log n steps. With ten questions, call `min` on the slice.
- **Equal-width ranges that move along the list** need no table. A [[monotonic-queue]] uses far less memory.

The same doubling idea, "prepare all jumps of length 1, 2, 4, 8", returns later for ancestors in trees, in [[lca]].

## recall: Why may the two blocks of a sparse table query overlap?
Because f(x, x) = x for minimum, maximum and gcd. A value counted twice does not change the result. For sums it would.

## recall: How do you choose the block length for a range of length L, and why are two blocks enough?
The largest power of two that is at most L. Twice that length is more than L, so one block at each end leaves no gap.

## recall: What do building, asking and changing cost in a sparse table?
Building O(n log n) time and memory, asking O(1), changing a value O(n), so it is only for fixed data.

## recall: Why use bit_length() − 1 instead of int(log2(L))?
bit_length works on exact integers. A floating point logarithm can be rounded across a whole number for large values and pick the wrong row.
