---
id: memoization
claim: If a function's answer depends only on its arguments, it never needs to compute the same question twice.
minutes: 24
---
## say: One staircase, thousands of calls
You climb a staircase with n steps, taking 1 or 2 steps at a time. In how many ways can you reach the top?

The last move was either a 1 or a 2. So the ways to step n are the ways to step n - 1 plus the ways to step n - 2. That is a complete recursive solution in three lines.

It is also hopeless for n = 80. Let us find out why.

## predict: How often is the same thing asked?
Count how many times `ways(1)` to `ways(5)` run while computing `ways(6)`. What is printed for the argument 2?

```python
from collections import Counter
calls = Counter()

def ways(n):
    calls[n] += 1
    if n <= 1:
        return 1
    return ways(n - 1) + ways(n - 2)

ways(6)
print(calls[2])
```

- ( ) 1 :: That is what you would hope for. But both ways(4) and ways(3) ask for ways(2), and each of them is called several times itself.
- ( ) 2 :: Two different functions ask for it, but they are called more than once.
- (x) 5 :: ways(3) runs 3 times and ways(4) runs 2 times. Each of these asks for ways(2) again.

## say: Only seven different questions
`ways(6)` makes 25 calls, but there are only 7 different arguments, 0 to 6. For n = 80 there are 81 different questions and more than 10¹⁶ calls.

The answer to `ways(2)` is the same every time. So write it down when you compute it first, and look it up afterwards.

A notebook of answers, indexed by the arguments, is a dictionary. The technique is called **memoization**, from "memo".

## watch: The notebook
Follow the calls. Notice that `ways(3)` is asked for a second time, and that this time nothing happens below it.

```python
memo = {}

def ways(n):
    if n <= 1:
        return 1
    if n in memo:            # answered before
        return memo[n]
    memo[n] = ways(n - 1) + ways(n - 2)
    return memo[n]

print(ways(5))
```

## key: Cost = questions × work per question
Every different argument is computed once. All further calls are lookups.

So count the **different argument tuples** and multiply by the work inside one call, without the recursive calls. For the staircase: n questions, constant work, O(n).

## run: One line in Python
`functools.cache` adds the notebook for you. The key is the tuple of arguments. `cache_info` shows how many calls were answered from the notebook.

```python
from functools import cache

@cache
def ways(n):
    if n <= 1:
        return 1
    return ways(n - 1) + ways(n - 2)

print(ways(80))
print(ways.cache_info())
```

## quiz: Counting the questions
A robot walks from the top left to the bottom right of a grid with r rows and c columns, only right or down. `paths(i, j)` calls `paths(i + 1, j)` and `paths(i, j + 1)` and is cached. What does it cost?

- ( ) O(2^(r + c)) :: That is the version without a cache, where each path is walked separately.
- ( ) O(r + c) :: That is the length of one path and the depth of the recursion, not the number of cells.
- (x) O(r · c) :: There are r · c different pairs (i, j), and each does one addition.

## order: Paths around the walls
A `#` is a wall. Put the lines in order. The tests for "outside" and "wall" must come before anything reads the cell.

```python
from functools import cache
grid = ["..#", "...", "#.."]

@cache
def paths(i, j):
    if i == 3 or j == 3 or grid[i][j] == "#":
        return 0
    if i == 2 and j == 2:
        return 1
    return paths(i + 1, j) + paths(i, j + 1)
print(paths(0, 0))
```

```distract
    return paths(i + 1, j + 1)
    if grid[i][j] == "#" or i == 3 or j == 3:
```

## predict: The answer that depends on something else
`bonus` is not an argument. What does the last line print?

```python
from functools import cache

bonus = 1

@cache
def reward(n):
    return n + bonus

reward(10)
bonus = 5
print(reward(10))
```

- (x) 11 :: The notebook has an entry for 10. It knows nothing about `bonus`, so the old answer comes back.
- ( ) 15 :: That would be right without the cache. With it, the function body does not run again.
- ( ) 16 :: The two bonuses are never added.

## fix: A key that says too little
`fits(i, room)` asks how many ways there are to choose some of the parcels from `i` on with a total of exactly `room`. For `[1, 2, 3]` and 3 the answer is 2: `1 + 2` and `3`. The code returns 1.

- hint: Which values change the result of fits?
- hint: Two calls with the same i but different room are different questions.
- hint: The key must contain everything the answer depends on: (i, room).

```python
def count_ways(parcels, room):
    memo = {}

    def fits(i, room):
        if room == 0:
            return 1
        if i == len(parcels) or room < 0:
            return 0
        if i not in memo:
            memo[i] = fits(i + 1, room) + fits(i + 1, room - parcels[i])
        return memo[i]

    return fits(0, room)
```

```tests
entry = "count_ways"
cases = [(([1, 2, 3], 3), 2), (([5, 5, 5], 5), 3, "three equal parcels"), (([2, 4], 5), 0, "impossible"), (([], 0), 1, "nothing to do"), (([1, 1, 1, 1], 2), 6, "pairs")]
```

```solution
def count_ways(parcels, room):
    memo = {}

    def fits(i, room):
        if room == 0:
            return 1
        if i == len(parcels) or room < 0:
            return 0
        key = i, room
        if key not in memo:
            without = fits(i + 1, room)
            memo[key] = without + fits(i + 1, room - parcels[i])
        return memo[key]

    return fits(0, room)
```

## optimise: Fewest coins
Return the smallest number of coins that add up to `amount`, or -1 if it cannot be done. Coins may be used any number of times. The code is correct but slow. Find out which question it asks again and again.

- hint: best(left) depends on left only. How many different values can left take?
- hint: Put @cache on the inner function, so that each call of fewest starts with an empty notebook.
- hint: Keep the inner function pure: it must return its answer and must not change anything outside.

```python
def fewest(coins, amount):
    def best(left):
        if left == 0:
            return 0
        options = [best(left - c) for c in coins if c <= left]
        return 1 + min(options, default=float("inf"))

    answer = best(amount)
    return answer if answer < float("inf") else -1
```

```tests
entry = "fewest"
cases = [(([1, 3, 4], 6), 2, "greedy would use 3"), (([5], 3), -1, "impossible"), (([2, 5], 0), 0, "nothing to pay"), (([2, 5], 11), 4), (([7], 14), 2, "one kind of coin")]
def big(rng, n): return ([2, 3, 7], n)
sizes = [20, 60, 180]
```

```solution
from functools import cache

def fewest(coins, amount):
    @cache
    def best(left):
        if left == 0:
            return 0
        options = [best(left - c) for c in coins if c <= left]
        return 1 + min(options, default=float("inf"))

    answer = best(amount)
    return answer if answer < float("inf") else -1
```

## predict: Lists as arguments
What happens here?

```python
from functools import cache

@cache
def total(values):
    return sum(values)

print(total([1, 2, 3]))
```

- (x) TypeError :: The arguments become a dictionary key, and a list has no hash. Pass a tuple, or better, an index into a list that stays fixed.
- ( ) 6 :: It would be 6 without the cache, or with the tuple (1, 2, 3).
- ( ) RecursionError :: Nothing here calls itself.

## say: Three practical limits
- **Depth.** Python stops at about 1,000 nested calls. `ways(5000)` fails even with a cache. Fill a list from small to large instead, or raise `sys.setrecursionlimit` with care.
- **Memory.** Each different question stays in the notebook. A million entries take on the order of 100 MB.
- **Key size.** A tuple of 1,000 items as an argument must be hashed at every call. Pass a position, not a slice.

And if no question ever comes back, the notebook is useless. When you list all orders of n items, every path is new, so a cache saves nothing.

## recall: Which two conditions make memoization worthwhile?
The function is pure: its answer depends only on its arguments. And the same arguments come back many times.

## recall: How do you estimate the running time of a memoized function?
Number of different argument tuples, times the work in one call without the recursive calls.

## recall: Your memoized function returns wrong answers, but the plain recursion is right. What do you check first?
Whether the key contains everything the answer depends on. A missing argument or a changing outer variable makes different questions share one entry.

## recall: Why does `@cache` fail with a list argument, and what do you do?
Arguments are used as a dictionary key and must be hashable. Pass a tuple, or keep the list outside, unchanged, and pass an index.

## recall: The recursion is cached but still crashes for n = 5000. Why?
The first descent is n calls deep, and Python limits the depth to about 1,000. Compute from small to large in a loop.
