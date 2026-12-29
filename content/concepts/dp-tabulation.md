---
id: dp-tabulation
claim: A table is the recursion with its waiting removed: fill each cell only after the cells it reads.
minutes: 24
---
## say: A correct function that crashes
Your ticket function from [[dp-transitions]] is correct and fast. Ask it about a long trip and something else gives way.

Every call waits for a smaller one. For day 5,000, thousands of calls are open at the same time, each holding a frame on the call stack. Python stops at about 1,000 by default.

## predict: A long chain
What happens here?

```python
from functools import cache

@cache
def ways(n):
    if n <= 1:
        return 1
    return ways(n - 1) + ways(n - 2)

print(ways(5000) > 0)
```

- ( ) True :: The memo removes repeated work. It does not remove depth: ways(5000) still waits for ways(4999), which waits for ways(4998).
- ( ) MemoryError :: The frames would fit in memory. Python refuses earlier, because of a limit on depth.
- (x) RecursionError :: The first call goes straight down 5,000 levels before anything is stored.

## run: In which order do answers appear?
The recursion starts at the big question. Watch when each answer is actually *finished*.

```python
memo = {}

def ways(n):
    if n <= 1:
        memo[n] = 1
        return 1
    if n not in memo:
        memo[n] = ways(n - 1) + ways(n - 2)
        print("finished", n, "=", memo[n])
    return memo[n]

ways(7)
```

## say: Skip the way down
The answers are finished from small to large, because a cell needs smaller ones first. The way down only discovered that order.

If you already know the order, go straight there. Make a list, fill in the base cases, then loop from small to large. No calls, no stack, no limit.

This is called **bottom-up** or **tabulation**. The recursion with a memo is called **top-down**. Same states, same transitions, same answers.

## watch: The same numbers in a list
`i` is the cell being filled. It reads only cells to its left, which are already final.

```python
def ways(n):
    table = [0] * (n + 1)
    table[0] = 1
    for i in range(1, n + 1):
        table[i] = table[i - 1]
        if i >= 2:
            table[i] += table[i - 2]
    return table[n]

print(ways(7))
```

## key: The one rule
When a cell is computed, every cell it reads must already hold its **final** value.

Everything about loop order follows from this rule. Draw arrows from a cell to the cells it reads, then walk against the arrows.

## say: Translating a memo function
The steps are mechanical:

1. **Arguments become indexes.** `best(i, streak)` becomes `best[i][streak]`.
2. **The range of arguments becomes the size.** States 0 to n need `n + 1` cells.
3. **Base cases become starting values.**
4. **The body becomes the loop body**, with calls replaced by lookups.
5. **The arrows give the loop direction.**
6. **The first call becomes the returned cell.**

Step 2 causes the most off-by-one errors. Step 5 causes the most silent ones, as the next question shows.

## predict: Walking the wrong way
The same recurrence, but the loop runs from large to small. What is printed?

```python
table = [0] * 6
table[0] = 1
for i in range(5, 0, -1):
    table[i] = table[i - 1]
    if i >= 2:
        table[i] += table[i - 2]
print(table)
```

- (x) [1, 1, 1, 0, 0, 0] :: Cells 5, 4 and 3 read neighbours that were still 0. No error appears, only wrong numbers.
- ( ) [1, 1, 2, 3, 5, 8] :: That needs cells 1 and 2 to be final before cell 3 is computed.
- ( ) IndexError :: Every index used exists. That is why this mistake is hard to notice.

## quiz: Order in two dimensions
A cell `t[i][j]` reads `t[i + 1][j]` and `t[i][j - 1]`. Which loops respect the rule?

- ( ) i from small to large, j from small to large :: `t[i + 1][j]` lies in a row that has not been filled yet.
- (x) i from large to small, j from small to large :: Row i + 1 is finished before row i starts, and j − 1 comes before j.
- ( ) i from large to small, j from large to small :: `t[i][j - 1]` would be read before it is written.

## fill: The ticket table
A day ticket costs 2, a week ticket costs 7 and covers 7 days. `travel` is a set of days, numbered from 1. Turn the recurrence into a table.

- hint: There is a cell for day 0, which means "nothing to cover yet".
- hint: `cost(d - 7)` was 0 below day 1. A list would read from its end with a negative index, so cut it off at 0.

```python
def cheapest(travel, last_day):
    cost = [0] * ___
    for d in range(1, last_day + 1):
        if d not in travel:
            cost[d] = ___
        else:
            day = cost[d - 1] + 2
            week = cost[___] + 7
            cost[d] = min(day, week)
    return cost[last_day]
```

```tests
entry = "cheapest"
cases = [(({1, 4, 6, 9}, 9), 8), (({1, 2, 3, 4, 5, 6}, 6), 7, "week ticket"), ((set(), 5), 0, "no travel"), (({1}, 1), 2, "one day"), ((set(range(1, 15)), 14), 14, "two weeks")]
```

```solution
def cheapest(travel, last_day):
    cost = [0] * (last_day + 1)
    for d in range(1, last_day + 1):
        if d not in travel:
            cost[d] = cost[d - 1]
        else:
            day = cost[d - 1] + 2
            week = cost[max(0, d - 7)] + 7
            cost[d] = min(day, week)
    return cost[last_day]
```

## predict: A table with two dimensions
Python builds this table in the first line. What does it print?

```python
table = [[0] * 3] * 2
table[0][1] = 5
print(table)
```

- ( ) [[0, 5, 0], [0, 0, 0]] :: That is what was intended. It needs a new inner list for every row: `[[0] * 3 for _ in range(2)]`.
- (x) [[0, 5, 0], [0, 5, 0]] :: `* 2` copies the reference to one inner list, so both rows are the same object.
- ( ) [[0, 5, 0]] :: The outer list does have two entries. They point to the same row.

## say: Pull or push
So far each cell **pulled** from earlier cells: "who could have come before me?"

You can also **push**: stand on a finished cell and update the cells it leads to.

```python
table = [1] + [0] * n
for i in range(n):
    for step in (1, 2):
        if i + step <= n:
            table[i + step] += table[i]
```

Both visit the same arrows. Pushing is handy when "where can I go from here" is easier to say than "where could I have come from". The rule stays: only push from a cell that is final.

## lab: dp
Step through a table and predict each cell before it is filled. Point at the cells it reads. If one of them is still empty, the order is wrong.

## say: Which form should you write?
**Top-down** is closest to the recurrence, needs no thought about order, and only visits states that are reachable. Good for finding the solution, and for odd states such as tuples or sets.

**Bottom-up** has no depth limit, is usually a few times faster in Python because a list lookup beats a function call, and allows you to save memory later.

A reliable habit: write the memo version, test it, then translate it if the depth or the speed demands it. You can raise the limit with `sys.setrecursionlimit`, but very deep recursion costs a lot of memory.

## optimise: From memo to table
This is the stream crossing from the last lesson. It is correct, and it crashes for a few thousand stones. Rewrite it as a table.

- hint: One cell per stone. Which cell is the base case, and what does it hold?
- hint: `cost[i]` reads cells to its left, so loop from left to right.
- hint: The inner loop over `j` stays as it is. Only the calls become lookups.

```python
from functools import cache

def cross(heights, k):
    @cache
    def cost(i):
        if i == 0:
            return 0
        best = float("inf")
        for j in range(max(0, i - k), i):
            jump = abs(heights[i] - heights[j])
            best = min(best, cost(j) + jump)
        return best
    return cost(len(heights) - 1)
```

```tests
entry = "cross"
cases = [(([10, 30, 40, 20], 2), 30), (([10, 30, 40, 20], 1), 50, "no choice"), (([5], 3), 0, "one stone"), (([7, 1, 9, 2], 9), 5, "jump over everything")]
def big(rng, n): return ([rng.randint(1, 1000) for _ in range(n)], 5)
sizes = [500, 3000, 12000]
```

```solution
def cross(heights, k):
    n = len(heights)
    cost = [0] + [float("inf")] * (n - 1)
    for i in range(1, n):
        for j in range(max(0, i - k), i):
            jump = abs(heights[i] - heights[j])
            cost[i] = min(cost[i], cost[j] + jump)
    return cost[-1]
```

## write: Codes without neighbouring A's
Count the strings of length `n` over the letters A, B and C in which no two A's are next to each other. For n = 2 there are 8: all 9 except AA.

Decide what you must remember about a string to extend it by one letter. Then fill a table, or keep only the numbers you need.

- hint: Two strings of the same length: when do they have different futures?
- hint: Track two counts per length: strings that end in A, and strings that do not.
- hint: An A may follow only the second kind. B or C may follow both.

```python
def codes(n):
    pass
```

```tests
entry = "codes"
cases = [((1,), 3, "one letter"), ((2,), 8), ((3,), 22), ((4,), 60), ((0,), 1, "the empty string")]
def big(rng, n): return (n,)
sizes = [20, 200, 3000]
```

```solution
def codes(n):
    ends_a = [0] * (n + 1)
    other = [0] * (n + 1)
    other[0] = 1
    for i in range(1, n + 1):
        ends_a[i] = other[i - 1]
        other[i] = 2 * (ends_a[i - 1] + other[i - 1])
    return ends_a[n] + other[n]
```

## recall: How do you find the right loop order for a DP table?
Look at which cells a cell reads. Those must already be final, so loop such that they are filled first.

## recall: A memoized function is fast but still crashes on long inputs. Why, and what helps?
The memo removes repeated calls, not depth. The first descent opens one frame per state. A bottom-up table needs no call stack.

## recall: What does a wrong fill order look like when you run it?
Usually like nothing: no error, only wrong numbers, because the unfilled cells still hold their starting value.

## recall: When is top-down the better choice?
When only a few of all possible states are reachable, when the states are not simple integers, or when the order is hard to see.

## recall: What is wrong with `[[0] * cols] * rows`?
All rows are the same list object. Writing to one row changes all of them. Build each row in a comprehension.
