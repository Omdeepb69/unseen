---
id: bar-to-clear
title: The bar to clear
level: 2
concepts: [heaps]
lookalikes: [bst, monotonic-stack, binary-search]
tier: interview
minutes: 25
signature: class QualifyingBar:\n    def __init__(self, places: int):\n        pass\n\n    def add(self, score: int) -> int | None:\n        pass
tell: Values arrive one at a time, and after each one the k-th largest so far is needed.
transfer: false
related: [kth-ticket]
---
# Statement
In a competition the best `places` athletes qualify for the final. The athletes start one after another. After each score, the scoreboard shows the **bar**: the score of the athlete who currently holds the last qualifying place.

Implement the class `QualifyingBar`:

- `QualifyingBar(places)` starts a competition with that many places.
- `add(score)` records a score and returns the current bar. As long as fewer than `places` athletes have started, there is no bar, and it returns `None`.

Equal scores count separately. After 9, 9, 7 with two places, the bar is 9.

# Constraints
- 1 ≤ places ≤ 10,000
- At most 100,000 calls of `add`
- −1,000,000 ≤ score ≤ 1,000,000

# Hints
1. There are 3 places and four athletes are better than you. Can your score ever become the bar again?
2. So how many scores do you have to keep at most?
3. Among the scores you keep, which one is shown on the board, and which one is dropped when a better one arrives?
4. The one you need and the one you drop are the same: the smallest you keep. Which structure gives the smallest quickly?

# Coach
## Which scores can be forgotten without risk?
- (x) All that are not among the best `places` so far :: Later scores can only push them further down. They will never be the bar again.
- ( ) None, since a later score could change the order :: The order of two existing scores never changes. New ones can only add to those ahead.
- ( ) The best scores, as they have qualified for certain :: They still count as holders of a place. If you drop one, a wrong athlete moves up.

## You keep the best `places` scores in a heap. What should be on top?
- ( ) The largest, because we look for large scores :: The board shows the *weakest* of the qualified. With the largest on top you would have to search for it.
- (x) The smallest, because it is the bar :: It is also the one that has to go when a better score arrives.
- ( ) The most recent one :: The time of arrival plays no role.

## What does one call cost if 100,000 scores have arrived and there are 100 places?
- ( ) About 1,700,000 steps, for sorting all scores :: That is what sorting everything anew costs. It is the brute force.
- ( ) About 17 steps, the height of a heap with 100,000 scores :: Close, but the heap holds only 100 scores.
- (x) About 7 steps, the height of a heap with 100 scores :: The heap never grows beyond the number of places.

# Brute
time: O(n log n) per call
space: O(n)
Keep all scores. After each new one, sort them in falling order and read the entry at the last qualifying place. Scores that were beaten long ago are sorted every time.

```python
class QualifyingBar:
    def __init__(self, places):
        self.places = places
        self.scores = []

    def add(self, score):
        self.scores.append(score)
        ranking = sorted(self.scores, reverse=True)
        if len(ranking) < self.places:
            return None
        return ranking[self.places - 1]
```

# Optimal
time: O(log k) per call for k places
space: O(k)
Keep only the best k scores, in a heap with the smallest on top. As long as places are free, push. Afterwards `heappushpop` adds the new score and removes the smallest of all. If the new one is too low, it is removed again immediately. The top is the bar.

```python
import heapq

class QualifyingBar:
    def __init__(self, places):
        self.places = places
        self.best = []                    # min-heap of the qualified

    def add(self, score):
        if len(self.best) < self.places:
            heapq.heappush(self.best, score)
        else:
            heapq.heappushpop(self.best, score)
        if len(self.best) < self.places:
            return None
        return self.best[0]
```

# Idiomatic
time: O(k) moves per call, O(log k) comparisons
space: O(k)
A sorted list of the best k scores, maintained with `insort`. Inserting shifts up to k entries, but this is one fast block move. For a few thousand places it is no slower than the heap, and you can also show the whole ranking in order at any time.

```python
from bisect import insort

class QualifyingBar:
    def __init__(self, places):
        self.places = places
        self.best = []                    # rising

    def add(self, score):
        insort(self.best, score)
        if len(self.best) > self.places:
            del self.best[0]
        if len(self.best) < self.places:
            return None
        return self.best[0]
```

# Correctness
**Invariant.** After each call, the heap contains the best min(n, k) of the n scores so far.

While fewer than k scores exist, all of them are kept. After that, let S be the best k scores before the call. The best k of all scores including the new one lie within S plus the new score, because every other score is already beaten by k others. These are k + 1 scores, and `heappushpop` removes the smallest. The best k remain.

The bar is the k-th best score, and so the smallest of the best k. In a min-heap it is on top.

# Wrong turns
- Using a max-heap of all scores and popping k times per call. That is correct only if you push everything back again, and it costs O(k log n).
- Skipping a score because it is already in the heap. Equal scores are separate athletes: after 9 and 9 with two places, both places are taken.
- Returning the smallest score kept before all places are taken. There is no bar yet.

# Interview
- What if scores can be cancelled after a protest? => Then a score that was dropped can return, so all scores have to be kept. Use two heaps with lazy deletion, or a sorted structure.
- How do you find the k best in a list that is complete already? => `heapq.nlargest(k, scores)` works in O(n log k) with the same idea.
- And the median instead of the k-th best? => Two heaps that meet in the middle: a max-heap for the lower half, a min-heap for the upper half.

# Edge cases
- One place: the bar is the highest score so far.
- Fewer athletes than places: always `None`.
- Equal scores at the bar.
- Negative scores.

# Bug
tag: off-by-one
The heap is allowed to hold one score too many before the smallest is removed. The top is then the best athlete who did *not* qualify.

```python
import heapq

class QualifyingBar:
    def __init__(self, places):
        self.places = places
        self.best = []

    def add(self, score):
        heapq.heappush(self.best, score)
        if len(self.best) > self.places + 1:
            heapq.heappop(self.best)
        if len(self.best) < self.places:
            return None
        return self.best[0]
```

# Tests
```tests
entry = "QualifyingBar"
kind = "class"
examples = [
    ((["QualifyingBar", "add", "add", "add", "add"], [[2], [7], [4], [9], [5]]), [None, None, 4, 7, 7], "after 7, 4, 9 the best two are 9 and 7"),
    ((["QualifyingBar", "add", "add", "add"], [[2], [9], [9], [7]]), [None, None, 9, 9], "equal scores take two places"),
]
edges = [((["QualifyingBar", "add", "add", "add"], [[1], [3], [8], [5]]), "one-place"), ((["QualifyingBar", "add", "add"], [[5], [3], [8]]), "too-few"), ((["QualifyingBar", "add", "add", "add"], [[2], [-4], [-9], [-1]]), "negatives"), ((["QualifyingBar", "add", "add", "add", "add"], [[3], [6], [6], [6], [6]]), "all-equal")]
def gen(rng):
    n = rng.randint(1, 10)
    return ["QualifyingBar"] + ["add"] * n, [[rng.randint(1, 4)]] + [[rng.randint(-5, 9)] for _ in range(n)]
def big(rng, n):
    return ["QualifyingBar"] + ["add"] * n, [[100 ]] + [[rng.randint(-10**6, 10**6)] for _ in range(n)]
sizes = [1000, 3500, 12000]
```
