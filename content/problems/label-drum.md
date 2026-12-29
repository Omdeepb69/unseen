---
id: label-drum
title: The label drum
level: 3
concepts: [binary-search]
lookalikes: [two-pointers, sort-patterns, fast-slow]
tier: interview
minutes: 30
signature: def find_labels(drum: list[int], wanted: list[int]) -> list[int]:
tell: Sorted except for one break, so one half of any range is still in perfect order.
transfer: false
related: [shift-log, ridge-camp]
---
# Statement
A printer holds labels on a drum, all with different numbers. They were put on in rising order, but the drum has been turned: some labels from the front are now at the back. `[12, 15, 19, 3, 5, 8]` is `[3, 5, 8, 12, 15, 19]` after turning.

For each number in `wanted`, return its position on the drum, or −1 if it is missing.

The printer has no spare memory: apart from the answer, use O(1) extra space, and do not move the labels.

# Constraints
- 0 ≤ len(drum) ≤ 100,000
- 0 ≤ len(wanted) ≤ 100,000
- 0 ≤ drum[i], wanted[i] ≤ 1,000,000,000
- All numbers on the drum are different. The drum may also not be turned at all.

# Hints
1. Look at the middle label. The rising order has only one break. In how many of the two halves can it be?
2. How do you recognise, by comparing two labels, that the left half is in perfect rising order?
3. For a half in perfect order, two comparisons tell you whether the wanted number lies in it. If not, where must it be?
4. Alternatively, first find where the smallest label is, with one binary search. What remains is an ordinary search in one of two sorted parts.

# Coach
## Why does an ordinary binary search fail on the drum?
- ( ) The labels are not all different :: They are, according to the constraints. The order is the problem.
- (x) "Too small" does not mean "go right" :: On [6, 7, 0, 1, 2], searching for 7: the middle is 0, which is too small, but the 7 is on the left.
- ( ) The middle position cannot be computed :: The middle depends on positions, not on the order of the labels.

## You cut the current range in the middle. What do you know for certain?
- ( ) Both halves are in rising order :: Only if the break lies exactly at the cut, or is not in the range.
- ( ) The left half is in order :: On [6, 7, 0, 1, 2, 3, 4] the break is on the left.
- (x) One half or both are in order :: There is a single break, and it cannot be in both halves.

## drum[lo] <= drum[mid]. What does this tell you?
- (x) The part from lo to mid has no break :: If the break lay in between, the labels after it would be smaller than drum[lo], including drum[mid].
- ( ) The part from mid to hi has no break :: It may contain the break. In [12, 15, 19, 3, 5] with mid at the 19, it does.
- ( ) The drum was not turned :: It only says something about this one part.

# Brute
time: O(n) per question
space: O(1)
Look at every label until the wanted one appears. It works on any list, and so it ignores what is known about this one.

```python
def find_labels(drum, wanted):
    out = []
    for w in wanted:
        place = -1
        for i, label in enumerate(drum):
            if label == w:
                place = i
                break
        out.append(place)
    return out
```

# Optimal
time: O(log n) per question
space: O(1) besides the output
A closed-range search with one extra question per step: which half is in order? If the wanted number lies between the ends of that half, go there. Otherwise it can only be in the other one. Each step removes about half of the range.

```python
def find_labels(drum, wanted):
    def find(w):
        lo, hi = 0, len(drum) - 1
        while lo <= hi:
            mid = (lo + hi) // 2
            if drum[mid] == w:
                return mid
            if drum[lo] <= drum[mid]:            # left is in order
                if drum[lo] <= w < drum[mid]:
                    hi = mid - 1
                else:
                    lo = mid + 1
            elif drum[mid] < w <= drum[hi]:      # right is in order
                lo = mid + 1
            else:
                hi = mid - 1
        return -1

    return [find(w) for w in wanted]
```

# Idiomatic
time: O(log n) per question
space: O(1) besides the output
Find the smallest label once: "is this label at most the last one?" reads no, no, yes, yes. Then the drum is two sorted parts, and `bisect_left` with `lo` and `hi` searches the right one. It is easier to get right than the version with two cases.

```python
from bisect import bisect_left

def find_labels(drum, wanted):
    if not drum:
        return [-1] * len(wanted)
    n, last = len(drum), drum[-1]
    start = bisect_left(range(n), True, key=lambda i: drum[i] <= last)
    out = []
    for w in wanted:
        lo, hi = (start, n) if w <= last else (0, start)
        i = bisect_left(drum, w, lo, hi)
        out.append(i if i < hi and drum[i] == w else -1)
    return out
```

# Correctness
**Invariant.** If w is on the drum, its position is in `lo..hi`.

At `mid`, the range has at most one break. If `drum[lo] <= drum[mid]`, there is none between them, since a label after the break is smaller than every label before it. So the left part is sorted, and w lies in it exactly when `drum[lo] <= w < drum[mid]`. If not, w can only be on the right. If `drum[lo] > drum[mid]`, the break is on the left, the right part is sorted, and the same argument applies there.

Either way the part that is dropped cannot contain w. The range loses at least `mid` in each step, so the loop ends. If it ends without a hit, w is not on the drum.

# Wrong turns
- Writing `drum[lo] < drum[mid]`. With two labels left, `mid == lo` and both are the same label. The strict test sends you into the wrong case: on [3, 1] the 1 is never found.
- Turning the drum back first. That moves labels or needs a copy.
- Testing only `w < drum[mid]` in the sorted half and forgetting its lower end.

# Interview
- Why not a dictionary from label to position? => For many questions it is the shortest fast way: O(n) to build and O(1) per question. Here the memory limit forbids it. Say both and let the situation decide.
- What if labels can be equal? => Then `drum[lo] == drum[mid]` no longer tells where the break is, as in [1, 1, 0, 1]. You can only shrink the range by one, and the worst case becomes O(n).
- How far was the drum turned? => The position of the smallest label tells it, found with one binary search.

# Edge cases
- An empty drum.
- One label, two labels in both orders.
- A drum that was not turned.
- The wanted label is the first, the last or the smallest one.

# Bug
tag: off-by-one
The test for "left half is in order" is strict. When `mid` equals `lo`, the left part is a single label and in order, but the code treats it as broken and may drop the half with the answer.

```python
def find_labels(drum, wanted):
    def find(w):
        lo, hi = 0, len(drum) - 1
        while lo <= hi:
            mid = (lo + hi) // 2
            if drum[mid] == w:
                return mid
            if drum[lo] < drum[mid]:
                if drum[lo] <= w < drum[mid]:
                    hi = mid - 1
                else:
                    lo = mid + 1
            elif drum[mid] < w <= drum[hi]:
                lo = mid + 1
            else:
                hi = mid - 1
        return -1

    return [find(w) for w in wanted]
```

# Tests
```tests
entry = "find_labels"
examples = [
    (([12, 15, 19, 3, 5, 8], [3, 19, 10]), [3, 2, -1], "10 is not on the drum"),
    (([3, 1], [1, 3]), [1, 0], "two labels, turned by one"),
]
edges = [(([], [5]), "empty"), (([8], [8, 7]), "single"), (([1, 2, 3, 4], [1, 4, 5]), "not-turned"), (([2, 3, 4, 1], [1, 4]), "break-at-end"), (([9, 1, 2, 3], [9, 3]), "break-at-start")]
def gen(rng):
    n = rng.randint(0, 9)
    a = sorted(rng.sample(range(15), n))
    k = rng.randint(0, n)
    return (a[k:] + a[:k], [rng.randint(0, 15) for _ in range(rng.randint(0, 5))])
def big(rng, n):
    a = sorted(rng.sample(range(10 * n), n))
    k = n // 3
    return (a[k:] + a[:k], [rng.randrange(10 * n) for _ in range(n)])
sizes = [1000, 3000, 9000]
```
