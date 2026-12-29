---
id: charging-loop
title: Once around the lake
level: 3
concepts: [greedy, prefix-sums]
lookalikes: [sliding-window, fast-slow, binary-search]
tier: interview
minutes: 30
signature: def start_pier(charge: list[int], use: list[int]) -> int:
tell: A running balance must never go below zero on a circle, and you choose where to begin.
transfer: true
related: [stepping-stones]
---
# Statement
An electric ferry goes once around a lake and stops at `n` piers in the order 0, 1, ..., n − 1, and then back to 0. At pier `i` it can load `charge[i]` units into its battery. The trip from pier `i` to the next one takes `use[i]` units.

The ferry starts with an empty battery at a pier of your choice, loads there, and sails once around to the same pier. The battery is large enough for any amount, but it must never drop below zero.

Return the number of the pier to start from. If several work, return the smallest number. If none does, return `-1`.

# Constraints
- 1 ≤ n ≤ 100,000
- len(use) == len(charge)
- 0 ≤ charge[i], use[i] ≤ 10,000

# Hints
1. At each pier only the difference `charge[i] - use[i]` matters. What must be true of the sum of all differences?
2. Start at pier 0 and suppose the battery fails on the way out of pier 5. Would starting at pier 3 have helped?
3. When you passed pier 3 the battery held at least 0. Starting there gives you exactly 0. So pier 3 fails at least as early.
4. After a failure at pier i, continue with i + 1 as the new candidate. One pass is enough. At the end check the total.

# Coach
## The sum of all charges is smaller than the sum of all uses. What follows?
- (x) No pier works :: After a full circle the battery would hold a negative amount, wherever you began.
- ( ) Nothing, a good starting pier may still help :: The starting pier changes the order of the differences, not their sum.
- ( ) Pier 0 fails, others may work :: All piers use the same n differences.

## You started at pier 2 and failed after pier 6. Which piers can you rule out?
- ( ) Only pier 2 :: You know more. Between 2 and 6 the battery never dropped below zero.
- ( ) Piers 0 to 6 :: Piers 0 and 1 may be ruled out for other reasons, but not by this trip alone.
- (x) Piers 2 to 6 :: You arrived at each of them with 0 or more. Starting there with 0 is no better, so you fail at the same place or earlier.

## The total is not negative, and the single pass ended with candidate s. Why does the trip from s also survive piers 0 to s - 1?
- ( ) Because the pass already checked them from s :: It did not. It checked them from earlier starts.
- (x) Because every stretch thrown away before s ended below zero, and the total is still not negative :: So the part after s holds enough to pay for everything before it.
- ( ) Because the piers before s all have positive differences :: Usually not. They contained the failures.

# Brute
time: O(n²)
space: O(1)
Try every pier as a start and sail around until the battery fails. Long trips that fail late are repeated from the next pier with almost the same numbers.

```python
def start_pier(charge, use):
    n = len(charge)
    for start in range(n):
        battery = 0
        for step in range(n):
            i = (start + step) % n
            battery += charge[i] - use[i]
            if battery < 0:
                break
        else:
            return start
    return -1
```

# Optimal
time: O(n)
space: O(1)
Go through the piers once with a candidate start. If the battery drops below zero after pier i, no pier from the candidate up to i can work, so i + 1 is the next candidate. At the end, the total tells whether any solution exists.

```python
def start_pier(charge, use):
    total = battery = start = 0
    for i, (gain, cost) in enumerate(zip(charge, use)):
        total += gain - cost
        battery += gain - cost
        if battery < 0:           # nobody in start..i works
            start = i + 1
            battery = 0
    return start if total >= 0 else -1
```

# Idiomatic
time: O(n)
space: O(n)
Look at the running total from pier 0. The best start is directly after its lowest point, because then nothing later falls below the starting level. `min` with a key returns the first lowest point, which gives the smallest pier.

```python
from itertools import accumulate

def start_pier(charge, use):
    level = [*accumulate(a - b for a, b in zip(charge, use))]
    if level[-1] < 0:
        return -1
    low = min(range(len(level)), key=level.__getitem__)
    return (low + 1) % len(level) if level[low] < 0 else 0
```

# Correctness
**Ruled-out piers never work.** Suppose the trip from s first fails after pier i. For any pier k between s and i, the battery on arrival at k was at least 0. Starting at k means starting with 0, so after pier i the battery is no higher than before, and it is below zero as well.

**The last candidate works if the total is not negative.** From s to the end the battery stays at 0 or above. The piers before s split into stretches, each with a negative sum. For the wrap-around, take any pier j before s. The battery there is the total minus the sum of the piers from j + 1 to s − 1. Such a sum is the end of one stretch plus whole stretches. Each stretch had a level of at least 0 before its last pier and ends below 0, so its end part is negative, and so are whole stretches. The total minus such a sum is never below zero.

All piers before s were ruled out, so s is the smallest answer.

# Wrong turns
- Starting at the pier with the largest charge. With charge 5, 0, 4 and use 1, 6, 2 the pier with 5 fails after the second pier: 4, then -2.
- Starting at the pier with the largest difference. In the same example the differences are 4, -6, 2. The largest is at pier 0, which fails, but pier 2 works: 2, then 6, then 0.
- Forgetting the total check. The pass always ends with some candidate, even if none works.

# Interview
- Can there be more than one valid pier? => Yes, for example when all differences are 0. The pass returns the smallest one, since all piers before it were ruled out.
- What if the battery has a maximum capacity? => The argument breaks, because arriving with more no longer means leaving with more. You need a different method, for example composing limits with doubling.
- Why is this greedy? => Each failure throws out a whole block of candidates with one argument, and no decision is ever revised.

# Edge cases
- One pier: it works if charge is at least use
- All differences are 0: pier 0
- Only the last pier works
- The total is exactly 0

# Bug
tag: missing-check
The total is never tested. The candidate at the end survived only until the last pier, and nobody asked whether its reserve covers the piers before it. When the last pier itself fails, the code even returns n, which is not a pier.

```python
def start_pier(charge, use):
    battery = start = 0
    for i, (gain, cost) in enumerate(zip(charge, use)):
        battery += gain - cost
        if battery < 0:
            start = i + 1
            battery = 0
    return start
```

# Tests
```tests
entry = "start_pier"
examples = [
    (([1, 2, 3, 4, 5], [3, 4, 5, 1, 2]), 3, "From pier 3 the battery reads 3, 6, 4, 2, 0."),
    (([2, 3, 4], [3, 4, 3]), -1, "9 units loaded, 10 needed."),
    (([4, 1, 4], [2, 5, 2]), 2, "From pier 2 the battery reads 2, 4, 0."),
]
edges = [(([5], [4]), "single"), (([3], [4]), "single-fails"), (([2, 2, 2], [2, 2, 2]), "all-zero"), (([0, 0, 9], [1, 1, 1]), "last-pier"), (([9, 0, 0], [1, 1, 1]), "first-pier"), (([5, 0, 4], [1, 6, 2]), "exactly-zero")]
def gen(rng):
    n = rng.randint(1, 8)
    return ([rng.randint(0, 6) for _ in range(n)], [rng.randint(0, 5) for _ in range(n)])
def big(rng, n):
    charge = [rng.randint(1, 9999) for _ in range(n)]
    use = charge[:]
    use[-2] += 1
    charge[-1] += 1
    return (charge, use)
sizes = [2000, 6000, 18000]
```
