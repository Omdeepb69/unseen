---
id: constraints
claim: The input limits tell you how fast the solution must be, and often which kind of solution it is.
minutes: 20
---
## say: The most useful line in the problem
"Given a list of prices, find the best day to buy and the best later day to sell. 1 ≤ len(prices) ≤ 100,000."

Most people skip the last sentence. It answers a question before you write any code: would comparing every pair of days be fast enough?

You need two numbers for that. How many steps the idea takes, and how many steps your machine can do.

## run: How fast is your device?
Python runs very roughly **10 million simple steps per second** on a phone. Measure your own.

```python
import time

steps = 2_000_000
start = time.perf_counter()
total = 0
for i in range(steps):
    total += i
seconds = time.perf_counter() - start
print("about", round(steps / seconds / 1e6), "million per second")
```

## say: The planning number
Your device may show more than 10 million. That loop is as light as loops get. Real steps index lists, compare tuples and update dictionaries, so plan with **10,000,000 steps per second**.

Now the pairs: 100,000 days make about 100,000² / 2 = 5,000,000,000 pairs. At 10 million a second that is 500 seconds.

You have learned something without coding: the solution must be O(n log n) or O(n).

## predict: Do the arithmetic
How many seconds would an O(n²) idea with n = 5,000 take?

```python
n = 5000
speed = 10_000_000
print(n * n / speed)
```

- ( ) 0.0005 :: That divides n, not n², by the speed.
- (x) 2.5 :: 25,000,000 steps. Borderline for a limit of 2 seconds, and fine if only half of the pairs are needed.
- ( ) 250.0 :: Two zeros too many. 5,000 × 5,000 is 25 million, not 2.5 billion.

## say: From n to a growth rate
Work backwards. Assume a budget of about a second, so 10 million steps, perhaps a few times that.

- **n ≤ 10**: O(n!) works. Try every order.
- **n ≤ 20**: O(2ⁿ). Try every subset.
- **n ≤ 200**: O(n³)
- **n ≤ 3,000**: O(n²)
- **n ≤ 200,000**: O(n log n)
- **n ≤ 5,000,000**: O(n), with a light loop
- **n up to 10¹⁸**: O(log n) or a formula. You cannot even loop once.

These lines are soft. Being over by a factor of 2 is a reason to write tight code. Being over by 100 is a reason to think again.

## quiz: Read the limit
"There are n parcels, 1 ≤ n ≤ 18. Split them between two vans as evenly as possible." What does 18 suggest?

- ( ) Sort the parcels and deal them out in turn :: Sorting would be fine for 100,000 parcels. A limit this small says nothing that fast is expected.
- ( ) Try all 18! orders :: About 6 × 10¹⁵. And order inside a van does not matter.
- ( ) There must be a formula :: Formulas are suggested by enormous limits, not tiny ones.
- (x) Try all 2¹⁸ = 262,144 ways to split :: A tiny limit is a strong hint that trying every subset is intended.

## fill: A feasibility check
Return `True` if `steps` simple steps fit into `seconds`, planning with 10 million steps per second.

- hint: How many steps are available in `seconds` seconds?
- hint: Exactly filling the budget counts as fitting.

```python
def fits(steps, seconds):
    budget = ___ * seconds
    return ___
```

```tests
entry = "fits"
cases = [((25_000_000, 2), False), ((20_000_000, 2), True, "exactly full"), ((1_700_000, 1), True, "n log n for 100,000"), ((5_000_000_000, 10), False, "all pairs of 100,000"), ((0, 1), True, "nothing to do")]
```

```solution
def fits(steps, seconds):
    budget = 10_000_000 * seconds
    return steps <= budget
```

## write: The largest input that fits
An algorithm takes n × n steps. Return the largest n that fits into a budget of `budget` steps. Then the table above is no longer something to memorise: you can compute it.

- hint: Increase n while the *next* n would still fit.
- hint: Check (n + 1) * (n + 1) against the budget before you step.

```python
def largest_square(budget):
    pass
```

```tests
entry = "largest_square"
cases = [((10_000_000,), 3162, "one second"), ((25,), 5, "exact"), ((24,), 4, "one short"), ((1,), 1), ((0,), 0, "no budget")]
```

```solution
def largest_square(budget):
    n = 0
    while (n + 1) * (n + 1) <= budget:
        n += 1
    return n
```

## key: Budget first
Read n. Multiply out the obvious idea. Compare with 10,000,000 steps per second. If it fits, write the obvious idea. If not, the gap tells you how much you must gain.

## say: The other limits talk too
n is not the only number with a message.

- **Small values**, such as "ages from 0 to 120": count how often each value occurs instead of comparing items.
- **"All values are positive"**: sums grow when you add more. Many scans rely on that.
- **"The array is sorted"**: somebody paid O(n log n) for you. Halving may work.
- **Two sizes**, n ≤ 100,000 and k ≤ 10: O(n · k) is allowed, O(n²) is not. Keep both letters.
- **Many queries**, q ≤ 100,000: O(n) per query is as bad as O(n²). Prepare something first.

## quiz: Two different sizes
A grid has up to 1,000 rows and 1,000 columns. Is a solution that visits every cell 4 times fast enough for 2 seconds?

- (x) Yes, about 4,000,000 steps :: 1,000 × 1,000 × 4. In terms of the input this is linear: the grid itself has a million cells.
- ( ) No, 1,000 is close to the limit for O(n²) :: Visiting every cell *is* the O(n²), with n = 1,000. The limit for that is about 3,000.
- ( ) Yes, about 4,000 steps :: That adds up rows and columns instead of multiplying them.

## order: Print your own table
Build a program that prints how many seconds each growth rate needs for n = 100,000.

```python
import math
n = 100_000
speed = 10_000_000
costs = {
    "n": n,
    "n log n": n * math.log2(n),
    "n^2": n * n,
}
for name, steps in costs.items():
    print(name, round(steps / speed, 2), "s")
```

```distract
    "n log n": n + math.log2(n),
    print(name, speed / steps, "s")
```

## quiz: When brute force is the right answer
n ≤ 300 and the direct solution compares all pairs. A colleague proposes a clever O(n log n) method with 60 lines. What do you do?

- ( ) Take the clever one, faster is always better :: 90,000 steps take about 10 milliseconds. Nobody can notice the gain, and 60 lines hold more bugs.
- ( ) Refuse to decide without measuring both :: The arithmetic already settles it, with a factor of 100 to spare.
- (x) Write the direct one and say why it is enough :: The limit is permission. State the count, note what would change for larger n, and move on.

## say: Where the arithmetic misleads
Three things break the simple count.

**Built-ins are faster than steps.** `sorted` on 1,000,000 numbers takes about a second or less, although n log n says 20 million steps. The loop runs in C.

**Some steps are heavy.** Copying a slice, joining strings or multiplying numbers with thousands of digits is not one step.

**No limits are given.** In an interview, ask: "How large can the input get, and can it be empty?" In real work, look at the data you have and assume ten times more.

## recall: Roughly how many simple steps does Python do in a second, and how do you use the number?
About 10 million. Insert the largest n into the growth rate of your idea and divide. If the result is far above the time limit, the idea is out before you code it.

## recall: n ≤ 20. What kind of solution is being hinted at?
Trying all subsets, O(2ⁿ), about a million cases. Something faster would have allowed a much larger limit.

## recall: n ≤ 100,000. Which growth rates remain, and what does that rule out?
O(n) and O(n log n). It rules out comparing all pairs, which would be about 5 billion steps.

## recall: There are n items and q queries, both up to 100,000. Why is an O(n) answer per query too slow?
It costs n × q = 10¹⁰ steps in total. Preprocess once so that each query takes O(1) or O(log n).

## recall: A limit says the values lie between 0 and 100. What does it invite you to do?
Count occurrences per value in a list with 101 places. The work then depends on the number of possible values, not on pairs of items.
