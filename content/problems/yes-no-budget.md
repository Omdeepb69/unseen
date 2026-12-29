---
id: yes-no-budget
title: The yes or no budget
level: 2
concepts: [logarithms]
lookalikes: [combinatorics, greedy, dp-1d]
tier: core
minutes: 15
signature: def questions(counts: list[int]) -> int:
tell: Every yes or no answer can at best halve what is still possible, and the numbers are far too large to count down one by one.
related: []
---
# Statement
In a guessing game somebody secretly picks one of `n` cards. You may only ask questions that are answered with yes or no, and you ask as cleverly as possible. In the worst case you still need a certain number of questions to be sure.

You play several games. `counts` holds the number of cards in each. Return how many questions you must allow for **in total**, if every game goes as badly as it can.

A game with one card needs no question.

# Constraints
- 1 ≤ len(counts) ≤ 10,000
- 1 ≤ counts[i] ≤ 10¹⁸

# Hints
1. How many cards can you tell apart with one question? With two? With three?
2. After a question, the cards split into a yes group and a no group. Which split makes the worse group as small as possible?
3. You are looking for the smallest q with 2 to the power q at least n.

# Coach
## There are 100 cards. How many questions does the worst case need?
- ( ) 6 :: Six answers have only 2⁶ = 64 different outcomes. Two cards would share one.
- (x) 7 :: 2⁷ = 128 is at least 100, and halving 100 to 50, 25, 13, 7, 4, 2, 1 takes seven steps.
- ( ) 50 :: That would be a game in which each question removes only two cards.

## An odd number of cards, for example 13, cannot be halved. How do you count on?
- ( ) With 6, the smaller half :: The worst case leaves the larger group.
- (x) With 7, the larger half :: You are planning for the worst answer, so round up.
- ( ) With 6.5 :: There are no half cards, and rounding only at the end gives wrong results.

## A count can be 10¹⁸. What does that mean for the solution?
- ( ) Trying q = 1, 2, 3, ... is too slow :: At most 60 values are needed, because 2⁶⁰ is above 10¹⁸.
- (x) Removing one card at a time is impossible, halving is not :: 10¹⁸ steps never finish. 60 steps are nothing. That is the difference a logarithm makes.
- ( ) Python cannot hold such numbers :: Whole numbers in Python grow as needed.

# Brute
time: O(largest count)
space: O(1)
Raise the number of cards that can be told apart one at a time, and count a further question whenever a power of two is passed. The answer is right, but the work grows with the number itself instead of its logarithm.

```python
def questions(counts):
    total = 0
    for n in counts:
        q, power, card = 0, 1, 1
        while card < n:
            card += 1
            if card > power:
                power *= 2
                q += 1
        total += q
    return total
```

# Optimal
time: O(k · log n)
space: O(1)
Halve the group, rounding up, until one card is left. Every halving is one question. For k games with up to n cards that is at most 60 steps each.

```python
def questions(counts):
    total = 0
    for n in counts:
        while n > 1:
            n = (n + 1) // 2    # the worse answer
            total += 1
    return total
```

# Idiomatic
time: O(k)
space: O(1)
A whole number written in binary has about log₂ n digits. `(n - 1).bit_length()` is exactly the smallest q with 2^q ≥ n, with no rounding error. `math.log2` works with fractions and is wrong for some large values.

```python
def questions(counts):
    return sum((n - 1).bit_length() for n in counts)
```

# Correctness
**Enough.** Split n cards as evenly as possible. The larger group has ⌈n/2⌉ cards, whatever the answer is. Repeating this reaches one card after exactly the number of steps counted.

**Necessary.** q yes or no answers have at most 2^q different outcomes. With more than 2^q cards, two cards produce the same answers and cannot be told apart. So no way of asking does better than the smallest q with 2^q ≥ n, and halving reaches it.

# Wrong turns
- Rounding down with `n // 2`. For 3 cards it counts one question, but one question cannot separate three cards.
- `int(math.log2(n))`. For 5 cards that gives 2, and 3 are needed.
- `math.ceil(math.log2(n))` for huge numbers. For 2⁵³ + 1 the fraction is rounded away and the answer is one too small.

# Interview
- What if every question had three possible answers? => Each question divides by three at best. You need the smallest q with 3^q ≥ n.
- Where does this appear in real code? => Binary search. The lookup in a sorted list of n entries needs exactly this many comparisons in the worst case.

# Edge cases
- One card: no questions.
- Exact powers of two: 8 cards need 3 questions, 9 need 4.
- Numbers near 10¹⁸.

# Bug
tag: off-by-one
Halving rounds down, which assumes the more convenient answer. With 3 cards it leaves 1, but the other group has 2.

```python
def questions(counts):
    total = 0
    for n in counts:
        while n > 1:
            n = n // 2
            total += 1
    return total
```

# Tests
```tests
entry = "questions"
examples = [
    (([100],), 7, "2⁷ = 128 outcomes are enough, 64 are not"),
    (([8, 9, 1],), 7, "3 + 4 + 0"),
]
edges = [(([1],), "single"), (([2, 3, 4, 5],), "boundary"), (([1, 1, 1],), "all-equal"), (([1024, 1025, 1023],), "boundary")]
def gen(rng):
    return ([rng.randint(1, 300) for _ in range(rng.randint(1, 6))],)
def big(rng, n):
    return ([n] * 20,)
sizes = [100000, 1000000, 10000000]
```
