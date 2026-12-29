---
id: quiet-pump
title: The quietest pump
level: 3
concepts: [search-answer, binary-search]
lookalikes: [greedy, dp-knapsack, heap-patterns]
tier: interview
minutes: 25
signature: def quietest_rate(tanks: list[int], hours: int) -> int:
tell: "Lowest rate that still finishes in time": checking one rate is easy, and every higher rate works too.
transfer: false
related: [split-the-saga]
---
# Statement
A pump empties tanks one after the other. At rate `r` it removes `r` litres in each full hour. It works on only one tank during an hour, so if a tank runs dry early, the rest of that hour is lost. Moving the pump from one tank to the next takes **one extra hour**.

The night shift has `hours` hours. The pump is quieter at a lower rate. Return the lowest whole-number rate at which all tanks are empty in time, or −1 if no rate is enough.

# Constraints
- 1 ≤ len(tanks) ≤ 100,000
- 1 ≤ tanks[i] ≤ 1,000,000,000 litres
- 1 ≤ hours ≤ 1,000,000,000

# Hints
1. If somebody suggests a rate, how do you find out whether it is enough?
2. The hours at rate r are the rounded-up quotients plus the moves. What happens to this number when r goes up?
3. So the rates split into "too slow" and "fast enough", with one border. What do you use to find a border?
4. At which rate does every tank take exactly one hour? What does it mean if even that is not enough?

# Coach
## Why is there no direct formula like total litres / hours?
- (x) Each tank is rounded up alone :: Two tanks of 1 litre need two hours at any rate, though the total is only 2 litres.
- ( ) The total number of litres can be too large :: Python handles large integers. The rounding is the obstacle.
- ( ) The tanks are not sorted :: The order makes no difference to the sum of hours.

## Which sentence makes a binary search valid?
- ( ) The hours fall by the same amount for each step of the rate :: They do not. At high rates the hours often stay the same.
- ( ) The tanks can be emptied in any order :: True, but it does not help to choose a rate.
- (x) If a rate is enough, every higher rate is enough :: No rounded-up quotient grows when the rate grows. So there is exactly one switch from "no" to "yes".

## Which upper limit is safe for the search?
- ( ) hours :: The rate and the hours have nothing to do with each other. One tank of 100 litres in 2 hours needs rate 50.
- (x) The largest tank :: At that rate every tank takes one hour, and no higher rate can do better. If this is not enough, nothing is.
- ( ) The average tank :: Tanks above the average would still take more than one hour.

# Brute
time: O(n · M) for a largest tank of M litres
space: O(1)
Try the rates 1, 2, 3, ... and return the first that is enough. With tanks of a billion litres this can take a billion passes.

```python
def quietest_rate(tanks, hours):
    moves = len(tanks) - 1
    if len(tanks) + moves > hours:
        return -1
    rate = 1
    while sum((t + rate - 1) // rate for t in tanks) + moves > hours:
        rate += 1
    return rate
```

# Optimal
time: O(n · log M)
space: O(1)
"Is this rate enough?" reads no, no, ..., yes, yes. Search for the first yes between 1 and the largest tank. Before that, check the impossible case: even at one hour per tank the moves are added on top.

```python
def quietest_rate(tanks, hours):
    left_over = hours - (len(tanks) - 1)     # hours for pumping
    if left_over < len(tanks):
        return -1

    def enough(rate):
        return sum((t + rate - 1) // rate for t in tanks) <= left_over

    lo, hi = 1, max(tanks)
    while lo < hi:
        mid = (lo + hi) // 2
        if enough(mid):
            hi = mid
        else:
            lo = mid + 1
    return lo
```

# Idiomatic
time: O(n · log M)
space: O(1)
`bisect_left` can search a `range` with a key. The key gives False or True, and the search looks for the first True. `-(-t // r)` is the usual short way to round up.

```python
from bisect import bisect_left

def quietest_rate(tanks, hours):
    pumping = hours - (len(tanks) - 1)
    if pumping < len(tanks):
        return -1

    def enough(r):
        return sum(-(-t // r) for t in tanks) <= pumping

    rates = range(1, max(tanks) + 1)
    return rates[bisect_left(rates, True, key=enough)]
```

# Correctness
**The check is right.** A tank with t litres takes ⌈t / r⌉ hours at rate r, and there are n − 1 moves, whatever the order.

**It switches once.** For r < s, ⌈t / s⌉ ≤ ⌈t / r⌉ holds for each tank. So if r is enough, s is too.

**The limits are right.** At rate `max(tanks)` each tank takes one hour, which is the minimum. If n + (n − 1) hours do not fit, the answer is −1. Otherwise `hi` starts at a rate that works. The search keeps "all rates below `lo` are too slow, `hi` is enough", and ends with both equal: the lowest sufficient rate.

# Wrong turns
- Rounding with `t // rate + 1`. For 6 litres at rate 3 that gives 3 hours, not 2.
- Using `ceil(t / rate)` for very large values. The quotient is a float and can be off by one. Whole-number arithmetic is safe.
- Forgetting the impossible case. The search then returns `max(tanks)`, a rate that is not enough.

# Interview
- Can you raise the lower limit? => Yes. The rate must be at least total litres / pumping hours, rounded up. It saves a few steps, not more than that.
- What if two pumps work at the same time on different tanks? => For a fixed rate each tank has a fixed number of hours. Sharing them fairly between two pumps is a partition problem, and the check becomes hard.
- What if the rate may be a fraction? => Halve the range about 60 times, or notice that the best rate is always some t / k, a tank divided by a whole number of hours.

# Edge cases
- One tank: no moves.
- Exactly 2n − 1 hours: the rate must be the largest tank.
- More hours than litres: rate 1.
- Too few hours: −1.

# Bug
tag: off-by-one
The hours are rounded with `t // rate + 1`. When the rate divides a tank exactly, this counts an hour too many, and the result is a higher rate than needed.

```python
def quietest_rate(tanks, hours):
    pumping = hours - (len(tanks) - 1)
    if pumping < len(tanks):
        return -1
    lo, hi = 1, max(tanks)
    while lo < hi:
        mid = (lo + hi) // 2
        if sum(t // mid + 1 for t in tanks) <= pumping:
            hi = mid
        else:
            lo = mid + 1
    return lo
```

# Tests
```tests
entry = "quietest_rate"
examples = [
    (([6, 10, 3], 8), 4, "2 + 3 + 1 hours of pumping, 2 of moving"),
    (([100], 2), 50, "one tank, no moves"),
    (([1, 1], 2), -1, "two tanks and one move take at least 3 hours"),
]
edges = [(([5], 1), "single"), (([4, 9, 2], 5), "boundary"), (([3, 3], 1000), "plenty-of-time"), (([7, 7, 7], 4), "impossible"), (([8, 8, 8], 14), "all-equal")]
def gen(rng):
    n = rng.randint(1, 6)
    return ([rng.randint(1, 20) for _ in range(n)], rng.randint(1, 30))
def big(rng, n):
    return ([rng.randint(10**8, 10**9) for _ in range(n)], 3 * n)
sizes = [500, 1500, 4500]
```
