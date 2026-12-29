---
id: matrix-power
claim: If every step is the same linear step, you can double the step instead of repeating it.
minutes: 26
---
## say: The 10¹⁸th Fibonacci number
Each Fibonacci number is the sum of the two before it. A loop with two variables finds the n-th one in n steps.

For n = 1,000,000,000,000,000,000 that loop would run for thousands of years, even when you keep every number small by reducing it modulo 1,000,000,007 as in [[modular]].

But the loop does **exactly the same thing** in every round. In [[modular]] you computed a¹³ without 13 multiplications, by squaring. Can you square a loop body?

## say: Who needs this
"Can you compute Fibonacci in O(log n)?" is an occasional follow-up question in interviews. Knowing that the answer is matrix power, and being able to write a 2 × 2 version, is plenty.

The general method is for contests: counting problems with a tiny state and an enormous n. The sign is a DP with a constant number of states and n up to 10¹⁸.

## say: One step, written as a table
Keep the pair (a, b) of two neighbouring Fibonacci numbers. One step turns it into (b, a + b):

- new a = **0**·a + **1**·b
- new b = **1**·a + **1**·b

The four coefficients describe the step completely. Written as rows, they are the matrix `[[0, 1], [1, 1]]`.

This works because every new value is a sum of old values times **constants**. Such a step is called linear.

## predict: Two steps at once
Apply the step twice to letters: (a, b) → (b, a + b) → (a + b, a + 2b). What are the coefficients of the double step?

```python
def double(a, b):
    a, b = b, a + b
    a, b = b, a + b
    return a, b

col_a = double(1, 0)      # coefficients of a
col_b = double(0, 1)      # coefficients of b
print([[col_a[0], col_b[0]], [col_a[1], col_b[1]]])
```

- ( ) [[0, 2], [2, 2]] :: Doubling every coefficient means applying the step once and doubling the result.
- ( ) [[0, 1], [1, 1]] :: That is the single step.
- (x) [[1, 1], [1, 2]] :: Two linear steps give one linear step. The double step fits in the same small table.

## say: Multiplying matrices means chaining steps
First apply step B, then step A. What does the combined table contain?

Row i of A says how the new value i is mixed from the values after B. Each of those is mixed from the old values. Follow old value j through every middle value k:

C[i][j] = A[i][0]·B[0][j] + A[i][1]·B[1][j] + ...

That sum is matrix multiplication. You do not have to accept it as a rule: it is what happens when you substitute one step into another.

Chaining is **associative**: grouping does not matter. So step⁸ = (step⁴)², and fast exponentiation works word for word.

## watch: Power by squaring, with tables
The same loop as for numbers. `result` starts as the step that changes nothing.

```python
def mul(A, B):
    (a, b), (c, d) = A
    (e, f), (g, h) = B
    return [[a * e + b * g, a * f + b * h],
            [c * e + d * g, c * f + d * h]]

def power(M, n):
    result = [[1, 0], [0, 1]]     # changes nothing
    while n > 0:
        if n % 2 == 1:
            result = mul(result, M)
        M = mul(M, M)
        n //= 2
    return result

print(power([[0, 1], [1, 1]], 10))
```

## quiz: Reading the result
The power for n = 10 is `[[34, 55], [55, 89]]`. The start pair is (F₀, F₁) = (0, 1). Where is F₁₀?

- (x) At the top right, 55 :: The new a is 34·0 + 55·1 = 55. The start pair picks out the second column.
- ( ) At the bottom right, 89 :: That is the new b, which is F₁₁.
- ( ) At the top left, 34 :: That is multiplied by F₀ = 0. It equals F₉.

## order: Any size, any modulus
Matrix product for square lists of lists, in idiomatic Python. `zip(*B)` yields the columns of B.

```python
def mat_mul(A, B, mod):
    cols = list(zip(*B))
    return [
        [sum(x * y for x, y in zip(row, col)) % mod
         for col in cols]
        for row in A
    ]
print(mat_mul([[1, 2], [3, 4]], [[5, 6], [7, 8]], 1000))
```

```distract
        [sum(x * y for x, y in zip(row, col)) % mod
         for row in cols]
    cols = list(zip(B))
```

## say: Building the matrix for a problem
Decide which values the next step needs. They form the state. Then write one row per new value.

Example: t(n) = t(n−1) + 2·t(n−3) + 5. The state must hold the last three values, and the constant 5 needs an entry that is always 1:

state = (t(n−1), t(n−2), t(n−3), 1)

- new t(n−1) = 1, 0, 2, 5
- new t(n−2) = 1, 0, 0, 0
- new t(n−3) = 0, 1, 0, 0
- the constant: 0, 0, 0, 1

The rows in the middle only pass values along.

## quiz: Which step does not fit?
For which recurrence is there **no** such matrix?

- ( ) f(n) = 3·f(n−1) − f(n−2) :: Constant coefficients, negative ones included. The state is the last two values.
- (x) f(n) = f(n−1) · f(n−2) :: Two state values are multiplied with each other. That is not a sum of constants times values.
- ( ) f(n) = f(n−1) + n :: Add n and the constant 1 to the state. Then n + 1 is itself a linear step.

## key: The condition
The next state must be a fixed linear combination of the current one. Then n steps are one matrix to the power n.

With k values in the state the cost is O(k³ · log n). This beats the plain loop, O(k · n) or better, only when k is small and n is enormous.

## fix: Everything is one
This returns the n-th Fibonacci number modulo `mod`, with F(0) = 0. All results are wrong. The multiplication is correct.

- hint: What should the result be for n = 0, before anything is multiplied?
- hint: Which number plays this role when multiplying numbers, and which matrix leaves every pair unchanged?
- hint: Ones on the diagonal, zeros elsewhere.

```python
def fib(n, mod):
    def mul(A, B):
        return [[sum(A[i][k] * B[k][j] for k in (0, 1)) % mod
                 for j in (0, 1)] for i in (0, 1)]

    result = [[1, 1], [1, 1]]
    step = [[0, 1], [1, 1]]
    while n:
        if n % 2:
            result = mul(result, step)
        step = mul(step, step)
        n //= 2
    return result[0][1]
```

```tests
entry = "fib"
cases = [((10, 1000), 55), ((0, 1000), 0, "no step"), ((1, 1000), 1), ((90, 10**9 + 7), 2880067194370816120 % (10**9 + 7)), ((10**18, 10), 5, "huge: last digit")]
```

```solution
def fib(n, mod):
    def mul(A, B):
        return [[sum(A[i][k] * B[k][j] for k in (0, 1)) % mod
                 for j in (0, 1)] for i in (0, 1)]

    result = [[1, 0], [0, 1]]
    step = [[0, 1], [1, 1]]
    while n:
        if n % 2:
            result = mul(result, step)
        step = mul(step, step)
        n //= 2
    return result[0][1]
```

## write: No two a's side by side
Count the strings of length `n` over the letters a, b, c in which the letter `a` never stands next to another `a`. Return the count modulo 1,000,000,007. n can be 10¹⁸.

For n = 2 there are 9 strings, and only `aa` is forbidden, so the answer is 8.

- hint: What must you know about a string to decide which letters may follow? Only whether it ends in a.
- hint: State: x = strings ending in a, y = the others. New x = y. New y = 2x + 2y.
- hint: Start with the empty string, which does not end in a: x = 0, y = 1. Raise the matrix to the power n.

```python
MOD = 1_000_000_007

def count_strings(n):
    pass
```

```tests
entry = "count_strings"
cases = [((2,), 8), ((1,), 3), ((0,), 1, "empty string"), ((3,), 22), ((4,), 60)]
def big(rng, n): return (n,)
sizes = [10**6, 10**12, 10**18]
```

```solution
MOD = 1_000_000_007

def count_strings(n):
    def mul(A, B):
        cols = list(zip(*B))
        return [[sum(x * y for x, y in zip(r, c)) % MOD
                 for c in cols] for r in A]

    result = [[1, 0], [0, 1]]
    step = [[0, 1], [2, 2]]
    while n:
        if n % 2:
            result = mul(result, step)
        step = mul(step, step)
        n //= 2
    return (result[0][1] + result[1][1]) % MOD
```

## say: Two useful relatives
**Counting walks.** If A[i][j] is the number of roads from i to j, then row i, column j of Aⁿ is the number of ways to go from i to j in exactly n moves. The middle stop k in the product is the last town before the end.

**Fast doubling.** For Fibonacci alone, F(2k) = F(k)·(2·F(k+1) − F(k)) and F(2k+1) = F(k)² + F(k+1)². Same number of rounds, fewer multiplications.

In Python, a 2 × 2 power with n = 10¹⁸ takes well under a millisecond. For k = 50 one product costs 125,000 multiplications, and 60 rounds take over a second.

## recall: What must be true of a recurrence before matrix exponentiation applies?
Each new state value is a sum of old state values times constants. The constants are the same at every step. Products of state values do not fit.

## recall: Why does matrix multiplication describe doing one step after another?
Entry (i, j) of A·B adds up, over all middle values k, how much j feeds k in the first step times how much k feeds i in the second. That is substitution of one step into the other.

## recall: Why may you square the step instead of repeating it?
Chaining steps is associative, so step⁸ equals (step⁴)². Each squaring doubles the number of steps, so n steps need about log₂ n rounds.

## recall: What does it cost, and when is the plain loop better?
O(k³ log n) for k state values. If n is small enough to loop over, about ten million, the plain DP is easier and often faster.

## recall: How do you handle a constant term, such as +5, in the recurrence?
Add an entry to the state that is always 1, with a row that keeps it at 1, and put the 5 as its coefficient.
