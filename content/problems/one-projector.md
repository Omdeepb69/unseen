---
id: one-projector
title: Only one projector
level: 2
concepts: [greedy, intervals]
lookalikes: [sweep-line, dp-1d, sliding-window]
tier: core
minutes: 25
signature: def cancelled(bookings: list[tuple[int, int]]) -> int:
tell: Keep as many non-overlapping intervals as possible, and all of them count the same.
transfer: false
related: [stepping-stones]
---
# Statement
A school owns one projector. Each booking is a pair `(start, end)` with `start < end`: the projector is needed from `start` up to `end`, but no longer at `end` itself. So a booking may begin at the exact moment another one ends.

Some bookings overlap, and those cannot all take place. Return the smallest number of bookings that must be cancelled so that the rest do not overlap.

# Constraints
- 0 ≤ len(bookings) ≤ 100,000
- 0 ≤ start < end ≤ 1,000,000,000

# Hints
1. Cancelling as few as possible is the same as keeping as many as possible. Which question is easier to think about?
2. You must choose the first booking that takes place. What makes one candidate better than another for everything that comes later?
3. The booking that ends first leaves the most room. Could a best plan ever be hurt by using it?
4. Sort by end. Go through the bookings and keep one whenever it starts at or after the end of the last kept one.

# Coach
## Which rule breaks on (1, 9), (2, 3), (4, 5)?
- (x) Keep the one that starts first :: (1, 9) blocks both others. One kept instead of two.
- ( ) Keep the one that ends first :: It keeps (2, 3) and (4, 5), which is the best possible.
- ( ) Keep the shortest first :: It works here. It fails on other inputs, such as (1, 5), (4, 6), (5, 9).

## What must you remember about the bookings kept so far?
- ( ) All of them, to test for overlaps :: With bookings sorted by end, everything kept earlier ended even earlier.
- (x) Only the end of the last one :: A new booking fits exactly when it starts at or after that moment.
- ( ) The total time in use :: The question counts bookings, not hours.

## Booking A is (2, 5) and B is (5, 7). What does the statement say about them?
- ( ) They overlap at 5 :: At 5, A has already given the projector back.
- ( ) It is up to you :: The statement says it clearly. When it does not, ask.
- (x) Both can take place :: So the test is `start >= free`, with equality allowed.

# Brute
time: O(n²)
space: O(n)
Dynamic programming without the greedy insight. Sort by end. The best plan that finishes with booking i extends the best plan that finishes with any earlier booking that is compatible. Every pair is looked at.

```python
def cancelled(bookings):
    order = sorted(bookings, key=lambda b: b[1])
    best = [1] * len(order)       # most kept, ending with i
    for i in range(len(order)):
        for j in range(i):
            if order[j][1] <= order[i][0]:
                best[i] = max(best[i], best[j] + 1)
    return len(order) - max(best, default=0)
```

# Optimal
time: O(n log n)
space: O(n)
Sort by end and keep every booking that starts after the last kept one has ended. Everything else is cancelled. The table of the slow version is not needed, because the plan that ends earliest is always at least as good as the others.

```python
def cancelled(bookings):
    free = kept = 0
    for start, end in sorted(bookings, key=lambda b: b[1]):
        if start >= free:
            kept += 1
            free = end
    return len(bookings) - kept
```

# Idiomatic
time: O(n log n)
space: O(n)
Count the cancellations directly, sorted by start. When two bookings collide, cancel the one that ends later. The same exchange idea, seen from the other side.

```python
def cancelled(bookings):
    count, free = 0, 0
    for start, end in sorted(bookings):
        if start >= free:
            free = end
        else:                     # collision: drop the later end
            count += 1
            free = min(free, end)
    return count
```

# Correctness
**Exchange argument.** Let g be the booking that ends first. Take a best plan and let f be its first booking. g ends no later than f, so replacing f by g overlaps nothing that comes after. The number of bookings is unchanged, so there is a best plan that contains g.

Once g is fixed, only bookings that start at or after its end can be added. They form a smaller problem of the same kind, and the same argument applies. By induction the greedy plan keeps as many bookings as possible, so the number of cancellations is as small as possible.

# Wrong turns
- Sorting by start and keeping the first one. `[(1, 9), (2, 3), (4, 5)]` cancels two instead of one.
- Counting the pairs that overlap. In `[(1, 9), (2, 3), (4, 5)]` there are two overlapping pairs, but one cancellation solves both.
- Using `start > free`. Bookings that touch would be cancelled for no reason.

# Interview
- What if each booking pays a different amount and you want the most money? => Greedy fails. Sort by end and use DP: either skip booking i, or take it plus the best result among bookings that end before it starts, found with binary search. O(n log n).
- What if there are several projectors? => Sort by end, and give each booking to the projector that became free last among those already free. This needs a sorted structure.
- How many projectors would be needed to cancel nothing? => That is the largest number of bookings at the same time, a sweep over starts and ends.

# Edge cases
- No bookings
- Bookings that touch
- Identical bookings: only one of them can stay
- One long booking over many short ones

# Bug
tag: wrong-sort-key
The list is sorted by start, and the first booking is always kept. A long booking that starts early then pushes out several short ones.

```python
def cancelled(bookings):
    free = kept = 0
    for start, end in sorted(bookings):
        if start >= free:
            kept += 1
            free = end
    return len(bookings) - kept
```

# Tests
```tests
entry = "cancelled"
examples = [
    (([(1, 9), (2, 3), (4, 5)],), 1, "Cancel (1, 9)."),
    (([(1, 4), (3, 6), (6, 8), (5, 7)],), 2, "(1, 4) and (6, 8) can stay. No three fit."),
]
edges = [(([],), "empty"), (([(0, 5)],), "single"), (([(1, 2), (2, 3), (3, 4)],), "touching"), (([(1, 2), (1, 2), (1, 2)],), "duplicates"), (([(1, 5), (4, 6), (5, 9)],), "short-in-the-middle")]
def gen(rng):
    out = []
    for _ in range(rng.randint(0, 7)):
        s = rng.randint(0, 9)
        out.append((s, s + rng.randint(1, 5)))
    return (out,)
def big(rng, n):
    out = []
    for _ in range(n):
        s = rng.randint(0, 10**9 - 10**6)
        out.append((s, s + rng.randint(1, 10**6)))
    return (out,)
sizes = [2000, 6000, 18000]
```
