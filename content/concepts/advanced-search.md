---
id: advanced-search
claim: Binary search needs a yes or no that flips once. Each variant finds a new question that does.
minutes: 30
---
## say: A valley has no yes or no
A shop earns too little when the price is too low, and too little when it is too high. Somewhere between lies the best price, and you can only ask "what is the profit at price x?".

[[search-answer]] needs a question whose answers go no, no, no, yes, yes. "Is the profit good?" gives no, yes, no. Halving on that would throw away the wrong half.

This lesson has three problems where plain binary search seems to fail. Each time, a better question saves it.

## say: What is worth your time
**Finding a peak** in O(log n) is a real interview question. It is the first part here, so learn it well.

Ternary search on real numbers, searching for the best ratio, and parallel binary search are contest tools. Read them as examples of the same idea, and come back when you need them.

## predict: Ask for the slope
Instead of "is it high?", ask "does it still rise from here to the next?". What does this print?

```python
profit = [1, 4, 6, 9, 8, 5, 2]
rising = []
for i in range(len(profit) - 1):
    rising.append(profit[i] < profit[i + 1])
print(rising)
```

- (x) [True, True, True, False, False, False] :: The answers flip once, at the peak. That is all binary search ever needed.
- ( ) [True, True, True, True, False, False] :: From 9 to 8 it already falls, so the fourth answer is False.
- ( ) [False, True, True, True, False, False] :: From 1 to 4 it rises, so the first answer is True.

## watch: Climbing to a peak
While the next value is higher, the peak lies to the right. Otherwise it is here or to the left.

```python
def peak(a):
    lo, hi = 0, len(a) - 1
    while lo < hi:
        mid = (lo + hi) // 2
        if a[mid] < a[mid + 1]:
            lo = mid + 1       # still rising
        else:
            hi = mid           # here or to the left
    return lo

print(peak([1, 4, 6, 9, 8, 5, 2]))
```

## quiz: Several peaks
The list is `[1, 5, 2, 3, 7, 6]`, and neighbours are never equal. What does `peak` guarantee?

- ( ) The highest value :: It follows slopes. It never sees the values it threw away, so it cannot compare peaks.
- (x) Some position higher than its neighbours :: `lo` is always entered by a rise and `hi` always starts a fall or is the end. Between a rise and a fall there is a peak.
- ( ) Nothing, there must be one peak only :: One peak is needed for the maximum. For any local peak the slopes at the two ends are enough.

## say: Real numbers: ternary search
If x can be any real number there is no "next" value. Compare two inner points instead, m1 < m2, for a function that falls and then rises.

- If f(m1) > f(m2), the lowest point is not left of m1. Otherwise both points would lie on the rising side, and f(m1) would be smaller.
- If f(m1) < f(m2), it is not right of m2, for the same reason.

Each round removes a third. Repeat a **fixed number of rounds**, for example 100. A loop such as `while hi - lo > 1e-12` can run for ever, because large floats are further apart than that.

## run: The lowest point of a curve
A cable costs 5 per metre in water and 3 on land. The function is a valley. Change the two prices and see where the landing point moves.

```python
from math import hypot

def cost(x):                  # come ashore at x
    return 5 * hypot(x, 30) + 3 * (100 - x)

lo, hi = 0.0, 100.0
for _ in range(100):
    m1 = lo + (hi - lo) / 3
    m2 = hi - (hi - lo) / 3
    if cost(m1) > cost(m2):
        lo = m1
    else:
        hi = m2
print(round(lo, 4), round(cost(lo), 4))
```

## quiz: Where it breaks
Ternary search looks for the minimum of `[4, 4, 4, 4, 1, 4]`. It compares positions 1 and 3 and finds 4 and 4. What now?

- ( ) Drop both outer thirds, the minimum is between them :: That is right for a strict valley. Here the minimum is at position 4, outside.
- ( ) Drop either third, ties do not matter :: Dropping the right third loses the 1.
- (x) It cannot decide :: A flat piece away from the bottom gives no slope. The function must fall strictly and then rise strictly, or you have to look at everything.

## say: The best ratio
Choose exactly k projects. Project i has gain g[i] and cost c[i]. Make **total gain / total cost** as large as possible.

Taking the k best single ratios is wrong. With gains 9, 1, 80 and costs 1, 2, 100 the best two ratios belong to the first and third, which together give 89/101. The first two give 10/3. So turn it around and guess: is a ratio of at least x possible?

sum(g) / sum(c) ≥ x means sum(g − x·c) ≥ 0

Now each project has its own number g − x·c, and the best k are the k largest. The question is easy, and it flips once: if x is possible, every smaller x is too.

This is binary search on the answer for a fraction, often called fractional programming.

## write: Best total ratio
Return the largest possible (sum of gains) / (sum of costs) when choosing exactly `k` projects. Costs are positive, gains are not negative. Answers within 0.000001 are accepted.

- hint: The answer lies between 0 and the best single ratio.
- hint: For a guess x compute g − x·c for all projects, sort, and add the k largest. Is the sum at least 0?
- hint: Run 60 rounds. Each halves the interval, so nothing is left to improve.

```python
def best_ratio(gains, costs, k):
    pass
```

```tests
entry = "best_ratio"
compare = "float"
cases = [(([5, 1], [1, 1], 1), 5.0), (([10, 1, 9], [10, 1, 10], 2), 1.0), (([3, 3], [2, 4], 2), 1.0, "take all"), (([0, 0], [1, 2], 1), 0.0, "no gain"), (([9, 1, 80], [1, 2, 100], 2), 10 / 3, "best singles mislead")]
```

```solution
def best_ratio(gains, costs, k):
    lo = 0.0
    hi = max(g / c for g, c in zip(gains, costs))
    for _ in range(60):
        x = (lo + hi) / 2
        spare = [g - x * c for g, c in zip(gains, costs)]
        spare.sort(reverse=True)
        if sum(spare[:k]) >= 0:
            lo = x
        else:
            hi = x
    return lo
```

## say: Many searches over one timeline
100,000 deliveries fill tanks, one after another. Each of 1,000 customers asks: after which delivery do **my** tanks together hold at least my target?

For one customer, binary search over time works, since levels only grow. But checking "after delivery 50,000" means replaying 50,000 deliveries. That is 1,000 customers × 17 checks × a replay: about 850,000,000 steps.

All customers replay **the same** timeline. So let them take their steps together. In each round every customer has one middle time. Sort the questions by time, replay once, and answer each question as its moment passes. 17 replays in total, not 17,000.

This is **parallel binary search**.

## fill: One replay per round
Fill the blanks. `deliveries` holds pairs `(tank, amount)`. A question is `(tanks, target)`. Answer with the number of deliveries needed, or -1.

- hint: `at[t]` collects the questions that want to look at the state after t deliveries.
- hint: If the target is reached at time t, the answer is t or earlier.
- hint: Otherwise the answer is later than t.

```python
def when_full(tank_count, deliveries, questions):
    m = len(deliveries)
    lo = [0] * len(questions)
    hi = [m + 1] * len(questions)          # m + 1: never
    while True:
        at = [[] for _ in range(m + 1)]
        busy = False
        for q in range(len(questions)):
            if lo[q] < hi[q]:
                at[(lo[q] + hi[q]) // 2].append(q)
                busy = True
        if not busy:
            break
        level = [0] * tank_count
        for t in range(m + 1):             # one replay
            if t > 0:
                tank, amount = deliveries[t - 1]
                level[tank] += amount
            for q in at[t]:
                tanks, target = questions[q]
                if sum(level[x] for x in tanks) >= target:
                    hi[q] = ___
                else:
                    lo[q] = ___
    return [x if x <= m else -1 for x in lo]
```

```tests
entry = "when_full"
cases = [((2, [(0, 5), (1, 3), (0, 4)], [([0], 6), ([0, 1], 8), ([1], 9), ([1], 0)]), [3, 2, -1, 0]), ((1, [], [([0], 1)]), [-1], "no deliveries"), ((3, [(2, 1)] * 5, [([2], 5), ([0, 2], 3)]), [5, 3])]
```

```solution
def when_full(tank_count, deliveries, questions):
    m = len(deliveries)
    lo = [0] * len(questions)
    hi = [m + 1] * len(questions)          # m + 1: never
    while True:
        at = [[] for _ in range(m + 1)]
        busy = False
        for q in range(len(questions)):
            if lo[q] < hi[q]:
                at[(lo[q] + hi[q]) // 2].append(q)
                busy = True
        if not busy:
            break
        level = [0] * tank_count
        for t in range(m + 1):             # one replay
            if t > 0:
                tank, amount = deliveries[t - 1]
                level[tank] += amount
            for q in at[t]:
                tanks, target = questions[q]
                if sum(level[x] for x in tanks) >= target:
                    hi[q] = t
                else:
                    lo[q] = t + 1
    return [x if x <= m else -1 for x in lo]
```

## key: One idea behind all of them
Find a yes-or-no question whose answer flips once.

A peak: "does it still rise?" A ratio: "is a sum of g − x·c at least 0?" Many searches: each has its own flip, and they share the cost of one replay per round.

## say: Two neighbours to know by name
**Fractional cascading** speeds up searching the same value in many sorted lists. Each list stores where its entries would fall in the next list, so only the first search costs O(log n). In Python, calling `bisect` on each list is nearly always faster.

`bisect_left` accepts a `key` function. For a yes-or-no question over a range you can write `bisect_left(range(n), True, key=ok)`, and Python runs the search for you. The answers must be all False, then all True.

## recall: Why does "is a[i] < a[i + 1]?" allow a binary search for a peak in an unsorted list?
If it rises at mid, a peak exists to the right. If it falls, one exists at mid or to the left. So one half can always be dropped while a peak stays inside.

## recall: What must hold for ternary search, and which input breaks it?
The function must fall strictly and then rise strictly, or the reverse. Flat stretches away from the optimum break it: two equal values do not tell on which side the optimum lies.

## recall: How do you turn "maximise sum of gains / sum of costs" into a yes-or-no question?
Guess x and ask whether some choice has sum(g − x·c) ≥ 0. Items then count independently, and the answer flips from yes to no once as x grows.

## recall: When does parallel binary search pay off?
When many queries each search the same timeline, and checking a moment requires replaying the timeline. All queries share one replay per round, so there are log n replays in total.

## recall: Why run ternary search on floats for a fixed number of rounds?
Floats have limited precision. A loop that waits for a tiny difference may never see it. A hundred rounds shrink the interval as far as floats allow.
