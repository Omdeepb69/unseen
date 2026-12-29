---
id: convoy-speed
title: Every possible convoy
level: 4
concepts: [monotonic-stack, combinatorics]
lookalikes: [sliding-window, prefix-sums, heap-patterns]
tier: interview
minutes: 35
signature: def total_speed(trucks: list[int]) -> int:
tell: A sum over all contiguous groups of each group's minimum. Ask how many groups each item decides.
transfer: true
related: [fence-poster, next-higher-tide]
---
# Statement
Trucks stand in a fixed line. `trucks[i]` is the top speed of truck `i`. A convoy is any group of one or more trucks that are next to each other in the line, and it travels at the speed of its slowest truck.

A planner writes down the speed of **every** possible convoy. Return the sum of all those speeds.

# Constraints
- 0 ≤ len(trucks) ≤ 100,000
- 1 ≤ trucks[i] ≤ 1,000,000

# Hints
1. There are n(n + 1)/2 convoys, but only n different trucks that can be the slowest. Can you turn the sum round?
2. For one truck, count the convoys in which it is the slowest. Its share of the total is its speed times that count.
3. Such a convoy may start anywhere after the nearest slower truck on the left, and end anywhere before the nearest slower one on the right. The two choices are independent.
4. If two equal trucks are in the same convoy, only one of them may claim it. Let the limit on one side be "slower" and on the other side "slower or equal".

# Coach
## With 100,000 trucks there are 5,000,050,000 convoys. What must a fast method avoid?
- (x) Looking at each convoy separately :: Even one step per convoy is too much. Group convoys that share the same slowest truck.
- ( ) Numbers larger than 64 bits :: Python integers grow as needed. Size is no obstacle here.
- ( ) Using more than O(1) memory :: 100,000 extra numbers are cheap.

## Truck i has 3 possible starting points and 4 possible end points before a slower truck appears. How many convoys does it decide?
- ( ) 7 :: You choose a start and an end together, so the choices multiply.
- (x) 12 :: Every start can be paired with every end: 3 × 4.
- ( ) 6 :: That subtracts the truck itself from both sides. A convoy may start or end at truck i.

## Speeds are 2, 2. Both trucks extend to both ends if limits are strictly slower trucks. What goes wrong?
- ( ) Nothing, the sum is 6 :: With strict limits each truck claims 2 convoys. That gives 2 × 2 + 2 × 2 = 8.
- ( ) The convoy of both trucks is missed :: It is found, twice.
- (x) The convoy of both trucks is counted twice :: Both claim it. Make one side stop at an equal truck, so that exactly one truck owns each convoy.

# Brute
time: O(n²)
space: O(1)
Fix the first truck and extend the convoy one truck at a time, keeping the lowest speed. Every convoy is visited once, and there are about n²/2 of them.

```python
def total_speed(trucks):
    total = 0
    for first in range(len(trucks)):
        slowest = trucks[first]
        for last in range(first, len(trucks)):
            slowest = min(slowest, trucks[last])
            total += slowest
    return total
```

# Optimal
time: O(n)
space: O(n)
Sum over trucks instead of convoys. A stack with speeds that never fall holds the trucks that have not met a slower one. When a slower truck pops truck `i`, both limits are known: the newcomer on the right, and the index below on the left. Truck `i` decides `(i - left) * (right - i)` convoys. A speed of 0 at the end pops everybody.

```python
def total_speed(trucks):
    total = 0
    stack = []                        # speeds never fall
    for right, speed in enumerate([*trucks, 0]):
        while stack and trucks[stack[-1]] > speed:
            i = stack.pop()
            left = stack[-1] if stack else -1
            total += trucks[i] * (i - left) * (right - i)
        stack.append(right)
    return total
```

# Idiomatic
time: O(n)
space: O(n)
Let `ending[i]` be the sum over convoys that end at truck `i`. Back to the nearest truck that is no faster, the new truck sets the speed. Before that, nothing changes, so the earlier sum can be reused. A small dynamic program on top of the same stack.

```python
def total_speed(trucks):
    ending = [0] * len(trucks)
    stack = []
    for i, speed in enumerate(trucks):
        while stack and trucks[stack[-1]] > speed:
            stack.pop()
        if stack:
            j = stack[-1]
            ending[i] = ending[j] + speed * (i - j)
        else:
            ending[i] = speed * (i + 1)
        stack.append(i)
    return sum(ending)
```

# Correctness
Give every convoy one owner: its slowest truck, and the **first** such truck if several tie.

Truck i owns a convoy exactly when the convoy contains i, everything before i in it is strictly faster, and nothing after i in it is slower.

The code finds those limits. Truck i is popped by a strictly slower truck, so equal trucks to its right stay inside its range. The truck below it on the stack is slower **or equal**, because equal trucks are not popped, so an equal truck on its left is outside. Every convoy has exactly one owner, so every speed is added once.

The number of convoys owned is the number of starts in `left+1..i` times the number of ends in `i..right-1`.

# Wrong turns
- Sliding a window. There is no condition that a window could satisfy or break; every convoy counts.
- Strict limits on both sides. `[2, 2]` gives 8 instead of 6.
- Adding the two reach counts instead of multiplying. For the 1 in `[3, 1, 2]` there are 2 starts and 2 ends, so 4 convoys, and those happen to match 2 + 2. In `[3, 4, 1, 2]` they do not: 6 convoys, not 5.

# Interview
- How would you sum (fastest − slowest) over all convoys? => Do the same with the comparison flipped to get the sum of maximums, then subtract. Each sum is independent.
- The result must be given modulo 1,000,000,007. => Reduce after each addition. In Python this also keeps the numbers small.
- Name the general trick. => Contribution counting. Swap the order of the sum: instead of asking each group for its value, ask each item how many groups it decides.

# Edge cases
- No trucks: 0
- One truck: its own speed
- All trucks equal: the speed times n(n + 1)/2
- The slowest truck in the middle, which decides every convoy that crosses it

# Bug
tag: overcounting
Both limits are the nearest strictly slower truck. When two trucks tie for slowest, each claims the convoys that contain both, and those are added twice. Ties need exactly one owner.

```python
def total_speed(trucks):
    n = len(trucks)
    left, right = [-1] * n, [n] * n
    stack = []
    for i in range(n):
        while stack and trucks[stack[-1]] > trucks[i]:
            right[stack.pop()] = i
        stack.append(i)
    stack = []
    for i in range(n - 1, -1, -1):
        while stack and trucks[stack[-1]] > trucks[i]:
            left[stack.pop()] = i
        stack.append(i)
    return sum(trucks[i] * (i - left[i]) * (right[i] - i)
               for i in range(n))
```

# Tests
```tests
entry = "total_speed"
examples = [
    (([3, 1, 2],), 9, "3 + 1 + 2 alone, 1 + 1 in pairs, 1 for all three."),
    (([2, 2],), 6, "Two single trucks and one pair, all at speed 2."),
    (([3, 1, 2, 4],), 17, "Singles 10, pairs 1 + 1 + 2, triples 1 + 1, all four 1."),
]
edges = [(([],), "empty"), (([5],), "single"), (([4, 4, 4, 4],), "all-equal"), (([1, 2, 3, 4],), "rising"), (([4, 3, 2, 1],), "falling"), (([2, 1, 2, 1, 2],), "duplicates")]
def gen(rng):
    return ([rng.randint(1, 5) for _ in range(rng.randint(0, 9))],)
def big(rng, n):
    return ([rng.randint(1, 1000000) for _ in range(n)],)
sizes = [2000, 6000, 18000]
```
