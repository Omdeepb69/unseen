---
id: fewest-tokens
title: Fewest tokens
level: 3
concepts: [dp-1d, dp-knapsack]
lookalikes: [greedy, two-pointers, binary-search]
tier: interview
minutes: 25
signature: def fewest_tokens(values: list[int], price: int) -> int:
tell: An exact amount from reusable pieces, as few as possible, and nothing promises that large pieces first is safe.
transfer: false
related: [ways-to-pay, stocked-pantry]
---
# Statement
An old arcade sells tokens with the values in `values`. You have plenty of each kind. A game costs `price`, and the machine gives no change, so the tokens must add up to exactly that.

Return the smallest number of tokens that pays the price, or `-1` if it cannot be paid exactly.

# Constraints
- 1 ≤ len(values) ≤ 20
- 1 ≤ values[i] ≤ 10,000, all different
- 0 ≤ price ≤ 10,000

# Hints
1. Try "largest token first" on values 1, 5, 6 and price 10. Is it always right?
2. One of the tokens you insert is the last one. After removing it, what is left to pay?
3. Let `need[a]` be the fewest tokens for amount a. It is one more than the smallest `need[a - v]` over all values v that fit.
4. Mark amounts that cannot be paid with infinity, so that they never win the minimum.

# Coach
## Values 1, 5, 6 and price 10. What does "largest first" give, and what is best?
- ( ) 2 and 2 :: The largest token is 6. After it, 4 is left, and that takes four 1s.
- (x) 5 and 2 :: 6, 1, 1, 1, 1 against 5, 5. A large token can leave an awkward rest.
- ( ) 5 and 5 :: 5 + 5 pays 10 with two tokens.

## Two different sets of tokens both add up to 7. What matters for the rest?
- ( ) Which tokens were used, since they are gone :: You have plenty of each kind.
- (x) Only that 7 is paid, with how few tokens :: The rest of the payment is the same for both, so the smaller count wins.
- ( ) The largest token used so far :: That would matter for counting combinations. Here any order is as good as another.

## How should an amount that cannot be paid be stored?
- ( ) As 0 :: 0 means "paid with no tokens". The minimum would prefer it to every real payment.
- ( ) As −1 :: −1 is a good return value at the end. Inside a minimum it is the smallest number and always wins.
- (x) As infinity :: It loses against every real count, and infinity plus one is still infinity.

# Brute
time: O(vᵖ)
space: O(p)
Try every token as the next one and pay the rest recursively. The same remaining amount is solved for every order of the tokens before it.

```python
def fewest_tokens(values, price):
    def need(rest):
        if rest == 0:
            return 0
        return min((1 + need(rest - v) for v in values if v <= rest),
                   default=float("inf"))
    answer = need(price)
    return -1 if answer == float("inf") else answer
```

# Optimal
time: O(price · v)
space: O(price)
Fill `need` for the amounts 1 to `price`. The last token has one of the values v, and before it the amount a − v was paid as cheaply as possible.

```python
def fewest_tokens(values, price):
    inf = float("inf")
    need = [0] + [inf] * price
    for amount in range(1, price + 1):
        for v in values:
            if v <= amount and need[amount - v] + 1 < need[amount]:
                need[amount] = need[amount - v] + 1
    return need[price] if need[price] < inf else -1
```

# Idiomatic
time: O(price · v)
space: O(price / 8) bytes per set
Think in rounds: which amounts can be paid with exactly 1 token, with 2, and so on. The set of amounts is a single integer, with bit a standing for amount a. Shifting by v adds a token of value v to all of them at once.

```python
def fewest_tokens(values, price):
    keep = (1 << price + 1) - 1
    seen = level = 1
    count = 0
    while level:
        if level >> price & 1:
            return count
        reached = 0
        for v in values:
            reached |= level << v
        level = reached & keep & ~seen
        seen |= level
        count += 1
    return -1
```

# Correctness
Induction over the amount. `need[0] = 0` is right. Take a best payment for amount a > 0 and remove any token v. What remains pays a − v, and it does so with the fewest tokens possible, otherwise the whole could be improved. So the best payment has 1 + `need[a - v]` tokens for some v, and the loop looks at all of them. If every `need[a - v]` is infinite or no token fits, no payment exists and the cell stays infinite.

# Wrong turns
- Largest token first. Values 1, 5, 6 and price 10 give 5 tokens instead of 2.
- Using −1 for impossible inside the table. The minimum then chooses the impossible way.
- Using `price` itself as "infinity". With only the token 1, the real answer is `price`, and it is mistaken for impossible.

# Interview
- When is "largest first" correct? => For systems where each larger value is built from the smaller ones in the right way, such as 1, 2, 5, 10, 20, 50. It needs a proof for the given values, for example if each value divides the next.
- How do you return the tokens themselves? => Store the last token for each amount and walk back from the price.
- What if each token exists only once? => Then loop over the tokens outside and over the amounts downwards.

# Edge cases
- Price 0: no tokens.
- All tokens are larger than the price.
- The price is a multiple of the only token, or is not.
- Token 1 alone: exactly `price` tokens.

# Bug
tag: wrong-init
The number `price` is used as "cannot be paid", because "more tokens than that are never needed". But exactly that many can be needed: with only the token 1, the true answer equals the marker and is reported as −1.

```python
def fewest_tokens(values, price):
    if price == 0:
        return 0
    need = [0] + [price] * price
    for amount in range(1, price + 1):
        for v in values:
            if v <= amount:
                need[amount] = min(need[amount], need[amount - v] + 1)
    return need[price] if need[price] < price else -1
```

# Tests
```tests
entry = "fewest_tokens"
examples = [
    (([1, 5, 6], 10), 2, "5 + 5 beats 6 + 1 + 1 + 1 + 1"),
    (([4, 7], 15), 3, "4 + 4 + 7"),
    (([4, 6], 9), -1, "Even tokens never make an odd price"),
]
edges = [(([3], 0), "empty"), (([1], 6), "only-ones"), (([8, 9], 5), "too-large"), (([7], 21), "single"), (([5], 5), "boundary"), (([2, 9], 7), "impossible")]
def gen(rng):
    return (rng.sample(range(1, 10), rng.randint(1, 3)), rng.randint(0, 12))
def big(rng, n):
    return ([2, 3, 7, 11, 19, 23], n)
sizes = [60, 1500, 10000]
```
