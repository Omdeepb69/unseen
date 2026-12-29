---
id: dp-optimisation
claim: Before speeding up a transition, watch how its winning choice moves. That movement decides which trick fits.
minutes: 34
---
## say: The state is right and it is still slow
You have a correct recurrence with n states. Each one scans up to n earlier states, so the total is O(n²). For n = 100,000 that is out of reach.

The states cannot be reduced further. What is left is the **scan** inside the transition. Compare two neighbouring scans, as you did with windows: most candidates are the same.

This lesson has four tools. Each has a **condition**. Without the condition, the tool gives wrong answers without complaint.

## say: Tool 1, a running sum
Count the ways to climb `n` steps when each move covers 1 to `k` steps:

`ways[i] = ways[i - 1] + ways[i - 2] + ... + ways[i - k]`

The sum for `i + 1` covers almost the same cells. One enters, one leaves. So keep the sum in a variable, or use [[prefix-sums]] over the table while it grows.

**Condition:** the transition is a sum, and the cells it reads form a contiguous range. Sums can be undone by subtracting. A maximum cannot, and that is why it needs another tool.

## fix: The cell that leaves
`window` should be the sum of the last `k` cells before `i`. The answers are right up to n = k and then too large.

- hint: For k = 2 and i = 3, the window should be ways[1] + ways[2]. Which cell must leave after i = 2?
- hint: Before computing cell i, the oldest allowed cell is i − k. So cell i − k − 1 has to go.

```python
def climb(n, k):
    ways = [1] + [0] * n
    window = 0
    for i in range(1, n + 1):
        window += ways[i - 1]
        if i > k + 1:
            window -= ways[i - k - 2]
        ways[i] = window
    return ways[n]
```

```tests
entry = "climb"
cases = [((5, 2), 8), ((3, 3), 4), ((4, 1), 1, "single steps"), ((0, 3), 1, "no steps"), ((6, 3), 24)]
```

```solution
def climb(n, k):
    ways = [1] + [0] * n
    window = 0
    for i in range(1, n + 1):
        window += ways[i - 1]
        if i > k:
            window -= ways[i - k - 1]
        ways[i] = window
    return ways[n]
```

## say: Tool 2, a monotonic queue
Now the transition is a **best** over a sliding range:

`best[i] = value[i] + max(best[i - k], ..., best[i - 1])`

A candidate that is older *and* not better than a newer one can never win again: it leaves the range earlier. Throw it away. The rest is a queue with falling values, as in [[monotonic-queue]], and its front is the maximum.

**Condition:** the range moves only forwards, and the part of the score that depends on `j` is a fixed number for each `j`. It must not change with `i`.

## watch: The queue of candidates
`queue` holds indexes. Its values in `best` fall from front to back.

```python
from collections import deque

value, k = [3, -2, -4, 5, -1, 2], 2
best = [value[0]]
queue = deque([0])
for i in range(1, len(value)):
    if queue[0] < i - k:                   # too old
        queue.popleft()
    best.append(value[i] + best[queue[0]])
    while queue and best[queue[-1]] <= best[i]:
        queue.pop()                        # older and not better
    queue.append(i)

print(best)
```

## quiz: Separate i from j
A jump from j to i costs `3 * (i - j)`. So `best[i] = value[i] + max over j of (best[j] − 3·(i − j))`. Can the queue still be used?

- ( ) No, the penalty changes with every i :: It changes by the same amount for *all* candidates, so their ranking stays the same.
- ( ) Yes, if the queue stores best[j] and the penalty is ignored :: Then candidates would be ranked wrongly. An older one pays more.
- (x) Yes, rank candidates by best[j] + 3·j and subtract 3·i afterwards :: 3·(i − j) splits into a part with only i and a part with only j. The second part is a fixed number per candidate.

## optimise: Hopping along tiles
Each tile has a score, possibly negative. Start on tile 0, finish on the last tile, and hop 1 to `k` tiles forward each time. Every tile you stand on counts. The function is right, but it scans `k` cells for every tile. Make it O(n).

- hint: The scan asks for the maximum of a sliding range of `best`.
- hint: Keep a deque of indexes whose `best` values fall. Drop the front when it is more than k behind.
- hint: After computing `best[i]`, remove from the back everything that is not better, then append i.

```python
def hop(score, k):
    best = [score[0]]
    for i in range(1, len(score)):
        reach = best[max(0, i - k):i]
        best.append(score[i] + max(reach))
    return best[-1]
```

```tests
entry = "hop"
cases = [(([3, -2, -4, 5, -1, 2], 2), 8), (([1, -1, -2, 4, -7, 3], 2), 7), (([10, -5, -2, 4, 0, 3], 3), 17), (([5], 1), 5, "one tile"), (([-1, -2, -3], 1), -6, "every tile"), (([1, -9, -9, 1], 5), 2, "one long hop")]
def big(rng, n): return ([-rng.randint(1, 100) for _ in range(n)], n // 3)
sizes = [2000, 15000, 60000]
```

```solution
from collections import deque

def hop(score, k):
    best = [score[0]]
    queue = deque([0])
    for i in range(1, len(score)):
        if queue[0] < i - k:
            queue.popleft()
        best.append(score[i] + best[queue[0]])
        while queue and best[queue[-1]] <= best[i]:
            queue.pop()
        queue.append(i)
    return best[-1]
```

## say: Tool 3, cuts that only move right
Cut a list into exactly `b` blocks, as in [[dp-partition]]. One layer is

`new[i] = min over j < i of old[j] + cost(j, i)`

Let `cut(i)` be the winning `j`. For many costs the winning cut **never moves left** when `i` grows.

Then use [[divide-conquer]]. Compute the middle `i` with a full scan. Its cut splits the candidates: smaller `i` need only cuts up to it, larger `i` only cuts from it on. Repeat on both sides. Each level of the recursion scans about n candidates in total, so a layer costs O(n log n) instead of O(n²).

**Condition:** cut(i) ≤ cut(i + 1). It must follow from the cost, not from a hope.

## run: Look at the cuts
Print the winning cuts of the second layer. For squared block sums they move only to the right. Then set `power` to 0.5 and watch the order break.

```python
from itertools import accumulate

power = 2
nums = [2, 1, 9, 1, 2, 1, 1, 1, 9]
total = list(accumulate(nums, initial=0))
n = len(nums)

def cost(j, i):
    return (total[i] - total[j]) ** power

one = [cost(0, i) for i in range(n + 1)]
cuts = [min(range(1, i), key=lambda j: one[j] + cost(j, i))
        for i in range(2, n + 1)]
print(cuts, cuts == sorted(cuts))
```

## say: When may you trust it?
There is a test on the cost alone. Take four positions a ≤ b ≤ c ≤ d and compare two ways to cover them with two blocks:

- crossing: `cost(a, c) + cost(b, d)`
- nested: `cost(a, d) + cost(b, c)`

If crossing is **never more expensive** than nested, the cuts of every layer move only to the right. This is called the quadrangle inequality.

For squared sums of non-negative numbers it holds: one very large block is worse than two medium ones. With square roots, large blocks are cheap, the inequality turns round, and the cuts jump.

In practice: write the O(n²) version, check `cuts == sorted(cuts)` on random inputs, then look for the proof.

## order: One layer by divide and conquer
`old` is the previous layer. Cuts for positions lo to hi lie between `first` and `last`.

```python
def layer(old, cost, n):
    new = [float("inf")] * (n + 1)
    def solve(lo, hi, first, last):
        if lo > hi:
            return
        mid = (lo + hi) // 2
        cuts = range(first, min(mid - 1, last) + 1)
        new[mid], cut = min((old[j] + cost(j, mid), j) for j in cuts)
        solve(lo, mid - 1, first, cut)
        solve(mid + 1, hi, cut, last)
    solve(1, n, 0, n - 1)
    return new
print(layer([0, 1, 4, 9, 16], lambda j, i: (i - j) ** 2, 4))
```

```distract
        solve(lo, mid - 1, cut, last)
        solve(mid + 1, hi, first, cut)
```

## say: Tool 4, candidates as lines
Jobs run in batches. A batch costs a setup fee `s` plus the **square** of its total size. With prefix totals `T`:

`cost[i] = min over j of cost[j] + (T[i] − T[j])² + s`

Expand the square. `T[i]² + s` does not depend on `j`. What remains is

`−2·T[j]·T[i] + (cost[j] + T[j]²)`

There is a product of an i-part and a j-part, so the queue from tool 2 fails: the ranking of candidates changes with `i`. But read it as a function of `x = T[i]`: it is a **straight line** with slope `−2·T[j]` and height `cost[j] + T[j]²`.

So each candidate is a line, and the transition asks: which line is lowest at `x`? This is the **convex hull trick**.

## predict: Which line is lowest?
Three lines as (slope, height). For each x the lowest value wins. What are the winning indexes for x = 0 to 4?

```python
lines = [(0, 0), (-1, 3), (-3, 6)]
winners = []
for x in range(5):
    heights = [m * x + b for m, b in lines]
    winners.append(heights.index(min(heights)))
print(winners)
```

- (x) [0, 0, 0, 2, 2] :: At x = 2 the values are 0, 1, 0, and the first wins. At x = 3 they are 0, 0, −3. Line 1 is never strictly lowest, so it can be deleted for good.
- ( ) [0, 0, 1, 2, 2] :: At x = 2 line 1 has the value 1, but line 0 has 0.
- ( ) [0, 1, 1, 2, 2] :: Line 1 starts at height 3 and falls by 1 per step. The others meet before it gets low enough.

## say: Two kinds of rubbish
Slopes fall from line to line, because `T` grows. So later lines win for larger `x`, and the queries `x = T[i]` grow too. Keep the useful lines in a deque:

- **Front:** if the second line is already at least as low as the first at `x`, the first is finished. It will never be lowest again.
- **Back:** before adding line `c`, look at the last two, `a` and `b`. If `c` overtakes `a` no later than `b` does, then `b` is never strictly lowest. Remove it.

Every line enters once and leaves at most once: O(n) in total.

**Condition:** the mixed term is a product of an i-part and a j-part. With slopes and queries both in order, a deque is enough. If the queries are not in order, search the lines with binary search.

## fill: Batches with a setup fee
All sizes are positive. Fill in the line for each candidate, using the formula above.

- hint: The first line belongs to j = 0, where T[0] = 0 and cost[0] = 0.
- hint: The line's value at x is only the part that depends on j. Add the rest, `x * x + setup`, afterwards.
- hint: The new line uses the cost that was computed a moment ago: slope `-2 * x`, height `cost[-1] + x * x`.

```python
from collections import deque
from itertools import accumulate

def batches(sizes, setup):
    def at(line, x):
        return line[0] * x + line[1]

    def useless(a, b, c):        # does c overtake a before b does?
        return ((c[1] - a[1]) * (a[0] - b[0])
                <= (b[1] - a[1]) * (a[0] - c[0]))

    cost = [0]
    lines = deque([(0, 0)])
    for x in accumulate(sizes):
        while len(lines) > 1 and at(lines[1], x) <= at(lines[0], x):
            lines.popleft()
        cost.append(at(lines[0], x) + ___)
        new = (___, ___)
        while len(lines) > 1 and useless(lines[-2], lines[-1], new):
            lines.pop()
        lines.append(new)
    return cost[-1]
```

```tests
entry = "batches"
cases = [(([1, 2, 3, 4], 5), 49), (([3], 2), 11, "one job"), (([], 9), 0, "no jobs"), (([1, 1, 1, 1], 100), 116, "one batch"), (([5, 5, 5], 0), 75, "no fee")]
def big(rng, n): return ([rng.randint(1, 9) for _ in range(n)], 500)
sizes = [500, 4000, 30000]
```

```solution
from collections import deque
from itertools import accumulate

def batches(sizes, setup):
    def at(line, x):
        return line[0] * x + line[1]

    def useless(a, b, c):        # does c overtake a before b does?
        return ((c[1] - a[1]) * (a[0] - b[0])
                <= (b[1] - a[1]) * (a[0] - c[0]))

    cost = [0]
    lines = deque([(0, 0)])
    for x in accumulate(sizes):
        while len(lines) > 1 and at(lines[1], x) <= at(lines[0], x):
            lines.popleft()
        cost.append(at(lines[0], x) + x * x + setup)
        new = (-2 * x, cost[-1] + x * x)
        while len(lines) > 1 and useless(lines[-2], lines[-1], new):
            lines.pop()
        lines.append(new)
    return cost[-1]
```

## key: Read the transition, then choose
**Sum over a range:** prefix sums.

**Best over a sliding range, j-part fixed:** monotonic queue.

**Layers whose cuts never move left:** divide and conquer.

**A product of an i-part and a j-part:** convex hull trick.

**None of these:** keep the slow version. It is correct.

## quiz: Which tool?
`f[i] = min over j < i of f[j] + a[j] · b[i]`, with `a` falling and `b` rising. Which tool fits?

- ( ) A monotonic queue, since the minimum moves with i :: The score of a candidate depends on `b[i]`, so an order that is right now can be wrong later.
- (x) The convex hull trick, one line for each j :: The mixed term is a product. Falling slopes and rising queries even allow the simple deque version.
- ( ) Prefix sums over f, one difference per i :: That works for sums. A minimum of products cannot be obtained by subtracting.

## recall: Which question do you ask before speeding up a DP transition?
How does the scan for i + 1 differ from the scan for i, and how does the winning choice move? The answer decides the tool.

## recall: When does a monotonic queue replace the inner scan?
When the range of candidates only moves forwards and the part of the score that depends on j is a fixed number for each candidate.

## recall: What is the condition for the divide and conquer speed-up, and how do you test it?
The best cut never moves left as i grows. Test it by printing the cuts of the slow version on random inputs. The quadrangle inequality of the cost proves it.

## recall: Which form of transition calls for the convex hull trick?
A minimum or maximum over j that contains a product of an i-part and a j-part. Each j is a line, and the i-part is the place where the lines are read.

## recall: Why does a running sum not work for a sliding maximum?
A sum can be undone by subtracting the value that leaves. After the maximum leaves, nothing tells you the next largest value.
