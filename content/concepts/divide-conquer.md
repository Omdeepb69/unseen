---
id: divide-conquer
claim: Splitting saves nothing by itself. The gain comes from a cheap way to combine the halves.
minutes: 26
---
## say: Halving is not enough
Find the largest number by splitting: the best of the left half, the best of the right half, then the larger of the two. It works. It also makes n − 1 comparisons, the same as a loop.

So why did splitting help in merge sort ([[sorting]])? Because joining two **sorted** halves takes n steps, while the pairs between them number n²/4. The join settles a quadratic number of pairs in linear time.

That is where to look: not at the split, but at what the join can do cheaply.

## quiz: Read the cost off the shape
Two halves, and a join that costs O(n). What is the total ([[recurrences]])?

- (x) O(n log n) :: Each level of the recursion does O(n) join work, and there are about log₂ n levels.
- ( ) O(n) :: That is the result when the join is O(1), as in finding the maximum.
- ( ) O(n²) :: That is the result when the join compares every left item with every right item, about n²/4 pairs. Then splitting gained nothing.

## key: The three-part answer
Whatever you are counting or searching lies

- completely in the left half,
- completely in the right half, or
- **across the middle**.

The first two are the same problem, smaller. All your thinking goes into the third. If it costs O(n), the whole costs O(n log n).

## say: Counting pairs in the wrong order
A pair i < j with `a[i] > a[j]` is an **inversion**. The count tells how far a list is from sorted. All pairs: O(n²).

Split. Inversions inside each half come from recursion. For those across the middle, take a right item x: how many left items are larger?

If both halves are sorted, the merge knows. At the moment x is written out before the left item at i, everything from i to the end of the left half is larger than x. That is `len(left) - i` inversions, counted in one step.

Sorting the halves does not disturb the count: which side an item is on stays the same.

## watch: One merge, counted
Two sorted halves. Watch `count` jump whenever an item from the right goes first.

```python
left, right = [2, 5, 8], [1, 3, 9]
out, i, j, count = [], 0, 0, 0
while i < len(left) and j < len(right):
    if left[i] <= right[j]:
        out.append(left[i])
        i += 1
    else:
        out.append(right[j])
        j += 1
        count += len(left) - i
out += left[i:] + right[j:]
print(out, count)
```

## fill: Count all inversions
The function returns the sorted list and the count. Fill in the base case's count and the two combined values.

- hint: A list with one item has no pairs.
- hint: Inversions in the left half, in the right half, and across the middle add up.

```python
def sort_count(a):
    if len(a) <= 1:
        return a, ___
    mid = len(a) // 2
    left, x = sort_count(a[:mid])
    right, y = sort_count(a[mid:])
    out, i, j, across = [], 0, 0, 0
    while i < len(left) and j < len(right):
        if left[i] <= right[j]:
            out.append(left[i])
            i += 1
        else:
            out.append(right[j])
            j += 1
            across += ___
    return out + left[i:] + right[j:], ___

def inversions(a):
    return sort_count(a)[1]
```

```tests
entry = "inversions"
cases = [(([3, 6, 2, 5, 4],), 5), (([3, 2, 1],), 3, "reversed"), (([1, 1, 1],), 0, "equal is not wrong"), (([],), 0, "empty"), (([5, 1, 2, 3],), 3)]
```

```solution
def sort_count(a):
    if len(a) <= 1:
        return a, 0
    mid = len(a) // 2
    left, x = sort_count(a[:mid])
    right, y = sort_count(a[mid:])
    out, i, j, across = [], 0, 0, 0
    while i < len(left) and j < len(right):
        if left[i] <= right[j]:
            out.append(left[i])
            i += 1
        else:
            out.append(right[j])
            j += 1
            across += len(left) - i
    return out + left[i:] + right[j:], x + y + across

def inversions(a):
    return sort_count(a)[1]
```

## say: The largest sum of a stretch
Numbers may be negative. Find the contiguous stretch with the largest sum. It lies left, right, or across the middle.

One that crosses must contain the last left item and the first right item. So it is the best sum **ending** at the middle plus the best sum **starting** there. The two parts do not influence each other, so each is one scan.

Join: O(n). Total: O(n log n). A single pass can do it in O(n), but this version teaches the move that segment trees use to answer such questions for any range.

## order: The part across the middle
Assemble the scan for the best sum that must start at the first item.

```python
def best_start(nums):
    total = 0
    best = float("-inf")
    for x in nums:
        total += x
        best = max(best, total)
    return best
left, right = [4, -9, 5, 2], [3, -8, 6]
print(best_start(left[::-1]) + best_start(right))
```

```distract
        total = max(0, total)
    best = 0
```

## predict: Two calls or one?
Both functions compute 2 to the power n by halving n. The counter counts the calls.

```python
calls = 0
def slow(n):
    global calls
    calls += 1
    if n == 0:
        return 1
    if n % 2:
        return 2 * slow(n // 2) * slow(n // 2)
    return slow(n // 2) * slow(n // 2)

slow(7)
print(calls)
```

- ( ) 4 :: That is what you get by calling once and squaring the result: n = 7, 3, 1, 0.
- (x) 15 :: 1 + 2 + 4 + 8. The two halves are the **same** problem, solved again and again. The work is O(n), not O(log n).
- ( ) 7 :: The calls form a full tree with four levels, not one call per unit of n.

## say: Throw half away
Sometimes one half can be dropped. Binary search does it with an O(1) step.

**Quickselect** finds the k-th smallest item. Partition around a random pivot, as in quicksort. The k-th smallest lies in one of the parts, and only that part matters.

Expected work: n + n/2 + n/4 + ..., which stays below 2n if the pivots split evenly. With random pivots it is O(n) on average, and O(n²) if every pivot is unlucky.

The same idea makes powers cheap: compute x to the n/2 **once** and square it. That is O(log n) multiplications.

## fix: The k-th smallest
`k = 1` means the smallest. It works until some values repeat.

- hint: Try `[2, 2, 1]` with k = 2 and pivot 2. How many items are in `small`?
- hint: The items equal to the pivot fill several places. When k falls among them, the pivot is the answer.
- hint: When you go to the larger part, subtract everything you left behind.

```python
import random

def kth_smallest(nums, k):
    pivot = random.choice(nums)
    small = [x for x in nums if x < pivot]
    large = [x for x in nums if x > pivot]
    if k <= len(small):
        return kth_smallest(small, k)
    if k == len(small) + 1:
        return pivot
    return kth_smallest(large, k - len(small) - 1)
```

```tests
entry = "kth_smallest"
cases = [(([7, 2, 9, 4], 2), 4), (([2, 2, 1], 3), 2, "duplicates"), (([5, 5, 5, 5], 4), 5, "all equal"), (([3], 1), 3, "single"), (([1, 1, 2, 2, 3, 3], 6), 3, "largest"), (([4, 4, 4, 1, 1, 9], 5), 4)]
```

```solution
import random

def kth_smallest(nums, k):
    pivot = random.choice(nums)
    small = [x for x in nums if x < pivot]
    large = [x for x in nums if x > pivot]
    if k <= len(small):
        return kth_smallest(small, k)
    equal = len(nums) - len(small) - len(large)
    if k <= len(small) + equal:
        return pivot
    return kth_smallest(large, k - len(small) - equal)
```

## write: The largest stretch, by halves
Return the largest sum of a non-empty contiguous stretch, using divide and conquer: solve the left half, the right half, and the part across the middle.

- hint: The base case is one item: its value is the answer, even if it is negative.
- hint: Across: the best sum ending at `mid - 1` plus the best sum starting at `mid`.
- hint: `max(accumulate(piece))` is the best sum starting at the front of a piece. Reverse the left half to use it there.

```python
from itertools import accumulate

def best_stretch(nums):
    pass
```

```tests
entry = "best_stretch"
cases = [(([4, -9, 5, 2, 3, -8, 6],), 10), (([-3, -1, -2],), -1, "all negative"), (([7],), 7, "single"), (([1, 2, 3],), 6, "whole list"), (([5, -1, 5],), 9, "crosses the middle")]
def big(rng, n): return ([rng.randint(-100, 100) for _ in range(n)],)
sizes = [2000, 6000, 18000]
```

```solution
from itertools import accumulate

def best_stretch(nums):
    if len(nums) == 1:
        return nums[0]
    mid = len(nums) // 2
    left, right = nums[:mid], nums[mid:]
    across = max(accumulate(reversed(left))) + max(accumulate(right))
    return max(best_stretch(left), best_stretch(right), across)
```

## say: The edge of validity
Halves must be **independent**: solving one never needs the other, and they are not the same subproblem twice. If the same smaller problems keep returning, store their answers instead ([[memoization]]).

Look at the join before writing anything. If it needs all pairs across the middle, find some order that makes it cheap, or drop the idea.

In Python, halving a list copies it. That is O(n) per level, the same as a linear join. When the join is O(1), pass `lo` and `hi` instead. The depth is only log₂ n, so the recursion limit is no concern.

## recall: Where does divide and conquer save work?
In the join. If n²/4 pairs across the middle are settled in O(n), the total falls from O(n²) to O(n log n). Splitting alone saves nothing.

## recall: During a merge, a right item goes out before the left item at index i. How many inversions is that?
len(left) − i, because every left item from i on is larger than that right item.

## recall: Why does a stretch crossing the middle split into two separate scans?
It contains both middle items, so it is a best part ending at the middle plus a best part starting there. Neither choice affects the other.

## recall: Why is quickselect O(n) on average while quicksort is O(n log n)?
It continues in one part only, so the work shrinks geometrically: n + n/2 + n/4 + ... < 2n for even splits.

## recall: How do you know that memoization, not divide and conquer, is what you need?
The same subproblem appears more than once, so the parts overlap. Divide and conquer needs independent, distinct parts.
