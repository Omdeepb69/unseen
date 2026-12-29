---
id: till-change
title: Largest coin first
level: 1
concepts: [loops, lists]
lookalikes: [sort-keys, dicts-sets, recursion]
tier: core
minutes: 12
signature: def pay_out(amount: int, coins: list[int]) -> list[int]:
tell: The statement prescribes the rule itself, so the work is to carry it out without taking one coin at a time.
transfer: false
related: [ticket-digits]
---
# Statement
A ticket machine pays out change by a fixed rule: as long as some coin fits into the amount that is still owed, it drops the **largest** coin that fits.

`coins` lists the values the machine holds, from largest to smallest, all different. It never runs out of coins. Return a list with the number of coins dropped for each value, in the same order, and add the amount that cannot be paid as the last item.

# Constraints
- 0 ≤ amount ≤ 1,000,000,000
- 1 ≤ len(coins) ≤ 20
- 1 ≤ coins[i] ≤ 1,000,000, strictly decreasing

# Hints
1. Follow the rule by hand for 87 with the coins 50, 20, 5. Which coin do you never return to once it stopped fitting?
2. If 1,000,000,000 is paid with the coin 1, must you really drop them one by one?
3. For one coin value, division tells you both how many fit and what is still owed.

# Coach
## The machine moved on from 50 to 20. Can it ever need a 50 again?
- ( ) Yes, after a few smaller coins :: Smaller coins only make the owed amount smaller. If 50 did not fit before, it does not fit now.
- (x) No, the amount only gets smaller :: So one pass over the coins, from large to small, carries out the rule completely.
- ( ) Only if the amount is a multiple of 50 :: In that case the 50s have already paid everything.

## 87 is owed and the coin is 20. How many are dropped, and what is still owed?
- (x) 4 and 7 :: 87 // 20 is 4, and 87 % 20 is 7.
- ( ) 4.35 and 0 :: `/` divides exactly. There is no 0.35 of a coin.
- ( ) 5 and -13 :: Five coins are 100, which is more than is owed.

## Does this rule always use as few coins as possible?
- ( ) Yes, large coins always save small ones :: It is true for many everyday coin sets, but not in general.
- (x) No, for 6 with the coins 4, 3, 1 it drops three coins :: 4 + 1 + 1. Two coins of 3 would do. The task only asks to follow the rule. The fewest coins are a harder problem.
- ( ) No, because it can leave a rest :: That happens when no coin of 1 exists, and has nothing to do with the number of coins.

# Brute
time: O(k + amount / smallest coin) for k coins
space: O(k)
Do what the machine does: drop one coin, reduce the amount, look again. An amount of 1,000,000,000 with a single coin of 1 takes a billion rounds.

```python
def pay_out(amount, coins):
    counts = [0] * len(coins)
    for i in range(len(coins)):
        while amount >= coins[i]:
            amount -= coins[i]
            counts[i] += 1
    return counts + [amount]
```

# Optimal
time: O(k) for k coins
space: O(k)
For each value, `//` gives the number of coins and `%` gives what is still owed. The size of the amount no longer matters.

```python
def pay_out(amount, coins):
    result = []
    for coin in coins:
        result.append(amount // coin)
        amount = amount % coin
    result.append(amount)
    return result
```

# Idiomatic
time: O(k) for k coins
space: O(k)
`divmod(a, b)` returns the pair `(a // b, a % b)`, which is the pair needed here.

```python
def pay_out(amount, coins):
    result = []
    for coin in coins:
        count, amount = divmod(amount, coin)
        result.append(count)
    return result + [amount]
```

# Correctness
Before the round for a coin, no larger coin fits into the owed amount: it is a remainder of dividing by the previous coin, so it is smaller than that coin and all larger ones. The rule therefore drops the current coin as long as it fits, which is `amount // coin` times, and leaves `amount % coin`. After the last coin nothing fits, so the rest is what cannot be paid.

# Wrong turns
- Subtracting one coin per round: correct, but far too slow for a large amount and a small coin.
- Using `/` for the number of coins: 87 / 20 is 4.35.
- Forgetting to reduce the amount. Every coin then pays the full sum again.

# Interview
- How do you find the fewest coins for any coin set? => This rule can fail, as 6 with 4, 3, 1 shows. You compare the options for every smaller amount, see [[dp-recognise]].
- What if the machine holds a limited number of each coin? => Drop `min(amount // coin, stock)` coins. The rest is then `amount - dropped * coin`, not the remainder.
- What if the coins are not sorted? => Sort them from large to small first, and remember the original places if the output has to match them.

# Edge cases
- Amount 0: all counts are 0 and the rest is 0.
- No coin fits: the whole amount is the rest.
- The amount is exactly one coin.
- No coin of value 1, so a rest can stay.

# Bug
tag: stale-state
The owed amount is never reduced. Each coin value is applied to the full amount, so for 87 it drops one 50 and then four 20s as if nothing had been paid.

```python
def pay_out(amount, coins):
    result = []
    for coin in coins:
        result.append(amount // coin)
    result.append(amount % coins[-1])
    return result
```

# Tests
```tests
entry = "pay_out"
examples = [
    ((87, [50, 20, 5]), [1, 1, 3, 2], "50 + 20 + 5 + 5 + 5 leaves 2"),
    ((6, [4, 3, 1]), [1, 0, 2, 0], "the rule takes the 4 first"),
]
edges = [((0, [10, 1]), "zero"), ((3, [10, 5]), "nothing-fits"), ((50, [50, 20]), "exact"), ((9, [2]), "one-coin")]
def gen(rng):
    coins = sorted(rng.sample(range(1, 30), rng.randint(1, 5)), reverse=True)
    return (rng.randint(0, 200), coins)
def big(rng, n):
    return (n, [7, 2, 1])
sizes = [100000, 5000000, 200000000]
```
