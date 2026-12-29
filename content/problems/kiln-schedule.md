---
id: kiln-schedule
title: One kiln, many glazes
level: 3
concepts: [greedy, frequency, heap-patterns]
lookalikes: [sliding-window, intervals, backtracking]
tier: interview
minutes: 30
signature: def total_minutes(jobs: list[str], rest: int) -> int:
tell: Equal items must keep a distance, and only the total length matters. The most frequent item forces a frame.
transfer: false
related: [garland, loudest-errors]
---
# Statement
A pottery has one small kiln. Every job takes 1 minute and uses one glaze, written as a letter. After a glaze was fired, its fumes must clear: at least `rest` full minutes must pass before the **same** glaze is fired again. During that time the kiln can fire other glazes or stand empty.

You may choose the order of the jobs. Return the smallest number of minutes from the first job to the end of the last one.

# Constraints
- 1 ≤ len(jobs) ≤ 100,000
- Each job is an uppercase letter from A to Z
- 0 ≤ rest ≤ 1,000

# Hints
1. Take jobs A, A, A and a rest of 2. Draw the minutes. Which of them are forced, whatever else has to be done?
2. The most frequent glaze makes a frame: its firings with gaps of size `rest` between them. Where do the other jobs go?
3. If several glazes share the highest count, each of them adds one job after the last gap.
4. The frame can be too small for all jobs. Then no empty minute is needed at all. What is the answer in that case?

# Coach
## Glaze A occurs 4 times and rest is 3. How many minutes are needed at least, for A alone?
- ( ) 16 :: That counts a rest after the last firing, but nothing has to follow it.
- (x) 13 :: Three blocks of 1 + 3 minutes and then the last A: 3 × 4 + 1.
- ( ) 12 :: That is three blocks. The fourth firing is still missing.

## Glazes A and B both occur 4 times, rest is 3. What changes?
- (x) One more minute at the end :: B fits next to A in each block, and the last B comes after the last A: 14 minutes.
- ( ) The time doubles :: The Bs use gaps that would otherwise be empty.
- ( ) Nothing :: There are three gaps but four Bs. The last one needs its own minute.

## The jobs are A, A, B, C, D and rest is 1. The frame A _ A has 3 minutes. What is the answer?
- ( ) 3 :: One gap has room for one job, but three are waiting. Five jobs cannot be done in 3 minutes.
- ( ) 6 :: No empty minute is needed. The gap may be longer than the rest demands.
- (x) 5 :: A B C D A works. When the jobs overflow the gaps, the kiln is never empty and the answer is the number of jobs.

# Brute
time: O(minutes × glazes)
space: O(glazes)
Play through the schedule minute by minute. Among the glazes that may be fired, take the one with the most jobs left. This gives a real schedule, but it also steps through every empty minute.

```python
def total_minutes(jobs, rest):
    left, ready = {}, {}
    for g in jobs:
        left[g] = left.get(g, 0) + 1
        ready[g] = 0
    minute = 0
    while left:
        best = None
        for g in left:
            if ready[g] <= minute:
                if best is None or left[g] > left[best]:
                    best = g
        if best:
            left[best] -= 1
            ready[best] = minute + rest + 1
            if left[best] == 0:
                del left[best]
        minute += 1
    return minute
```

# Optimal
time: O(n)
space: O(1)
Only the counts matter. If the highest count is `top`, the frame has `top - 1` blocks of `rest + 1` minutes, followed by one job for each glaze that reaches `top`. If the jobs do not fit into the frame, the blocks grow and no minute stays empty, so the answer is the number of jobs.

```python
from collections import Counter

def total_minutes(jobs, rest):
    counts = Counter(jobs).values()
    top = max(counts)
    ties = sum(c == top for c in counts)
    frame = (top - 1) * (rest + 1) + ties
    return max(len(jobs), frame)
```

# Idiomatic
time: O(n)
space: O(1)
Count the empty minutes instead. The top glaze opens `(top - 1) * rest` slots. Every other glaze fills at most one slot per gap, so at most `top - 1`. What is left over stays empty.

```python
from collections import Counter

def total_minutes(jobs, rest):
    counts = sorted(Counter(jobs).values(), reverse=True)
    gaps = counts[0] - 1
    empty = gaps * rest - sum(min(c, gaps) for c in counts[1:])
    return len(jobs) + max(0, empty)
```

# Correctness
**Lower bounds.** One job per minute means at least `len(jobs)` minutes. Consecutive firings of a top glaze are at least `rest + 1` minutes apart, so the last firing of any top glaze is at minute `(top - 1)(rest + 1) + 1` or later. The `ties` glazes with the highest count finish in different minutes, so the last of them ends at `frame` or later.

**The larger bound is reached.** Make `top - 1` blocks and put each top glaze once into every block and once at the end. Deal the other jobs into the blocks one after another, round and round, all jobs of one glaze together, starting with glazes that have exactly `top - 1` jobs. Those fill one position in every block. A glaze with fewer jobs never appears twice in a block, and where its dealing starts again at the first block, at least one full block lies in between. If all blocks have at most `rest + 1` jobs, fill up with empty minutes and the length is `frame`. Otherwise all blocks have at least `rest + 1` jobs, nothing is empty, and the length is `len(jobs)`.

# Wrong turns
- Using `top * (rest + 1)`. After the last firing no rest is needed.
- Forgetting the ties. For A, A, B, B and rest 2 the answer is 5: A B _ A B.
- Returning the frame without the maximum. For A, A, B, C, D and rest 1 the frame has 3 minutes, but there are 5 jobs.

# Interview
- What if the schedule itself is needed? => Simulate with a max-heap of (jobs left, glaze) and a queue of glazes that are resting. Take the most frequent one that is ready.
- What if the order of the jobs is fixed? => Then there is nothing to choose. Remember when each glaze was last fired and wait if necessary, O(n).
- Which greedy idea is behind it? => The glaze with the most jobs left has the least freedom, so serve it first.

# Edge cases
- rest is 0: the answer is the number of jobs
- One job
- All jobs with the same glaze
- So many different glazes that the kiln is never empty

# Bug
tag: missing-case
The frame is right only while the other jobs fit into the gaps. With many different glazes it promises fewer minutes than there are jobs. A formula built from one bottleneck has to be compared with the other one.

```python
from collections import Counter

def total_minutes(jobs, rest):
    counts = Counter(jobs).values()
    top = max(counts)
    ties = sum(c == top for c in counts)
    return (top - 1) * (rest + 1) + ties
```

# Tests
```tests
entry = "total_minutes"
examples = [
    ((["A", "A", "A", "B", "B"], 2), 7, "A B _ A B _ A"),
    ((["A", "A", "B", "B"], 2), 5, "A B _ A B"),
    ((["A", "A", "B", "C", "D"], 1), 5, "A B A C D leaves no minute empty."),
]
edges = [((["A"], 1000), "single"), ((["A", "A", "A"], 0), "no-rest"), ((["Z", "Z"], 1000), "boundary"), ((["A", "B", "C"], 5), "all-different"), ((["A", "A", "B", "B", "C", "C", "D"], 2), "exact-fit")]
def gen(rng):
    return ([rng.choice("ABCD") for _ in range(rng.randint(1, 10))], rng.randint(0, 4))
def big(rng, n):
    return (["A"] * n + [rng.choice("BCDEF") for _ in range(n // 2)], 1000)
sizes = [3000, 9000, 27000]
```
