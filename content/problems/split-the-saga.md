---
id: split-the-saga
title: Splitting the saga
level: 4
concepts: [search-answer, greedy]
lookalikes: [sliding-window, dp-knapsack, sort-patterns]
tier: interview
minutes: 35
signature: def thinnest_maximum(chapters: list[int], volumes: int) -> int:
tell: "Make the largest part as small as possible" with parts in a fixed order: for a given limit, filling greedily tells you whether it works.
transfer: false
related: [quiet-pump]
---
# Statement
A long novel is to be printed in several volumes. `chapters[i]` is the number of pages of chapter i. The chapters stay in order, and no chapter is divided. Each volume holds at least one chapter, and exactly `volumes` volumes are printed.

The binding machine must be set up for the **thickest** volume. Split the novel so that this volume is as thin as possible, and return its number of pages.

# Constraints
- 1 ≤ len(chapters) ≤ 100,000
- 1 ≤ chapters[i] ≤ 100,000
- 1 ≤ volumes ≤ len(chapters)

# Hints
1. How many ways are there to place the cuts? Is that a number you can try out?
2. Ask an easier question: can the novel be split so that no volume has more than L pages?
3. For a fixed L, fill the first volume as far as possible, then the next one. Why is it never better to stop earlier?
4. If the limit L works, L + 1 works too. So you can search for the smallest limit by halving.
5. No limit below the longest chapter can work. The total number of pages always works.

# Coach
## With the limit L fixed, how do you use as few volumes as possible?
- ( ) Distribute the pages evenly :: Even volumes can waste space under the limit, and the chapters may not allow it.
- (x) Fill each volume until the next chapter does not fit :: Ending a volume earlier moves chapters into later ones, which can only become fuller.
- ( ) Put the longest chapters into volumes of their own :: The order is fixed. A long chapter shares its volume with its neighbours if they fit.

## The greedy pass needs 3 volumes for the limit L, but 5 are to be printed. Does L count as possible?
- ( ) No, the number has to match exactly :: Look again: can a volume with several chapters be cut into two without making any volume thicker?
- ( ) Only if L is the total :: The total always works, but smaller limits can too.
- (x) Yes, a volume can always be cut in two :: There are at least 5 chapters, so there is always a volume that can be divided. "At most 5" is enough.

## Which lower limit does the search need?
- (x) The longest chapter :: That chapter has to be in some volume. For smaller limits the greedy pass would put it into a volume it does not fit.
- ( ) 1 :: The greedy pass as usually written does not notice that a single chapter exceeds the limit, and says yes to impossible limits.
- ( ) The average volume, rounded down :: It can be lower than the longest chapter, with the same problem.

# Brute
time: O(n² · v) for n chapters and v volumes
space: O(n)
Dynamic programming. `best[i]` is the smallest possible maximum for the first i chapters with the number of volumes considered so far. For one more volume, try every place where the last volume could begin.

```python
from itertools import accumulate

def thinnest_maximum(chapters, volumes):
    pages = list(accumulate(chapters, initial=0))
    n = len(chapters)
    best = pages[:]                      # one volume
    for v in range(2, volumes + 1):
        new = [float("inf")] * (n + 1)
        for i in range(v, n + 1):
            for j in range(v - 1, i):
                thick = max(best[j], pages[i] - pages[j])
                if thick < new[i]:
                    new[i] = thick
        best = new
    return best[n]
```

# Optimal
time: O(n · log S) for S pages in total
space: O(1)
Search on the answer. For a limit L, count the volumes that a greedy filling needs. If they are at most `volumes`, L is possible, and so is everything above. The first possible limit between the longest chapter and the total is the answer.

```python
def thinnest_maximum(chapters, volumes):
    def fits(limit):
        used, pages = 1, 0
        for c in chapters:
            if pages + c > limit:
                used += 1
                pages = 0
            pages += c
        return used <= volumes

    lo, hi = max(chapters), sum(chapters)
    while lo < hi:
        mid = (lo + hi) // 2
        if fits(mid):
            hi = mid
        else:
            lo = mid + 1
    return lo
```

# Idiomatic
time: O(n + v · log n · log S)
space: O(n)
With running totals, a full volume is found by `bisect_right` instead of chapter by chapter. Worth it when there are few volumes and many chapters.

```python
from bisect import bisect_left, bisect_right
from itertools import accumulate

def thinnest_maximum(chapters, volumes):
    pages = list(accumulate(chapters, initial=0))
    n = len(chapters)

    def fits(limit):
        at = 0
        for _ in range(volumes):
            at = bisect_right(pages, pages[at] + limit) - 1
            if at == n:
                return True
        return False

    limits = range(max(chapters), pages[-1] + 1)
    return limits[bisect_left(limits, True, key=fits)]
```

# Correctness
**Greedy uses the fewest volumes.** Compare greedy with any other split under the same limit. By induction, after j volumes greedy has placed at least as many chapters as the other split: it starts volume j at the same chapter or later, and it takes everything that fits. So greedy never needs more volumes.

**Fewer is fine.** If greedy needs at most `volumes`, cut volumes with several chapters until the number matches. There are enough chapters, and no volume becomes thicker.

**One switch.** A split that respects L also respects L + 1. So the possible limits form an upper range, and the search returns its smallest element. A split with thickest volume T exists exactly when T is possible, so this is the answer.

# Wrong turns
- Aiming for the average: closing each volume as soon as it reaches total / volumes. For [1, 1, 1, 9] with 2 volumes the average is 6, no volume is ever closed before the 9, and the result is 12, not 9.
- Starting the search at 1. For chapters [5, 5] and 2 volumes, the pass accepts limit 1.
- Requiring `used == volumes`. A larger limit then looks impossible because it needs fewer volumes, and the answers no longer switch once.

# Interview
- Why not dynamic programming? => It is correct, at O(n² · v). For 100,000 chapters that is far too slow. It is needed when the cost of a volume is less simple, such as squared empty space.
- What if you must print the split itself? => Run the greedy pass once more with the answer as the limit, and note where volumes end. If there are too few, cut any volume with several chapters.
- What if chapters may be placed in any order? => Then the greedy check is no longer valid. It becomes a packing problem for which no fast exact method is known.

# Edge cases
- One volume: the total.
- As many volumes as chapters: the longest chapter.
- One chapter.
- All chapters equal.

# Bug
tag: wrong-init
The lower limit is 1, not the longest chapter. The greedy pass puts a chapter into a fresh volume without checking that it fits, so limits smaller than a chapter are accepted.

```python
def thinnest_maximum(chapters, volumes):
    def fits(limit):
        used, pages = 1, 0
        for c in chapters:
            if pages + c > limit:
                used += 1
                pages = 0
            pages += c
        return used <= volumes

    lo, hi = 1, sum(chapters)
    while lo < hi:
        mid = (lo + hi) // 2
        if fits(mid):
            hi = mid
        else:
            lo = mid + 1
    return lo
```

# Tests
```tests
entry = "thinnest_maximum"
examples = [
    (([6, 3, 4, 9, 8], 2), 17, "6 + 3 + 4 = 13 and 9 + 8 = 17"),
    (([1, 1, 1, 9], 2), 9, "the long chapter gets its own volume"),
    (([4, 4, 4], 3), 4, "one chapter per volume"),
]
edges = [(([6], 1), "single"), (([1, 2, 3, 4], 1), "one-volume"), (([5, 5, 5, 5], 2), "all-equal"), (([9, 1, 1, 1], 4), "one-each")]
def gen(rng):
    n = rng.randint(1, 8)
    return ([rng.randint(1, 12) for _ in range(n)], rng.randint(1, n))
def big(rng, n):
    return ([rng.randint(1, 100000) for _ in range(n)], n // 10)
sizes = [500, 1500, 4500]
```
