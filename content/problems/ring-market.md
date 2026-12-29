---
id: ring-market
title: Market on the square
level: 3
concepts: [dp-1d, dp-state]
lookalikes: [two-pointers, greedy, sliding-window]
tier: interview
minutes: 25
signature: def ring_market(income: list[int]) -> int:
tell: The rule for a row, but the first and the last element are neighbours too.
transfer: false
related: [night-market]
---
# Statement
This time the stalls stand in a **circle** round the town square. Stall `i` would earn `income[i]`, and no two neighbouring stalls may open. The last stall in the list stands next to the first one.

Return the highest total income.

# Constraints
- 1 ≤ len(income) ≤ 100,000
- 0 ≤ income[i] ≤ 10,000

# Hints
1. You can solve a straight street. Which single pair of stalls makes the circle different?
2. The first and the last stall cannot both open. So at least one of them stays closed. What remains in each case?
3. Solve the straight street without the first stall, and the straight street without the last one. Take the better result.
4. Check what these two streets look like when there is only one stall.

# Coach
## Scanning from stall 0, what must you still know when you arrive at the last stall?
- ( ) Only whether the stall before it is open :: That is enough on a street. Here stall 0 is a neighbour as well.
- (x) Whether the stall before it and stall 0 are open :: The start has an influence at the end. Either carry that fact along or split into cases.
- ( ) All open stalls :: Only two of them touch the last stall.

## Which two cases cover every allowed plan?
- ( ) Stall 0 is open, or the last stall is open :: A plan with both closed belongs to neither case.
- ( ) Open stalls at even, or at odd positions :: Plans may contain gaps of two closed stalls.
- (x) Stall 0 is closed, or the last stall is closed :: Both cannot be open, so at least one case applies. Some plans fall into both, which does no harm to a maximum.

## Overlapping cases are fine here. Where would they be a mistake?
- (x) When counting the number of plans :: A plan with both stalls closed would be counted twice.
- ( ) When looking for a minimum :: A minimum does not change either when a candidate is looked at twice.
- ( ) When incomes are equal :: Equal values do not affect the comparison.

# Brute
time: O(2ⁿ)
space: O(n)
Test every selection of stalls, reject those with two open neighbours on the circle, and keep the best total.

```python
def ring_market(income):
    n, best = len(income), 0
    if n == 1:
        return income[0]
    for plan in range(2 ** n):
        opened = [plan >> i & 1 for i in range(n)]
        if any(opened[i] and opened[i - 1] for i in range(n)):
            continue
        best = max(best, sum(x for x, o in zip(income, opened) if o))
    return best
```

# Optimal
time: O(n)
space: O(1)
At least one of the two border stalls is closed. Remove it, and the circle becomes a street. Solve the street twice, once for each border, and take the better result. A single stall has no neighbour, so it is a separate case.

```python
def ring_market(income):
    def street(lo, hi):
        two_back = one_back = 0
        for i in range(lo, hi):
            here = max(one_back, two_back + income[i])
            two_back, one_back = one_back, here
        return one_back

    n = len(income)
    if n == 1:
        return income[0]
    return max(street(0, n - 1), street(1, n))
```

# Idiomatic
time: O(n)
space: O(n)
Slices make the two streets visible. They copy the list, which costs memory and saves explanations.

```python
def ring_market(income):
    def street(row):
        opened = closed = 0
        for x in row:
            opened, closed = closed + x, max(opened, closed)
        return max(opened, closed)

    return max(income[0] if len(income) == 1 else 0,
               street(income[1:]), street(income[:-1]))
```

# Correctness
Let n ≥ 2. In an allowed plan stall 0 and stall n − 1 are not both open. If stall 0 is closed, the plan is an allowed plan for the street 1 to n − 1. If stall n − 1 is closed, it is one for the street 0 to n − 2. So the best plan is found in one of the two streets.

The other way round, every allowed plan for one of these streets is allowed on the circle, because the only additional pair of neighbours contains a closed stall. So neither result is too high, and the larger one is exact.

# Wrong turns
- Solving the street once and subtracting the smaller border stall if both are open. The best plan with one border closed may look completely different.
- Forgetting a circle with one stall. Both streets are then empty and the result is 0.
- Starting the scan at the richest stall because "it is surely open". In [9, 10, 9, 0] the best plan is 9 + 9 without the 10.

# Interview
- Can it be done in one pass? => Yes, with four variables instead of two: for each choice at stall 0, carry the best totals with the previous stall open and closed. At the end, combine them according to the last stall.
- What if the stalls form several separate circles? => Solve each one alone and add the results.
- How would you count the plans instead? => Case split on stall 0: closed gives a street of n − 1 stalls, open gives a street of n − 3. These cases do not overlap.

# Edge cases
- One stall: it opens.
- Two stalls: the richer one opens.
- Three stalls: only one can open.
- All incomes 0.

# Bug
tag: boundary
The two streets are right for every circle of at least two stalls. With a single stall, both slices are empty and the function reports 0.

```python
def ring_market(income):
    def street(row):
        two_back = one_back = 0
        for x in row:
            two_back, one_back = one_back, max(one_back, two_back + x)
        return one_back
    return max(street(income[1:]), street(income[:-1]))
```

# Tests
```tests
entry = "ring_market"
examples = [
    (([2, 3, 2],), 3, "The two 2s are neighbours on the circle"),
    (([1, 2, 3, 1],), 4, "1 + 3"),
    (([9, 10, 9, 0],), 18, "Both 9s, across the 0"),
]
edges = [(([7],), "single"), (([4, 9],), "two"), (([5, 5, 5, 5, 5],), "all-equal"), (([0, 0, 0],), "zeros"), (([8, 1, 1, 8],), "borders-tempting")]
def gen(rng):
    return ([rng.randint(0, 9) for _ in range(rng.randint(1, 9))],)
def big(rng, n):
    return ([rng.randint(0, 10000) for _ in range(n)],)
sizes = [18, 5000, 60000]
```
