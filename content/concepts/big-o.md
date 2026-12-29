---
id: big-o
claim: For large inputs only the fastest-growing part of the cost matters, and the hardware never changes which part that is.
minutes: 22
---
## say: Which part of the bill matters?
You counted a program carefully and got **n² + 100n + 5,000** steps. Three parts. Which one should you worry about?

For n = 10 the parts are 100, 1,000 and 5,000. The constant dominates and n² looks harmless.

So far that suggests ignoring n². Before you do, let the input grow.

## run: Watch the parts trade places
Read the last column. It shows how much of the total comes from n².

```python
print("n, n*n, 100n, share of n*n")
for n in [10, 100, 1000, 10_000, 100_000]:
    square, linear, fixed = n * n, 100 * n, 5000
    total = square + linear + fixed
    share = round(100 * square / total)
    print(n, square, linear, str(share) + "%")
```

## say: Keep the leader, drop the rest
At n = 10,000 the n² part is already 99% of the bill. At 100,000 the other parts are rounding errors.

So two things get thrown away:

- **Smaller terms**, because the leader outgrows them.
- **Constant factors**, because they depend on the machine and on how you count. A phone that is 3 times faster divides the whole formula by 3. It never turns n² into n.

What is left is n². We write **O(n²)** and say "order n squared". Here `n²` is a *growth rate*, not a number of steps.

## quiz: Shrink the formula
A program takes 5n + 3n·n + 40 steps. What is its growth rate?

- ( ) O(8n²) :: Terms with different growth cannot be added like that, and the constant would be dropped anyway.
- (x) O(n²) :: 3n·n is the leader. The factor 3 goes, and 5n and 40 are swallowed.
- ( ) O(n) :: 5n has the bigger constant, but n² passes it as soon as n is above 1 or 2.

## say: What the letter O promises
"f(n) is O(g(n))" has an exact meaning. There is a constant `c` and a starting point `n₀` such that

**f(n) ≤ c · g(n) for every n ≥ n₀.**

It is an *upper* bound. After some point, f never rises above a scaled copy of g.

To prove that n² + 100n + 5,000 is O(n²), show a pair that works. With c = 2 you need n² ≥ 100n + 5,000, and that holds from n = 137 onward. One pair is enough. It need not be the smallest.

## fill: Test a promise
Return `True` if `f(n) <= c * g(n)` for every `n` from `n0` to `limit`. The functions are given as lists: `f[n]` is the value at `n`.

- hint: The promise covers `n0` itself, and also `limit`.
- hint: One broken value of n breaks the promise, so you may stop there.

```python
def holds(f, g, c, n0, limit):
    for n in range(n0, ___):
        if f[n] > ___:
            return False
    return True
```

```tests
entry = "holds"
cases = [
    (([5, 6, 7, 8, 9], [0, 1, 2, 3, 4], 3, 3, 4), True, "n + 5 <= 3n from n = 3"),
    (([5, 6, 7, 8, 9], [0, 1, 2, 3, 4], 3, 2, 4), False, "breaks at n = 2"),
    (([0, 1, 4, 9, 16], [0, 1, 2, 3, 4], 3, 0, 4), False, "squares escape at the end"),
    (([0, 1, 4, 9, 16], [0, 1, 2, 3, 4], 4, 0, 4), True, "equal at the limit"),
]
```

```solution
def holds(f, g, c, n0, limit):
    for n in range(n0, limit + 1):
        if f[n] > c * g[n]:
            return False
    return True
```

## lab: growth
Move the input size from 10 upwards and watch which bars leave the blue first. Find the first size where O(n²) needs minutes while O(n log n) is still instant. Then measure on this device: when n doubles, by how much does each line rise?

## say: Omega and Theta
O says "no faster growth than this". That makes some true statements useless: a program with n steps is also O(n²), and O(2ⁿ). Like saying a trip takes at most ten years.

Two more symbols fix that.

- **Ω(g)**, Omega: f grows *at least* as fast as g. A lower bound.
- **Θ(g)**, Theta: both at once. f is squeezed between two scaled copies of g.

n² + 100n + 5,000 is Θ(n²). It is O(n³) as well, but not Θ(n³).

In conversation people say "O" and mean Θ: the tightest bound they know. Do the same, and be ready to say which one you mean.

## quiz: True or useless?
A function looks at every element of a list exactly once. Which statement is **false**?

- ( ) Its running time is O(n²) :: True, though not tight. An upper bound may be far above the real cost.
- ( ) Its running time is Ω(1) :: True and weak. It certainly takes at least a constant number of steps.
- (x) Its running time is Ω(n²) :: False. That would claim the cost grows at least as fast as n², and n steps do not.
- ( ) Its running time is Θ(n) :: True. This is the tight statement.

## predict: Read the loops
How many steps for n = 1,000, and what growth is it?

```python
n = 1000
steps = 0
for i in range(n):
    for j in range(5):
        steps += 1
for k in range(300):
    steps += 1
print(steps)
```

- ( ) 1000000 :: Nested loops are not automatically n². The inner one runs 5 times whatever n is.
- (x) 5300 :: 5n + 300 steps, which is O(n). A loop of fixed length is a constant factor.
- ( ) 1500000 :: That multiplies all three loops. The last one stands after the others, so it adds.

## key: The question behind the symbol
Do not ask "how many steps". Ask **"if the input doubles, what happens to the work?"**

Same: O(1). One more step: O(log n). Double: O(n). A bit more than double: O(n log n). Four times: O(n²). Squared: O(2ⁿ).

## order: Measure the doubling
Build a program that prints how the work of a pair loop grows each time `n` doubles. Its output should settle near 4.

```python
def steps(n):
    return n * (n - 1) // 2
n = 10
for _ in range(5):
    before = steps(n)
    after = steps(2 * n)
    print(n, round(after / before, 2))
    n *= 2
```

```distract
    after = 2 * steps(n)
    n += 2
```

## write: Where the slow one starts to lose
Program A needs `n * n` steps. Program B needs `per_item * n + setup` steps. For small inputs A may be cheaper.

Return the smallest n ≥ 1 at which A needs **more** steps than B.

- hint: Try n = 1, 2, 3, ... and stop at the first one that satisfies the condition.
- hint: A `while` loop whose condition says "A is still no worse than B" ends exactly at the answer.

```python
def crossover(per_item, setup):
    pass
```

```tests
entry = "crossover"
cases = [((1, 0), 2, "equal at 1"), ((100, 0), 101), ((0, 0), 1, "B is free"), ((10, 100), 17), ((100, 5000), 137, "the bill from the start")]
```

```solution
def crossover(per_item, setup):
    n = 1
    while n * n <= per_item * n + setup:
        n += 1
    return n
```

## say: What Big O hides
Big O speaks about *large enough* n. Your crossover function shows where that begins.

For 20 items, an O(n²) program with tiny steps can beat an O(n log n) one with heavy steps. Two O(n) programs can differ by a factor of 50, for example a Python loop against a built-in that runs in C.

Use Big O to choose the algorithm. Use a stopwatch to choose between algorithms with the *same* growth.

## recall: Why may constant factors be dropped in Big O?
They depend on the machine and on what you call a step, and no constant factor can change which of two different growth rates wins for large n.

## recall: What exactly must you show to prove f(n) is O(g(n))?
One constant c and one starting point n₀ so that f(n) ≤ c · g(n) for every n ≥ n₀. They do not have to be the smallest possible.

## recall: A loop over n items contains a loop that always runs 26 times. What is the growth, and why?
O(n). The inner loop does not depend on n, so it is a constant factor of 26.

## recall: Why is "this algorithm is O(n²)" not proof that it is slow?
O is an upper bound. A linear algorithm is O(n²) too. To claim it is slow you need a lower bound: Ω(n²), or Θ(n²).

## recall: When can an O(n²) program beat an O(n log n) one?
When n is small, below the crossover point, where the constant factors and lower terms still dominate.
