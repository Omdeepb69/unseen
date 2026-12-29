---
id: prefix-sums
claim: Any stretch is the difference of two beginnings, so n² stretches need only n + 1 numbers.
minutes: 26
---
## say: Adding the same numbers for every question
A river gauge stores the rainfall of each day. People ask for totals: days 3 to 90, days 5 to 88, days 2 to 91.

```python
rain = [4, 0, 7, 2, 5, 1]
sum(rain[1:5])    # copies the slice, then adds it
```

Each question adds up its whole range, and the ranges overlap almost completely. With 100,000 days and 100,000 questions, that is around 10,000,000,000 additions.

A car does not work this way. To know how far you drove today, you do not add up every metre. You read the odometer twice.

## predict: Reading the odometer
`total[i]` is the rainfall of the first i days. What does this print?

```python
rain  = [4, 0, 7, 2, 5, 1]
total = [0, 4, 4, 11, 13, 18, 19]
print(total[5] - total[1])
```

- ( ) 13 :: That is `total[4]`, or 18 minus 5. The question subtracts what fell before day 1, which is 4.
- (x) 14 :: The first five days minus the first one: 0 + 7 + 2 + 5. The part they share cancels.
- ( ) 18 :: That is the first five days from the very beginning. The 4 from day 0 still has to go.

## watch: Building the totals
One pass. Each entry is the previous total plus one more day.

```python
rain = [4, 0, 7, 2, 5, 1]
total = [0]
for x in rain:
    total.append(total[-1] + x)

lo, hi = 1, 5            # days 1, 2, 3, 4
answer = total[hi] - total[lo]
print(answer)
```

`itertools.accumulate(rain, initial=0)` builds the same list, faster.

## key: One definition, no off-by-one
`total[i]` is the sum of the first i items, so `total[0]` is 0 and the list has n + 1 entries.

The sum of `nums[lo:hi]` is `total[hi] - total[lo]`. Same `lo`, same `hi` as the slice. If you keep the leading 0, no special case is ever needed.

## quiz: Forgetting the leading zero
Someone builds the totals without the 0: `total = [4, 4, 11, 13, 18, 19]`, and computes the sum of days lo to hi inclusive as `total[hi] - total[lo - 1]`. What goes wrong when lo is 0?

- ( ) It raises IndexError :: Index −1 is legal in Python, which is why this bug is quiet.
- (x) It subtracts the grand total :: `total[-1]` is the last entry, 19. The result is wrong without any error.
- ( ) Nothing, since total[-1] counts as 0 :: Python reads −1 as "last element", not as "before the start".

## say: The harder question
Now count the stretches whose sum is **exactly k**. Numbers may be negative.

A sliding window is out. With negative numbers, making a window longer can make its sum smaller, so no left end can be thrown away for good.

With totals, the question changes shape. A stretch `lo..hi` has sum k when `total[hi] - total[lo] == k`. So for each `hi`, count the earlier totals equal to `total[hi] - k`.

"How many earlier items equal this value?" You have answered that before, in [[frequency]].

## order: Count stretches with sum k
Assemble it. The dictionary counts the totals of all beginnings seen so far.

```python
from collections import defaultdict
def count_runs(nums, k):
    seen = defaultdict(int)
    seen[0] = 1
    total = count = 0
    for x in nums:
        total += x
        count += seen[total - k]
        seen[total] += 1
    return count
print(count_runs([1, -1, 1, 1], 1))
```

```distract
        count += seen[k - total]
        seen[x] += 1
```

## quiz: Why start with seen[0] = 1?
Before the loop, the dictionary already says "total 0 was seen once". What does that entry stand for?

- ( ) An item with value 0 at the front :: No item is invented. The dictionary holds totals, not items.
- ( ) A guard against a missing key :: `defaultdict` already handles missing keys. Its answer would be 0, and that is what would be wrong.
- (x) The empty beginning, before any item :: Without it, a stretch that starts at the very first item is never counted. For `[5]` with k = 5 the answer would be 0.

## fix: The longest stretch with sum k
Return the length of the longest stretch with sum exactly k, or 0. It fails on `[0, 0, 5]` with k = 5.

- hint: The dictionary maps a total to an index. Which index makes the stretch longest?
- hint: Print `first` after the loop. What happened to the entry for total 0?
- hint: Store a total only the first time it appears.

```python
def longest_run(nums, k):
    first = {0: 0}          # total -> how many items it covers
    total = best = 0
    for i, x in enumerate(nums, start=1):
        total += x
        if total - k in first:
            best = max(best, i - first[total - k])
        first[total] = i
    return best
```

```tests
entry = "longest_run"
cases = [(([0, 0, 5], 5), 3, "zeros in front"), (([1, -1, 5, -2, 3], 3), 4), (([], 1), 0, "empty"), (([2, 2], 5), 0, "none"), (([-1, 1, -1, 1], 0), 4, "whole list")]
```

```solution
def longest_run(nums, k):
    first = {0: 0}          # total -> how many items it covers
    total = best = 0
    for i, x in enumerate(nums, start=1):
        total += x
        if total - k in first:
            best = max(best, i - first[total - k])
        first.setdefault(total, i)
    return best
```

## say: More than sums
The trick needs one thing: an operation you can **undo**. Then a middle piece is "long beginning, with the short beginning undone".

- Sums, counts ("how many vowels before i"), and XOR all work.
- Maximum does **not**. Knowing max of the first 90 days and max of the first 3 tells you nothing certain about days 3 to 90.
- For divisibility, store `total % k`. Two beginnings with the same remainder enclose a stretch divisible by k.

In a grid, `total[r][c]` holds the sum of the rectangle above and left of (r, c). A block is then big − top − left + the corner that was subtracted twice.

## predict: The corner that leaves twice
Each cell holds 1, so a block's sum is its area. We want rows 1 to 2 and columns 1 to 3, which is 2 × 3 cells.

```python
def T(r, c):        # sum of the top-left r x c block of ones
    return r * c

print(T(3, 4) - T(1, 4) - T(3, 1) + T(1, 1))
```

- ( ) 5 :: This is what you get without the last term. The top-left cell was removed with the top strip and again with the left strip.
- ( ) 12 :: That is the whole block from the corner. The strips above and to the left were never removed.
- (x) 6 :: 12 − 4 − 3 + 1. The corner lies in both strips, so it is added back once.

## write: Stretches divisible by k
Count the contiguous stretches whose sum is divisible by `k` (k ≥ 1). Numbers may be negative.

What must be true of two beginnings for the piece between them to be divisible by k?

- hint: `total[hi] - total[lo]` is divisible by k exactly when both totals leave the same remainder.
- hint: Keep a counter of remainders, starting with remainder 0 seen once.
- hint: Python's `%` already gives a result from 0 to k − 1, even for negative totals.

```python
def divisible_runs(nums, k):
    pass
```

```tests
entry = "divisible_runs"
cases = [(([2, 1, 3, -6, 4], 3), 6), (([5], 9), 0, "none"), (([], 3), 0, "empty"), (([1, 2, 3], 1), 6, "k is 1"), (([-1, 2, 9], 2), 2, "negatives")]
def big(rng, n): return ([rng.randint(-50, 50) for _ in range(n)], 7)
sizes = [2000, 6000, 18000]
```

```solution
from collections import defaultdict

def divisible_runs(nums, k):
    seen = defaultdict(int)
    seen[0] = 1
    total = count = 0
    for x in nums:
        total = (total + x) % k
        count += seen[total]
        seen[total] += 1
    return count
```

## say: The edge of validity
Prefix sums describe data that **does not change**. Change one item and up to n totals are wrong, so an update costs O(n). For many updates mixed with many questions, use a Fenwick tree ([[fenwick]]).

If all updates come first and all questions after, there is a cheaper way, and it is this lesson run backwards: [[difference-arrays]].

## recall: Why define total[i] as the sum of the first i items, with total[0] = 0?
Then nums[lo:hi] sums to total[hi] − total[lo] with no special case, even when lo is 0.

## recall: Counting subarrays with sum k: what is looked up for each position, and why?
The number of earlier totals equal to total − k, because each one marks a start whose piece sums to exactly k.

## recall: Why must the dictionary start with total 0 already seen once?
It stands for the empty beginning. Without it, pieces that start at the first item are missed.

## recall: For which operations does the prefix trick fail, and why?
Those you cannot undo, such as max and min. The value of a long beginning does not reveal the value of its last part.

## recall: For the longest subarray with sum k, why store only the first index of each total?
The earliest start gives the longest piece. Overwriting it with a later index loses length.
