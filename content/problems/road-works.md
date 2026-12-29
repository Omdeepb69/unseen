---
id: road-works
title: Road works
level: 2
concepts: [intervals, sort-patterns]
lookalikes: [difference-arrays, sliding-window, greedy]
tier: interview
minutes: 20
signature: def closed_parts(works: list[list[int]]) -> list[list[int]]:
tell: Overlapping ranges must become separate ones, and the ranges come in no useful order.
transfer: false
related: [late-booking, fewest-studios]
---
# Statement
Several companies dig up the same motorway. Each reports a part `[from, to]` in kilometres that it closes. The parts can overlap, touch or contain one another, and the reports come in any order.

The traffic service wants one clean list of closed parts: they must not overlap or touch, and together they cover exactly the same kilometres. Return the list sorted by position.

Two parts that share only one point, such as [2, 5] and [5, 9], count as touching and become one.

# Constraints
- 0 ≤ len(works) ≤ 100,000
- 0 ≤ from ≤ to ≤ 1,000,000,000

# Hints
1. If the parts were sorted by where they begin, which earlier part could the next one touch?
2. Hold one closed part in your hand. When does the next one belong to it, and when is the one in your hand finished?
3. The next part belongs to it if it begins no later than the held part ends. Then the end may move. To which value?

# Coach
## Without any order, how many comparisons might you need?
- (x) About n²/2, because any two parts may overlap :: And joining two parts creates a longer one that has to be compared again.
- ( ) n, each part with the one before it in the list :: Neighbours in the list can lie far apart on the road.
- ( ) About n log n, whatever you do :: That is what sorting makes possible. Without order you do not get there.

## The parts are sorted by beginning. You hold [3, 10], and the next one is [4, 6]. What do you hold afterwards?
- ( ) [3, 6] :: This loses the kilometres from 6 to 10. The new end can lie before the old one.
- ( ) [4, 10] :: The beginning cannot move to the right. Kilometre 3 to 4 is closed too.
- (x) [3, 10] :: The end is the larger one of 10 and 6.

## You hold [3, 10], and the next part begins at 12. Why is [3, 10] finished?
- ( ) Because 12 − 10 is larger than 1 :: The size of the gap does not matter here, only that there is one.
- (x) Because no later part begins before 12 :: Nothing that follows can reach back to 10. This is what the sorting buys.
- ( ) Because parts have at most length 7 :: There is no such limit.

# Brute
time: O(n²)
space: O(n)
Keep a list of separate parts. Compare each new part with all of them, absorb those that overlap or touch, and add the result. It needs no sorting until the end, but it scans the whole list each time.

```python
def closed_parts(works):
    parts = []
    for a, b in works:
        apart = []
        for c, d in parts:
            if a <= d and c <= b:          # share a point
                a, b = min(a, c), max(b, d)
            else:
                apart.append([c, d])
        apart.append([a, b])
        parts = apart
    return sorted(parts)
```

# Optimal
time: O(n log n)
space: O(n)
Sort by beginning. Go through the parts and compare each only with the last one in the result. If it begins no later than that one ends, extend the end if necessary. Otherwise it starts a new closed part.

```python
def closed_parts(works):
    out = []
    for a, b in sorted(works):
        if out and a <= out[-1][1]:
            out[-1][1] = max(out[-1][1], b)
        else:
            out.append([a, b])
    return out
```

# Idiomatic
time: O(n log n)
space: O(n)
Another view: sort all beginnings and all ends separately. A new closed part begins at position i when the i-th beginning lies after the (i − 1)-th end, because then every part begun so far has also ended.

```python
def closed_parts(works):
    begins = sorted(a for a, b in works)
    ends = sorted(b for a, b in works)
    out, first = [], 0
    for i in range(len(works)):
        last = i + 1 == len(works)
        if last or begins[i + 1] > ends[i]:
            out.append([begins[first], ends[i]])
            first = i + 1
    return out
```

# Correctness
**Invariant.** After some parts have been processed, `out` covers exactly their kilometres, is sorted, and its parts neither overlap nor touch.

Let [a, b] be the next part. It begins no earlier than all processed ones, so no earlier than the last part in `out`. All other parts in `out` end before that last part begins, so [a, b] cannot reach them. Only the last part matters.

If a ≤ its end, the two together form one part without a gap, from the old beginning to the larger end. If a is greater, there is a gap, and [a, b] becomes a new last part. The invariant holds in both cases.

# Wrong turns
- Setting the end to `b` without `max`. A contained part then shortens the closed area.
- Sorting by end. With [[1, 2], [4, 5], [0, 9]] the long part comes last and has to swallow several finished ones.
- Appending the lists from the input themselves and changing them later. The caller's data then changes. Unpacking and building a new list avoids this.

# Interview
- How many kilometres are closed in total? => Add up `to - from` over the result. The merged parts do not overlap, so nothing counts twice.
- What if new reports arrive all the time? => Keep the merged list sorted and insert each new part with binary search, absorbing the neighbours it touches.
- What if touching parts must stay separate? => Use `a < out[-1][1]`. Ask before you write the code, since both readings are common.

# Edge cases
- No reports.
- One part that contains all others.
- Identical parts.
- Parts that share one point.
- A part of length 0.

# Bug
tag: wrong-order
The parts are not sorted. The comparison with the last part is only enough if nothing that comes later can begin earlier. In any other order, overlaps are missed.

```python
def closed_parts(works):
    out = []
    for a, b in works:
        if out and a <= out[-1][1]:
            out[-1][1] = max(out[-1][1], b)
        else:
            out.append([a, b])
    return out
```

# Tests
```tests
entry = "closed_parts"
examples = [
    (([[8, 10], [1, 4], [3, 6]],), [[1, 6], [8, 10]], "[1, 4] and [3, 6] overlap"),
    (([[2, 5], [5, 9]],), [[2, 9]], "touching parts become one"),
    (([[1, 10], [2, 3]],), [[1, 10]], "one lies inside the other"),
]
edges = [(([],), "empty"), (([[4, 4]],), "single"), (([[1, 2], [1, 2], [1, 2]],), "duplicates"), (([[5, 6], [3, 4], [1, 2]],), "reversed"), (([[1, 3], [4, 6]],), "gap")]
def gen(rng):
    out = []
    for _ in range(rng.randint(0, 7)):
        a = rng.randint(0, 15)
        out.append([a, a + rng.randint(0, 4)])
    return (out,)
def big(rng, n):
    parts = [[10 * i, 10 * i + rng.randint(0, 9)] for i in range(n)]
    rng.shuffle(parts)
    return (parts,)
sizes = [2000, 6000, 18000]
```
