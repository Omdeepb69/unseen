---
id: search-answer
claim: When checking an answer is easier than finding it, search the answers instead of the input.
minutes: 24
---
## say: You can check it, but you cannot find it
Four boxes of letters, `[28, 9, 17, 6]`, must be stamped within 5 hours. A machine stamps `s` letters an hour, one box at a time, and never starts a second box in the same hour. What is the slowest speed that finishes in time?

There is no formula. Hours per box are rounded up, and the roundings interact.

But suppose someone suggests a speed. Can you **check** it? Yes, by adding up a few divisions. So you could check speed 1, 2, 3, ... until one works.

Now ask what the sequence of results looks like.

## predict: The shape of the checks
Every speed from 14 to 20 is checked in turn. What is printed?

```python
from math import ceil
boxes = [28, 9, 17, 6]
def works(s):
    return sum(ceil(b / s) for b in boxes) <= 5
print([s for s in range(14, 21) if works(s)])
```

- (x) [17, 18, 19, 20] :: At 17 the hours are 2 + 1 + 1 + 1 = 5. Every faster speed works too, so the checks read False, False, False, True, True, True, True.
- ( ) [17] :: 17 is the first speed that works. A faster machine never needs more hours, so all later ones work as well.
- ( ) [] :: That assumes the speed must reach 28, the largest box. One box may take two hours here, because there are 5 hours for 4 boxes.

## key: Monotone answers
If one candidate works and every larger one must work too, then the checks have a single switch. The smallest workable answer is the first True, and [[binary-search]] finds it.

You need two parts: a `works(x)` that is right, and a reason why it can switch only once.

## watch: Searching speeds
There is no list to search here. `lo` and `hi` are speeds.

```python
def slowest_speed(boxes, hours):
    def works(speed):
        need = 0
        for b in boxes:
            need += (b + speed - 1) // speed   # round up
        return need <= hours

    lo, hi = 1, max(boxes)       # hi surely works
    while lo < hi:
        mid = (lo + hi) // 2
        if works(mid):
            hi = mid
        else:
            lo = mid + 1
    return lo

print(slowest_speed([28, 9, 17, 6], 5))
```

`(b + s - 1) // s` rounds up using whole numbers only. `ceil(b / s)` goes through a float and can be wrong for very large values.

## quiz: The cost
There are n boxes and the largest holds M letters. What does the search cost?

- ( ) O(n + log M) :: That would be one check in total. Every halving step runs a full check.
- ( ) O(n · M) :: That is trying the speeds 1, 2, 3, ... one after another.
- (x) O(n · log M) :: About log₂ M candidates are checked, at O(n) each. For M = 1,000,000,000 that is 30 passes over the boxes.

## say: The recipe
1. **Name the answer** as a number x: a speed, a capacity, a time, a distance.
2. **Say the monotone sentence**: "if x works, then x + 1 works, because ...". If you cannot finish it, stop.
3. **Write works(x)** for a fixed x. It is an easier problem, often a greedy pass.
4. **Pick bounds.** `hi` must be a value that surely works, since the search may return it without ever checking it. `lo` is the smallest value that makes sense.
5. **Search** for the first True. If the pattern is True True False, search for the first False and step back one.

The words "smallest maximum", "largest minimum" and "least ... so that ... within" are strong signals.

## order: A check that is a greedy pass
Parcels must be shipped in the given order. A van of capacity `cap` loads parcels until the next one does not fit. That van leaves, one per day. Build the check.

```python
def works(weights, days, cap):
    used, load = 1, 0
    for w in weights:
        if load + w > cap:
            used += 1
            load = 0
        load += w
    return used <= days
print(works([5, 1, 3, 2, 4, 2], 3, 6))
print(works([5, 1, 3, 2, 4, 2], 3, 5))
```

```distract
            load = w
    used, load = 0, 0
```

## quiz: The lower bound for the van
Parcels weigh `[5, 1, 3, 2, 4, 2]`. If the search starts with `lo = 1`, the check above can be asked about a capacity of 2. What does it do?

- ( ) It raises an error :: Nothing in the code complains when a single parcel exceeds the capacity.
- (x) It loads a parcel of 5 into a van that carries 2 :: After starting a new van it adds the parcel without asking whether it fits. With enough days the check says True for an impossible capacity. Start at `lo = max(weights)`.
- ( ) It always returns False, which is harmless :: With many days allowed it returns True: every parcel gets its own overloaded van.

## fix: The bound nobody checked
Machine i makes one part every `times[i]` minutes. All run in parallel. Return the least number of minutes to make `goal` parts. It passes the easy tests and fails when there are few machines.

- hint: `works` is correct and so is the loop. What does the search return if no candidate below `hi` works?
- hint: Try one machine with time 5 and goal 3. The answer is 15. What is `hi`?
- hint: One machine alone, say the fastest, can always finish the job. How long does it need?

```python
def least_time(times, goal):
    def works(t):
        return sum(t // m for m in times) >= goal
    lo, hi = 0, max(times)
    while lo < hi:
        mid = (lo + hi) // 2
        if works(mid):
            hi = mid
        else:
            lo = mid + 1
    return lo
```

```tests
entry = "least_time"
cases = [(([5], 3), 15, "one machine"), (([1, 2, 3], 5), 3), (([2, 3], 1), 2), (([4, 4], 4), 8), (([7, 9], 0), 0, "nothing to make")]
```

```solution
def least_time(times, goal):
    def works(t):
        return sum(t // m for m in times) >= goal
    lo, hi = 0, min(times) * goal
    while lo < hi:
        mid = (lo + hi) // 2
        if works(mid):
            hi = mid
        else:
            lo = mid + 1
    return lo
```

## write: The largest smallest gap
Beacons can stand at the given `spots` along a road. Place exactly `count` of them (count ≥ 2, and there are at least that many spots) so that the **smallest distance between two beacons is as large as possible**. Return that distance. Spots are distinct and unsorted.

- hint: Fix a gap g. Can you place `count` beacons at least g apart? Walk from the left and take every spot that is far enough from the last one taken.
- hint: If gap g is possible, so is every smaller gap. The pattern is True True False, and you want the last True.
- hint: Search for the first g that does **not** work, from 1 to (largest spot − smallest spot + 1), then return that minus 1.

```python
def widest_gap(spots, count):
    pass
```

```tests
entry = "widest_gap"
cases = [(([3, 20, 7, 12, 1], 3), 8), (([5, 1], 2), 4, "two spots"), (([1, 2, 3, 4], 4), 1, "all used"), (([10, 0, 100], 2), 100, "both ends"), (([1, 2, 3, 100], 3), 2)]
def big(rng, n): return (rng.sample(range(n * 100), n), n // 2)
sizes = [1000, 3000, 9000]
```

```solution
def widest_gap(spots, count):
    spots = sorted(spots)

    def works(gap):
        placed, last = 1, spots[0]
        for s in spots:
            if s - last >= gap:
                placed += 1
                last = s
        return placed >= count

    lo, hi = 1, spots[-1] - spots[0] + 1
    while lo < hi:
        mid = (lo + hi) // 2
        if not works(mid):
            hi = mid
        else:
            lo = mid + 1
    return lo - 1
```

## say: The edge of validity
Some checks look monotone and are not. "Can 24 tiles be split into x equal groups?" is True for 6, False for 7, True for 8. The search still returns something. Say the "because" before you trust it, and compare with a linear scan on small inputs.

If the answer is a real number, halve a fixed number of times, for example 60, instead of waiting for `lo == hi`. Floats may never meet.

And if a formula or one greedy pass gives the answer directly, the search is wasted effort.

## recall: What two things must you have before searching on the answer?
A correct check for one fixed candidate, and a reason why the checks switch only once as the candidate grows.

## recall: Why must the upper bound be a value that surely works?
The search returns hi without checking it if nothing smaller works. A bound that is too low comes back as a wrong answer, with no error.

## recall: Which phrases suggest binary search on the answer?
"Minimise the maximum", "maximise the minimum", "least speed, capacity or time so that it can be done within a limit".

## recall: What is the total cost of a search on the answer?
The cost of one check times log₂ of the size of the answer range. The range may be huge, since 1,000,000,000 candidates need only about 30 checks.

## recall: How do you handle "largest x that still works"?
The pattern is True then False. Find the first x that fails and return x − 1, or search with the mid rounded up.
