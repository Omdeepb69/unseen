---
id: logarithms
claim: A logarithm counts how often you can halve something before nothing is left to halve. For a billion, that is 30.
minutes: 18
---
## say: A guessing game
I think of a number from 1 to 1,000. You guess, and I say "higher", "lower" or "yes".

Guessing 1, 2, 3, ... may take 1,000 tries. Guess the middle, 500, and whatever I answer, half of the numbers are gone.

How many guesses do you need if every guess halves what is left? Try to estimate it for 1,000 before you read on. Then for 1,000,000.

## run: Count the halvings
Run it, then add your own numbers to the list.

```python
def halvings(n):
    count = 0
    while n > 1:
        n //= 2
        count += 1
    return count

for n in [8, 1000, 1_000_000, 1_000_000_000]:
    print(n, "->", halvings(n))
```

## say: The name for that count
The number of times you can halve n before reaching 1 is the **logarithm of n to base 2**, written log₂ n.

It is also the answer to the opposite question: how often must you *double* 1 to reach n? Since 2¹⁰ = 1,024, about 10 doublings reach a thousand.

Three values to remember:

- log₂ 1,000 ≈ 10
- log₂ 1,000,000 ≈ 20
- log₂ 1,000,000,000 ≈ 30

Each factor of 1,000 adds 10. For values that are not powers of two, `n //= 2` counts the logarithm rounded down.

## quiz: Twice as much data
A method that halves needs 20 steps for 1,000,000 items. How many for 2,000,000?

- ( ) 40 :: That would be proportional growth. The first halving already takes you back to 1,000,000.
- (x) 21 :: One extra halving brings 2,000,000 down to 1,000,000. From there it is the old problem.
- ( ) 400 :: Squaring the steps belongs to nested loops, not to halving.

## watch: The guessing game itself
Step through the search for 11 among 0 to 15. Compare the gap between `lo` and `hi` after each round.

```python
def guesses(target, lo, hi):
    count = 1
    while True:
        mid = (lo + hi) // 2
        if mid == target:
            return count
        if mid < target:
            lo = mid + 1
        else:
            hi = mid - 1
        count += 1

print(guesses(11, 0, 15))
```

## predict: Doubling is halving in reverse
How often does the loop run?

```python
size = 1
rounds = 0
while size < 100:
    size *= 2
    rounds += 1
print(rounds, size)
```

- (x) 7 128 :: 2⁷ = 128 is the first power of two that is not below 100.
- ( ) 6 64 :: 64 is still below 100, so the loop runs once more.
- ( ) 50 100 :: That is what adding 2 would do. Multiplying gets there much sooner.

## key: How to spot a logarithm
If a loop **divides or multiplies** its variable by a constant, it runs O(log n) times. If it **adds or subtracts** a constant, it runs O(n) times.

## quiz: Does the base matter?
One method cuts the data to a half in each step, another to a tenth. Why do both get called O(log n) without naming a base?

- ( ) Because both take the same number of steps :: They do not. For a million it is 20 steps against 6.
- ( ) Because computers only work in base 2 :: The growth rate has nothing to do with how numbers are stored.
- (x) Because changing the base only multiplies by a constant :: log₂ n = log₁₀ n × 3.32 for every n. A constant factor disappears in Big O.

## fix: How many digits?
This should return how many decimal digits a whole number n ≥ 0 has. That count is a logarithm to base 10. One input gives a wrong answer.

- hint: Try the smallest inputs by hand: 0, 1, 9, 10.
- hint: How many digits does 0 have when you write it down, and how often does the loop run for it?

```python
def digits(n):
    count = 0
    while n > 0:
        n //= 10
        count += 1
    return count
```

```tests
entry = "digits"
cases = [((7,), 1), ((10,), 2, "boundary"), ((999,), 3), ((1000,), 4, "boundary"), ((0,), 1, "zero"), ((123456789012,), 12)]
```

```solution
def digits(n):
    count = 1
    while n >= 10:
        n //= 10
        count += 1
    return count
```

## say: n log n
Many good algorithms do about n steps on each of log n levels. Sorting is the famous one. That is **O(n log n)**.

For n = 1,000,000 it means 20 × 1,000,000 = 20,000,000 steps. An O(n²) method would need 1,000,000,000,000.

So a logarithm in a formula is nearly free. O(n log n) behaves almost like O(n), and a factor of log n is seldom worth fighting for.

## lab: growth
Move the input size from 10 to 10,000,000. Compare how far the bars for log n, n and n log n travel. Which two stay close together, and which one hardly moves at all?

## order: Loop inside a halving loop
Build a program that counts the steps of a loop over n inside a loop that halves. For n = 16 it prints 80: 16 steps on each of 5 levels.

```python
def steps(n):
    count = 0
    size = n
    while size >= 1:
        for _ in range(n):
            count += 1
        size //= 2
    return count
print(steps(16))
```

```distract
        size -= 2
    while size > n:
```

## predict: A halving loop that is not n log n
Now the inner loop runs over `size`, which shrinks. How many steps for n = 16?

```python
count = 0
size = 16
while size >= 1:
    for _ in range(size):
        count += 1
    size //= 2
print(count)
```

- ( ) 80 :: That is the previous program, where every level costs 16.
- (x) 31 :: 16 + 8 + 4 + 2 + 1. Halving *work* adds up to less than 2n, so this is O(n), not O(n log n).
- ( ) 5 :: That counts the levels only, not the work on them.

## write: Folding paper
A sheet is `t` micrometres thick. Each fold doubles the thickness. Return the smallest number of folds after which it is at least `goal` micrometres thick. Both numbers are positive whole numbers.

- hint: No fold is needed if it is thick enough already.
- hint: Double in a loop and count. How many rounds can that take, even if `goal` is huge?

```python
def folds(t, goal):
    pass
```

```tests
entry = "folds"
cases = [((100, 100), 0, "already there"), ((100, 101), 1, "a little short"), ((1, 1024), 10), ((100, 384_400_000_000_000), 42, "to the Moon"), ((3, 1), 0, "thicker than needed")]
```

```solution
def folds(t, goal):
    count = 0
    while t < goal:
        t *= 2
        count += 1
    return count
```

## say: Python's own logarithms
`math.log2(n)` gives the exact logarithm as a decimal number. `n.bit_length()` gives the number of binary digits of a whole number, which is ⌊log₂ n⌋ + 1 for n ≥ 1.

Prefer `bit_length` or a loop for whole numbers. Decimal results are rounded: `math.log(1000, 10)` prints 2.9999999999999996, and turning that into a whole number gives 2 instead of 3.

A logarithm needs a positive number. log 0 is undefined, so treat 0 as a special case, as in the digits exercise.

## recall: What question does log₂ n answer?
How many times can n be halved before it reaches 1? Or the other way around: how many doublings take 1 to n?

## recall: Estimate log₂ of a thousand, a million and a billion.
About 10, 20 and 30. Each factor of 1,000 adds 10, because 2¹⁰ is close to 1,000.

## recall: Why does nobody write the base in O(log n)?
Logarithms to different bases differ only by a constant factor, and Big O ignores constant factors.

## recall: A loop halves `size` each round and does `size` steps inside. Why is it O(n) and not O(n log n)?
The work halves too: n + n/2 + n/4 + ... stays below 2n. You get n log n only if every level costs n.

## recall: Why is int(math.log(n, 10)) a risky way to count digits?
It works with rounded decimals, so exact powers such as 1000 can come out slightly too small. Divide in a loop, or use len(str(n)).
