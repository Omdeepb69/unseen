---
id: even-loads
title: Two even loads
level: 3
concepts: [dp-knapsack, dp-recognise]
lookalikes: [greedy, two-pointers, prefix-sums]
tier: interview
minutes: 25
signature: def even_loads(weights: list[int]) -> bool:
tell: Splitting into two equal groups means that some of the items add up to exactly half.
transfer: false
related: [crab-walk, stocked-pantry]
---
# Statement
A cable car has two cabins, one on each side of the rope. It runs smoothly only if both carry exactly the same weight. All parcels in `weights` have to go up in one ride, and no parcel may be opened.

Return whether the parcels can be divided so that both cabins weigh the same.

# Constraints
- 1 ≤ len(weights) ≤ 200
- 1 ≤ weights[i] ≤ 100

# Hints
1. If the total is odd, what follows at once?
2. If one cabin carries exactly half of the total, what does the other one carry? So how many cabins do you have to look at?
3. The question is now: do some of the parcels add up to exactly half? Take or leave each parcel.
4. Keep a row of yes or no for each sum up to half. Update it for each parcel, from large sums to small ones.

# Coach
## There are 200 parcels of at most 100 each. Which quantity is small enough for a table?
- ( ) The number of ways to divide the parcels :: That is 2²⁰⁰.
- (x) The possible sums :: Half of the total is at most 10,000. So 200 × 10,000 yes or no questions are enough.
- ( ) The number of parcels in a cabin :: It is small, but it does not tell the weight.

## Put the next parcel, from heavy to light, into the lighter cabin. Is that enough?
- ( ) Yes, it always ends balanced if a balance exists :: Try 5, 4, 3, 3, 3. The rule gives 5 + 3 and 4 + 3 + 3, but 5 + 4 = 3 + 3 + 3.
- ( ) Yes, if the total is even :: 18 is even, and 5, 4, 3, 3, 3 still fails.
- (x) No, it can miss an exact solution :: The rule keeps the cabins close at every step. The exact solution may need them to be far apart in between.

## In a single row of sums, why go from large to small?
- (x) So that no parcel is used twice :: Going upwards, a parcel of 3 would turn 0 into 3, 3 into 6 and 6 into 9.
- ( ) To find half sooner :: The order inside the row does not make the search shorter.
- ( ) Because the weights are sorted that way :: They are not sorted, and it does not matter.

# Brute
time: O(2ⁿ)
space: O(n)
Decide for each parcel whether it goes into the first cabin and see whether half of the total can be reached. Different selections with the same sum are continued separately.

```python
def even_loads(weights):
    total = sum(weights)
    if total % 2:
        return False
    def fill(i, left):
        if left == 0:
            return True
        if i == len(weights) or left < 0:
            return False
        return fill(i + 1, left - weights[i]) or fill(i + 1, left)
    return fill(0, total // 2)
```

# Optimal
time: O(n · total)
space: O(total)
`reach[s]` says whether some of the parcels seen so far weigh exactly s. A new parcel w makes s reachable if s − w was reachable before. Walking from half downwards guarantees that "before" is true.

```python
def even_loads(weights):
    half, odd = divmod(sum(weights), 2)
    if odd:
        return False
    reach = [True] + [False] * half
    for w in weights:
        for s in range(half, w - 1, -1):
            if reach[s - w]:
                reach[s] = True
        if reach[half]:
            return True
    return reach[half]
```

# Idiomatic
time: O(n · total / 30)
space: O(total) bits
One Python integer holds all reachable sums, bit s for sum s. Shifting by w adds the parcel to every sum at once, and each parcel is used only once because the shift reads the old number.

```python
def even_loads(weights):
    total = sum(weights)
    sums = 1
    for w in weights:
        sums |= sums << w
    return total % 2 == 0 and bool(sums >> total // 2 & 1)
```

# Correctness
A balanced division exists exactly if some selection weighs half of the total: that selection fills one cabin, and what remains weighs the other half.

**Invariant.** After each parcel, `reach[s]` is true exactly if a selection of the parcels seen so far weighs s. A selection either omits the new parcel w, so s was reachable before, or contains it, and then s − w was reachable without it. The downward loop reads `reach[s - w]` before it is updated for this parcel, so both cases are covered and no parcel is used twice.

# Wrong turns
- Always filling the lighter cabin. 5, 4, 3, 3, 3 has a solution that this misses.
- Testing only whether the total is even. [1, 1, 4] has the total 6 but no selection with 3.
- Sorting and looking for a cut point. The groups need not be neighbours in sorted order.

# Interview
- What if the cabins cannot be balanced, and you want the smallest difference? => Compute all reachable sums and take the one closest to half.
- What if the weights go up to a billion, with only 40 parcels? => Split the parcels into two halves, list the 2²⁰ sums of each, and match them with a set or two pointers.
- What about three equal cabins? => The state needs the loads of two cabins, or a search over sets of parcels when there are few of them.

# Edge cases
- One parcel: never possible.
- The total is odd.
- One parcel is heavier than half.
- Two equal parcels.

# Bug
tag: wrong-order
The sums are visited from small to large. A parcel can then be added to a sum that already contains it, and the function claims balances that use the same parcel twice.

```python
def even_loads(weights):
    half, odd = divmod(sum(weights), 2)
    if odd:
        return False
    reach = [True] + [False] * half
    for w in weights:
        for s in range(w, half + 1):
            if reach[s - w]:
                reach[s] = True
    return reach[half]
```

# Tests
```tests
entry = "even_loads"
examples = [
    (([5, 4, 3, 3, 3],), True, "5 + 4 = 3 + 3 + 3"),
    (([1, 1, 4],), False, "The total is even, but no selection weighs 3"),
    (([2, 3, 4],), False, "The total 9 is odd"),
]
edges = [(([6],), "single"), (([7, 7],), "two-equal"), (([1, 2, 9],), "one-too-heavy"), (([4, 4, 4, 4],), "all-equal"), (([3, 3, 3, 5],), "tempting-reuse")]
def gen(rng):
    return ([rng.randint(1, 9) for _ in range(rng.randint(1, 8))],)
def big(rng, n):
    w = [2 * rng.randint(1, 50) for _ in range(n)]
    if sum(w) // 2 % 2 == 0:
        w[0] = w[0] + 2 if w[0] < 100 else 98
    return (w,)
sizes = [18, 60, 160]
```
