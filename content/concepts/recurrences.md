---
id: recurrences
claim: To price a recursion, draw its tree and ask which level pays: the top, the bottom, or all of them equally.
minutes: 28
---
## say: Counting steps when there is no loop
A loop shows you how often it runs. A recursive function does not. What does this cost?

```python
def work(n):
    if n <= 1:
        return 1
    return work(n // 2) + work(n // 2) + n
```

Call the cost T(n). Reading the code gives a sentence about T: "two calls of half the size, plus my own work".

If that own work is n steps:

**T(n) = 2 · T(n/2) + n, and T(1) = 1.**

An equation that defines T by smaller values of T is a **recurrence**. Solving it means getting rid of the T on the right.

## predict: Unfold it by hand
Work it out for n = 8 before you choose. T(2) = 2 · 1 + 2 = 4.

```python
def T(n):
    if n <= 1:
        return 1
    return 2 * T(n // 2) + n

print(T(8))
```

- (x) 32 :: T(2) = 4, T(4) = 2 · 4 + 4 = 12, T(8) = 2 · 12 + 8 = 32. That is 8 × 4: four levels of 8.
- ( ) 24 :: That is 8 × 3, the own work on three levels. The 8 calls of size 1 at the bottom cost 1 each as well.
- ( ) 16 :: That counts one recursive call instead of two.

## say: Draw the tree
Write each call as a box with its **own** work inside, without the work of its children.

```python
#  level 0:         8              = 8
#  level 1:     4       4          = 8
#  level 2:   2   2   2   2        = 8
#  level 3:  1 1 1 1 1 1 1 1       = 8
```

Now add up **by level**. Every level costs 8, because the pieces halve while their number doubles.

There are log₂ 8 + 1 = 4 levels. For general n: n per level, log₂ n + 1 levels, so **T(n) = n log₂ n + n**, which is O(n log n).

## run: The three kinds of tree
The number of children and the size of the pieces decide how the levels compare. Look at the sums from top to bottom.

```python
def levels(n, a, b, d):
    # own work per level of T(n) = a * T(n/b) + n^d
    calls = 1
    out = []
    while n >= 1:
        out.append(calls * n ** d)
        calls *= a
        n //= b
    return out

print("top heavy   ", levels(64, 2, 2, 2))
print("balanced    ", levels(64, 2, 2, 1))
print("bottom heavy", levels(64, 4, 2, 1))
```

## say: Who pays?
Three patterns, and nothing else can happen while the level sums change by a constant factor.

**Top heavy.** The sums shrink quickly: 4096, 2048, 1024, ... Together they are less than twice the first. The root dominates, and the total is O(own work of the root).

**Balanced.** All levels cost the same. The total is one level times the number of levels, so you gain a factor log n.

**Bottom heavy.** The sums grow: 64, 128, 256, ... The last level dominates, and the total is O(number of leaves).

## say: How many leaves?
With a children per call and pieces of size n/b, the depth is log_b n. Each level multiplies the calls by a, so the bottom has a^(log_b n) calls.

The same number can be written as **n^(log_b a)**. This form is more useful, because it is a power of n.

- a = 2, b = 2: n¹ leaves
- a = 4, b = 2: n² leaves
- a = 3, b = 2: n^1.585 leaves
- a = 1, any b: n⁰ = 1 leaf

The exponent log_b a answers "how many times must I multiply b by itself to get a?"

## key: The master theorem
T(n) = a · T(n/b) + Θ(n^d). Compare d with e = log_b a, the exponent of the leaves.

d > e: the root wins, Θ(n^d).

d = e: a tie, Θ(n^d · log n).

d < e: the leaves win, Θ(n^e).

## quiz: Binary search
One call of half the size, plus a constant amount of work: T(n) = T(n/2) + 1. What is it?

- ( ) Θ(n) :: That would need a leaf for every item. With a = 1 there is one chain of calls and a single leaf.
- (x) Θ(log n) :: a = 1, b = 2, d = 0 and e = log₂ 1 = 0. A tie, so n⁰ · log n.
- ( ) Θ(1) :: The own work is constant, but it is paid on each of log n levels.
- ( ) Θ(n log n) :: That is two calls with n own work.

## fill: Let the theorem answer
Return `"root"`, `"tie"` or `"leaves"` for T(n) = a · T(n/b) + n^d. Avoid logarithms, which round: comparing d with log_b a is the same as comparing b^d with a.

- hint: If d > log_b a, raise b to both sides: b^d > a.
- hint: b^d is the factor by which the own work shrinks per level, a is the factor by which the calls grow.

```python
def who_pays(a, b, d):
    shrink = ___
    if shrink > a:
        return ___
    if shrink == a:
        return "tie"
    return ___
```

```tests
entry = "who_pays"
cases = [((2, 2, 1), "tie", "merge sort"), ((1, 2, 0), "tie", "binary search"), ((2, 2, 2), "root"), ((4, 2, 1), "leaves"), ((3, 2, 1), "leaves", "Karatsuba"), ((1, 2, 1), "root", "n + n/2 + n/4 + ..."), ((8, 2, 3), "tie")]
```

```solution
def who_pays(a, b, d):
    shrink = b ** d
    if shrink > a:
        return "root"
    if shrink == a:
        return "tie"
    return "leaves"
```

## quiz: Throwing half away
A method looks at all n items, then continues with one half and forgets the other: T(n) = T(n/2) + n. What does it cost?

- ( ) O(n log n), since there are log n levels :: The levels do not cost the same. The second is half as expensive as the first.
- ( ) O(log n), like binary search :: Binary search does constant work per level. Here the first level alone costs n.
- (x) O(n) :: n + n/2 + n/4 + ... stays below 2n. The root dominates.

## say: When the theorem does not apply
It needs a pieces of the **same** size n/b, with a and b constant. These do not fit:

- **T(n) = T(n − 1) + n.** Subtracting, not dividing. Unfold it: n + (n − 1) + ... + 1 = O(n²).
- **T(n) = 2 · T(n − 1) + 1.** Doubling n times: O(2ⁿ).
- **T(n) = T(n/3) + T(2n/3) + n.** Unequal pieces. The tree still helps: no level costs more than n, and the longest path has log₁.₅ n levels, so O(n log n).
- **T(n) = 2 · T(n/2) + n log n.** n log n is not a power n^d, it only lies slightly above n¹. The tree gives O(n log² n).

The theorem is a shortcut. The tree always works.

## lab: recursion
Compare Factorial, which calls itself once on n − 1, with Halving, which calls itself twice on half the size. Use the same n for both and note the depth and the number of calls. Then predict both numbers for a larger n before you change it.

## watch: Fibonacci pays at the bottom
Each call makes two calls that are only slightly smaller. Watch how often `fib(1)` is computed.

```python
def fib(n):
    if n < 2:
        return n
    return fib(n - 1) + fib(n - 2)

print(fib(5))
```

## predict: How many calls?
For the same function, what does the counter show?

```python
calls = 0

def fib(n):
    global calls
    calls += 1
    if n < 2:
        return n
    return fib(n - 1) + fib(n - 2)

fib(10)
print(calls)
```

- ( ) 11 :: There are 11 different arguments, 0 to 10, but most of them are computed many times.
- ( ) 1023 :: That is a full binary tree of 10 levels. The branches through n − 2 end earlier, so 2ⁿ is only an upper bound.
- (x) 177 :: The calls follow the recurrence C(n) = C(n − 1) + C(n − 2) + 1 and grow by a factor of about 1.6 per step.

## write: Evaluate any recurrence
Return the exact value of T(n) = a · T(n // b) + n^d with T(0) = 0 and T(1) = 1. Use it to check your answers: double n and look at the ratio.

- hint: The function has the same shape as the equation.
- hint: Do not make a separate recursive calls. All of them return the same number, so call once and multiply.

```python
def T(n, a, b, d):
    pass
```

```tests
entry = "T"
cases = [((8, 2, 2, 1), 32), ((1, 2, 2, 1), 1, "base"), ((0, 3, 2, 1), 0, "empty"), ((1024, 1, 2, 0), 11, "binary search"), ((64, 4, 2, 1), 8128, "leaves win"), ((10**6, 3, 2, 1), 5178016663, "large")]
```

```solution
def T(n, a, b, d):
    if n <= 1:
        return n
    return a * T(n // b, a, b, d) + n ** d
```

## order: Halve instead of subtract
Two ways to compute 2ⁿ by recursion. T(n) = T(n − 1) + 1 is O(n). Build the version with T(n) = T(n/2) + 1. The single recursive call is what makes it O(log n).

```python
def power_of_two(n):
    if n == 0:
        return 1
    half = power_of_two(n // 2)
    if n % 2 == 0:
        return half * half
    return half * half * 2
print(power_of_two(10))
```

```distract
    return power_of_two(n // 2) * power_of_two(n // 2)
    if n == 1:
```

## say: One call or two
In the last exercise, writing `power_of_two(n // 2) * power_of_two(n // 2)` gives the same result. The recurrence becomes T(n) = 2 · T(n/2) + 1. Now a = 2 and d = 0, so the leaves win: O(n).

One repeated call turned O(log n) into O(n). When you read recursive code, count the calls first, then how much smaller they are, then the work outside them. Those three numbers are the recurrence.

Watch for hidden own work too. A slice such as `nums[:mid]` costs n/2, even though it looks like part of the call.

## recall: How do you read a recurrence from code?
Count the recursive calls (a), see how large their inputs are (n/b or n − 1), and add the work done outside the calls, including slices.

## recall: What decides the three cases of the master theorem?
Whether the cost per level shrinks, stays equal or grows from the root to the leaves. That is b^d compared with a.

## recall: Solve T(n) = 2T(n/2) + n without the theorem.
Draw the tree. Level k has 2ᵏ calls of size n/2ᵏ, so each level costs n. There are about log₂ n levels, so the total is O(n log n).

## recall: Name two recurrences for which the master theorem is useless, and what to do.
T(n) = T(n − 1) + n, because it subtracts, and T(n) = T(n/3) + T(2n/3) + n, because the pieces differ. Unfold the equation or add up the levels of the tree.

## recall: Why is T(n) = T(n/2) + n only O(n) although it has log n levels?
Each level costs half of the one above. n + n/2 + n/4 + ... is below 2n, so the root dominates.
