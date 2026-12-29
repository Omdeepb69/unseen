---
id: repaint-panels
title: One colour, k repaints
level: 3
concepts: [sliding-window, frequency]
lookalikes: [dp-strings, greedy, prefix-sums]
tier: interview
minutes: 25
signature: def longest_uniform(panels: str, k: int) -> int:
tell: Longest contiguous stretch with at most k exceptions, and lengthening a stretch never removes an exception.
transfer: false
related: [calm-stretch, shortest-clip]
---
# Statement
A light wall is a row of panels. `panels[i]` is an uppercase letter for the colour of panel i. You may repaint at most `k` panels, each to any colour.

Return the length of the longest stretch of neighbouring panels that can have a single colour afterwards.

# Constraints
- 0 ≤ len(panels) ≤ 100,000
- 0 ≤ k ≤ len(panels)
- `panels` contains only the letters A to Z

# Hints
1. Look at one fixed stretch. Which colour would you turn it into, and how many repaints does that take?
2. The cost of a stretch is its length minus the count of its most frequent colour. Can the cost fall if the stretch gets longer?
3. So a window can slide: let panels in on the right, and move the left end while the cost is above k.
4. Keep a count per colour. Updating it is one step per panel that enters or leaves.

# Coach
## A stretch is A B A A C. How many repaints make it a single colour?
- ( ) 3, one per different colour :: Colours do not matter one by one. Every panel that is not the target colour costs one.
- (x) 2, everything except the A's :: Keep the three A's and repaint B and C. No other target is cheaper.
- ( ) 5, all of them :: Panels that already have the right colour need no paint.

## You extend a stretch by one panel. What can happen to its cost?
- (x) It stays the same or grows by 1 :: The length grows by 1, and the highest count grows by 0 or 1. A stretch that is too expensive stays too expensive.
- ( ) It can fall if the new panel has the main colour :: Then the length and the highest count both grow by 1, so the cost stays.
- ( ) It always grows by 1 :: Not when the new panel has the most frequent colour.

## What must the window remember?
- ( ) Which panels have been repainted :: The choice of target can change as the window moves. Only counts matter.
- ( ) The set of colours inside :: A set cannot tell you how many panels have the main colour.
- (x) How often each colour occurs :: Entering and leaving change one count each. The highest count is found among at most 26.

# Brute
time: O(n²)
space: O(1), at most 26 counts
Start at every panel and extend to the right, keeping counts. Stop when the stretch needs more than k repaints. Neighbouring starts repeat almost all of the counting.

```python
def longest_uniform(panels, k):
    best = 0
    for left in range(len(panels)):
        count, top = {}, 0
        for right in range(left, len(panels)):
            c = panels[right]
            count[c] = count.get(c, 0) + 1
            top = max(top, count[c])
            if right - left + 1 - top > k:
                break
            best = max(best, right - left + 1)
    return best
```

# Optimal
time: O(26 · n)
space: O(1), at most 26 counts
Slide a window with a count per colour. When the cost, length minus highest count, exceeds k, panels leave on the left until it fits. One removal may not be enough: if the panel that leaves has the main colour, length and highest count both drop, and the cost stays.

```python
from collections import defaultdict

def longest_uniform(panels, k):
    count = defaultdict(int)
    left = best = 0
    for right, colour in enumerate(panels):
        count[colour] += 1
        while right - left + 1 - max(count.values()) > k:
            count[panels[left]] -= 1
            left += 1
        best = max(best, right - left + 1)
    return best
```

# Idiomatic
time: O(n)
space: O(1)
A known refinement: never lower `top`, and let the window slide without shrinking. The window may then be illegal for a while, but its length only grows when a new highest count justifies it. The final width is the answer. It is faster and harder to explain, so offer it as a second step.

```python
from collections import Counter

def longest_uniform(panels, k):
    count = Counter()
    left = top = 0
    for right, colour in enumerate(panels):
        count[colour] += 1
        top = max(top, count[colour])
        if right - left + 1 - top > k:
            count[panels[left]] -= 1
            left += 1
    return len(panels) - left
```

# Correctness
For a fixed stretch, the cheapest plan keeps the most frequent colour, so its cost is the length minus the highest count. A stretch is possible exactly when that cost is at most k.

**Invariant.** After the inner loop, `left` is the smallest start for which `left..right` is possible.

Extending a stretch never lowers its cost. So a start that failed for an earlier right end also fails for every later one, and `left` never has to move back. The longest possible stretch ending at `right` is measured at each step, and the best of them is returned.

# Wrong turns
- Solving it once per colour, always assuming the first panel's colour is the target. In "ABBB" with k = 1 the target is B, and panel 0 is repainted.
- Repainting greedily while walking. A repaint spent early may have to be taken back when the target changes.
- Forgetting that fewer than k repaints are fine. "AAAA" with k = 2 gives 4.

# Interview
- Why is `max(count.values())` not a problem? => There are at most 26 counts, so it is a constant. With a large alphabet, use the version that never lowers `top`.
- What if the row is a ring? => Run the same window over the row written twice, and limit the length to n.
- What if repainting costs a different amount for each panel? => The cost of a stretch is then its total cost minus the cost of the main colour's panels. Keep sums per colour in place of counts.

# Edge cases
- An empty row.
- k = 0: the longest run of equal panels.
- k at least as large as the row: the whole row.
- Two colours with equal counts.

# Bug
tag: stale-state
When the left panel leaves, its count is not reduced. The counts then describe panels that are no longer in the window, the cost looks too low, and stretches are reported that need more than k repaints.

```python
from collections import defaultdict

def longest_uniform(panels, k):
    count = defaultdict(int)
    left = best = 0
    for right, colour in enumerate(panels):
        count[colour] += 1
        while right - left + 1 - max(count.values()) > k:
            left += 1
        best = max(best, right - left + 1)
    return best
```

# Tests
```tests
entry = "longest_uniform"
examples = [
    (("ABAAC", 1), 4, "repaint the B: A A A A"),
    (("RGBRGB", 0), 1, "no repaint, no equal neighbours"),
    (("ABBB", 1), 4, "repaint the first panel"),
]
edges = [(("", 0), "empty"), (("Q", 1), "single"), (("AAAA", 2), "all-equal"), (("ABCD", 4), "whole-row"), (("AABBBBAA", 2), "boundary")]
def gen(rng):
    n = rng.randint(0, 10)
    return ("".join(rng.choice("ABC") for _ in range(n)), rng.randint(0, min(3, n)))
def big(rng, n):
    return ("".join(rng.choice("ABC") for _ in range(n)), n // 2)
sizes = [2000, 6000, 18000]
```
