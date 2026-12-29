---
id: pulse-loop
title: The pulse generator
level: 3
concepts: [fast-slow]
lookalikes: [memoization, number-theory, binary-search]
tier: interview
minutes: 25
signature: def loop_length(x: int, c: int, m: int) -> int:
tell: One state fully decides the next and there are finitely many states, so the path must end in a loop.
transfer: false
related: [ring-road, misprinted-locker]
---
# Statement
A pulse generator shows a number. At every tick it replaces the number x by

`(x * x + c) % m`

Sooner or later a number comes back, and from then on the display repeats for ever. The numbers before the repeating part never return.

Given the starting number `x` and the constants `c` and `m`, return the **length of the repeating part**. The generator has almost no memory: use O(1) extra space.

# Constraints
- 1 ≤ m ≤ 1,000,000,000
- 0 ≤ x < m
- 0 ≤ c < m
- The display repeats within 200,000 ticks

# Hints
1. How many different numbers can the display show? What follows if it runs for longer than that?
2. Think of every number as a node with one arrow to the next number. What shape does the path from x have?
3. Two readers follow the same path at different speeds. What happens once both are in the loop?
4. When they stand on the same number, you are inside the loop. How do you measure a loop you are standing in?

# Coach
## Why must the display repeat at all?
- ( ) Because the squares grow until they overflow :: Python integers do not overflow, and `% m` keeps the value small anyway.
- (x) Only m numbers exist, and each fixes the next :: After m + 1 ticks some number has occurred twice. From there everything happens again in the same way.
- ( ) Because c is constant :: Needed, but not enough. x + c without `% m` would never repeat.

## You store every number seen in a list and test with `in`. What is the bottleneck?
- ( ) Computing the squares :: One multiplication per tick is cheap.
- (x) Each test scans the list :: The path can have 100,000 numbers, so the scans add up to billions of comparisons. A set repairs the time but not the memory.
- ( ) The modulo operation in each tick :: It is also one step per tick.

## The two readers have met. How do you get the length of the loop?
- (x) Let one wait, walk the other until it returns :: Both are inside the loop, so one full lap brings the walker back. Count its steps.
- ( ) It is the number of rounds until the two met :: That number is a multiple of the length. It can be two or more laps when the way into the loop is long.
- ( ) It is the number they met on :: That is a state, not a distance.

# Brute
time: O(s²) for s ticks until the first repeat
space: O(s)
Write down every number. When the next one is already on the list, the loop runs from its position to the end of the list.

```python
def loop_length(x, c, m):
    path = []
    while x not in path:
        path.append(x)
        x = (x * x + c) % m
    return len(path) - path.index(x)
```

# Optimal
time: O(s)
space: O(1)
Two readers start on x. The slow one makes one tick, the fast one two. Once both are in the loop, the gap between them changes by one per round, so they must land on the same number. From there, walk one full lap and count.

```python
def loop_length(x, c, m):
    def tick(v):
        return (v * v + c) % m

    slow, fast = tick(x), tick(tick(x))
    while slow != fast:
        slow = tick(slow)
        fast = tick(tick(fast))

    length, v = 1, tick(slow)
    while v != slow:
        v = tick(v)
        length += 1
    return length
```

# Idiomatic
time: O(s)
space: O(s)
If memory is allowed, a dictionary from number to tick index is shorter and calls the rule only once per tick.

```python
from itertools import count

def loop_length(x, c, m):
    first = {}
    for tick in count():
        if x in first:
            return tick - first[x]
        first[x] = tick
        x = (x * x + c) % m
```

# Correctness
**The path ends in a loop.** There are at most m numbers. By then one has occurred twice, and since a number decides its successor, the part between the two occurrences repeats for ever.

**The readers meet.** After enough rounds both are in the loop. Let g be the number of steps from fast forward to slow, counted around the loop. Each round, fast gains one step, so g falls by one until it is 0. It cannot skip 0.

**The count is right.** The meeting number lies on the loop. Following the rule from it visits each number of the loop once before returning, so the count is the loop's length.

# Wrong turns
- Returning the number of ticks before the first repeat. For x = 2, c = 0, m = 12 the display shows 2, 4, 4, ... The repeating part has length 1, though 2 came first.
- Comparing before the first move. Both readers start on x, so the loop would end at once.
- Returning the number of rounds until the meeting. It is a multiple of the length, not always the length.

# Interview
- How would you find the number where the loop starts? => After the meeting, put one reader back on x and move both one tick at a time. They meet at the first number of the loop.
- Why speed 2 and not 3? => With 2, the gap shrinks by 1 and always hits 0. With 3 it shrinks by 2 and can step over 0, so the proof needs more care.
- Where is this used in practice? => To test random number generators for short periods, and in Pollard's rho method, which finds factors of large numbers with exactly this rule.

# Edge cases
- m = 1: the display always shows 0, so the length is 1.
- x maps to itself at once.
- The path enters the loop only after many ticks.
- The whole path is the loop, with nothing before it.

# Bug
tag: wrong-init
The number of rounds until the readers meet is a multiple of the loop length, but not always the length itself. When the way into the loop is longer than one lap, this returns two or more laps.

```python
def loop_length(x, c, m):
    def tick(v):
        return (v * v + c) % m

    slow, fast = tick(x), tick(tick(x))
    rounds = 1
    while slow != fast:
        slow = tick(slow)
        fast = tick(tick(fast))
        rounds += 1
    return rounds
```

# Tests
```tests
entry = "loop_length"
examples = [
    ((2, 1, 10), 6, "2, 5, 6, 7, 0, 1, then 2 again"),
    ((2, 0, 12), 1, "2, 4, 4, 4: only the 4 repeats"),
    ((3, 0, 7), 2, "3, 2, 4, 2, 4: the part 2, 4 repeats"),
]
edges = [((0, 0, 1), "single"), ((0, 0, 5), "fixed-point"), ((3, 3, 16), "long-tail"), ((1, 1, 2), "two-states")]
def gen(rng):
    m = rng.randint(1, 60)
    return (rng.randrange(m), rng.randrange(m), m)
def big(rng, n):
    return (2, 1, n)
sizes = [10007, 1000003, 1000000007]
```
