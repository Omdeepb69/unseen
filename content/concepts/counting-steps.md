---
id: counting-steps
claim: Seconds describe one machine on one day. Step counts describe the algorithm for ever.
minutes: 18
---
## say: Two ways to the same total
You save 1 coin on day 1, 2 coins on day 2, 3 on day 3, and so on. How many coins after `n` days?

One program adds the days up. Another uses a formula.

```python
def by_loop(n):
    total = 0
    for day in range(1, n + 1):
        total += day
    return total

def by_formula(n):
    return n * (n + 1) // 2
```

Both are correct. To say which is *better*, you need a way to compare them that does not depend on whose phone is running them.

## run: Try a stopwatch first
Run this three times and compare the numbers. Then change `n` to 2,000,000.

```python
import time

def by_loop(n):
    total = 0
    for day in range(1, n + 1):
        total += day
    return total

n = 1_000_000
for attempt in range(4):
    start = time.perf_counter()
    by_loop(n)
    ms = (time.perf_counter() - start) * 1000
    print("attempt", attempt, round(ms, 1), "ms")
```

## say: What the stopwatch cannot tell you
The time changes on every run. It changes with the device, the battery level and whatever else is running.

One thing did not change: the loop body ran 1,000,000 times, every time. Double `n` and it runs exactly twice as often, on any machine ever built.

So count instead of timing. Pick the line that runs most often, and work out **how many times it runs as a formula in `n`**. A step here means a piece of work whose cost does not depend on `n`: one addition, one comparison, reading one list position.

## predict: A loop inside a loop
Every person in a room of 5 shakes hands with everyone who arrived earlier. What does the counter show?

```python
n = 5
shakes = 0
for person in range(n):
    for earlier in range(person):
        shakes += 1
print(shakes)
```

- ( ) 25 :: That would be 5 × 5. The inner loop does not run 5 times each time: `range(person)` starts empty and grows.
- ( ) 15 :: That is 1 + 2 + 3 + 4 + 5. The first person finds nobody there, so the sum starts at 0.
- (x) 10 :: 0 + 1 + 2 + 3 + 4. Each round of the outer loop does one more step than the round before.

## watch: The staircase
Step through with 4 people. Watch how long `earlier` runs for each `person`: 0 times, then 1, then 2, then 3.

```python
def handshakes(n):
    shakes = 0
    for person in range(n):
        for earlier in range(person):
            shakes += 1
    return shakes

print(handshakes(4))
```

## say: Adding a staircase without adding
The steps are 0 + 1 + 2 + ... + (n − 1). Write the same sum backwards underneath:

```python
#   0     1     2   ...  n-1
#  n-1   n-2   n-3  ...   0
```

Every column adds up to n − 1. There are n columns, so the two rows together make n × (n − 1). One row is half of that.

**0 + 1 + ... + (n − 1) = n(n − 1)/2.**

This sum turns up whenever a loop compares every pair. It is worth knowing by heart. For n = 5 it gives 10, which matches the counter.

## quiz: Twice the people
A room of 1,000 people makes 499,500 handshakes. Roughly how many does a room of 2,000 make?

- ( ) About 1,000,000 :: That doubles the answer, as if each person did a fixed amount of work. But each person now also has twice as many others to greet.
- (x) About 2,000,000 :: Twice as many people, each with twice as many partners: 4 times the work. The exact number is 1,999,000.
- ( ) About 250,000,000,000 :: That squares the old answer. It is n that gets squared, not the result.

## fill: Count it without looping
Return the number of handshakes for `n` people with no loop at all.

- hint: Pair the first term with the last, the second with the second to last.
- hint: n columns that each add to n − 1 count everything twice.

```python
def handshakes(n):
    return n * (___) // ___
```

```tests
entry = "handshakes"
cases = [((5,), 10), ((1,), 0, "alone"), ((0,), 0, "empty room"), ((2,), 1), ((1000,), 499500, "large")]
```

```solution
def handshakes(n):
    return n * (n - 1) // 2
```

## quiz: One after the other, or inside
Which program does more work when `n` is 10,000?

```python
# Program A
for i in range(n):
    steps += 1
for j in range(n):
    steps += 1

# Program B
for i in range(n):
    for j in range(n):
        steps += 1
```

- ( ) They are equal, both have two loops :: The number of loops is not what counts. Where they stand is.
- ( ) A, because it has more lines :: Lines of code are not steps. A line runs as often as the loops around it say.
- (x) B, by a factor of 5,000 :: Loops that follow each other **add**: n + n = 20,000. Nested loops **multiply**: n × n = 100,000,000.

## key: The two rules
Blocks that follow each other: **add** their counts.

Blocks inside each other: **multiply**, or if the inner count changes, add it up over every round of the outer loop.

## order: A step counter you can trust
Build a function that counts how many comparisons it takes to check every pair in a list for equality. It should print 6 for a list of 4 different numbers.

```python
def pair_checks(items):
    checks = 0
    for i in range(len(items)):
        for j in range(i + 1, len(items)):
            checks += 1
            if items[i] == items[j]:
                return checks
    return checks
print(pair_checks([7, 3, 9, 4]))
```

```distract
        for j in range(len(items)):
    checks += 1
```

## optimise: Coin by coin
This version of the savings plan is correct, but it drops the coins in one at a time. For 18,000 days that is about 162,000,000 steps.

Return the same total with far fewer steps. One loop is enough. No loop is better.

- hint: What does the whole inner loop add to `total` for one day?
- hint: 1 + 2 + ... + n is the staircase again, but it starts at 1 and ends at n.

```python
def coins(n):
    total = 0
    for day in range(1, n + 1):
        for coin in range(day):
            total += 1
    return total
```

```tests
entry = "coins"
cases = [((1,), 1), ((3,), 6), ((0,), 0, "no days"), ((10,), 55), ((100,), 5050)]
def big(rng, n): return (n,)
sizes = [2000, 8000, 18000]
```

```solution
def coins(n):
    return n * (n + 1) // 2
```

## recall: Why count steps instead of measuring seconds?
Seconds depend on the device, its load and the language. The number of steps as a formula in n belongs to the algorithm and also predicts what happens for inputs you have not tried.

## recall: How many pairs do n items have, and why?
n(n − 1)/2. Write 0 + 1 + ... + (n − 1) forwards and backwards: n columns of n − 1 each, counted twice.

## recall: When do you add loop counts and when do you multiply them?
Add when one loop runs after the other. Multiply when one runs inside the other. If the inner length changes, sum it over the outer rounds.

## recall: A program compares every pair. The input grows 10 times. What happens to its work?
It grows about 100 times, because both members of the pair range over 10 times as many items.
