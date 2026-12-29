---
id: three-chutes
title: Three chutes
level: 3
concepts: [two-pointers, sorting]
lookalikes: [heap-patterns, sliding-window, difference-arrays]
tier: interview
minutes: 25
signature: def sort_parcels(parcels: list[int]) -> None:
tell: Only three kinds of values, rearranged in place, in a single pass.
transfer: false
related: [badge-log]
---
# Statement
Parcels lie on a belt. Each is marked 0 (local), 1 (national) or 2 (abroad). A robot arm can swap any two parcels.

Rearrange the list **in place** so that all 0s come first, then all 1s, then all 2s. Return nothing.

Use only O(1) extra memory, and look at each parcel only a constant number of times. Calling `sort` would work, but the point is to do it without.

# Constraints
- 0 ≤ len(parcels) ≤ 100,000
- parcels[i] is 0, 1 or 2

# Hints
1. If there were only 0s and 1s, how would you separate them in one pass with swaps?
2. At any moment the belt can be divided into four zones: finished 0s, finished 1s, not yet seen, finished 2s. Which index marks each border?
3. Look at the first unseen parcel. A 0 goes to the end of the 0 zone, a 1 stays, a 2 goes to the front of the 2 zone.
4. When you swap a 2 to the back, an unseen parcel comes to you. When you swap a 0 to the front, what comes back?

# Coach
## Why is a comparison sort more than you need?
- (x) Only three different values occur :: Sorting must tell n! arrangements apart. Here each parcel's zone is known the moment you see it.
- ( ) Sorting does not work with equal values :: It works fine. It is the cost, O(n log n), that is avoidable.
- ( ) Sorting needs a second list :: `list.sort` is in place from the outside. The reason is the special structure, not memory.

## You swap a 2 at position i with the last unseen parcel. What do you know about the parcel now at i?
- ( ) It is a 0 or a 1 :: It comes from the unseen zone, so it may well be another 2.
- ( ) It must be a 1, so move on :: You have not looked at it yet.
- (x) Nothing at all yet :: That is why `i` does not advance after this swap.

## You swap a 0 at position i with the first 1. Why may i advance now?
- ( ) Because i always advances :: It does not after a swap with the back.
- (x) What arrives was already examined :: It comes from a zone that was already examined, so it needs no second look.
- ( ) Because the order of the 1s matters :: Equal parcels cannot be told apart. The reason is what is known about the item that arrives.

# Brute
time: O(n²)
space: O(1)
Selection by scanning: for each place, look through the rest of the belt for the smallest mark and swap it forward. It is in place and correct, and it rereads the same unsorted parcels for every place.

```python
def sort_parcels(parcels):
    n = len(parcels)
    for i in range(n):
        low = i
        for j in range(i + 1, n):
            if parcels[j] < parcels[low]:
                low = j
        parcels[i], parcels[low] = parcels[low], parcels[i]
```

# Optimal
time: O(n)
space: O(1)
Three borders: before `low` everything is 0, from `low` to `i` everything is 1, from `high` on everything is 2, and `i..high` is unseen. Each step places one parcel and shrinks the unseen zone by one.

```python
def sort_parcels(parcels):
    low = i = 0
    high = len(parcels)          # first index of the 2 zone
    while i < high:
        x = parcels[i]
        if x == 0:
            parcels[low], parcels[i] = parcels[i], parcels[low]
            low += 1
            i += 1
        elif x == 1:
            i += 1
        else:
            high -= 1
            parcels[i], parcels[high] = parcels[high], parcels[i]
```

# Idiomatic
time: O(n)
space: O(1)
Count, then rewrite. Two passes instead of one, but shorter and hard to get wrong. It only works because equal marks cannot be told apart. If each parcel carried an address, you would have to move the parcels themselves.

```python
def sort_parcels(parcels):
    zeros, ones = parcels.count(0), parcels.count(1)
    for i in range(len(parcels)):
        parcels[i] = 0 if i < zeros else 1 if i < zeros + ones else 2
```

# Correctness
**Invariant.** `parcels[:low]` are 0s, `parcels[low:i]` are 1s, `parcels[high:]` are 2s.

It holds at the start, since all three zones are empty. If the next parcel is a 0, it is swapped with position `low`. That position holds a 1, or is i itself, so the 1 zone shifts right by one place and stays intact. A 1 extends its zone. A 2 goes to the new front of the 2 zone, and the unknown parcel that comes back is still in the unseen part.

Each step reduces `high - i` by one. When it reaches 0 the three zones cover the whole belt.

# Wrong turns
- Advancing `i` after swapping a 2 to the back. With `[1, 2, 0]` the 0 arrives at position 1, is skipped, and the result is [1, 0, 2].
- Looping while `i < len(parcels)`. The scan then enters the finished 2s and swaps them back out.
- Building three lists and joining them into a new list. The caller's list does not change, unless you assign to `parcels[:]`, and it uses O(n) memory.

# Interview
- What if there were k kinds of parcels? => Count them in O(n + k), or split around a middle kind and repeat on both sides in O(n log k).
- Is the result stable? => No. Swapping moves equal parcels past each other. A stable version needs extra memory or more moves.
- Where does this appear inside a real sort? => It is the three-way partition of quicksort. It keeps inputs with many equal keys from becoming quadratic.

# Edge cases
- An empty belt.
- Only one kind of parcel.
- Already sorted, and fully reversed.
- No 1s at all: the 1 zone stays empty.

# Bug
tag: skipped-item
After a swap with the back, the parcel that arrives has not been examined, but the code moves on anyway. A 0 or another 2 that arrives this way stays in the wrong zone.

```python
def sort_parcels(parcels):
    low = i = 0
    high = len(parcels)
    while i < high:
        x = parcels[i]
        if x == 0:
            parcels[low], parcels[i] = parcels[i], parcels[low]
            low += 1
        elif x == 2:
            high -= 1
            parcels[i], parcels[high] = parcels[high], parcels[i]
        i += 1
```

# Tests
```tests
entry = "sort_parcels"
inplace = 0
examples = [
    (([2, 0, 1, 2, 0],), [0, 0, 1, 2, 2], "two local, one national, two abroad"),
    (([1, 2, 0],), [0, 1, 2], "every parcel has to move"),
    (([],), [], "an empty belt"),
]
edges = [(([1],), "single"), (([2, 2, 2],), "all-equal"), (([0, 0, 1, 2],), "sorted"), (([2, 1, 0],), "reversed"), (([2, 0, 2, 0],), "no-ones")]
def gen(rng):
    n = rng.randint(0, 9)
    return ([rng.randint(0, 2) for _ in range(n)],)
def big(rng, n):
    return ([rng.randint(0, 2) for _ in range(n)],)
sizes = [2000, 6000, 18000]
```
