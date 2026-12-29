---
id: loudest-errors
title: The loudest error codes
level: 3
concepts: [heap-patterns, frequency]
lookalikes: [sliding-window, monotonic-stack, binary-search]
tier: core
minutes: 25
signature: def loudest(codes: list[int], k: int) -> list[int]:
tell: "Top k" by a count. Only k winners are needed, not a full ranking.
transfer: false
related: [middle-wait, merge-tills]
---
# Statement
A server writes one error code per failed request. The team wants to fix the `k` codes that appear most often.

Return those `k` codes, the most frequent one first. If two codes appear equally often, the smaller code comes first.

# Constraints
- 1 ≤ len(codes) ≤ 200,000
- 0 ≤ codes[i] ≤ 1,000,000,000
- 1 ≤ k ≤ number of different codes

# Hints
1. The question has two parts: how often does each code occur, and which are the best k? What structure answers the first part in one pass?
2. With the counts in hand, do you need all codes in order, or only the best few?
3. Keep k candidates. The one you would give up first should be the easiest to reach.
4. Compare codes by a pair: count first, then the code. For a min-heap that keeps the winners, a larger code must count as weaker, so negate it.

# Coach
## Which part of the work can never be faster than O(n)?
- (x) Counting :: Every request has to be read at least once.
- ( ) Choosing the top k :: This works on the different codes only, and there may be few of them.
- ( ) Neither, both can be done in O(k) :: You cannot know the counts without reading the list.

## There are m different codes and k = 10. Compare sorting all counts with a heap of size k.
- ( ) Both are O(m) :: A comparison sort of m counts takes O(m log m).
- ( ) The heap is slower, because it does m pushes :: Each push works on at most 10 items, about 3 levels.
- (x) Sorting is O(m log m), the heap O(m log k) :: With k fixed at 10 the heap's cost per code is constant.

## Codes 7 and 3 both appear 5 times, and there is one place left. How should they compare in the min-heap of winners?
- ( ) By count only :: The heap would then keep an arbitrary one of them. The statement says the smaller code wins.
- (x) As (5, -7) and (5, -3), so that 7 is weaker :: The smallest entry leaves first. -7 is smaller than -3, so code 7 is dropped.
- ( ) As (5, 7) and (5, 3), so that 3 is weaker :: That drops 3, the code that should stay.

# Brute
time: O(n · m)
space: O(m)
Take each different code and count it by reading the whole list. With m different codes that means m full passes, although one pass could count them all.

```python
def loudest(codes, k):
    different = []
    for c in codes:
        if c not in different:
            different.append(c)
    counted = [(-codes.count(c), c) for c in different]
    counted.sort()
    return [c for _, c in counted[:k]]
```

# Optimal
time: O(n + m log k)
space: O(m)
Count in one pass with a dictionary. Then hold the best k codes in a min-heap whose top is the weakest: the lowest count, and among equal counts the largest code. Popping the heap gives the winners from weakest to strongest, so reverse at the end.

```python
from collections import Counter
from heapq import heappush, heappop

def loudest(codes, k):
    winners = []
    for code, count in Counter(codes).items():
        heappush(winners, (count, -code))
        if len(winners) > k:
            heappop(winners)
    winners.sort(reverse=True)
    return [-code for _, code in winners]
```

# Idiomatic
time: O(n + m log k)
space: O(m)
`heapq.nsmallest` keeps a heap of size k internally. The key puts the highest count first and breaks ties by the smaller code. `Counter.most_common(k)` alone is not enough, because it leaves ties in the order of first appearance.

```python
from collections import Counter
from heapq import nsmallest

def loudest(codes, k):
    count = Counter(codes)
    return nsmallest(k, count, key=lambda c: (-count[c], c))
```

# Correctness
After counting, each code has an exact pair (count, -code), and no two pairs are equal. So the ranking is a strict order, and the answer is unique.

**Invariant.** After each code, the heap holds the best k pairs seen so far, or all of them if there are fewer. A new pair is pushed, and if there are now k + 1, the weakest is popped. That one has k better pairs above it, so it cannot belong to the final k. At the end the heap holds the k best, and sorting puts them in the demanded order.

# Wrong turns
- Counting with `codes.count(c)` inside a loop. With 100,000 different codes that is 100,000 passes.
- Trusting `most_common` on ties. For `[9, 2, 9, 2]` and k = 1 it returns 9, but 2 is the smaller code.
- Keeping the heap at size k with the strongest on top. Then the weakest has to be searched.

# Interview
- Can you avoid the log factor? => Yes. A count is at most n, so put the codes into buckets by count and read the buckets from the top. O(n) time, plus sorting inside the buckets that you use for the tie rule.
- The codes arrive as an endless stream and memory is small. => Then exact counts are impossible in general. Keep approximate counts with a fixed number of counters and accept a known error.
- What if k is almost m? => Sort all of them. log k is then about log m, and sorting has the smaller constant.

# Edge cases
- One code only
- k equals the number of different codes
- All counts are equal, so only the tie rule decides
- Two codes with equal counts at the border of place k

# Bug
tag: tie-break
Ties are decided the wrong way round. With `(count, code)` in a min-heap, the smaller code counts as weaker and is dropped first, but the statement wants to keep it.

```python
from collections import Counter
from heapq import heappush, heappop

def loudest(codes, k):
    winners = []
    for code, count in Counter(codes).items():
        heappush(winners, (count, code))
        if len(winners) > k:
            heappop(winners)
    winners.sort(key=lambda w: (-w[0], w[1]))
    return [code for _, code in winners]
```

# Tests
```tests
entry = "loudest"
examples = [
    (([500, 404, 500, 503, 404, 500], 2), [500, 404], "500 appears 3 times, 404 twice."),
    (([9, 2, 9, 2, 5], 1), [2], "9 and 2 tie, and the smaller code wins."),
]
edges = [(([7], 1), "single"), (([3, 3, 3], 1), "all-equal"), (([4, 1, 3, 2], 2), "all-tied"), (([5, 5, 1, 1, 9], 3), "all-codes"), (([0, 1000000000, 0], 2), "boundary")]
def gen(rng):
    codes = [rng.randint(0, 6) for _ in range(rng.randint(1, 12))]
    return (codes, rng.randint(1, len(set(codes))))
def big(rng, n):
    return ([rng.randint(0, 10**9) for _ in range(n)], 10)
sizes = [3000, 9000, 27000]
```
