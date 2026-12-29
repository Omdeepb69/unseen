---
id: fallen-digits
title: Knock tiles off the price
level: 3
concepts: [monotonic-stack, greedy]
lookalikes: [sliding-window, backtracking, sort-patterns]
tier: interview
minutes: 30
signature: def cheapest(price: str, k: int) -> str:
tell: Delete items without reordering so that the result is as small as possible. An earlier position always outweighs all later ones.
transfer: true
related: [next-higher-tide]
---
# Statement
A shop shows its price as a row of digit tiles. You may knock off exactly `k` tiles. The remaining tiles slide together, in the same order.

Return the lowest price you can leave behind, as a string without leading zeros. If nothing remains, the price is `"0"`.

# Constraints
- 1 ≤ len(price) ≤ 100,000
- `price` contains only digits and does not start with 0, unless it is "0"
- 0 ≤ k ≤ len(price)

# Hints
1. All results have the same number of tiles. When you compare two numbers of equal length, which digit matters first?
2. Take 5 2 3 9 1 and knock off one tile. Try each one. What is special about the tile that helps most?
3. A tile should go when the tile after it is smaller. After it is gone, the one before it may now be in the same position.
4. Build the answer from left to right on a stack. While you have knocks left and the top is larger than the new digit, pop it. Then deal with unused knocks and leading zeros.

# Coach
## Which removal lowers 52391 the most?
- ( ) The 9, because it is the largest digit :: That leaves 5231. The first digit is still 5.
- (x) The 5, because a smaller digit follows it :: That leaves 2391. Making the first place smaller beats any change further right.
- ( ) The 1, because it is last :: That leaves 5239, and the first digit is still 5.

## The digits kept so far are 2, 3, 9 and the next digit is 1. You have one knock left. What happens?
- (x) The 9 goes and the 3 stays :: 1 is smaller than 9, so pop it and use the knock. The 3 is also larger than 1, but no knock is left.
- ( ) The 2 goes, because it is in the most important place :: 3 would take its place, and 3 is worse than 2.
- ( ) Nothing, the knock is saved for later :: Position three would keep a 9 where a 1 is possible. No later gain makes up for that.

## The price is 1234 and k is 2. No digit is followed by a smaller one. What now?
- ( ) Return 1234 :: Exactly k tiles must fall.
- ( ) Knock off the first two :: That leaves 34. The small digits belong in front.
- (x) Knock off the last two :: With digits that never fall, the largest are at the end. That leaves 12.

# Brute
time: O(n · k)
space: O(n)
Knock off one tile at a time. For a single knock, the best tile is the first one that is followed by a smaller digit, or the last tile if there is none. Every round starts looking from the beginning again, although nothing changed before the last knock.

```python
def cheapest(price, k):
    for _ in range(k):
        i = 0
        while i + 1 < len(price) and price[i] <= price[i + 1]:
            i += 1
        price = price[:i] + price[i + 1:]
    return price.lstrip("0") or "0"
```

# Optimal
time: O(n)
space: O(n)
The repeated search always resumes one place before the last knock, so a stack does the job in one pass. The kept digits never fall, except where knocks ran out. A smaller newcomer pops larger digits while knocks remain. Unused knocks take digits from the end.

```python
def cheapest(price, k):
    kept = []
    for digit in price:
        while k and kept and kept[-1] > digit:
            kept.pop()
            k -= 1
        kept.append(digit)
    if k:                         # digits never fell: cut the end
        del kept[-k:]
    return "".join(kept).lstrip("0") or "0"
```

# Correctness
All results have n − k digits, so the smaller one is decided at the first place where they differ.

**Exchange argument.** Let `a` be the first digit that is directly followed by a smaller digit `b`. The digits up to `a` never fall. Take any result that keeps `a`, and change it so that `a` is knocked off instead.

- If the result dropped an earlier digit, put that one back. Every place up to `a` now holds a digit that is no larger than before.
- Otherwise it dropped digits only after `a`. Put `b` back if it was dropped, or else any other dropped digit. Now `b` stands where `a` stood, and the result is smaller.

Either way it does not get worse, so knocking off `a` is safe. Repeat with the remaining digits and one knock fewer. The stack finds these pairs from left to right.

When no such pair is left, the digits never fall. Then dropping the last digit puts the smallest possible digit in every place.

# Wrong turns
- Removing the k largest digits. For `"1921"` and k = 1 the 9 is right, but for `"2196"` it leaves 216, while removing the 2 leaves 196.
- Trying all choices of k positions. With 40 digits and k = 20 there are more than 137,000,000,000 of them.
- Turning the string into an `int`. Python refuses to convert text longer than 4,300 digits by default, and the conversion is slow anyway.

# Interview
- How would you get the highest price instead? => Pop while the top is smaller than the new digit. Everything else stays the same.
- How would you keep exactly m digits of two rows combined for the largest number? => Take the best i digits from one row and m − i from the other with this stack, merge them, and try every i.
- What if every letter must appear exactly once in the smallest result? => The same stack, but only pop a letter if it occurs again later, and skip letters that are already kept.

# Edge cases
- k equals the number of tiles: `"0"`
- k is 0
- Digits that never fall, such as `"1234"` or `"777"`: cut the end
- Zeros that move to the front, such as `"10200"` with k = 1

# Bug
tag: leftover-work
The loop knocks off a tile only when a smaller digit follows. For rising prices that never happens, and the function returns too many digits. When a loop spends a budget only under a condition, ask what happens to the rest of the budget.

```python
def cheapest(price, k):
    kept = []
    for digit in price:
        while k and kept and kept[-1] > digit:
            kept.pop()
            k -= 1
        kept.append(digit)
    return "".join(kept).lstrip("0") or "0"
```

# Tests
```tests
entry = "cheapest"
examples = [
    (("52391", 2), "231", "Knock off the 5, then the 9."),
    (("10200", 1), "200", "Without the 1 the tiles read 0200."),
    (("1234", 2), "12", "Nothing is followed by a smaller digit, so the end goes."),
]
edges = [(("9", 1), "all-removed"), (("9", 0), "single"), (("7777", 2), "all-equal"), (("100", 1), "only-zeros-left"), (("987654321", 8), "falling"), (("123456789", 8), "rising"), (("10", 2), "boundary")]
def gen(rng):
    n = rng.randint(1, 7)
    s = str(rng.randint(1, 9)) + "".join(rng.choice("0123459") for _ in range(n - 1))
    return (s, rng.randint(0, n))
def big(rng, n):
    half = n // 2
    return ("1" * half + "".join(rng.choice("23456789") for _ in range(n - half)), half // 2)
sizes = [3000, 9000, 27000]
```
