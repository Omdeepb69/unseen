---
id: ways-to-pay
title: Ways to pay
level: 3
concepts: [dp-knapsack, dp-transitions]
lookalikes: [combinatorics, backtracking, greedy]
tier: interview
minutes: 25
signature: def ways_to_pay(coins: list[int], amount: int) -> int:
tell: It counts collections, not sequences: the same coins in another order are the same payment.
transfer: false
related: [fewest-tokens, gallery-steps]
---
# Statement
A shopkeeper has a large box of every coin in `coins`. She wonders in how many ways she could hand out exactly `amount`.

Only the **number of coins of each kind** matters. Handing out 1, 2, 2 and handing out 2, 1, 2 is the same way.

Return the number of ways.

# Constraints
- 1 ≤ len(coins) ≤ 30
- 1 ≤ coins[i] ≤ 5,000, all different
- 0 ≤ amount ≤ 5,000

# Hints
1. For amount 3 and coins 1, 2 the answer is 2. Which payments would you count twice if you asked for the *last coin*?
2. To count each collection once, fix an order: first all coins of the first kind, then all of the second, and so on.
3. Consider the last kind of coin. Either it is not used any more, or one more of it is used. Which two smaller questions are left?
4. One row is enough. For each kind of coin, go through the amounts upwards and add the ways for amount minus coin.

# Coach
## Asking "which coin was handed out last?" gives 3 for coins 1, 2 and amount 3. Why is that too many?
- (x) 1 then 2, and 2 then 1, are counted as two ways :: The last coin differs, so they fall into different groups. For ordered walks that would be right.
- ( ) The payment 1, 1, 1 is counted three times :: Its last coin is always a 1, so it is counted once.
- ( ) Amount 0 should count as 0 ways :: There is one way to pay nothing. With 0 there, all counts would be 0.

## Which state makes every collection appear exactly once?
- ( ) The amount left :: From here the coins could be picked in any order again.
- (x) The amount left and which kinds may still be used :: Once a kind is closed, it never returns. So the kinds appear in a fixed order and each collection has one path.
- ( ) The amount left and the number of coins used :: The number of coins does not stop two orders of the same coins.

## In one row, why do the amounts go upwards?
- ( ) It makes no difference here :: Going downwards uses each kind at most once, which answers a different question.
- ( ) Because the amounts are sorted from small to large :: That is a coincidence of the loop, not a reason.
- (x) So that `ways[a - coin]` may already contain this coin :: The supply is unlimited. The updated cell allows a second and third coin of the same kind.

# Brute
time: exponential in amount / smallest coin
space: O(amount / smallest coin)
For each kind of coin, decide: use one more, or close this kind for good. Every collection appears once, but the same pair (kind, rest) is solved many times.

```python
def ways_to_pay(coins, amount):
    def ways(kind, rest):
        if rest == 0:
            return 1
        if rest < 0 or kind == len(coins):
            return 0
        return ways(kind + 1, rest) + ways(kind, rest - coins[kind])
    return ways(0, amount)
```

# Optimal
time: O(k · amount)
space: O(amount)
`ways[a]` counts the collections worth a that use only the kinds seen so far. A new coin adds the collections that contain it at least once. Remove one such coin, and a collection worth a − coin remains, which may contain the coin again. That is why the row is filled upwards.

```python
def ways_to_pay(coins, amount):
    ways = [1] + [0] * amount
    for coin in coins:
        for a in range(coin, amount + 1):
            ways[a] += ways[a - coin]
    return ways[amount]
```

# Idiomatic
time: O(k · amount)
space: O(amount)
For one coin, the update is a running sum along steps of the coin's size. Slices and `accumulate` express that directly and move the inner loop into C.

```python
from itertools import accumulate

def ways_to_pay(coins, amount):
    ways = [1] + [0] * amount
    for coin in coins:
        for start in range(min(coin, amount + 1)):
            ways[start::coin] = accumulate(ways[start::coin])
    return ways[amount]
```

# Correctness
**Invariant.** After a coin has been processed, `ways[a]` is the number of collections worth a that use only the coins processed so far.

At the start only the empty collection exists: 1 for amount 0. For a new coin c, split the collections worth a into those without c and those with at least one c. The first group is the old value of `ways[a]`. In the second, removing one c gives a collection worth a − c over the same kinds, and this is reversible. Its number is the **new** value of `ways[a - c]`, already computed because a − c < a. The groups are disjoint and complete.

# Wrong turns
- Amounts outside, coins inside. This counts sequences: coins 1, 2 and amount 3 give 3 instead of 2.
- Going downwards through the amounts. Each kind is then used at most once, and coins [2] with amount 4 give 0 instead of 1.
- Setting `ways[0] = 0`. All sums are then 0.

# Interview
- What if order matters after all? => Swap the loops: amounts outside, coins inside. Then each cell asks for the last coin.
- What if there is only one coin of each kind? => Go downwards through the amounts, so that every coin is used at most once.
- How do you list all ways? => Backtracking over the kinds. The number of ways can be huge, so listing cannot be fast.

# Edge cases
- Amount 0: one way, no coins.
- All coins are larger than the amount: 0.
- A single kind: 1 or 0.
- Coin 1 is missing, so some amounts have no way.

# Bug
tag: overcounting
The loops are swapped. For each amount, every coin is tried as the last one, so different orders of the same coins count as different ways.

```python
def ways_to_pay(coins, amount):
    ways = [1] + [0] * amount
    for a in range(1, amount + 1):
        for coin in coins:
            if coin <= a:
                ways[a] += ways[a - coin]
    return ways[amount]
```

# Tests
```tests
entry = "ways_to_pay"
examples = [
    (([1, 2], 3), 2, "1+1+1 and 1+2"),
    (([1, 2, 5], 5), 4, "5, 2+2+1, 2+1+1+1 and five 1s"),
    (([2], 3), 0, "Even coins cannot make 3"),
]
edges = [(([3, 4], 0), "empty"), (([6], 6), "single"), (([7, 9], 5), "too-large"), (([2], 8), "one-kind"), (([5, 2, 1], 10), "unsorted")]
def gen(rng):
    return (rng.sample(range(1, 9), rng.randint(1, 4)), rng.randint(0, 14))
def big(rng, n):
    return (rng.sample(range(1, 60), 15), n)
sizes = [150, 1000, 5000]
```
