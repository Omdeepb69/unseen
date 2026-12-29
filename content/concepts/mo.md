---
id: mo
claim: If you may answer in any order, choose one in which neighbouring questions share almost everything.
minutes: 24
---
## say: Questions that overlap
A shop logs the product of every sale. Analysts send 10,000 questions: "how many **different** products were sold between sale l and sale r?"

A running total does not help: the number of different values in two halves cannot be added. Counting each range from scratch costs up to n steps per question.

But two ranges such as 100 to 900 and 105 to 910 share 795 sales. You would count those twice.

## say: Honest expectations
You will not need this in an interview. It is a contest technique, and a niche one. It works only if **all questions are known in advance**.

Read it for the idea: when the order of the answers is free, sorting the work is a tool. That thought is useful far beyond this algorithm.

## say: Reuse the last window
Keep a window a[l:r] with a counter of its values, as in [[two-pointers]]. When a value enters or leaves, the number of different ones changes in O(1):

- it enters and its count becomes 1: one more
- it leaves and its count becomes 0: one fewer

To go from one question to the next, move the two ends. The cost is the distance they travel. So the total cost depends only on the **order** of the questions.

## predict: Same questions, two orders
`walk` adds up how far both ends travel. What prints?

```python
def walk(ranges):
    l = r = total = 0
    for a, b in ranges:
        total += abs(a - l) + abs(b - r)
        l, r = a, b
    return total

asked = [(0, 10), (90, 100), (5, 15), (95, 105)]
print(walk(asked), walk(sorted(asked)))
```

- ( ) 200 200 :: The order matters: the first one jumps between the far ends three times.
- (x) 540 200 :: The jumps cost 10 + 180 + 170 + 180. Sorted, the window drifts slowly to the right.
- ( ) 540 105 :: The right end alone travels 105. The left end travels 95 as well.

## say: Sorting by the left end is not enough
With sorted left ends the left end moves at most n in total. But the right end may jump from one side to the other at **every** question. That is O(n) per question again.

Sort by both? Only one key can be first. So compromise: cut the positions into blocks of width B, and sort by

1. the block of the left end,
2. the right end.

Within a block, the right end only moves forward. The left end jumps around, but never further than B.

## say: Adding up the cost
Let there be n values and q questions.

- **Left end**: about B per question, together q · B.
- **Right end**: at most n per block, because it only moves forward inside one. With n/B blocks that is n · n/B.

One part grows with B, the other shrinks: the pattern of [[sqrt-decomposition]]. They are equal when B = n/√q. For q near n this means B = √n and a total of about **n · √n** steps.

For n = q = 10,000 that is about 2,000,000 steps instead of up to 100,000,000.

## watch: The window visits the questions
Blocks of width 2. The indices `l` and `r` mark the window. Notice the order in which the questions are answered.

```python
def distinct(a, ranges, B):
    order = sorted(range(len(ranges)),
                   key=lambda q: (ranges[q][0] // B, ranges[q][1]))
    count, l, r, kinds = {}, 0, 0, 0
    out = [0] * len(ranges)
    for q in order:
        left, right = ranges[q]
        while l > left or r < right:          # grow
            if l > left:
                l -= 1
                x = a[l]
            else:
                x = a[r]
                r += 1
            count[x] = count.get(x, 0) + 1
            kinds += count[x] == 1
        while l < left or r > right:          # shrink
            if l < left:
                x = a[l]
                l += 1
            else:
                r -= 1
                x = a[r]
            count[x] -= 1
            kinds -= count[x] == 0
        out[q] = kinds
    return out

print(distinct([1, 2, 1, 3, 2], [(3, 5), (0, 3), (1, 4)], 2))
```

## quiz: Grow before you shrink
The window is a[0:3], the next one is a[5:8]. What can happen if you shrink on the left **first**?

- (x) The window gets a negative length and removes values it never had :: l would move to 5 while r is still 3. Values 3 and 4 are removed before they were added, and counts drop below 0.
- ( ) Nothing, the final counts are the same :: Sums would come out right in the end, but tests such as "count is 0 now" fire at the wrong moments.
- ( ) It only takes longer :: The number of moves is similar. The problem is the state in between.

## key: What the order buys
The window's state depends only on its two ends, not on how you got there. So the questions may be visited in any order.

Sorted by left block, then right end, the ends travel about n · √q + n · √q steps in total instead of n · q.

## fix: The wrong key
This counts equal **pairs** in each range: positions i < j with a[i] = a[j]. The results are right, but the test counts how far the ends travel and finds far too much. Repair the order.

- hint: What does the current key use as its first component?
- hint: With exact left ends first, right ends are sorted only among questions with the same left end.
- hint: Group the left ends into blocks: divide by B.

```python
def equal_pairs(a, ranges):
    B = max(1, int(len(a) / max(1, len(ranges)) ** 0.5))
    order = sorted(range(len(ranges)),
                   key=lambda q: (ranges[q][0], ranges[q][1]))
    count = {}
    l = r = pairs = moves = 0
    out = [0] * len(ranges)
    for q in order:
        left, right = ranges[q]
        moves += abs(l - left) + abs(r - right)
        while l > left:
            l -= 1
            pairs += count.get(a[l], 0)
            count[a[l]] = count.get(a[l], 0) + 1
        while r < right:
            pairs += count.get(a[r], 0)
            count[a[r]] = count.get(a[r], 0) + 1
            r += 1
        while l < left:
            count[a[l]] -= 1
            pairs -= count[a[l]]
            l += 1
        while r > right:
            r -= 1
            count[a[r]] -= 1
            pairs -= count[a[r]]
        out[q] = pairs
    return out, moves
```

```tests
entry = "equal_pairs"
def zigzag(n):
    return ([i % 5 for i in range(n)], [(i, n if i % 2 else n // 2) for i in range(n // 2)])
def slow(a, ranges):
    parts = [a[l:r] for l, r in ranges]
    return [sum(p.count(v) * (p.count(v) - 1) // 2 for v in set(p)) for p in parts]
def check(args, got, want):
    out, moves = got
    n, q = len(args[0]), len(args[1])
    return out == want[0] and moves <= 5 * n * (q ** 0.5 + 1)
cases = [(([1, 1, 2, 1], [(0, 4), (1, 3), (0, 2)]), ([3, 0, 1], 0)), (([5, 5, 5], [(0, 3), (2, 2)]), ([3, 0], 0), "empty range"), (zigzag(400), (slow(*zigzag(400)), 0), "right end jumps")]
```

```solution
def equal_pairs(a, ranges):
    B = max(1, int(len(a) / max(1, len(ranges)) ** 0.5))
    order = sorted(range(len(ranges)),
                   key=lambda q: (ranges[q][0] // B, ranges[q][1]))
    count = {}
    l = r = pairs = moves = 0
    out = [0] * len(ranges)
    for q in order:
        left, right = ranges[q]
        moves += abs(l - left) + abs(r - right)
        while l > left:
            l -= 1
            pairs += count.get(a[l], 0)
            count[a[l]] = count.get(a[l], 0) + 1
        while r < right:
            pairs += count.get(a[r], 0)
            count[a[r]] = count.get(a[r], 0) + 1
            r += 1
        while l < left:
            count[a[l]] -= 1
            pairs -= count[a[l]]
            l += 1
        while r > right:
            r -= 1
            count[a[r]] -= 1
            pairs -= count[a[r]]
        out[q] = pairs
    return out, moves
```

## write: The strength of a range
For each question `(l, r)`: every value v that occurs c times in a[l:r] contributes c · c · v. Return the sums in the order of the questions.

For `[2, 1, 2]` and the whole range: 2·2·2 + 1·1·1 = 9.

- hint: When a value v goes from c to c + 1 occurrences, the sum grows by v · (2c + 1).
- hint: Sort question numbers by (left end // B, right end), and write each result to its own place.
- hint: Four while loops: grow left, grow right, shrink left, shrink right.

```python
def strengths(a, ranges):
    pass
```

```tests
entry = "strengths"
cases = [(([2, 1, 2], [(0, 3), (0, 1), (1, 3), (1, 1)]), [9, 2, 3, 0]), (([4], [(0, 1)]), [4], "single"), (([3, 3, 3, 1], [(0, 3), (2, 4), (0, 4)]), [27, 4, 28]), (([1, 2, 3], []), [], "no questions")]
def big(rng, n):
    a = [rng.randint(1, 50) for _ in range(n)]
    ends = [(rng.randint(0, n // 2), rng.randint(n // 2, n)) for _ in range(n)]
    return (a, ends)
sizes = [500, 2000, 5000]
```

```solution
def strengths(a, ranges):
    B = max(1, int(len(a) / max(1, len(ranges)) ** 0.5))
    order = sorted(range(len(ranges)),
                   key=lambda q: (ranges[q][0] // B, ranges[q][1]))
    count = [0] * (max(a) + 1)
    l = r = total = 0
    out = [0] * len(ranges)
    for q in order:
        left, right = ranges[q]
        while l > left:
            l -= 1
            v = a[l]
            total += v * (2 * count[v] + 1)
            count[v] += 1
        while r < right:
            v = a[r]
            total += v * (2 * count[v] + 1)
            count[v] += 1
            r += 1
        while l < left:
            v = a[l]
            count[v] -= 1
            total -= v * (2 * count[v] + 1)
            l += 1
        while r > right:
            r -= 1
            v = a[r]
            count[v] -= 1
            total -= v * (2 * count[v] + 1)
        out[q] = total
    return out
```

## quiz: When does the method not apply?
Which change to the task rules it out?

- ( ) The values are strings instead of numbers :: Replace each by a small number first. The method only needs O(1) updates.
- ( ) The answers are wanted in the original order :: Store each result under its question number, as in the exercise.
- (x) Each question depends on the answer to the previous one :: Then the questions are not known in advance and cannot be sorted. The method is offline only.

## say: Practical advice for Python
- Replace values by small numbers and count in a **list**, not in a dictionary.
- Turn every second block around: sort its right ends downwards. The right end then sweeps back instead of jumping, which saves up to half its moves.
- 10,000,000 moves take a few seconds in Python. That is n and q around 50,000.
- `len(set(a[l:r]))` runs in C. For short ranges or few questions it wins.

If removing is hard but adding is easy, as with a maximum, there is a variant that only grows and then rolls back. If the questions change the list as well, look for another method.

## recall: By which key are the questions sorted, and what does each part limit?
First the block of the left end: then it moves at most about one block width per question. Second the right end: within one block it only moves forward, at most n.

## recall: Why does a block width near √n appear when there are about n questions?
The left end costs q · B, the right end n · n/B. The sum is smallest when both are equal, which gives B = n/√q.

## recall: What two conditions must a problem meet?
All questions are known in advance, and the window's result can be updated quickly when one element enters or leaves.

## recall: Why should the window grow before it shrinks?
Shrinking first can move the left end past the right end. The window then has negative length, and values are removed that were never added.
