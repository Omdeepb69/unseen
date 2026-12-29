---
id: impossible-payment
title: The first price you cannot pay
level: 3
concepts: [greedy, sort-patterns]
lookalikes: [dp-knapsack, bitmasks, prefix-sums]
tier: interview
minutes: 25
signature: def first_impossible(coins: list[int]) -> int:
tell: "Smallest sum that cannot be formed" sounds like subset sums, but sorted items extend one unbroken range.
transfer: true
related: [balance-lorry, one-projector]
---
# Statement
Your purse holds some coins, and `coins[i]` is the value of coin `i`. Each coin can be used at most once, and you never get change back.

You can pay some prices exactly and others not. Return the smallest positive whole price that you **cannot** pay.

# Constraints
- 0 ≤ len(coins) ≤ 100,000
- 1 ≤ coins[i] ≤ 1,000,000,000

# Hints
1. If the purse has no coin of value 1, what is the answer?
2. Suppose some coins let you pay every price from 1 to 10. You add a coin of value 4. Which prices can you pay now?
3. Now add a coin of value 15 instead. Which price is missing, and can any larger coin help?
4. Take the coins from small to large and remember how far the unbroken range goes. Stop at the first coin that leaves a gap.

# Coach
## With 100,000 coins, why not compute all possible sums?
- (x) There can be far too many of them :: 40 different coins can already give about a million million sums.
- ( ) Because sums are hard to compute in Python :: One addition is cheap. The number of subsets is the problem.
- ( ) Because the coins are not sorted :: Sorting is easy, and the number of sums does not depend on it.

## You can pay every price from 0 to 10. A coin of value 7 is added. What can you pay now?
- ( ) 0 to 10, and 17 :: You can add the 7 to any of the old prices, not only to the 10.
- (x) 0 to 17 :: Without the coin 0 to 10, with it 7 to 17. The two ranges overlap.
- ( ) 0 to 70 :: The coin can be used once.

## You can pay 0 to 10. The next coin in sorted order is 12. What is the answer?
- ( ) 12 :: You can pay 12 with the coin itself.
- ( ) 23 :: That would be right if there were no gap below it.
- (x) 11 :: The smaller coins end at 10, and every remaining coin is at least 12.

# Brute
time: O(n × S), S is the sum of all coins
space: O(S)
Keep the set of all sums that can be formed. Each coin doubles it at worst. Afterwards count up from 1 until a price is missing. Almost all of the stored sums are never needed.

```python
def first_impossible(coins):
    sums = {0}
    for c in coins:
        sums |= {s + c for s in sums}
    price = 1
    while price in sums:
        price += 1
    return price
```

# Optimal
time: O(n log n)
space: O(n)
Sort the coins. `price` is the smallest price that has not been covered, so everything below it can be paid. A coin of at most `price` extends the range by its full value. A larger coin leaves `price` uncovered for ever.

```python
def first_impossible(coins):
    price = 1                 # 0..price-1 can be paid
    for c in sorted(coins):
        if c > price:
            break
        price += c
    return price
```

# Correctness
**Invariant.** With the coins used so far, exactly the prices from 0 to `price - 1` can be paid. At the start that is only 0.

Take the next coin c in sorted order. If c ≤ `price`, the old sums cover 0 to `price - 1` and the sums with c cover c to `price - 1 + c`. The second range begins inside the first one or directly after it, so together they are unbroken up to `price + c - 1`, which is the sum of all coins used. The invariant holds with the new value.

If c > `price`, no sum that contains c or a later coin equals `price`, since each of them is larger. The earlier coins do not reach it either. So `price` cannot be paid, and everything below it can.

# Wrong turns
- Returning the first number that is not in the list. For `[1, 2, 5]` the 3 is missing, but 1 + 2 pays it. The answer is 4.
- Reading the coins in the given order. `[3, 1, 1]` would stop at the 3, although 1 + 1 closes the gap.
- Thinking of knapsack because of "sums". A table over all sums is right but useless with coins of 1,000,000,000.

# Interview
- You may add one coin. Which value extends the range the most? => `price` itself. It is the largest coin that leaves no gap, and it doubles the range.
- How few coins are enough to pay everything up to N? => 1, 2, 4, 8 and so on, about log₂ N coins, because each one doubles the range.
- What if each coin may be used many times? => Then with a coin of 1 everything can be paid, and without it the answer is 1.

# Edge cases
- An empty purse: 1
- No coin of value 1: 1
- All coins have value 1: n + 1
- A gap in the middle, with large coins after it

# Bug
tag: off-by-one
The test uses `c >= price`. A coin that is exactly as large as the first missing price fills it perfectly, and the range goes on. With `[1]` this code already stops at the first coin.

```python
def first_impossible(coins):
    price = 1
    for c in sorted(coins):
        if c >= price:
            break
        price += c
    return price
```

# Tests
```tests
entry = "first_impossible"
examples = [
    (([5, 1, 2],), 4, "1, 2 and 1 + 2 can be paid. 4 cannot."),
    (([1, 1, 3, 4],), 10, "The coins add up to 9, and there is no gap."),
    (([2, 3],), 1, "Without a coin of 1 the first price is missing."),
]
edges = [(([],), "empty"), (([1],), "single"), (([1, 1, 1],), "all-equal"), (([3, 1, 1],), "unsorted"), (([1, 2, 4, 8],), "doubling"), (([1, 1000000000],), "boundary")]
def gen(rng):
    return ([rng.randint(1, 9) for _ in range(rng.randint(0, 7))],)
def big(rng, n):
    return ([rng.randint(1, 40) for _ in range(n)],)
sizes = [1000, 3000, 9000]
```
