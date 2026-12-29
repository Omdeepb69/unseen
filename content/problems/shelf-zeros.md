---
id: shelf-zeros
title: Zeros on the shelf label
level: 2
concepts: [number-theory, combinatorics]
lookalikes: [dp-1d, prefix-sums, bits]
tier: interview
minutes: 18
signature: def shelf_zeros(books: int) -> int:
tell: You are asked about the end of a gigantic number, not about the number itself.
transfer: false
related: [cell-growth]
---
# Statement
A library prints on each shelf in how many different orders its books could stand. For 5 books that is 5 × 4 × 3 × 2 × 1 = 120.

The label printer writes the trailing zeros in small print, so it needs to know how many there are. 120 has one trailing zero.

Return the number of zeros at the end of the number of orders for `books` different books.

# Constraints
- 0 ≤ books ≤ 1,000,000,000

# Hints
1. For a billion books the number itself has over 8 billion digits. What creates a zero at the end?
2. A trailing zero is a factor of 10, and 10 is 2 × 5. Which of the two factors is rarer among 1, 2, 3, ..., n?
3. Every fifth number contributes one 5. What about 25, 50 and 125?
4. Count the multiples of 5, add the multiples of 25, add the multiples of 125, and so on.

# Coach
## What limits the number of trailing zeros?
- ( ) The number of 2s in the product :: Every second number has a 2, so they are never in short supply.
- (x) The number of 5s in the product :: Each zero needs one 2 and one 5. Only every fifth number has a 5, so the 5s run out first.
- ( ) The number of multiples of 10 :: That misses 5 × 2 and 15 × 4. For 5 books there is no multiple of 10, but there is one zero.

## How many zeros does 25! have?
- ( ) 5 :: The multiples of 5 up to 25 are five numbers, but 25 = 5 × 5 contributes two.
- (x) 6 :: One each from 5, 10, 15 and 20, and two from 25.
- ( ) 2 :: That counts the multiples of 10 only.

## Why does the loop over 5, 25, 125, ... need so few rounds?
- (x) The divisor grows by a factor of 5 each time :: Only 12 powers of 5 lie below a billion. That is a logarithm.
- ( ) Because most numbers have no 5 :: True, but we never look at the individual numbers.
- ( ) Because we stop at the square root :: That rule is for finding divisors. Here all powers of 5 up to n count.

# Brute
time: O(n²) or worse, the product has O(n log n) digits
space: O(n log n)
Multiply all numbers together, then divide by 10 as long as nothing is left over. The product becomes enormous, and every single multiplication has to go through all of its digits.

```python
def shelf_zeros(books):
    orders = 1
    for i in range(2, books + 1):
        orders *= i
    zeros = 0
    while orders % 10 == 0:
        orders //= 10
        zeros += 1
    return zeros
```

# Optimal
time: O(log n)
space: O(1)
Count how many 5s the product contains. ⌊n/5⌋ numbers have at least one 5. ⌊n/25⌋ of them have a second one, ⌊n/125⌋ a third. Dividing n by 5 again and again produces these counts one after the other.

```python
def shelf_zeros(books):
    fives = 0
    while books:
        books //= 5        # multiples of 5, of 25, of 125, ...
        fives += books
    return fives
```

# Idiomatic
time: O(log n)
space: O(log n)
The same as a sentence: the zeros of n! are ⌊n/5⌋ plus the zeros of ⌊n/5⌋!. It holds because taking one 5 out of each of the numbers 5, 10, 15, ... leaves 1, 2, 3, ..., ⌊n/5⌋.

```python
def shelf_zeros(books):
    if books < 5:
        return 0
    return books // 5 + shelf_zeros(books // 5)
```

# Correctness
The number of trailing zeros of a number is min(a, b), where 2ᵃ and 5ᵇ are the highest powers of 2 and 5 that divide it. In n!, a = ⌊n/2⌋ + ⌊n/4⌋ + ... and b = ⌊n/5⌋ + ⌊n/25⌋ + ... Each term of the first sum is at least as large as the matching term of the second, so b is the minimum.

b is counted correctly: a number that contains exactly k factors of 5 is a multiple of 5, 25, ..., 5ᵏ, so it is counted k times.

# Wrong turns
- Returning ⌊n/5⌋. It is right up to 24 and wrong from 25 on.
- Computing the factorial and converting it to text. Besides the time, Python refuses by default to convert numbers with more than 4,300 digits.
- Counting how many numbers end in 0. Five books have one zero without any multiple of 10.

# Interview
- How many trailing zeros does n! have in base 12? => 12 = 2² × 3. Count the 2s and the 3s, halve the number of 2s, and take the smaller result.
- What is the smallest n whose factorial has at least z zeros? => The count never falls as n grows, so binary search on n with this function as the test.
- Can a factorial have exactly 5 trailing zeros? => No. 24! has 4 and 25! has 6. The 25 brings two at once.

# Edge cases
- 0 books: one possible order, so no zeros
- 4 and 5 books: the first zero appears
- 24 and 25 books: the count jumps by 2

# Bug
tag: overcounting
Counting the multiples of 5 only once misses the second 5 in 25, 50, 75 and so on. The small examples pass, and the first wrong answer appears at 25.

```python
def shelf_zeros(books):
    return books // 5
```

# Tests
```tests
entry = "shelf_zeros"
examples = [
    ((5,), 1, "120 ends in one zero"),
    ((12,), 2, "479001600"),
    ((25,), 6, "25 brings two fives"),
]
edges = [((0,), "zero"), ((4,), "boundary"), ((24,), "boundary"), ((125,), "three fives"), ((625,), "four fives")]
def gen(rng):
    return (rng.randint(0, 160),)
def big(rng, n):
    return (n,)
sizes = [2000, 50000, 200000]
```
