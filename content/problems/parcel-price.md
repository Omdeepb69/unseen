---
id: parcel-price
title: The parcel counter
level: 1
concepts: [conditions]
tier: core
minutes: 8
signature: program
tell: One number decides which of a few cases applies, so a chain of conditions is enough.
---
# Statement
A counter charges by weight. The program reads one whole number, the weight of a parcel in grams, and prints one word.

- up to 500 grams: `small`
- up to 2000 grams: `medium`
- up to 10000 grams: `large`
- anything heavier: `refused`

A weight of 0 or less is a mistake at the scale. Print `error`.

# Constraints
- The input is one whole number between −10,000 and 1,000,000

# Hints
1. How many different answers are there? That is how many branches you need.
2. Which question should come first, so that the later ones can take it for granted?
3. If you have already ruled out weights of 0 or less and weights up to 500, what do you know about the number when you ask "is it at most 2000"?

# Coach
## The weight is exactly 500. What should be printed?
- (x) small :: "Up to 500" includes 500, so the comparison is <= and not <.
- ( ) medium :: That would be right for "less than 500". Read limits word by word: they are where most mistakes sit.
- ( ) error :: Only 0 and below are errors.

## You test `weight <= 10000` first. What goes wrong?
- ( ) Nothing, the order does not matter :: With elif only the first true branch runs, so the order decides.
- (x) A parcel of 300 grams is called large :: 300 is also at most 10000. The first true test wins, so the tightest limit has to come first.
- ( ) Heavy parcels are called large :: Those fail this test and move on correctly.

## After `if weight <= 0`, do you need `elif 0 < weight <= 500`?
- ( ) Yes, otherwise negative weights slip through :: They were caught by the first branch and never reach this one.
- (x) No, `elif weight <= 500` is enough :: An elif runs only when everything before it was false. You already know that the weight is above 0.
- ( ) Yes, Python requires both ends :: Python accepts either form.

# Brute
time: O(1)
space: O(1)
Write every case with both of its limits. This is correct, but each limit is written twice, and two copies can drift apart.

```python
weight = int(input())
if weight <= 0:
    print("error")
if 0 < weight <= 500:
    print("small")
if 500 < weight <= 2000:
    print("medium")
if 2000 < weight <= 10000:
    print("large")
if weight > 10000:
    print("refused")
```

# Optimal
time: O(1)
space: O(1)
One chain, from the smallest limit to the largest. Each branch relies on the ones above it having failed, so every limit appears once.

```python
weight = int(input())
if weight <= 0:
    print("error")
elif weight <= 500:
    print("small")
elif weight <= 2000:
    print("medium")
elif weight <= 10000:
    print("large")
else:
    print("refused")
```

# Correctness
A branch runs only if all tests above it were false. So when `weight <= 2000` is reached, the weight is known to be more than 500. The branches cover every number, because the last one has no condition, and no number fits two of them.

# Wrong turns
- Using `<` where the statement says "up to". 500 would then be medium.
- Starting with the largest limit. Every small parcel would be called large.
- Comparing the text from `input()` with a number. Convert it with `int` first.

# Interview
- What if there were 200 price bands? => Keep the limits in a sorted list and look the band up. Code that repeats itself 200 times cannot be checked by eye.

# Edge cases
- Exactly on a limit: 500, 2000, 10000.
- One gram above a limit.
- 0 and negative numbers.

# Bug
tag: off-by-one
Every comparison uses `<`. A parcel that weighs exactly the limit lands one band too high. "Up to" includes the limit itself.

```python
weight = int(input())
if weight <= 0:
    print("error")
elif weight < 500:
    print("small")
elif weight < 2000:
    print("medium")
elif weight < 10000:
    print("large")
else:
    print("refused")
```

# Tests
```tests
kind = "program"
cases = [("300", "small"), ("500", "small", "boundary"), ("501", "medium", "boundary"), ("2000", "medium", "boundary"),
         ("10000", "large", "boundary"), ("10001", "refused", "boundary"), ("0", "error", "zero"), ("-20", "error", "negatives"), ("7000", "large")]
```
