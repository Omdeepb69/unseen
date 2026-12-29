---
id: rest-day-trader
title: The trader's rest day
level: 3
concepts: [dp-1d, dp-state]
lookalikes: [greedy, sliding-window, monotonic-stack]
tier: interview
minutes: 30
signature: def rest_day_trader(prices: list[int]) -> int:
tell: Actions follow each other day by day, and what is allowed today depends on a small mode: holding, resting or free.
transfer: false
related: [night-market]
---
# Statement
A trader deals in antique clocks but has room for only **one** clock. On each day `i` a clock costs `prices[i]`, whether bought or sold. Per day he may buy a clock, sell the one he has, or do nothing.

Selling is exhausting: on the day after a sale he **cannot buy**. He may buy and sell as often as he likes otherwise.

He starts without a clock. Return the greatest profit he can make.

# Constraints
- 0 ≤ len(prices) ≤ 50,000
- 0 ≤ prices[i] ≤ 10,000

# Hints
1. You take over for the trader one morning. What do you have to ask him so that you know what is allowed today?
2. There are three situations in the evening: he has a clock, he sold one today, or he has none and may buy tomorrow.
3. Draw the three situations as circles. Which action leads from which circle to which, and what does it cost or earn?
4. Update the three best values once per day, all from yesterday's values: `hold`, `sold`, `free`.

# Coach
## What must be known in the evening?
- ( ) Only whether he has a clock :: Without a clock there are two cases. If he sold today, he may not buy tomorrow. Otherwise he may.
- ( ) The price at which he bought the clock he has :: The purchase has already been subtracted from the profit. It has no influence on what is allowed.
- (x) Whether he has one, sold one today, or neither :: Two pasts in the same situation have exactly the same futures. The larger profit wins.

## From which situation can he be holding a clock tonight?
- (x) He was already holding it, or he was free and bought today :: The two arrows lead into "holding". From "sold" no arrow leads there. That is the rest day.
- ( ) He was free or sold yesterday, and bought today :: Buying on the day after a sale is not allowed.
- ( ) Only by buying today :: He may keep a clock for many days.

## Why not earn every single rise, from one day to the next?
- ( ) That would be right, a rest day never costs anything :: With prices 1, 2, 3, 0, 2 a sale on day 1 blocks day 2.
- (x) A sale blocks the next day, which costs part of a rise :: Without the rest day, adding up all rises would be optimal. The rule makes holding valuable.
- ( ) Because he can only trade once :: He may trade any number of times.

# Brute
time: O(2ⁿ)
space: O(n)
For each day try every allowed action. After a sale, jump over the next day. The same day in the same situation is solved again for every way of trading before it.

```python
def rest_day_trader(prices):
    def best(day, holding):
        if day >= len(prices):
            return 0
        wait = best(day + 1, holding)
        if holding:
            return max(wait, prices[day] + best(day + 2, False))
        return max(wait, best(day + 1, True) - prices[day])
    return best(0, False)
```

# Optimal
time: O(n)
space: O(1)
Three numbers hold the best profit for each situation in the evening. Every arrow of the state machine is one term. The tuple assignment computes all three from yesterday's values.

```python
def rest_day_trader(prices):
    hold = sold = float("-inf")     # impossible before day 0
    free = 0
    for p in prices:
        hold, sold, free = (
            max(hold, free - p),    # keep, or buy today
            hold + p,               # sell today
            max(free, sold))        # do nothing
    return max(free, sold)
```

# Idiomatic
time: O(n)
space: O(n)
As a table over the days. Before a purchase on day i, the last sale was on day i − 2 or earlier, so it builds on the best profit up to day i − 2. `held` is the best value of "profit minus purchase price" so far.

```python
def rest_day_trader(prices):
    profit = [0, 0]                 # before day 0, and one earlier
    held = float("-inf")
    for p in prices:
        held = max(held, profit[-2] - p)
        profit.append(max(profit[-1], held + p))
    return profit[-1]
```

# Correctness
**Invariant.** After each day, `hold`, `sold` and `free` are the best profits over all allowed plans that end the day holding a clock, having sold today, and without a clock and without a sale today.

Before the first day only "free" with profit 0 is possible. Every plan that ends a day in some situation was in one of the three situations the evening before, and the listed arrows are exactly the allowed actions. The value added depends only on today's action and price, so the best earlier plan per situation is sufficient. In the end, holding a clock is never better than never having bought it, so the maximum of the other two is the answer.

# Wrong turns
- Adding up all rises. This ignores the rest day.
- Using two situations, with and without a clock. The ban on buying cannot be expressed then.
- Updating the three values one after the other. A sale and a purchase can then happen on the same day.

# Interview
- What if the rest takes k days? => "Free" is then reached k days after a sale. Keep the last k values of "sold" in a queue, or use the table and look back k + 1 days.
- What if each purchase also costs a fee? => Subtract it on the arrow for buying. The states stay the same.
- What if at most m sales are allowed? => The number of sales joins the state, which gives three values for each count from 0 to m.

# Edge cases
- No days or one day: 0.
- Falling prices: 0.
- A rise over all days: buy once, sell once.
- Equal prices.

# Bug
tag: wrong-order
The three values are updated one after the other. `free` already sees the sale of today, and so on the next morning he can buy at once. The rest day has disappeared.

```python
def rest_day_trader(prices):
    hold = sold = float("-inf")
    free = 0
    for p in prices:
        hold = max(hold, free - p)
        sold = hold + p
        free = max(free, sold)
    return max(free, sold)
```

# Tests
```tests
entry = "rest_day_trader"
examples = [
    (([1, 2, 3, 0, 2],), 3, "Buy 1, sell 2, rest, buy 0, sell 2"),
    (([1, 4, 2, 7],), 6, "Buy 1, hold, sell 7. Selling at 4 would forbid buying at 2."),
    (([5, 4, 3],), 0, "Never buy"),
]
edges = [(([],), "empty"), (([8],), "single"), (([3, 3, 3],), "all-equal"), (([1, 2, 3, 4],), "rising"), (([2, 9],), "two"), (([6, 1, 3, 2, 4, 7],), "mixed")]
def gen(rng):
    return ([rng.randint(0, 9) for _ in range(rng.randint(0, 9))],)
def big(rng, n):
    return ([rng.randint(0, 10000) for _ in range(n)],)
sizes = [35, 2000, 50000]
```
