---
id: fair-vouchers
title: Fair vouchers for the stalls
level: 4
concepts: [greedy]
lookalikes: [monotonic-stack, sliding-window, sort-patterns]
tier: interview
minutes: 30
signature: def vouchers(sales: list[int]) -> int:
tell: Each item has a condition towards its left and its right neighbour. Handle one direction at a time.
transfer: false
related: [rain-terraces]
---
# Statement
Market stalls stand in one row. After a festival every stall gets at least one voucher, and the organisers promise fairness: a stall that sold **more** than a direct neighbour must get **more** vouchers than that neighbour. Neighbours with equal sales may get different amounts.

Return the smallest number of vouchers that keeps the promise.

# Constraints
- 0 ≤ len(sales) ≤ 100,000
- 0 ≤ sales[i] ≤ 1,000,000

# Hints
1. Suppose stalls only had to be compared with their left neighbour. How would you hand out the vouchers?
2. Now only with the right neighbour. In which direction do you have to walk?
3. Each stall has two lower limits, one from each direction. What is the smallest number that satisfies both?
4. Walk from left to right, then from right to left, and take the larger of the two numbers for each stall.

# Coach
## A stall stands at the bottom of a valley: both neighbours sold more. How many vouchers does it get?
- ( ) It depends on the neighbours :: Its neighbours depend on it. Nothing forces the stall itself above 1.
- (x) 1 :: No rule asks for more, and every stall must get at least one.
- ( ) 0 :: Every stall gets at least one voucher.

## Sales are 1, 2, 3, 2, 1. What does the stall with 3 need?
- ( ) 2 :: Its neighbours have 2 vouchers each, because they sold more than the outer stalls.
- (x) 3 :: The rise on the left has three stalls, and so does the fall on the right.
- ( ) 5 :: The two sides are not added. One number has to be larger than both neighbours.

## You walk from left to right only. What is still wrong for 3, 2, 1?
- (x) All three get 1, but the first two sold more than their right neighbour :: Falls are visible only from the other side. The second walk repairs that.
- ( ) Nothing, 1, 1, 1 is fair :: 3 sold more than 2, so it must get more.
- ( ) The first stall gets too much :: It gets too little.

# Brute
time: O(n²)
space: O(n)
Begin with one voucher each and repair broken promises until none is left. On falling sales each sweep fixes only one more stall, so there can be n sweeps.

```python
def vouchers(sales):
    n = len(sales)
    given = [1] * n
    changed = True
    while changed:
        changed = False
        for i in range(n):
            for j in (i - 1, i + 1):
                if 0 <= j < n and sales[i] > sales[j]:
                    if given[i] <= given[j]:
                        given[i] = given[j] + 1
                        changed = True
    return sum(given)
```

# Optimal
time: O(n)
space: O(n)
Split the promise into two directions. The first walk settles every comparison with the left neighbour. The second walk settles those with the right one, and raises a stall only if necessary, so that the first promise stays true.

```python
def vouchers(sales):
    n = len(sales)
    given = [1] * n
    for i in range(1, n):
        if sales[i] > sales[i - 1]:
            given[i] = given[i - 1] + 1
    for i in range(n - 2, -1, -1):
        if sales[i] > sales[i + 1]:
            given[i] = max(given[i], given[i + 1] + 1)
    return sum(given)
```

# Idiomatic
time: O(n log n)
space: O(n)
Hand out vouchers from the lowest sales to the highest. When it is a stall's turn, every neighbour that sold less is already final, so the smallest legal number is one more than the larger of them. Slower on paper, but you cannot get the directions wrong.

```python
def vouchers(sales):
    n = len(sales)
    given = [1] * n
    for i in sorted(range(n), key=sales.__getitem__):
        for j in (i - 1, i + 1):
            if 0 <= j < n and sales[j] < sales[i]:
                given[i] = max(given[i], given[j] + 1)
    return sum(given)
```

# Correctness
**No stall can get less.** Let a stall end a strict rise of a stalls from the left, and begin a strict fall of b stalls to the right, itself included in both. Along the rise the numbers must grow by at least 1 each time, starting from at least 1, so the stall needs at least a. In the same way it needs at least b. So max(a, b) is a lower limit.

**The code gives exactly max(a, b).** The first walk computes a for every stall. The second walk computes b from right to left and keeps the larger value. When it raises stall i, stall i sold more than stall i + 1, so the rise at i + 1 does not continue from i, and the comparison between them is settled. If stall i also sold more than i − 1, raising it only helps.

Every stall reaches its lower limit at the same time, so the sum is minimal.

# Wrong turns
- One walk that looks at both neighbours. The right neighbour's number is not final yet. For `[3, 2, 1]` the first stall gets 2 instead of 3.
- Overwriting instead of taking the maximum in the second walk. For `[1, 2, 3, 1]` the third stall falls from 3 to 2 and ties with the second.
- Giving equal neighbours equal numbers. The promise does not ask for that: `[2, 2]` needs 2 vouchers, and `[1, 2, 2]` needs 4, not 5.

# Interview
- Can you do it with O(1) memory? => Yes. Walk once and count the length of the current rise and the current fall. Add the numbers of each slope as you go, and lengthen the peak when the fall becomes longer than the rise.
- What if the stalls stand in a circle? => Begin at a stall with the lowest sales. It gets 1, and the circle opens there.
- What if the stalls form a general network instead of a row? => Process them by rising sales, as in the version with sorting. Each stall needs one more than the largest number among its lower neighbours.

# Edge cases
- No stalls
- One stall: 1
- All sales equal: one each
- Long rises or long falls: 1 + 2 + ... + n

# Bug
tag: lost-constraint
The second walk overwrites the number instead of keeping the larger one. At a peak whose left side is longer than its right side, the promise to the left neighbour is broken again.

```python
def vouchers(sales):
    n = len(sales)
    given = [1] * n
    for i in range(1, n):
        if sales[i] > sales[i - 1]:
            given[i] = given[i - 1] + 1
    for i in range(n - 2, -1, -1):
        if sales[i] > sales[i + 1]:
            given[i] = given[i + 1] + 1
    return sum(given)
```

# Tests
```tests
entry = "vouchers"
examples = [
    (([1, 2, 3, 1],), 7, "1, 2, 3, 1 vouchers."),
    (([3, 2, 1],), 6, "3, 2, 1 vouchers."),
    (([1, 2, 2],), 4, "1, 2, 1. Equal neighbours may differ."),
]
edges = [(([],), "empty"), (([9],), "single"), (([4, 4, 4],), "all-equal"), (([1, 2, 3, 4, 5],), "rising"), (([1, 3, 5, 4, 3, 2, 1],), "uneven-peak"), (([5, 1, 5],), "valley")]
def gen(rng):
    return ([rng.randint(0, 5) for _ in range(rng.randint(0, 9))],)
def big(rng, n):
    return (list(range(n, 0, -1)),)
sizes = [1500, 4500, 13500]
```
