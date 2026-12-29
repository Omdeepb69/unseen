---
id: night-market
title: Night market
level: 2
concepts: [dp-1d, dp-state]
lookalikes: [greedy, sort-patterns, sliding-window]
tier: core
minutes: 20
signature: def night_market(income: list[int]) -> int:
tell: A best total over a row, with a rule that only concerns direct neighbours.
transfer: false
related: [ring-market, lantern-tree]
---
# Statement
Stalls stand in a row on a street. Stall `i` would earn `income[i]` tonight. Two stalls next to each other share one power line, and it can feed only one of them. So no two neighbouring stalls may open.

Return the highest total income of the evening.

# Constraints
- 0 ≤ len(income) ≤ 100,000
- 0 ≤ income[i] ≤ 10,000

# Hints
1. Look at the last stall only. What are the two options, and what does each one leave over?
2. If the last stall stays closed, the best total is that of the row without it. If it opens, which stall must stay closed?
3. Let `best(i)` be the most from the first i stalls. Write it with `best(i - 1)` and `best(i - 2)`.
4. Only the last two values are ever read, so two variables are enough.

# Coach
## What do you have to know about the stalls to the left before deciding on stall i?
- ( ) Which of them are open :: Far too much. Stalls further left than i − 1 have no effect on stall i.
- (x) Whether stall i − 1 is open :: That is the only thing the rule asks about. The income so far is compared, not remembered as a condition.
- ( ) How many are open :: The number is not limited by anything.

## Someone opens the richest stall first, then the richest that is still allowed. What happens on [9, 10, 9]?
- (x) It earns 10, but 18 is possible :: The 10 blocks two stalls that are together worth more. Greedy looks at one stall and not at what it blocks.
- ( ) It earns 18, so the rule is right :: It takes the 10 first, and then both neighbours must stay closed.
- ( ) It earns 19 :: 9 and 10 are neighbours.

## Is "all even positions or all odd positions" enough?
- ( ) Yes, a gap larger than one stall is never useful :: On [5, 1, 1, 5] both patterns give 6. The best is 10, with a gap of two.
- ( ) Yes, if all incomes are positive :: [5, 1, 1, 5] is all positive and still a counterexample.
- (x) No, sometimes two closed stalls in a row are best :: The pattern can shift in the middle, and nobody tells you where.

# Brute
time: O(2ⁿ)
space: O(n)
For every stall, try both options. If it opens, jump over the next one. Correct, but the best result for the rest of the row is computed again for every way of getting there.

```python
def night_market(income):
    def best(i):
        if i >= len(income):
            return 0
        return max(best(i + 1), income[i] + best(i + 2))
    return best(0)
```

# Optimal
time: O(n)
space: O(1)
`best(i) = max(best(i − 1), income + best(i − 2))`. Keep the last two results in `one_back` and `two_back` and move them forward with every stall.

```python
def night_market(income):
    two_back = one_back = 0
    for x in income:
        here = max(one_back, two_back + x)
        two_back, one_back = one_back, here
    return one_back
```

# Idiomatic
time: O(n)
space: O(1)
The same idea as a small state machine: the best total with the last stall open, and with it closed. This form is easier to extend when more rules are added.

```python
def night_market(income):
    opened = closed = 0
    for x in income:
        opened, closed = closed + x, max(opened, closed)
    return max(opened, closed)
```

# Correctness
**Invariant.** After stall i, `one_back` is the best total for the stalls up to i, and `two_back` the best for the stalls up to i − 1.

A best plan for the first i stalls either leaves stall i closed, and then it is a plan for the first i − 1. Or it opens stall i, stall i − 1 is closed, and the rest is a plan for the first i − 2 stalls. In both cases that rest must be a best plan, otherwise replacing it would give a higher total. So the larger of the two options is the best.

# Wrong turns
- Taking the richest free stall again and again. [9, 10, 9] gives 10 instead of 18.
- Comparing the even with the odd positions. [5, 1, 1, 5] gives 6 instead of 10.
- Starting the variables with `income[0]` and `income[1]`. That fails for short rows, and the second start value should be the larger of the two.

# Interview
- Which stalls should open? => Keep the full table and walk back: if best(i) equals best(i − 1), stall i stays closed. Otherwise it opens, and you jump back two.
- What if two open stalls need at least k closed ones between them? => Opening stall i then builds on best(i − k − 1). Keep a table instead of two variables.
- What if incomes can be negative? => The recurrence already handles it, since a stall may always stay closed.

# Edge cases
- An empty street earns 0.
- One stall opens.
- With two stalls, the richer one opens.
- Zeros and equal incomes.

# Bug
tag: greedy
Only the pattern "every second stall" is considered, starting at the first or the second. As soon as two poor stalls lie between two rich ones, both patterns miss the best plan.

```python
def night_market(income):
    return max(sum(income[::2]), sum(income[1::2]))
```

# Tests
```tests
entry = "night_market"
examples = [
    (([9, 10, 9],), 18, "The two outer stalls beat the one in the middle"),
    (([5, 1, 1, 5],), 10, "Two closed stalls in a row are allowed"),
    (([2, 7, 9, 3, 1],), 12, "2 + 9 + 1"),
]
edges = [(([],), "empty"), (([4],), "single"), (([3, 8],), "two"), (([6, 6, 6, 6],), "all-equal"), (([0, 0, 0],), "zeros"), (([1, 2, 3, 4, 5, 6],), "rising")]
def gen(rng):
    return ([rng.randint(0, 9) for _ in range(rng.randint(0, 10))],)
def big(rng, n):
    return ([rng.randint(0, 10000) for _ in range(n)],)
sizes = [30, 2000, 100000]
```
