---
id: dp-reconstruct
claim: The table already knows the choices. Walk back from the answer and ask which choice explains each number.
minutes: 21
---
## say: "Three coins" is not enough
Your table says that 11 can be paid with 3 coins. The customer asks: *which* three?

One idea is to store the whole list of coins in every cell. Then each cell copies a list from an earlier cell and adds one entry. For an amount of 10,000 that copies up to 10,000 entries per cell.

There is a cheaper way. The numbers in the table are not only answers, they are evidence.

## predict: Reading the evidence
`best` holds the fewest coins for 0 to 6, with coins 1, 3 and 4. You stand at 6. Which coins could have been the last one? This prints them.

```python
best = [0, 1, 2, 1, 1, 2, 2]
amount = 6
print([c for c in (1, 3, 4)
       if best[amount - c] == best[amount] - 1])
```

- ( ) [4] :: From 6 a 4 leaves 2, and best[2] is 2, not 1. A 4 leads to three coins in total.
- (x) [3] :: best[3] is 1, exactly one less than best[6]. So a 3 explains the number, and the others do not.
- ( ) [1, 3, 4] :: All three fit into 6. Only one of them leaves an amount that is payable with one coin.

## say: Walk back
Every value was produced by some choice. Standing at a cell, look for a choice that explains its value:

`best[amount] == best[amount - c] + 1`

At least one choice must fit, because the value came from one. Record it, move to `amount - c`, and repeat until you reach the base case.

This walk costs a few comparisons per step. The table is not changed, and nothing extra was stored.

## watch: Build, then walk
The first loop fills the table. The second starts at the answer and goes backwards.

```python
def pay(coins, amount):
    best = [0] * (amount + 1)
    for a in range(1, amount + 1):
        best[a] = 1 + min(best[a - c] for c in coins if c <= a)
    used, a = [], amount
    while a > 0:                       # walk back to the base
        for c in coins:
            if c <= a and best[a] == best[a - c] + 1:
                used.append(c)
                a -= c
                break
    return used

print(pay((1, 3, 4), 6))
```

## key: Two ways to remember
**Recompute:** at each cell, find a choice whose result equals the stored value.

**Record:** while filling the table, store the winning choice next to the value.

Recomputing needs no extra memory. Recording is simpler when a transition is expensive or has many options.

## run: Recording the choice
Here a second list keeps the last coin of the best payment. `min` over tuples compares the count first and carries the coin along.

```python
def pay(coins, amount):
    best = [0] * (amount + 1)
    last = [0] * (amount + 1)
    for a in range(1, amount + 1):
        options = [(best[a - c] + 1, c) for c in coins if c <= a]
        best[a], last[a] = min(options)
    print("last coin:", last)
    used = []
    while amount > 0:
        used.append(last[amount])
        amount -= last[amount]
    return used

print(pay((1, 3, 4), 10))
```

## quiz: What is stored?
Each cell stores only its own winning choice, not the full solution. Why is that enough to rebuild everything?

- ( ) Because the choices are the same in every cell :: They differ from cell to cell. That is why there is one entry per cell.
- (x) Because each choice leads to a cell with the next one :: The cells form a chain that ends in the base case. It is the same chain the recurrence used.
- ( ) Because the solution never has more than two choices :: It can have as many choices as there are steps.

## order: Walking back through a grid
`cost[r][c]` is the cheapest toll for reaching a cell by moving right or down. Collect the cells of one cheapest route, from the end to the start, then turn them round.

```python
def route(cost):
    r, c = len(cost) - 1, len(cost[0]) - 1
    cells = [(r, c)]
    while (r, c) != (0, 0):
        up = cost[r - 1][c] if r > 0 else float("inf")
        left = cost[r][c - 1] if c > 0 else float("inf")
        if up <= left:
            r -= 1
        else:
            c -= 1
        cells.append((r, c))
    return cells[::-1]
print(route([[1, 4, 5], [2, 7, 6], [6, 8, 7]]))
```

```distract
    return cells
    r, c = 0, 0
```

## quiz: Why not walk forwards?
Someone starts at the top left and always steps to the neighbour with the smaller `cost`. What is wrong?

- ( ) Nothing, both directions give the same route :: Try it on a grid where a cheap first step leads into an expensive corner.
- ( ) It is correct but needs more steps :: Every route has the same number of steps. The problem is which route you get.
- (x) `cost` describes the way so far, not the way ahead :: Forward steps need values that describe the rest of the way. Prefix values explain the past, so they are read backwards.

## say: Ties
Often several choices explain the same number. Any of them leads to a correct solution, so a problem usually accepts all.

If a **specific** one is required, such as the alphabetically first, the tie-break matters. Then define the table over **suffixes**: `best[i]` describes the rest from position `i`. The walk now goes forwards, and at each position you pick the smallest choice that still explains the value.

With prefix tables you would fix the last element first, and that says little about which solution comes first alphabetically.

## fix: The walk that does not follow the table
A rope of length `n` is cut into pieces, and a piece of length `i + 1` sells for `prices[i]`. The function should return the pieces of a best sale. The table is right, but for prices `[1, 10, 17]` and length 4 it returns pieces worth 18 instead of 20.

- hint: Print `best`. Then check the first piece the walk picks: does it explain `best[4]`?
- hint: The walk picks the highest price that fits. What equation should the chosen piece satisfy instead?

```python
def cut(prices, n):
    best = [0] * (n + 1)
    for size in range(1, n + 1):
        best[size] = max(prices[p - 1] + best[size - p]
                         for p in range(1, min(size, len(prices)) + 1))
    pieces, rest = [], n
    while rest > 0:
        fits = range(1, min(rest, len(prices)) + 1)
        piece = max(fits, key=lambda p: prices[p - 1])
        pieces.append(piece)
        rest -= piece
    return pieces
```

```tests
entry = "cut"
def check(args, got, want):
    prices, n = args
    return sum(got) == n and all(1 <= p <= len(prices) for p in got) and sum(prices[p - 1] for p in got) == sum(prices[p - 1] for p in want)
cases = [(([1, 10, 17], 4), [2, 2], "best rate loses"), (([1, 5, 8, 9], 4), [2, 2]), (([3], 3), [1, 1, 1], "one length"), (([2, 5, 7, 8], 5), [2, 2, 1]), (([4], 0), [], "no rope")]
```

```solution
def cut(prices, n):
    best = [0] * (n + 1)
    for size in range(1, n + 1):
        best[size] = max(prices[p - 1] + best[size - p]
                         for p in range(1, min(size, len(prices)) + 1))
    pieces, rest = [], n
    while rest > 0:
        fits = range(1, min(rest, len(prices)) + 1)
        piece = next(p for p in fits
                     if best[rest] == prices[p - 1] + best[rest - p])
        pieces.append(piece)
        rest -= piece
    return pieces
```

## say: Three traps
**Rolling rows.** If you kept only one row to save memory, as in [[dp-space]], there is nothing left to walk through. Keep the full table, or keep a table of choices. A choice can be one small number per cell.

**Floating point.** The test `best[a] == best[a - c] + price` may fail because of rounding. Record the choice instead.

**Impossible cells.** Check for "no solution" before you start walking. From an unreachable cell no choice explains the value, and the loop never ends.

## predict: Copying on every step
Storing the whole solution in each cell means copying. This adds up the lengths of all those copies for an amount of 1,000 paid in coins of 1.

```python
copied = sum(length for length in range(1, 1001))
print(copied)
```

- ( ) 1000 :: That is the cost of one walk back. Copying does this again in every cell.
- (x) 500500 :: About n²/2 entries, against 1,000 for a walk. For 100,000 coins it would be five billion.
- ( ) 2000 :: Two steps per cell would need lists that share their beginnings. Python lists do not.

## write: Which days did she work?
A worker earns `pay[i]` on day `i`, but may never work on two consecutive days. All values are positive. Return the list of day indexes, in increasing order, that gives the most money. Any best plan is accepted.

- hint: `best[i]` is the most money from the first i days. Day i − 1 is either unused, giving `best[i - 1]`, or used, giving `pay[i - 1] + best[i - 2]`.
- hint: Walk from i = n downwards. If `best[i] == best[i - 1]`, the day was not needed. Otherwise it was worked: record it and jump back by 2.
- hint: The days are found from last to first, so reverse them at the end.

```python
def workdays(pay):
    pass
```

```tests
entry = "workdays"
def check(args, got, want):
    pay = args[0]
    ok = all(b - a >= 2 for a, b in zip(got, got[1:])) and all(0 <= d < len(pay) for d in got)
    return ok and sum(pay[d] for d in got) == sum(pay[d] for d in want)
cases = [(([5, 1, 1, 5],), [0, 3]), (([2, 7, 9, 3, 1],), [0, 2, 4]), (([4],), [0], "one day"), (([],), [], "no days"), (([1, 9],), [1]), (([3, 3, 3, 3],), [0, 2], "ties")]
def big(rng, n): return ([rng.randint(1, 1000) for _ in range(n)],)
sizes = [30, 1000, 20000]
```

```solution
def workdays(pay):
    n = len(pay)
    best = [0] * (n + 1)
    for i in range(1, n + 1):
        before = best[i - 2] if i >= 2 else 0
        best[i] = max(best[i - 1], pay[i - 1] + before)
    days, i = [], n
    while i > 0:
        if best[i] == best[i - 1]:
            i -= 1
        else:
            days.append(i - 1)
            i -= 2
    return days[::-1]
```

## recall: How can you recover the choices from a table that stores only values?
Start at the answer cell. Find a choice whose result equals the stored value, record it, move to the cell it came from, and repeat until the base case.

## recall: Why is storing the full solution in every cell expensive?
Each cell copies a solution that can be as long as the input, so n cells cost about n² copying. A walk back costs only the length of one solution.

## recall: When should you record the winning choice instead of recomputing it?
When a transition has many options, when values are floating point, or when the value table is not kept in full.

## recall: You need the alphabetically smallest of all best solutions. What changes?
Define the table over suffixes and walk forwards, taking the smallest choice that still explains the value at each position.

## recall: What must you check before walking back?
That a solution exists. From an impossible cell no choice explains the value and the walk does not end.
