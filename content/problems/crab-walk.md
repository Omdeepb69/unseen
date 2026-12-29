---
id: crab-walk
title: The crab walk
level: 3
concepts: [dp-knapsack, dp-state]
lookalikes: [backtracking, two-pointers, combinatorics]
tier: interview
minutes: 30
signature: def crab_walk(moves: list[int], goal: int) -> int:
tell: Every number must be used once, with plus or minus. The plus group alone fixes the result.
transfer: true
related: [even-loads, ways-to-pay]
---
# Statement
A crab sits at position 0 on a long beach. Its walk is a list of distances: in step `i` it runs exactly `moves[i]` metres, either to the left or to the right. It performs all steps in the given order.

Return the number of different walks that end exactly at position `goal`. Two walks are different if at least one step goes in another direction. That is also true for a step of 0 metres: running 0 to the left and 0 to the right count as two walks.

# Constraints
- 1 ≤ len(moves) ≤ 200
- 0 ≤ moves[i] ≤ 100
- −20,000 ≤ goal ≤ 20,000
- The result can be very large

# Hints
1. After some steps, does it matter *which* directions the crab took, or only where it is?
2. The crab can only be on positions between −total and +total. Count the walks for each position. That already works.
3. For something simpler: let R be the sum of all steps to the right and L the sum to the left. You know R + L and R − L. What is R?
4. R = (total + goal) / 2. So count the selections of moves with the sum R, each move at most once.

# Coach
## Two walks have done the first 10 steps and sit at position 4. What about their futures?
- (x) They are the same, so the walks can be counted together :: The remaining distances are fixed by the list. Only the position decides which endings reach the goal.
- ( ) They differ, because the remaining distances depend on the earlier directions :: The list is the same for every walk. Directions do not change distances.
- ( ) They differ if one of them was further left before :: No rule mentions earlier positions.

## Total distance 11, goal 4. How many walks are there?
- ( ) It depends on the moves :: The parity already decides, whatever the moves are.
- ( ) One :: Turning one move from left to right changes the end by twice its length.
- (x) None :: R = (11 + 4) / 2 would have to be 7.5. Total and goal must both be even or both be odd.

## Which known question remains after the change to R?
- ( ) Can some of the moves add up to R? :: The task asks for the number of walks, not for yes or no.
- (x) How many selections of the moves add up to R? :: Every selection is the group of steps to the right. All others go left.
- ( ) In how many ways can R be paid with these distances? :: That would allow a move to be used several times.

# Brute
time: O(2ⁿ)
space: O(n)
Try both directions for each step and count the walks that end at the goal. Different walks that meet at the same position are continued separately.

```python
def crab_walk(moves, goal):
    def walks(i, position):
        if i == len(moves):
            return int(position == goal)
        return (walks(i + 1, position - moves[i])
                + walks(i + 1, position + moves[i]))
    return walks(0, 0)
```

# Optimal
time: O(n · total)
space: O(total)
The steps to the right must add up to R = (total + goal) / 2. If that is not a whole number or lies outside 0 to total, there is no walk. Otherwise count the selections with sum R in one row, from large sums to small, so that each move is used at most once. A move of 0 doubles every count, which is what the task wants.

```python
def crab_walk(moves, goal):
    total = sum(moves)
    right, odd = divmod(total + goal, 2)
    if odd or not 0 <= right <= total:
        return 0
    ways = [1] + [0] * right
    for m in moves:
        for s in range(right, m - 1, -1):
            ways[s] += ways[s - m]
    return ways[right]
```

# Idiomatic
time: O(n · total)
space: O(total)
Without any algebra: a counter from position to number of walks. Each step sends every position to two new ones. It is easy to write and easy to defend, and a little slower.

```python
from collections import defaultdict

def crab_walk(moves, goal):
    walks = {0: 1}
    for m in moves:
        following = defaultdict(int)
        for position, count in walks.items():
            following[position + m] += count
            following[position - m] += count
        walks = following
    return walks.get(goal, 0)
```

# Correctness
Each walk is determined by the set of steps that go to the right. With their sum R and the sum L of the others, R + L = total and the walk ends at R − L. So it ends at the goal exactly if 2R = total + goal. This matches walks and selections with sum R one to one, including steps of length 0, which may be in the set or not.

The row counts selections: after each move, `ways[s]` is the number of selections of the moves so far with sum s. They either omit the new move (old `ways[s]`) or contain it (old `ways[s - m]`). The downward loop reads old values only.

# Wrong turns
- Forgetting the parity check. Rounding down (total + goal) / 2 counts walks that end one metre next to the goal.
- Treating 0 as a special case and skipping it. Each 0 doubles the number of walks.
- Using R without checking its range. For a goal below −total, R becomes negative.

# Interview
- What if the crab must never leave the range from −50 to 50? => Then the order of the steps matters. Use the version with positions and drop all positions outside the range after each step.
- What if you want the end position closest to 0? => Compute all reachable sums for the right group and look for the one closest to half of the total.
- Why does the version with positions need about twice as many cells? => It covers −total to +total, while the other covers only 0 to R. Half of those positions have the wrong parity and never appear.

# Edge cases
- The goal is further away than the total distance.
- Total and goal differ in parity.
- Steps of length 0.
- All steps to one side: exactly one walk.

# Bug
tag: missing-case
The parity is never checked. If total + goal is odd, the division rounds down, and the function counts walks that end at a neighbouring position.

```python
def crab_walk(moves, goal):
    total = sum(moves)
    if abs(goal) > total:
        return 0
    right = (total + goal) // 2
    ways = [1] + [0] * right
    for m in moves:
        for s in range(right, m - 1, -1):
            ways[s] += ways[s - m]
    return ways[right]
```

# Tests
```tests
entry = "crab_walk"
examples = [
    (([1, 1, 1], 1), 3, "Any one of the three steps goes left"),
    (([2, 3], 4), 0, "The possible ends are -5, -1, 1 and 5"),
    (([0, 5], 5), 2, "The step of 0 metres can go either way"),
]
edges = [(([4], -4), "single"), (([4], 9), "out-of-reach"), (([0, 0, 0], 0), "zeros"), (([2, 2, 2, 2], 0), "all-equal"), (([1, 2, 3], -6), "boundary"), (([3, 1], -9), "negative-out-of-reach")]
def gen(rng):
    return ([rng.randint(0, 5) for _ in range(rng.randint(1, 8))], rng.randint(-10, 10))
def big(rng, n):
    m = [rng.randint(1, 60) for _ in range(n)]
    return (m, sum(m) % 2)
sizes = [16, 60, 180]
```
