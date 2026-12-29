---
id: dp-bitmask
claim: If only the set of used items matters and not their order, n! arrangements collapse into 2ⁿ sets.
minutes: 28
---
## say: Who does what?
Four workers, four jobs. `cost[w][j]` is what worker `w` charges for job `j`. Everyone gets exactly one job. Which assignment is cheapest?

Letting each worker take the cheapest free job is risky: the first one may grab the job that the last one needed. Trying every assignment is safe: 4 × 3 × 2 × 1 = 24.

For 12 workers there are 479,001,600. But most of that work is repeated, and [[dp-state]] tells you how to see it.

## quiz: What must be remembered?
Workers choose in order: 0, 1, 2, and so on. It is worker 3's turn. What does she need to know about the past?

- ( ) Which worker took which job :: Who holds a job makes no difference to her. The jobs are gone either way.
- (x) The set of jobs already taken :: Two pasts with the same set leave the same choices and the same costs for everyone who follows. The cheaper past wins.
- ( ) How many jobs are taken :: She knows that already: three. But she must know *which* three, or she cannot choose.

## predict: Orders and sets
This compares the number of arrangements of 12 jobs with the number of sets of jobs.

```python
from math import factorial
print(factorial(12), 2 ** 12)
```

- ( ) 479001600 144 :: 144 is 12². A set answers yes or no for each of the 12 jobs, so the twos multiply.
- ( ) 4096 479001600 :: The arrangements are the larger number, by a factor of more than 100,000.
- (x) 479001600 4096 :: Every set of k taken jobs stands for k! orders in which they were taken. This collapse is the whole gain.

## say: A set as a list index
From [[bitmasks]] you know that a whole number can represent a set: bit `j` is 1 if job `j` is taken. So `best` can be an ordinary list with 2ⁿ cells.

- is job j taken? `mask >> j & 1`
- take job j: `mask | 1 << j`
- how many are taken? `mask.bit_count()`

`best[mask]` is the least cost at which the first workers take exactly the jobs in `mask`. How many workers is that? As many as there are bits. So the worker's number does not have to be in the state: it follows from the mask.

## watch: Three workers
For each set, the next worker tries every free job. The result is pushed into the larger set.

```python
cost = [[4, 2, 8], [4, 3, 7], [3, 1, 6]]
n = len(cost)
best = [0] + [99] * (2 ** n - 1)

for mask in range(2 ** n):
    worker = mask.bit_count()
    for job in range(n):
        if not mask >> job & 1:
            more = mask | 1 << job
            price = best[mask] + cost[worker][job]
            best[more] = min(best[more], price)

print(best)
```

## quiz: Why is counting upwards enough?
The masks are visited as plain numbers 0, 1, 2, 3 and so on. Why is `best[mask]` final when we reach it?

- (x) Every set it was built from is a smaller number :: All sets that push into `mask` lack one of its bits. They were visited earlier.
- ( ) Because smaller numbers always contain fewer jobs :: Not true: 4 is one job and 3 is two jobs. The argument needs subsets only, not sizes.
- ( ) It is not final, the loop must be repeated :: Every arrow goes from a smaller to a larger number, so one pass is enough.

## key: DP over subsets
**State:** the set of items already used, as a bitmask.

**Order:** masks ascending, because every proper subset is a smaller number.

**Limit:** 2ⁿ × n steps. In plain Python that means n up to about 16.

## say: When the last item matters too
A courier must visit all shops, and the time between shops depends on the pair. Two pasts have visited the same shops, but one ends at the harbour and the other at the station. Their next steps cost different amounts.

The set alone is too small. Add the **last** place: `best[mask][last]` is the shortest route that visits exactly the shops in `mask` and ends at `last`.

The order *inside* the route is still forgotten, and that is where the saving comes from: 2ⁿ × n states with n choices each, instead of n! routes.

## order: Shortest route through all shops
The courier may start anywhere and need not return. Build the memo version, defined from the current shop onwards.

```python
from functools import cache
def shortest(dist):
    n = len(dist)
    full = 2 ** n - 1
    @cache
    def go(mask, last):
        if mask == full:
            return 0
        return min(dist[last][nxt] + go(mask | 1 << nxt, nxt)
                   for nxt in range(n) if not mask >> nxt & 1)
    return min(go(1 << s, s) for s in range(n))
print(shortest([[0, 5, 1], [5, 0, 2], [1, 2, 0]]))
```

```distract
    full = 2 * n
        return min(dist[last][nxt] + go(mask, nxt)
```

## fix: Testing the wrong bit
The assignment function returns impossible values for three workers. One condition does not ask what it seems to ask.

- hint: For job 0, what is `mask & 0`?
- hint: The job number is a position. You need the number that has only this bit set.

```python
def assign(cost):
    n = len(cost)
    best = [0] + [float("inf")] * (2 ** n - 1)
    for mask in range(2 ** n):
        worker = mask.bit_count()
        for job in range(n):
            if mask & job:
                continue
            more = mask | 1 << job
            if worker < n:
                price = best[mask] + cost[worker][job]
                best[more] = min(best[more], price)
    return best[-1]
```

```tests
entry = "assign"
cases = [(([[4, 2, 8], [4, 3, 7], [3, 1, 6]],), 12), (([ [7] ],), 7, "one worker"), (([[1, 2], [1, 9]],), 3, "greedy fails"), (([[9, 2, 7, 8], [6, 4, 3, 7], [5, 8, 1, 8], [7, 6, 9, 4]],), 13)]
```

```solution
def assign(cost):
    n = len(cost)
    best = [0] + [float("inf")] * (2 ** n - 1)
    for mask in range(2 ** n):
        worker = mask.bit_count()
        for job in range(n):
            if mask & 1 << job:
                continue
            more = mask | 1 << job
            price = best[mask] + cost[worker][job]
            best[more] = min(best[more], price)
    return best[-1]
```

## say: Fix the first free item
Pair up 14 people into 7 teams of two. `cost[a][b]` is the price of a team. The set of people already paired is a sufficient state.

If each step tries **every** free pair, the same pairing is built in 7! different orders. That is wasted choice.

Take the **lowest free person** instead. She needs a partner sooner or later, so decide it now. Only her partner is a real choice. This removes a factor of about n from the transitions, and the same trick works for groups, tilings and coverings.

## fill: Pairing up
Fill in the state update.

- hint: The first free person is the lowest bit that is 0.
- hint: After pairing `a` and `b`, both of their bits must be set.

```python
from functools import cache

def pair_up(cost):
    n = len(cost)

    @cache
    def best(mask):
        if mask == ___:
            return 0
        a = 0
        while mask >> a & 1:
            a += 1
        return min(cost[a][b] + best(___)
                   for b in range(___, n) if not mask >> b & 1)

    return best(0)
```

```tests
entry = "pair_up"
cases = [(([[0, 1, 9, 9], [1, 0, 9, 9], [9, 9, 0, 5], [9, 9, 5, 0]],), 6), (([[0, 3], [3, 0]],), 3, "one team"), (([],), 0, "nobody"), (([[0, 1, 2, 9], [1, 0, 9, 4], [2, 9, 0, 9], [9, 4, 9, 0]],), 6, "cheapest pair is a trap")]
```

```solution
from functools import cache

def pair_up(cost):
    n = len(cost)

    @cache
    def best(mask):
        if mask == 2 ** n - 1:
            return 0
        a = 0
        while mask >> a & 1:
            a += 1
        return min(cost[a][b] + best(mask | 1 << a | 1 << b)
                   for b in range(a + 1, n) if not mask >> b & 1)

    return best(0)
```

## predict: All subsets of a set
If the last decision is a whole **group** and not one item, you need every subset of a mask. This loop lists them. What is printed?

```python
mask = 0b1010
sub, found = mask, []
while sub:
    found.append(sub)
    sub = (sub - 1) & mask
print(found)
```

- ( ) [10, 9, 8, 7, 6, 5, 4, 3, 2, 1] :: Without `& mask` that would be right. The `&` removes all bits that are not in the set, so the loop jumps.
- (x) [10, 8, 2] :: The set {1, 3}, then {3}, then {1}. Subtracting 1 and cutting back to the mask gives the next smaller subset.
- ( ) [8, 2] :: The full set is a subset of itself and comes first.

## quiz: What does it cost?
You run that loop for **every** mask of n items. How many steps are there in total?

- (x) 3ⁿ :: Each item is in the subset, in the mask but not in the subset, or not in the mask: three options per item. For n = 14 that is about 4.8 million.
- ( ) 4ⁿ :: That would be 2ⁿ subsets for every mask. Small masks have far fewer.
- ( ) n · 2ⁿ :: That counts one step per item, not one per subset.

## write: Work sessions
Tasks take `tasks[i]` hours. A session lasts at most `limit` hours, and a task must be finished in the session in which it starts. No task is longer than `limit`. Return the fewest sessions that finish all tasks. There are at most 14 tasks.

- hint: Two pasts have done the same tasks. What else influences how the rest fits?
- hint: Store a pair for each mask: (sessions used, hours used in the last one). Which of two pairs is better? Python compares tuples in exactly that order.
- hint: Add task i: if it fits into the last session, the hours grow. Otherwise there is one more session, and its hours are `tasks[i]`.

```python
def sessions(tasks, limit):
    pass
```

```tests
entry = "sessions"
cases = [(([1, 2, 3], 3), 2), (([3, 1, 3, 1, 1], 8), 2), (([1, 2, 3, 4, 5], 15), 1, "all in one"), (([5, 5, 5], 5), 3, "one each"), (([4], 9), 1, "one task"), (([6, 5, 4, 3, 2, 2], 11), 2, "exact fit")]
def big(rng, n): return ([rng.randint(1, 9) for _ in range(n)], 12)
sizes = [7, 10, 13]
```

```solution
def sessions(tasks, limit):
    n = len(tasks)
    best = [(1, 0)] + [(n + 1, 0)] * (2 ** n - 1)
    for mask in range(2 ** n):
        count, used = best[mask]
        for i, hours in enumerate(tasks):
            if mask >> i & 1:
                continue
            if used + hours <= limit:
                option = (count, used + hours)
            else:
                option = (count + 1, hours)
            more = mask | 1 << i
            best[more] = min(best[more], option)
    return best[-1][0]
```

## recall: When does a subset DP replace trying all orders?
When the future depends only on which items were used, possibly plus the last one, and not on the order in which they were used.

## recall: Why is it correct to process masks in ascending numeric order?
Adding an item sets a bit and makes the number larger. So every set that leads to a mask is a smaller number and is already final.

## recall: When must the last item join the mask in the state?
When the cost of the next step depends on where you are now, as in a route.

## recall: Which n is realistic for a subset DP in plain Python?
About 16 for n · 2ⁿ steps, less if the last item is part of the state. Listing all subsets of all masks costs 3ⁿ, so about 13 or 14.

## recall: In a pairing problem, why always take the lowest free person?
She must be paired at some point anyway. Deciding about her now avoids building the same pairing in many different orders.
