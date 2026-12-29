---
id: exact-postage
title: Stamps for the exact amount
level: 3
concepts: [subsets-permutations, backtracking]
lookalikes: [greedy, dp-knapsack, two-pointers]
tier: interview
minutes: 30
signature: def postage(stamps: list[int], total: int) -> list[list[int]]:
tell: List every combination that reaches an exact total, with items that may be used again.
transfer: false
related: [bouquets, impossible-payment]
---
# Statement
A post office sells stamps with the values in `stamps`. All values are different, and there is an unlimited supply of each.

A letter needs postage of exactly `total`. Return every combination of stamps that adds up to it. A combination is described by how many stamps of each value it uses, so 2 + 3 and 3 + 2 are the same. The order of the combinations and the order inside them do not matter.

# Constraints
- 1 ≤ len(stamps) ≤ 20
- 1 ≤ stamps[i] ≤ 200, all different
- 1 ≤ total ≤ 200
- There are at most 5,000 combinations

# Hints
1. Choose one stamp. What is left to solve afterwards?
2. That way you find 2 + 3 and also 3 + 2. What rule about the order of stamps leaves only one of them?
3. Never go back to an earlier value. After choosing value i you may choose i again or a later one.
4. Sort the values. As soon as one is larger than the remaining amount, all later ones are too, and the loop can stop.

# Coach
## Total 5 with stamps 2 and 3. You subtract any stamp at each step. How many paths end at 0?
- ( ) 1 :: Only one combination exists, but two paths lead to it.
- (x) 2 :: 2 then 3, and 3 then 2. For larger totals the number of orders per combination explodes.
- ( ) 4 :: Paths such as 2, 2 end with 1 left over and are dropped.

## After you chose the stamp at index i, which stamps may come next?
- (x) Index i and all later ones :: The same stamp may be used again, and earlier ones are over. So each combination appears in one order only.
- ( ) Only later ones :: That would allow each value once. Then 2 + 2 is lost.
- ( ) All of them :: Then every order of a combination is found.

## The values are sorted, 4 is left, and the loop is at the value 6. What do you do?
- ( ) Skip this value and look at the next :: The next values are even larger. Looking at them is wasted.
- (x) Leave the loop :: Sorting guarantees that nothing after 6 fits.
- ( ) Recurse and return when the remainder is negative :: Correct, but it creates a useless call for every value that is too large.

# Brute
time: exponential in total
space: O(size of the result)
Try every stamp at every step, sort each finished sequence, and let a set remove the copies. Every combination is built once for each order of its stamps.

```python
def postage(stamps, total):
    seen = set()
    path = []

    def go(left):
        if left == 0:
            seen.add(tuple(sorted(path)))
            return
        for s in stamps:
            if s <= left:
                path.append(s)
                go(left - s)
                path.pop()

    go(total)
    return [list(c) for c in seen]
```

# Optimal
time: exponential, but each combination is built once
space: O(total / smallest stamp) besides the result
Sort the stamps and allow only the current value or a larger one as the next choice. Each combination then has exactly one path, its rising order. The loop ends at the first value that does not fit.

```python
def postage(stamps, total):
    stamps = sorted(stamps)
    found, path = [], []

    def go(start, left):
        if left == 0:
            found.append(path[:])
            return
        for i in range(start, len(stamps)):
            if stamps[i] > left:
                break             # all later ones are larger
            path.append(stamps[i])
            go(i, left - stamps[i])
            path.pop()

    go(0, total)
    return found
```

# Idiomatic
time: O(stamps × total) plus the size of the lists
space: O(size of all partial results)
Build the answers for every amount from 0 up to `total`, one stamp value at a time. Taking the values in the outer loop keeps every list in the order of the values, so no combination appears twice. Short to write, but it stores the combinations of all smaller amounts as well.

```python
def postage(stamps, total):
    ways = [[[]]] + [[] for _ in range(total)]
    for s in stamps:
        for amount in range(s, total + 1):
            ways[amount] += [c + [s] for c in ways[amount - s]]
    return ways[total]
```

# Correctness
Write each combination in rising order.

**All are found.** Take a valid combination s₁ ≤ s₂ ≤ ... in this order. After choosing one value, the next is the same or larger, so its index is in the loop's range. It fits, because the rest of the combination adds up to exactly what is left, so the loop does not stop before it.

**No copies.** Two different paths differ at some first place. There they chose different values, and from then on the smaller one never appears in the path with the larger one. So the combinations are different.

**It ends.** Each step lowers `left` by at least 1.

# Wrong turns
- Passing `i + 1`. Each value can then be used only once, and 2 + 2 for total 4 is missing.
- Starting each loop at 0 and filtering at the end. For total 24 with stamps 1, 2, 3 that is more than a million paths for 61 combinations.
- Greedy choice of the largest stamp. It finds one combination at best, and it can miss even that: stamps 3 and 4, total 6.

# Interview
- What if only the number of combinations is needed? => Use a table: for each stamp, `ways[a] += ways[a - s]`. O(stamps × total), and no lists are built.
- What if each stamp exists once and values can repeat? => Continue at `i + 1`, and skip equal values in the same loop.
- What if you want the fewest stamps? => That is an optimum, not a list. Use DP over amounts, or a breadth-first search over the remaining amount.

# Edge cases
- No combination: return an empty list
- One stamp value that divides the total, or does not
- A stamp value equal to the total
- Unsorted input

# Bug
tag: broken-pruning
The loop stops at the first stamp that does not fit, but the stamps were never sorted. With `[5, 2]` and total 4 the loop leaves at the 5 and never tries the 2. A pruning rule is only valid together with the property it relies on.

```python
def postage(stamps, total):
    found, path = [], []

    def go(start, left):
        if left == 0:
            found.append(path[:])
            return
        for i in range(start, len(stamps)):
            if stamps[i] > left:
                break
            path.append(stamps[i])
            go(i, left - stamps[i])
            path.pop()

    go(0, total)
    return found
```

# Tests
```tests
entry = "postage"
compare = "unordered-deep"
examples = [
    (([2, 3, 6], 7), [[2, 2, 3]], "2 + 2 + 3 is the only way."),
    (([5, 2, 3], 8), [[2, 2, 2, 2], [2, 3, 3], [3, 5]], "Three different combinations."),
]
edges = [(([4], 7), "impossible"), (([7], 7), "single"), (([5, 2], 4), "unsorted"), (([1], 5), "all-equal"), (([9, 8], 3), "all-too-large")]
def gen(rng):
    return (rng.sample(range(1, 9), rng.randint(1, 4)), rng.randint(1, 10))
def big(rng, n):
    return ([3, 1, 2], n)
sizes = [12, 18, 24]
```
