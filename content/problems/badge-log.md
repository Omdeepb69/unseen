---
id: badge-log
title: The stuttering badge reader
level: 2
concepts: [two-pointers]
lookalikes: [frequency, stacks, sliding-window]
tier: core
minutes: 15
signature: def clean_log(badges: list[int]) -> None:
tell: Sorted input, delete in place, constant memory. A reader looks at everything and a writer marks what stays.
transfer: false
related: [three-chutes]
---
# Statement
A door logs the badge number of each person who enters. At the end of the day the log is **sorted by badge number**. The reader stutters, so one badge can appear many times.

Change the list `badges` **in place** so that each badge number appears exactly once, still in sorted order. Return nothing. Use O(1) extra memory besides the list itself.

# Constraints
- 0 ≤ len(badges) ≤ 100,000
- 1 ≤ badges[i] ≤ 1,000,000,000
- `badges` is sorted, smallest first

# Hints
1. The list is sorted. Where can the copies of one badge number be?
2. Deleting an item with `pop(i)` shifts every later item. How often is one item shifted if there are many repeats?
3. What if you never delete, but copy each item that should stay to its final place?
4. Keep the index where the next kept item goes. An item stays if it differs from the last one you kept.

# Coach
## The list is sorted. How do you recognise a repeat?
- ( ) Remember all badges in a set :: It works, but costs O(n) memory and ignores that the list is sorted.
- (x) Compare it with the last badge that was kept :: Copies stand next to each other, so one comparison is enough.
- ( ) Search the part of the list already cleaned :: That is a scan per item, O(n²), for something the neighbour can tell you.

## What does `badges.pop(i)` cost in the middle of a long list?
- (x) O(n), all later items move :: Doing it for up to n repeats gives O(n²) moves in total.
- ( ) O(1), the same as `pop()` at the end :: Only the last item can be removed without moving others.
- ( ) O(log n) :: Finding a place in a sorted list may be that cheap. Closing the gap is not.

## Items are copied to the front while the rest is still being read. Why is nothing lost?
- ( ) Because Python copies the list first :: It does not. Reader and writer work on the same list.
- ( ) Because equal items are the same anyway :: Overwriting an item that was not read yet would lose a different badge.
- (x) Because writing never overtakes reading :: Every place that gets overwritten has already been read.

# Brute
time: O(n²)
space: O(1)
Walk through the list and pop each item that equals its left neighbour. Each `pop` in the middle moves everything after it. The code is short and the cost is hidden inside `pop`.

```python
def clean_log(badges):
    i = 1
    while i < len(badges):
        if badges[i] == badges[i - 1]:
            badges.pop(i)
        else:
            i += 1
```

# Optimal
time: O(n)
space: O(1)
A reader visits every item. `write` is the place for the next item that stays. An item stays if it is the first one, or differs from the last item kept at `write - 1`. At the end the leftover tail is cut off in one step.

```python
def clean_log(badges):
    write = 0
    for x in badges:
        if write == 0 or x != badges[write - 1]:
            badges[write] = x
            write += 1
    del badges[write:]
```

# Idiomatic
time: O(n)
space: O(n)
`groupby` yields one key per run of equal neighbours. The slice assignment `badges[:]` changes the caller's list, where `badges = ...` would only rebind a local name. It builds a temporary list, so it breaks the memory rule. Say so if you use it.

```python
from itertools import groupby

def clean_log(badges):
    badges[:] = [badge for badge, _ in groupby(badges)]
```

# Correctness
**Invariant.** After reading k items, `badges[:write]` holds each different badge among those k exactly once, in sorted order.

The next item x is at least as large as all previous ones. So it has occurred before exactly when it equals the largest kept item, which is `badges[write - 1]`. If it is new, appending it keeps the prefix sorted and free of repeats. If not, nothing changes. And `write ≤ k`, so only items already read are overwritten.

After all items are read, the prefix is the answer, and `del` removes the rest.

# Wrong turns
- Writing `badges = sorted(set(badges))`. It creates a new list and leaves the caller's list as it was.
- Removing items inside `for x in badges`. After a removal the loop skips the next item, so `[7, 7, 7, 7]` ends as `[7, 7]`.
- Comparing `badges[read]` with `badges[read - 1]` after writing has begun is safe here, but it breaks as soon as you allow two copies. Comparing with the last **kept** item always works.

# Interview
- What if each badge may stay at most twice? => Keep x if `write < 2` or `x != badges[write - 2]`. The same loop works for any limit k.
- What if the list is not sorted, and order must be kept? => You need to remember what you have seen: a set, at O(n) memory.
- Why not `list(dict.fromkeys(badges))`? => It is correct and short, but it uses O(n) memory and does not use that the list is sorted.

# Edge cases
- An empty list, where there is no "last kept item".
- One item.
- All items equal.
- No repeats: every item is copied onto itself.

# Bug
tag: aliasing
The assignment creates a new list and gives it the local name `badges`. The caller's list never changes. To change it, assign to `badges[:]` or write into its positions.

```python
def clean_log(badges):
    badges = sorted(set(badges))
```

# Tests
```tests
entry = "clean_log"
inplace = 0
examples = [
    (([4, 4, 7, 9, 9, 9],), [4, 7, 9], "one of each stays"),
    (([1, 2, 3],), [1, 2, 3], "nothing to remove"),
    (([],), [], "an empty day"),
]
edges = [(([5],), "single"), (([8, 8, 8, 8],), "all-equal"), (([1, 1, 2],), "repeat-first"), (([1, 2, 2],), "repeat-last")]
def gen(rng):
    n = rng.randint(0, 9)
    return (sorted(rng.randint(1, 6) for _ in range(n)),)
def big(rng, n):
    return (sorted(rng.randint(1, n // 2) for _ in range(n)),)
sizes = [30000, 90000, 270000]
```
