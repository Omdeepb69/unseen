---
id: dp-partition
claim: To cut a sequence into blocks, decide only where the last block starts. The rest is a smaller problem.
minutes: 25
---
## say: Boxes on shelves
Boxes must go onto shelves in the given order. Each shelf is 6 wide. Free space on a shelf looks bad, and large gaps look much worse than small ones: a gap of `g` costs `g²`.

Box widths: `[3, 2, 2, 5]`.

The usual way is to fill each shelf until the next box no longer fits. That uses the fewest shelves. Does it also give the lowest cost?

## predict: Fill it up, or not
The function adds the squared gaps for a given arrangement. First the filled-up version, then another one.

```python
def cost(shelves):
    return sum((6 - sum(s)) ** 2 for s in shelves)

print(cost([[3, 2], [2], [5]]), cost([[3], [2, 2], [5]]))
```

- ( ) 6 6 :: Those are the plain gaps added up. They are equal, but the cost squares each gap.
- (x) 18 14 :: 1 + 16 + 1 against 9 + 4 + 1. Filling the first shelf leaves a gap of 4 on the second, and the square punishes that.
- ( ) 14 18 :: The first arrangement has the shelf with a single box of width 2. A gap of 4 costs 16 alone.

## say: The last decision
Every arrangement ends in a last shelf. That shelf holds some boxes from position `j` to the end. Everything before `j` is the same problem, only shorter.

`waste(i)` is the least cost for the first `i` boxes.

`waste(i) = min over j of waste(j) + cost of a shelf with boxes j to i − 1`

What must be remembered about the shelves before? Nothing except that boxes 0 to j − 1 are placed. Their cost is in the value, as [[dp-state]] suggests.

There are 2ⁿ⁻¹ ways to cut the sequence, but only n states with at most n choices each.

## quiz: Why the last shelf?
You could also ask "is there a cut before box i, yes or no?" for every box. What would be missing?

- (x) At box i you would not know how full the current shelf is :: Then the state must also contain the free space or the start of the shelf. Choosing the whole last block at once avoids that.
- ( ) Nothing, a yes or no per box is a complete description :: It does describe an arrangement. But two pasts with the same i can have different free space, so i alone is not a sufficient state.
- ( ) The order of the boxes :: The order is fixed in both cases.

## watch: Growing the last shelf backwards
For each `i`, the last shelf starts at `j`, and `j` moves left until the shelf is too full.

```python
def least_waste(boxes, width):
    waste = [0]
    for i in range(1, len(boxes) + 1):
        best, used = float("inf"), 0
        for j in range(i - 1, -1, -1):
            used += boxes[j]
            if used > width:
                break
            best = min(best, waste[j] + (width - used) ** 2)
        waste.append(best)
    return waste[-1]

print(least_waste([3, 2, 2, 5], 6))
```

## key: Partition DP
**State:** the length of the prefix that is already cut into blocks.

**Decision:** where the last block starts.

**Cost of a block** must be cheap: extend it step by step while `j` moves left, or look it up with [[prefix-sums]].

## predict: Block sums without adding
If `j` does not move step by step, use prefix sums. What is printed for the block of boxes 1 to 3?

```python
from itertools import accumulate

boxes = [3, 2, 2, 5]
total = list(accumulate(boxes, initial=0))
j, i = 1, 4
print(total[i] - total[j])
```

- ( ) 7 :: That is total[3]. The block starts at box 1, so what comes before it must be subtracted.
- ( ) 12 :: That is everything, including box 0.
- (x) 9 :: total[4] = 12 minus total[1] = 3. The block j to i − 1 has the sum total[i] − total[j].

## order: Fewest shelves with a rent
Now each shelf costs a rent of 10 plus its gap (not squared). Order the lines.

```python
def rent(boxes, width):
    cost = [0] + [float("inf")] * len(boxes)
    for i in range(1, len(boxes) + 1):
        used = 0
        for j in range(i - 1, -1, -1):
            used += boxes[j]
            if used > width:
                break
            cost[i] = min(cost[i], cost[j] + 10 + width - used)
    return cost[-1]
print(rent([3, 2, 2, 5], 6))
```

```distract
            used = boxes[j]
            cost[i] = cost[j] + 10 + width - used
```

## fix: The shelf that is too full
Books are `(thickness, height)` and stand in the given order. A shelf holds books up to a total thickness of `width`, and is as high as its tallest book. Return the smallest total height of all shelves. The code sometimes puts too many books on a shelf.

- hint: For books [(4, 1), (4, 9)] and width 6, both books end up on one shelf. When is the width checked?
- hint: A candidate may only count after you know that the shelf is legal.

```python
def shelf_height(books, width):
    best = [0] + [float("inf")] * len(books)
    for i in range(1, len(books) + 1):
        used = tallest = 0
        for j in range(i - 1, -1, -1):
            thick, high = books[j]
            used += thick
            tallest = max(tallest, high)
            best[i] = min(best[i], best[j] + tallest)
            if used > width:
                break
    return best[-1]
```

```tests
entry = "shelf_height"
cases = [(([(4, 1), (4, 9)], 6), 10, "two shelves needed"), (([(1, 1), (2, 3), (2, 3), (1, 1), (1, 1), (1, 1), (1, 2)], 4), 6), (([], 5), 0, "no books"), (([(5, 7)], 5), 7, "exact fit"), (([(1, 3), (2, 4), (3, 2)], 6), 4, "all on one")]
```

```solution
def shelf_height(books, width):
    best = [0] + [float("inf")] * len(books)
    for i in range(1, len(books) + 1):
        used = tallest = 0
        for j in range(i - 1, -1, -1):
            thick, high = books[j]
            used += thick
            tallest = max(tallest, high)
            if used > width:
                break
            best[i] = min(best[i], best[j] + tallest)
    return best[-1]
```

## say: Exactly k blocks
Add a rule: cut into **exactly** `k` blocks. Two pasts have both placed the first 10 items. One used 2 blocks, the other 4. Their futures differ, so the number of blocks joins the state.

`best(b, i)`: the best result for the first `i` items in exactly `b` blocks. The last block starts at `j`, and before it lie `b − 1` blocks: `best(b - 1, j)`.

This gives layers: layer `b` reads only layer `b − 1`. Two rows are enough, and the time is O(k · n²).

Base case: 0 items in 0 blocks costs 0. Everything else in layer 0 is impossible.

## quiz: The base row for exactly k
What would go wrong if the whole layer 0 held 0 instead of infinity?

- ( ) Nothing, since layer 0 is never the answer :: It is read by layer 1, and through it by all others.
- (x) Items could be skipped for free at the start :: `best(0, 5) = 0` claims that five items are placed in no blocks at no cost. Layer 1 would then leave them out.
- ( ) The number of blocks could exceed k :: The layers still count the blocks correctly. It is the items that get lost.

## fill: The fairest split
Cut the list into exactly `k` non-empty blocks so that the **largest block sum** is as small as possible. The result of an arrangement is the maximum over its blocks, so the combination changes.

- hint: The last block j to i − 1 has the sum `total[i] - total[j]`.
- hint: An arrangement is as bad as its worst block: the maximum of the earlier result and the new block.
- hint: b − 1 non-empty blocks need at least b − 1 items, so j starts at b − 1.

```python
from itertools import accumulate

def fairest(nums, k):
    n, inf = len(nums), float("inf")
    total = list(accumulate(nums, initial=0))
    best = [0] + [inf] * n
    for b in range(1, k + 1):
        layer = [inf] * (n + 1)
        for i in range(b, n + 1):
            layer[i] = min(max(___, ___) for j in range(b - 1, i))
        best = ___
    return best[n]
```

```tests
entry = "fairest"
cases = [(([7, 2, 5, 10, 8], 2), 18), (([1, 2, 3, 4, 5], 2), 9), (([4], 1), 4, "one item"), (([5, 5, 5], 3), 5, "one each"), (([1, 9, 1], 1), 11, "one block")]
```

```solution
from itertools import accumulate

def fairest(nums, k):
    n, inf = len(nums), float("inf")
    total = list(accumulate(nums, initial=0))
    best = [0] + [inf] * n
    for b in range(1, k + 1):
        layer = [inf] * (n + 1)
        for i in range(b, n + 1):
            layer[i] = min(max(best[j], total[i] - total[j])
                           for j in range(b - 1, i))
        best = layer
    return best[n]
```

## say: Where it fits, and where it does not
Partition DP works when the cost of a block depends only on **the block itself**. Shelves, lines of text, batches of deliveries and chapters all do.

It needs more state when neighbouring blocks interact, for example "each block must have a larger sum than the one before". Then you must remember something about the previous block, such as its start.

It is unnecessary when a greedy cut is provably safe. If you only want the *fewest* shelves, filling each one up is optimal: moving a box forward never helps the shelves after it.

## write: Everyone gets the maximum
A list is cut into blocks of at most `k` neighbouring numbers. Then every number is replaced by the **largest** number of its block. Return the highest possible sum of the new list.

For `[1, 15, 7, 9, 2, 5, 10]` and k = 3 the best is 84: blocks `[1, 15, 7]`, `[9]`, `[2, 5, 10]`.

- hint: `best[i]` is the highest sum for the first i numbers. How long can the last block be?
- hint: While the block grows to the left, keep its maximum. The block of length `size` contributes `size * largest`.

```python
def raised(nums, k):
    pass
```

```tests
entry = "raised"
cases = [(([1, 15, 7, 9, 2, 5, 10], 3), 84), (([1, 4, 1, 5, 7, 3, 6, 1, 9, 9, 3], 4), 83), (([1], 1), 1, "one number"), (([3, 8, 2], 1), 13, "blocks of one"), (([], 2), 0, "empty"), (([2, 9], 5), 18, "k larger than the list")]
def big(rng, n): return ([rng.randint(0, 1000) for _ in range(n)], 12)
sizes = [22, 500, 8000]
```

```solution
def raised(nums, k):
    best = [0] * (len(nums) + 1)
    for i in range(1, len(nums) + 1):
        largest = 0
        for size in range(1, min(k, i) + 1):
            largest = max(largest, nums[i - size])
            total = best[i - size] + size * largest
            best[i] = max(best[i], total)
    return best[-1]
```

## recall: What are state and decision in a partition DP?
The state is the length of the prefix already cut into blocks. The decision is where the last block starts.

## recall: How do you get the cost of the last block cheaply?
Grow the block to the left and update its sum or maximum step by step, or use prefix sums for sums.

## recall: Why does "exactly k blocks" need another dimension?
Two pasts with the same prefix but different numbers of blocks used have different futures. The number of blocks must be part of the state.

## recall: What is the base case for exactly k blocks, and why not all zeros?
Only 0 items in 0 blocks is valid. Zeros elsewhere would let items be skipped without belonging to any block.

## recall: When does choosing only the last block's start fail?
When the cost or legality of a block depends on the block before it. Then the state must also describe that previous block.
