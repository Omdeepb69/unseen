---
id: last-ember
title: The last ember
level: 2
concepts: [heaps]
lookalikes: [stacks, two-pointers, sort-keys]
tier: interview
minutes: 20
signature: def last_ember(coals: list[int]) -> int:
tell: You need the two largest values again and again, while new values keep being added.
related: [bar-to-clear]
---
# Statement
Pieces of coal glow with different strength. In each round the **two brightest** are pressed together. If they are equally bright, both go out. Otherwise the darker one goes out, and the brighter one glows on with the **difference** of the two strengths.

This continues until at most one piece is left. Return its strength, or 0 if none is left.

# Constraints
- 0 ≤ len(coals) ≤ 100,000
- 1 ≤ coals[i] ≤ 1,000,000,000

# Hints
1. Play it by hand with 7, 4, 2 and 8. What do you look for in every round?
2. Sorting once gives you the first pair. What happens to the order after you have put the difference back?
3. Which structure gives you the largest item again and again, although items are added in between?
4. `heapq` always gives the smallest. How do you make it give the largest?

# Coach
## Why is it not enough to sort once at the start?
- ( ) Sorting is too slow for 100,000 pieces :: Sorting once is fast. The trouble comes after it.
- (x) The difference has to go back in at the right place :: It may belong anywhere in the order. Putting it into a sorted list moves up to n items per round.
- ( ) Because equal pieces lose their order :: Equal strengths are interchangeable here.

## How many rounds are there at most?
- (x) n − 1 :: Every round removes at least one piece.
- ( ) log n :: The number of pieces does not halve. It falls by one or two.
- ( ) n² :: The number of pieces falls every round, so there cannot be more rounds than pieces.

## `heapq` is a min-heap. How do you get the largest?
- ( ) Take the last item of the heap's list :: The last item is some leaf. Only position 0 is guaranteed.
- (x) Store the negative strengths :: The smallest negative number belongs to the largest strength. Change the sign again when you take it out.
- ( ) Reverse the list after `heapify` :: Then it is no longer a heap at all.

# Brute
time: O(n² log n)
space: O(n)
Sort again in every round and take the two largest from the end. Each round undoes only a little of the order, but the sort looks at everything again.

```python
def last_ember(coals):
    coals = list(coals)
    while len(coals) > 1:
        coals.sort(key=lambda c: c)
        a = coals.pop()
        b = coals.pop()
        if a != b:
            coals.insert(0, a - b)
    return coals[0] if coals else 0
```

# Optimal
time: O(n log n)
space: O(n)
A heap keeps exactly as much order as needed: the brightest piece is on top. Each round takes two pieces out and puts at most one back, three operations of log n each. Negative values turn Python's min-heap into a max-heap.

```python
from heapq import heapify, heappop, heappush

def last_ember(coals):
    heap = [-c for c in coals]
    heapify(heap)                       # O(n)
    while len(heap) > 1:
        a = -heappop(heap)
        b = -heappop(heap)
        if a != b:
            heappush(heap, -(a - b))
    return -heap[0] if heap else 0
```

# Correctness
The rounds are prescribed, so all that has to be shown is that they are carried out as described. The top of the heap is always the largest strength. After it has been removed, the new top is the largest of the rest. So `a` and `b` are the two brightest. The difference is put back exactly when they are not equal. Every round removes at least one piece, so the loop ends.

# Wrong turns
- Sorting only once and working from the end. For 8, 7, 4, 2 the difference 1 goes to the front, not to the end.
- Forgetting the minus sign when putting the difference back. The heap then mixes both signs.
- Answering with `heap[0]` when nothing is left. That is an IndexError for 5, 5.

# Interview
- What if the pieces to be pressed could be chosen freely, and the last one should be as dark as possible? => Then it is a different problem: split the numbers into two groups with sums as close as possible. That is dynamic programming, and the heap does not help.
- Would a sorted list with `bisect.insort` do? => Finding the place takes log n, but inserting moves up to n items. For moderate n that is fast in practice, but it is still O(n²).

# Edge cases
- No pieces: 0.
- A single piece: it stays.
- Two equal pieces: 0.
- All pieces equal: the answer depends on whether their number is even.

# Bug
tag: stale-state
The list is sorted once and never again. The difference is appended at the end and treated as the brightest, although it may be one of the darkest.

```python
def last_ember(coals):
    coals = sorted(coals)
    while len(coals) > 1:
        a = coals.pop()
        b = coals.pop()
        if a != b:
            coals.append(abs(a - b))
    return coals[0] if coals else 0
```

# Tests
```tests
entry = "last_ember"
examples = [
    (([7, 4, 2, 8],), 1, "8 and 7 leave 1, then 4 and 2 leave 2, then 2 and 1 leave 1"),
    (([5, 5],), 0, "both go out"),
]
edges = [(([],), "empty"), (([9],), "single"), (([3, 3, 3],), "all-equal"), (([1, 2, 3, 4, 5, 6],), "rising"), (([1000000000, 1],), "large")]
def gen(rng):
    return ([rng.randint(1, 20) for _ in range(rng.randint(0, 9))],)
def big(rng, n):
    return ([rng.randint(1, 10**9) for _ in range(n)],)
sizes = [2000, 5000, 10000]
```
