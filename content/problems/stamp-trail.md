---
id: stamp-trail
title: The stamp trail
level: 4
concepts: [euler-paths, dfs]
lookalikes: [backtracking, topological, bfs]
tier: interview
minutes: 40
signature: def stamp_trail(legs: list[list[str]], start: str) -> list[str]:
tell: Every item must be used exactly once and neighbours must match: items are edges, and an Euler path is wanted.
transfer: false
related: [no-shared-village, one-letter-at-a-time]
---
# Statement
A hiker collects stamps. Her booklet contains one-way legs `[from, to]` between huts, and each leg may appear several times. For the prize she must walk **every** leg in the booklet exactly once, in one continuous trail that begins at the hut `start`.

Return the huts in the order of the trail, including the first and the last. If there are several trails, return the one that comes first alphabetically, compared hut by hut. The booklet is made so that at least one trail exists.

# Constraints
- 1 ≤ len(legs) ≤ 10,000
- Hut names consist of 1 to 10 uppercase letters

# Hints
1. What is used exactly once: a hut or a leg? What should be the vertices of your graph and what the edges?
2. At each hut, the alphabetically smallest next hut is tempting. When does this choice lead to a dead end?
3. If you get stuck while legs are left, you are at the end of the trail. The missing legs form round trips from huts you have already passed.
4. Walk on, always with the smallest unused leg. Whenever a hut has no unused leg left, write it down and go back one step. What does the written list look like in reverse?

# Coach
## Why is it better to treat legs as edges and not as vertices?
- ( ) There are always fewer huts than legs :: Not always, and the number is not the point.
- (x) "Every edge once" can be solved in linear time :: As vertices, you would have to visit every vertex once. No fast method is known for that.
- ( ) Because legs have a direction :: Direction can be expressed in both models.

## You take the smallest next hut and get stuck, although legs are left. What does it mean?
- ( ) There is no trail :: The booklet guarantees one. Your walk took the final branch too early.
- ( ) You have to start again with the second smallest hut :: That is backtracking. It works, but it may try enormously many orders.
- (x) This hut is the end of the trail :: Only at the end is there one more arrival than departures. The missing round trips have to be inserted before it.

## When is a hut written into the result?
- ( ) When it is reached for the first time :: Then a dead end would stand in the middle of the result.
- (x) When it has no unused leg left :: Nothing can follow it except what is already written. So the result is built from back to front.
- ( ) When all huts have been seen :: Seeing all huts does not mean that all legs are used.

# Brute
time: exponential in the number of legs
space: O(m) for m legs
Backtracking: at each hut, try the unused legs in alphabetical order. The first complete trail is the smallest. If a wrong branch contains many round trips, all their orders are tried before the branch is given up.

```python
def stamp_trail(legs, start):
    legs = sorted(legs)
    used = [False] * len(legs)
    trail = [start]

    def walk():
        if len(trail) == len(legs) + 1:
            return True
        for i, (a, b) in enumerate(legs):
            if not used[i] and a == trail[-1]:
                used[i] = True
                trail.append(b)
                if walk():
                    return True
                used[i] = False
                trail.pop()
        return False

    walk()
    return trail
```

# Optimal
time: O(m log m)
space: O(m)
Hierholzer's algorithm. The next huts are sorted in descending order, so `pop()` returns the smallest. The stack is the current walk. A hut without unused legs moves from the stack to the result. Finally the result is reversed.

```python
from collections import defaultdict

def stamp_trail(legs, start):
    following = defaultdict(list)
    for a, b in sorted(legs, reverse=True):
        following[a].append(b)       # smallest at the end
    stack, trail = [start], []
    while stack:
        here = stack[-1]
        if following[here]:
            stack.append(following[here].pop())
        else:
            trail.append(stack.pop())
    return trail[::-1]
```

# Idiomatic
time: O(m log m)
space: O(m)
The same algorithm with a heap per hut. It is an advantage if legs can be added while the hiker is on her way, because no sorted order has to be repaired.

```python
from collections import defaultdict
from heapq import heappop, heappush

def stamp_trail(legs, start):
    following = defaultdict(list)
    for a, b in legs:
        heappush(following[a], b)
    stack, trail = [start], []
    while stack:
        while following[stack[-1]]:
            stack.append(heappop(following[stack[-1]]))
        trail.append(stack.pop())
    trail.reverse()
    return trail
```

# Correctness
**All legs are used.** A leg is removed when it is walked. A hut leaves the stack only when it has no legs left. Every hut with legs lies on the trail, so it is reached, and at the end no leg is left.

**The result is a connected trail.** When a hut is written down directly after hut x, either the leg from this hut to x was the one that brought x onto the stack, or a round trip was inserted. In both cases the leg exists and is written once.

**It is the smallest one.** At each hut the smallest unused leg is walked first. It is moved behind other legs only if the walk from it gets stuck without returning, which means it leads to the end of the trail. Any trail has to take this branch last, so no smaller one is lost.

# Wrong turns
- Always taking the smallest hut and appending it to the result at once. With the legs A → B, A → C, C → A from A, the walk ends in B with two legs left.
- Recursing for each leg. 10,000 legs exceed the recursion limit.
- Storing the next huts in a set. A leg that appears twice would be lost.

# Interview
- What if you do not know whether a trail exists? => Check the degrees: departures equal arrivals everywhere, except for one more departure at the start and one more arrival at the end. And check at the end whether the result has m + 1 entries.
- What if legs can be walked in both directions? => Give each leg a number and store it at both ends. Skip numbers that are already used.
- What is `pop(0)` on the list of next huts worth? => It shifts all others, O(degree) per leg. Sorting in descending order and taking from the end avoids that.

# Edge cases
- A single leg.
- A round trip that ends at the start.
- The same leg several times.
- A leg from a hut to itself.
- The smallest next hut is a dead end.

# Bug
tag: greedy
The smallest next hut is always written into the result at once. If this hut is a dead end, the trail stops there and legs remain unused.

```python
from collections import defaultdict

def stamp_trail(legs, start):
    following = defaultdict(list)
    for a, b in sorted(legs, reverse=True):
        following[a].append(b)
    trail = [start]
    while following[trail[-1]]:
        trail.append(following[trail[-1]].pop())
    return trail
```

# Tests
```tests
entry = "stamp_trail"
examples = [
    (([["A", "B"], ["A", "C"], ["C", "A"]], "A"), ["A", "C", "A", "B"], "B is smaller than C, but from B there is no way on"),
    (([["K", "M"], ["M", "K"], ["K", "L"], ["L", "K"]], "K"), ["K", "L", "K", "M", "K"], "both round trips are possible first, L comes before M"),
]
edges = [(([["X", "Y"]], "X"), "single"), (([["A", "B"], ["B", "A"], ["A", "B"]], "A"), "duplicates"), (([["A", "A"], ["A", "B"]], "A"), "self-loop"), (([["Z", "Y"], ["Y", "X"], ["X", "W"]], "Z"), "chain"), (([["S", "A"], ["A", "D"], ["D", "A"], ["S", "T"], ["T", "S"]], "S"), "dead-end-with-a-loop")]
def gen(rng):
    huts = ["A", "B", "C", "D"][:rng.randint(1, 4)]
    trail = [rng.choice(huts) for _ in range(rng.randint(2, 8))]
    legs = [list(p) for p in zip(trail, trail[1:])]
    rng.shuffle(legs)
    return (legs, trail[0])
def big(rng, n):
    names = [chr(66 + i % 24) + chr(65 + i // 24 % 26) + chr(65 + i // 624) for i in range(n)]
    legs = [["S", "A"], ["S", "T"], ["T", "S"]]
    for name in names:
        legs += [["A", name], [name, "A"]]
    rng.shuffle(legs)
    return (legs, "S")
sizes = [12, 1000, 4000]
```
