---
id: ridge-camp
title: Camping on the ridge
level: 3
concepts: [binary-search]
lookalikes: [monotonic-stack, two-pointers, greedy]
tier: interview
minutes: 30
signature: def camp_sites(heights: list[int], sections: list[list[int]]) -> list[int]:
tell: Any local peak will do, and comparing two neighbours tells you on which side one must exist.
transfer: false
related: [shift-log, label-drum]
---
# Statement
A mountain ridge is measured at equal distances. `heights[i]` is the height at point i, and two neighbouring points never have the same height.

Hiking groups receive permits. A permit `[first, last]` allows a group to be at the points from `first` to `last`, both included. A group wants to camp at a **peak of its section**: a point that is higher than each neighbouring point **inside its section**. A neighbour outside the section does not count.

Return one camp site per permit, in the order of the permits. If a section has several peaks, any of them is fine.

# Constraints
- 1 ≤ len(heights) ≤ 100,000
- 0 ≤ len(sections) ≤ 100,000
- 0 ≤ first ≤ last < len(heights)
- 0 ≤ heights[i] ≤ 1,000,000,000

# Hints
1. Does every section have a peak at all? Think of its highest point.
2. You do not need the highest point, any peak will do. What does it tell you if the ground rises from point i to point i + 1?
3. Walk uphill in your mind. You cannot rise for ever, because the section ends. So where must a peak be?
4. Compare the middle point with its right neighbour. One comparison is enough to drop half of the section.

# Coach
## The heights are not sorted. Why is a binary search possible all the same?
- ( ) You can sort them first :: That destroys the neighbourhoods that define a peak.
- (x) One comparison proves a peak on one side :: The search does not need order. It needs a reason why the kept half contains an answer.
- ( ) It is not possible, it only works by luck :: There is a proof: uphill always leads to a peak or to the edge of the section, which is then a peak itself.

## heights[mid] < heights[mid + 1]. Where is a peak guaranteed?
- ( ) Somewhere to the left of mid :: There may be one, but nothing guarantees it. All points to the left could be rising towards mid.
- ( ) At mid + 1 :: Only if the ground falls after it. It could go on rising.
- (x) Somewhere from mid + 1 on :: Go uphill from mid + 1. Either the ground falls at some point, or it rises to the edge. Both give a peak.

## heights[mid] > heights[mid + 1]. Which points do you keep?
- (x) From the start up to mid :: mid itself stays, since it is higher than its right neighbour and may be the peak.
- ( ) From the start up to mid − 1 :: That can throw away the only peak. On [1, 5, 2] with mid at the 5, the 5 would be lost.
- ( ) From mid + 1 to the end :: On [5, 4, 3, 2] the right part only falls. Its first point looks like a peak there, but its taller neighbour was cut off.

# Brute
time: O(n) per section
space: O(1)
Walk from the first point for as long as the ground rises. The point where it stops rising is a peak. On a long slope that is the whole section, for every group again.

```python
def camp_sites(heights, sections):
    out = []
    for first, last in sections:
        i = first
        while i < last and heights[i] < heights[i + 1]:
            i += 1
        out.append(i)
    return out
```

# Optimal
time: O(log n) per section
space: O(1) besides the output
Look at the slope in the middle. If it goes up to the right, a peak lies on the right side. If it goes down, a peak lies at the middle or left of it. Keep that half and repeat until one point is left.

```python
def camp_sites(heights, sections):
    out = []
    for lo, hi in sections:
        while lo < hi:
            mid = (lo + hi) // 2
            if heights[mid] < heights[mid + 1]:
                lo = mid + 1          # uphill to the right
            else:
                hi = mid              # mid may be the peak
        out.append(lo)
    return out
```

# Idiomatic
time: O(n + q) for q sections
space: O(n)
With many sections on a fixed ridge, prepare the answers. For each point, note where the ground stops rising if you walk to the right. One pass from the right does it. Each section then takes one step, cut off at its end.

```python
def camp_sites(heights, sections):
    n = len(heights)
    stop = list(range(n))
    for i in range(n - 2, -1, -1):
        if heights[i] < heights[i + 1]:
            stop[i] = stop[i + 1]
    return [min(stop[first], last) for first, last in sections]
```

# Correctness
**Invariant.** The part `lo..hi` contains a peak of the section. More exactly: the point left of `lo`, if it belongs to the section, is lower than `lo`, and the point right of `hi`, if it belongs to the section, is lower than `hi`.

At the start there are no such points. If the ground rises from mid to mid + 1, the new `lo` is mid + 1, and its left neighbour is lower. Otherwise the ground falls, the new `hi` is mid, and its right neighbour is lower.

When `lo == hi`, one point is left, and both of its neighbours in the section are lower. That is a peak. The part becomes smaller in each step, because mid is always smaller than `hi`.

# Wrong turns
- Looking for the highest point of the section. That is one valid answer, but it needs O(n) per section.
- Using `hi = mid - 1` after a falling slope. It drops mid, which may be the only peak.
- Reading `heights[mid + 1]` beyond the section. With `while lo <= hi`, mid can equal `last`, and a point outside decides.

# Interview
- Why does the condition "neighbours are never equal" matter? => On flat ground a comparison does not say which way is up. With many equal heights you may have to look at all points.
- How does this work in a grid? => Take the middle column, find its highest cell, and compare it with its left and right neighbours. Go to the higher side. That takes O(rows · log columns).
- What if you want the highest point of each section? => Then local comparisons are not enough. Use a sparse table: O(n log n) to build, O(1) per section.

# Edge cases
- A section with one point: that point.
- Rising or falling throughout: the peak is at an edge.
- Several peaks: any is accepted.
- A section whose end lies on a slope that continues outside.

# Bug
tag: off-by-one
After a falling slope the code continues with `mid - 1`. But mid is higher than its right neighbour and may itself be the peak, so the only right answer can be thrown away.

```python
def camp_sites(heights, sections):
    out = []
    for lo, hi in sections:
        while lo < hi:
            mid = (lo + hi) // 2
            if heights[mid] < heights[mid + 1]:
                lo = mid + 1
            else:
                hi = mid - 1
        out.append(lo)
    return out
```

# Tests
```tests
entry = "camp_sites"
examples = [
    (([3, 8, 5, 6, 2], [[0, 4], [2, 4]]), [1, 3], "point 1 has height 8. Point 3 is also a peak of the first section."),
    (([1, 2, 3, 4], [[0, 3], [0, 1]]), [3, 1], "the ground rises, so the last point of each section is a peak"),
]
edges = [(([5], [[0, 0]]), "single"), (([4, 3, 2, 1], [[0, 3], [1, 2]]), "falling"), (([1, 9, 1], [[0, 2], [0, 0], [2, 2]]), "one-point-sections"), (([2, 1, 2], [[0, 2]]), "valley"), (([1, 2], []), "empty")]
def check(args, got):
    heights, sections = args
    if len(got) != len(sections):
        return False
    for p, (a, b) in zip(got, sections):
        if not a <= p <= b:
            return False
        if p > a and heights[p - 1] > heights[p] or p < b and heights[p + 1] > heights[p]:
            return False
    return True
def gen(rng):
    n = rng.randint(1, 9)
    h = [rng.randint(0, 6)]
    while len(h) < n:
        x = rng.randint(0, 6)
        if x != h[-1]:
            h.append(x)
    s = [sorted((rng.randrange(n), rng.randrange(n))) for _ in range(rng.randint(0, 4))]
    return (h, s)
def big(rng, n):
    return ([3 * i for i in range(n)], [[rng.randint(0, n // 4), rng.randint(3 * n // 4, n - 1)] for _ in range(n)])
sizes = [1000, 3000, 9000]
```
