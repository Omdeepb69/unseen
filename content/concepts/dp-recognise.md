---
id: dp-recognise
claim: When many different pasts leave the same question behind, answer that question once and keep the answer.
minutes: 20
---
## say: Paying six with the fewest coins
A machine accepts coins worth 1, 3 and 4. You owe 6 and want to put in as few coins as possible.

A natural plan: always insert the largest coin that still fits. It is fast, it needs no memory, and it is how most people pay.

A method that commits to the best-looking choice at each step and never reconsiders is called **greedy**. Try it before you trust it.

## predict: Largest coin first
What does this print for an amount of 6?

```python
def pay(amount):
    used = []
    for coin in (4, 3, 1):
        while amount >= coin:
            used.append(coin)
            amount -= coin
    return used

print(pay(6))
```

- ( ) [3, 3] :: That is the best answer, two coins. The code never sees it, because it commits to the 4 first.
- (x) [4, 1, 1] :: The 4 looks best now but leaves 2, which only small coins can fill. Three coins instead of two.
- ( ) [4, 3] :: That pays 7. The loop checks that the coin still fits.

## say: If you cannot trust a rule, try everything
Taking the 4 was a guess. Without a proof that a guess is safe, try every first coin and let the rest be solved the same way:

- pay 1, then 5 remains
- pay 3, then 3 remains
- pay 4, then 2 remains

```python
def best(rest):
    if rest == 0:
        return 0
    return 1 + min(best(rest - c)
                   for c in (1, 3, 4) if c <= rest)
```

This is correct, because it considers every possible payment. It is also slow. Before fixing that, find out *why* it is slow.

## run: How often is the same question asked?
Run it, then change the amount to 12 and to 30.

```python
from collections import Counter

asked = Counter()

def best(rest):
    asked[rest] += 1
    if rest == 0:
        return 0
    return 1 + min(best(rest - c)
                   for c in (1, 3, 4) if c <= rest)

print("coins needed:", best(20))
print("calls:", sum(asked.values()))
print("different questions:", len(asked))
print("times we solved 'pay 5':", asked[5])
```

## quiz: Where does the waste come from?
Paying 1 then 3, paying 3 then 1, and paying 4 are three different pasts. Each leaves 2 to pay. What follows?

- (x) The best way to pay the remaining 2 is identical in all three, so it needs solving once :: The future depends only on what is left, not on how you got there. That is the whole reason a memo works.
- ( ) Two of the three pasts are redundant and can be deleted from the search :: They use different numbers of coins, so they still have to be compared. Only the work *after* them is shared.
- ( ) The coins should be sorted so that each combination is tried once :: That removes reorderings such as 1, 3 and 3, 1, but 4 and 1 + 3 would still both lead to 2.

## key: The two conditions
**Overlap:** different pasts lead to the same remaining question.

**Best parts make a best whole:** once you fix a choice, using the best answer to the remaining question is right.

When both hold, store answers. That is dynamic programming, and [[memoization]] is its first form.

## watch: Every question answered once
The memo holds one entry per remaining amount. Watch how the second request for a small amount returns at once.

```python
memo = {0: 0}

def best(rest):
    if rest in memo:
        return memo[rest]
    options = []
    for coin in (1, 3, 4):
        if coin <= rest:
            options.append(1 + best(rest - coin))
    memo[rest] = min(options)
    return memo[rest]

print(best(6))
```

## quiz: Splitting is not enough
Merge sort also solves smaller versions of itself: sort the left half, sort the right half, merge. Would a memo speed it up?

- ( ) Yes, any recursion with two calls benefits from a memo :: The number of calls is not the point. What matters is whether the *same* call happens twice.
- (x) No, the halves never overlap, so no piece is ever sorted twice :: The recursion visits every slice once. A memo would store results nobody asks for again.
- ( ) No, because lists cannot be dictionary keys :: You could use index pairs as keys. The memo would work, and it would still never be hit.

## say: When the best part is the wrong part
Now the second condition. You pick one number from each pair and want the **last digit** of the total to be as small as possible.

Pairs: (3, 4) then (6, 9).

It is tempting to say: find the smallest last digit after the first pair, then extend it. After one pair the best is 3. Hold on to that and look at what happens.

## predict: Extending the best start
The first number extends only the best start. The second tries everything. What is printed?

```python
first, second = (3, 4), (6, 9)
start = min(x % 10 for x in first)
greedy = min((start + y) % 10 for y in second)
full = min((x + y) % 10 for x in first for y in second)
print(greedy, full)
```

- ( ) 0 0 :: The 0 comes from 4 + 6. The first line threw the 4 away, so it cannot find it.
- ( ) 9 0 :: 3 + 6 gives 9, but 3 + 9 = 12 gives last digit 2, which is smaller.
- (x) 2 0 :: From 3 you reach 9 or 2. From the worse start 4 you reach 0. The best whole did not contain the best part.

## say: What to do when the second condition fails
The failure does not mean "give up". It means the question was too vague. "Smallest last digit so far" forgets something the future needs.

Ask a sharper question instead: *which* last digits are reachable so far? There are at most 10 of them, and that set is enough to continue correctly.

Making the question sharp enough is called designing the **state**, and it is the next lesson.

## order: The memo version
Build the function that returns the fewest coins for `amount`, or infinity if it cannot be paid.

```python
from functools import cache
def fewest(coins, amount):
    @cache
    def best(rest):
        if rest == 0:
            return 0
        if rest < 0:
            return float("inf")
        return 1 + min(best(rest - c) for c in coins)
    return best(amount)
print(fewest((1, 3, 4), 6))
```

```distract
            return -1
        return min(best(rest - c) for c in coins)
```

## fix: An impossible payment that looks cheap
`fewest` should return -1 when the amount cannot be paid exactly. With coins 3 and 4 and an amount of 5 it claims 2 coins are enough. Repair it.

- hint: Follow 5 → 2 → −1. What does the call for −1 answer, and what does that claim mean?
- hint: "Paid too much" is not a success. It must lose against every real payment when `min` compares them.

```python
from functools import cache

def fewest(coins, amount):
    @cache
    def best(rest):
        if rest <= 0:
            return 0
        return 1 + min(best(rest - c) for c in coins)
    answer = best(amount)
    return -1 if answer == float("inf") else answer
```

```tests
entry = "fewest"
cases = [(([3, 4], 5), -1, "impossible"), (([1, 3, 4], 6), 2), (([5], 0), 0, "nothing to pay"), (([2], 7), -1, "odd amount"), (([2, 5], 11), 4)]
```

```solution
from functools import cache

def fewest(coins, amount):
    @cache
    def best(rest):
        if rest == 0:
            return 0
        if rest < 0:
            return float("inf")
        return 1 + min(best(rest - c) for c in coins)
    answer = best(amount)
    return -1 if answer == float("inf") else answer
```

## write: Cutting a rope for sale
A piece of length `i + 1` sells for `prices[i]`. You have a rope of length `n` and may cut it into pieces of any lengths that have a price. Return the highest total. The pieces must use up the whole rope.

With prices `[1, 10, 17]` and length 4, the best price per metre is the 3 metre piece, yet 17 + 1 loses to 10 + 10.

- hint: The past is "which pieces I already cut". What is the only part of it that matters for the rest of the rope?
- hint: Try every length for the next piece: its price plus the best sale of what remains.
- hint: A rope of length 0 sells for 0.

```python
def best_sale(prices, n):
    pass
```

```tests
entry = "best_sale"
cases = [(([1, 10, 17], 4), 20, "best rate loses"), (([1, 5, 8, 9], 4), 10), (([2], 3), 6, "one length"), (([4, 1], 0), 0, "no rope"), (([1, 5, 8, 9, 10, 17, 17, 20], 8), 22)]
def big(rng, n): return ([rng.randint(1, 9) * (i + 1) for i in range(n)], n)
sizes = [20, 60, 180]
```

```solution
from functools import cache

def best_sale(prices, n):
    @cache
    def best(rest):
        if rest == 0:
            return 0
        longest = min(rest, len(prices))
        return max(prices[size - 1] + best(rest - size)
                   for size in range(1, longest + 1))
    return best(n)
```

## say: Signals and warnings
Suspect dynamic programming when all of these are true:

- The question asks for a **best** value, a **count** of ways, or whether something is **possible**.
- The answer is built from a sequence of choices.
- What remains after a choice can be described by a few small numbers.
- Limits are in the hundreds or low thousands, too many for 2ⁿ and few enough for n².

Two warnings. If you can prove that one choice is always safe, a greedy method is shorter and faster. If you are asked to **list** all solutions, there is nothing to share: that is a search.

## recall: What two conditions make dynamic programming worth using?
Overlap: many pasts lead to the same remaining question. And optimal substructure: after fixing a choice, the best answer to the remaining question is the right one to use.

## recall: Why does a memo not help merge sort, although it is recursive?
Its subproblems are disjoint slices. No slice is ever sorted twice, so a stored result would never be read again.

## recall: How do you show that a greedy rule is unsafe?
Find one small input where it loses. For coins 1, 3, 4 and amount 6, largest first gives 4, 1, 1, while 3, 3 is better.

## recall: The best start does not lead to the best finish. What does that tell you about your subproblem?
It forgets something the future needs. Make the question more specific, for example "best for each last digit" instead of "best so far".

## recall: In a "fewest coins" recursion, why must an overpaid amount return infinity and not 0 or -1?
`min` would pick 0 or -1 as the cheapest option. Infinity loses against every real payment.
