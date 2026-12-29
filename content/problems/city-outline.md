---
id: city-outline
title: The outline of the city
level: 5
concepts: [sweep-line, heap-patterns]
lookalikes: [monotonic-stack, dp-interval, two-pointers]
tier: interview
minutes: 45
signature: def outline(blocks: list[tuple[int, int, int]]) -> list[tuple[int, int]]:
tell: The highest active object is needed at every position, and it can change only where an object starts or ends.
transfer: false
related: [radar-patches, fence-poster]
---
# Statement
From far away a city looks like one dark shape. Every building is a rectangle standing on flat ground, given as `(left, right, height)` with `left < right`. It covers the ground from `left` up to `right`.

Describe the upper edge of the shape as a list of points `(x, height)`, ordered by x: one point for every x at which the visible height **changes**, together with the new height. Where no building stands, the height is 0. The last point therefore always has height 0, if there are any buildings.

# Constraints
- 0 ≤ len(blocks) ≤ 20,000
- 0 ≤ left < right ≤ 1,000,000,000
- 1 ≤ height ≤ 1,000,000,000

# Hints
1. At how many places can the outline change at all?
2. At such a place, the visible height is the highest building that covers the ground to the right of it. What do you need to know while moving from left to right?
3. Buildings begin and end. You always want the highest one that is active. Which structure shows a maximum quickly?
4. Removing a building from the middle of a heap is slow. Does an ended building do any harm while it is not at the top?
5. Before you read the height at x, push all buildings that begin at x and drop buildings from the top that have ended at or before x.

# Coach
## At which x values can the outline change?
- (x) Only at left and right ends of buildings :: Between two neighbouring ends the same buildings are active, so their highest one stays the same.
- ( ) At every whole number between 0 and 1,000,000,000 :: Almost all of them lie between two ends, where nothing happens.
- ( ) Only at left ends :: When the highest building ends, the outline drops. That happens at a right end.

## The highest building ends at x. What is the new height?
- ( ) 0 :: Only if no other building is active there.
- ( ) The height of the building that began before it :: Age has nothing to do with it. A lower but wider building may have begun much earlier or later.
- (x) The highest of the buildings still active :: That is why one number is not enough. You need the order of all active heights.

## A building in the middle of the heap has ended. What should happen?
- ( ) Search for it and remove it at once :: The search takes O(n), and the whole run becomes O(n²).
- (x) Nothing, until it reaches the top :: It can only do harm as a maximum. Then its right end shows that it is over, and it is dropped.
- ( ) Rebuild the heap from the active buildings :: That costs O(n) for every event.

# Brute
time: O(n²)
space: O(n)
Take every left and right end, in order. For each one, look through all buildings for the highest that covers the ground directly to the right. Record a point if the height has changed.

```python
def outline(blocks):
    xs = sorted({x for l, r, _ in blocks for x in (l, r)})
    points, height = [], 0
    for x in xs:
        top = 0
        for l, r, h in blocks:
            if l <= x < r and h > top:
                top = h
        if top != height:
            points.append((x, top))
            height = top
    return points
```

# Optimal
time: O(n log n)
space: O(n)
Sweep over the ends from left to right. A max-heap holds the buildings that have begun, with their right ends. At each x, first push the buildings that begin there, then drop ended ones from the top. The top is the visible height. Each building is pushed once and popped at most once.

```python
from heapq import heappush, heappop

def outline(blocks):
    blocks = sorted(blocks)
    xs = sorted({x for l, r, _ in blocks for x in (l, r)})
    points, height = [], 0
    begun = []                        # (-height, right)
    i = 0
    for x in xs:
        while i < len(blocks) and blocks[i][0] == x:
            _, right, h = blocks[i]
            heappush(begun, (-h, right))
            i += 1
        while begun and begun[0][1] <= x:
            heappop(begun)            # over, and in the way
        top = -begun[0][0] if begun else 0
        if top != height:
            points.append((x, top))
            height = top
    return points
```

# Idiomatic
time: O(n log n)
space: O(n)
Divide and conquer, like a merge sort. Split the buildings, compute both outlines, and merge them. While merging, remember the current height of each side: the visible height is the larger of the two. No heap and no removal.

```python
def outline(blocks):
    if not blocks:
        return []
    if len(blocks) == 1:
        left, right, h = blocks[0]
        return [(left, h), (right, 0)]
    mid = len(blocks) // 2
    a, b = outline(blocks[:mid]), outline(blocks[mid:])
    points, height = [], 0
    ha = hb = i = j = 0
    while i < len(a) or j < len(b):
        if j == len(b) or i < len(a) and a[i][0] <= b[j][0]:
            x = a[i][0]
        else:
            x = b[j][0]
        if i < len(a) and a[i][0] == x:
            ha = a[i][1]
            i += 1
        if j < len(b) and b[j][0] == x:
            hb = b[j][1]
            j += 1
        if max(ha, hb) != height:
            height = max(ha, hb)
            points.append((x, height))
    return points
```

# Correctness
**Only the ends matter.** Between two neighbouring values of `xs` no building begins or ends, so the visible height is constant there.

**The top is right.** At x, after both inner loops, the heap contains every building with left ≤ x, except some that have been dropped, and each dropped one had ended at or before some position up to x. So every building that covers the ground to the right of x is in the heap. The top has a right end greater than x, so it is one of them, and nothing in the heap is higher. Hence it is the highest active building. If the heap is empty, no building is active and the height is 0.

**No repeated points.** A point is stored only if the height differs from the last one, so neighbouring buildings of equal height melt into one line.

# Wrong turns
- One point per building end. For the buildings (1, 5, 3) and (2, 4, 1) the small one is invisible and gives no points at all.
- Handling each event on its own at equal x. If one building ends where another of the same height begins, the height falls to 0 and rises again, and two false points appear.
- A height array over all x values. With positions up to 1,000,000,000 it does not fit into memory.

# Interview
- Where do most solutions break? => At ties: several buildings beginning at the same x, or one ending where another begins. Treat all events of one x together, then read the height once.
- What if buildings are added one after another and you must always know the outline? => Use a tree over compressed positions that stores maxima for ranges, or merge the new building into the existing outline in O(n).
- Can the height be found without a heap? => With compression and buildings sorted by falling height: each building paints only the stretches that are still unpainted. A union-find structure skips painted ones.

# Edge cases
- No buildings: an empty list
- Buildings of equal height that touch or overlap
- A building completely hidden behind another
- Several buildings with the same left end, or the same right end
- A gap between buildings, where the height is 0

# Bug
tag: wrong-boundary
Ended buildings are dropped only if their right end is **below** x. A building does not cover the ground from its right end on, so at x equal to the right end it must go. The outline falls one event too late.

```python
from heapq import heappush, heappop

def outline(blocks):
    blocks = sorted(blocks)
    xs = sorted({x for l, r, _ in blocks for x in (l, r)})
    points, height = [], 0
    begun = []
    i = 0
    for x in xs:
        while i < len(blocks) and blocks[i][0] == x:
            _, right, h = blocks[i]
            heappush(begun, (-h, right))
            i += 1
        while begun and begun[0][1] < x:
            heappop(begun)
        top = -begun[0][0] if begun else 0
        if top != height:
            points.append((x, top))
            height = top
    return points
```

# Tests
```tests
entry = "outline"
examples = [
    (([(1, 5, 3), (2, 4, 7), (6, 8, 2)],), [(1, 3), (2, 7), (4, 3), (5, 0), (6, 2), (8, 0)], "The tall building stands in front of the wide one."),
    (([(0, 3, 4), (3, 6, 4)],), [(0, 4), (6, 0)], "Equal heights that touch form one line."),
]
edges = [(([],), "empty"), (([(2, 9, 5)],), "single"), (([(1, 9, 5), (3, 4, 2)],), "hidden"), (([(1, 4, 2), (1, 6, 5), (1, 2, 9)],), "same-start"), (([(1, 7, 2), (3, 7, 5), (5, 7, 9)],), "same-end"), (([(1, 5, 6), (5, 8, 3)],), "touching")]
def gen(rng):
    out = []
    for _ in range(rng.randint(0, 6)):
        l = rng.randint(0, 8)
        out.append((l, l + rng.randint(1, 5), rng.randint(1, 5)))
    return (out,)
def big(rng, n):
    out = []
    for _ in range(n):
        l = rng.randint(0, 9 * 10**8)
        out.append((l, l + rng.randint(1, 10**8), rng.randint(1, 10**9)))
    return (out,)
sizes = [1000, 3000, 9000]
```
