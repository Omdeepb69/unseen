---
id: connections
claim: Fast algorithms do two things: discard what cannot win, and never answer the same question twice.
minutes: 28
---
## say: Many names, one starting point
You have met sliding windows, binary search on the answer, monotonic stacks, greedy rules and memoization. Each came with its own code. Learned as separate recipes, they leave you with one question when a new problem arrives: which one?

But each of them began in the same place, with a brute force that did too much. There are only two ways in which a search does too much.

- It looks at **candidates that cannot win** any more.
- It **answers a question again** that it has already answered.

Every pattern so far removes one of these two.

## quiz: What does a window throw away?
In "longest stretch with a sum of at most 10", all values positive, the window drops its left end. What exactly has been discarded at that moment?

- ( ) One number of the input :: The number may still be part of the best answer, in a window recorded earlier.
- (x) All stretches from that left end to any later right end :: They contain the stretch that is already too heavy, so they are too heavy as well. One step removes up to n candidates.
- ( ) The sum computed so far :: The sum is kept and only repaired. Keeping it is the other idea, reuse.

## key: The question behind every pattern
**Which candidates can I prove useless without looking at them?**

**Which result will I need again?**

If you can answer one of them with a reason, you have an algorithm. The name of the pattern comes afterwards.

## say: Four ways to discard
- **Sliding window** ([[sliding-window]]): a start that fails now fails for every later end. Drop the start.
- **Binary search on the answer** ([[search-answer]]): if capacity 50 is enough, all larger ones are too. Drop half of the answers with one test.
- **Monotonic stack** ([[monotonic-stack]]): an item hidden behind a better, newer one is never asked for again. Drop the item.
- **Greedy** ([[greedy]]): some best answer contains this choice. Drop all other choices.

Each line is a small proof: *because of this, that can never win*. When the proof breaks, the pattern breaks, and that is how you notice in time.

## quiz: The same sentence, a different input
"Longest stretch with a sum of at most 10" again, but now values may be negative. Which step fails?

- ( ) Updating the sum when a value enters or leaves :: Adding and subtracting works for negative numbers too.
- ( ) Recording the longest window :: Measuring a length does not depend on the values.
- (x) The claim that a start that is too heavy stays too heavy :: A later negative value can bring the sum back under 10. The discarded start might have won.

## say: Three ways to reuse
- **Running state**: the sum of the next window is the old sum plus one value minus another.
- **Prefix sums** ([[prefix-sums]]): the total up to each position is computed once. Every range is then a difference of two stored numbers.
- **Memoization** ([[memoization]]): the answer to each smaller problem is stored under its arguments. Dynamic programming is this idea, organised so that small problems come first.

Reuse needs a **small description** of the past. If the future depends on every detail of what you did, nothing repeats and nothing can be reused.

## watch: One loop, three explanations
The largest sum of a contiguous stretch, with negative values allowed. Watch `ending`, the best sum of a stretch that ends here.

```python
def best_stretch(values):
    best = ending = values[0]
    for x in values[1:]:
        ending = max(x, ending + x)   # restart or extend
        best = max(best, ending)
    return best

print(best_stretch([4, -6, 3, -1, 5, -9, 2]))
```

## quiz: Which explanation is right?
Three people explain the line `ending = max(x, ending + x)`.

A says: a beginning with a negative sum can never help, so throw it away. B says: the best stretch ending here is built from the best stretch ending one step earlier. C says: compare the prefix sum here with the smallest prefix sum before.

- ( ) Only A, because it is a greedy algorithm :: A's proof is right, but the other two are complete proofs as well.
- ( ) Only B, because it is dynamic programming :: It is, and the state is one number. That does not exclude the other views.
- (x) All three describe the same computation :: Discarding, reusing and prefix sums are views, not separate boxes. Use the one whose proof you can say first.

## run: Two roads to one answer
Cut a row of loads into `k` parts so that the heaviest part is as light as possible. One solution remembers subproblems. The other guesses the answer, and a greedy check says whether the guess is enough. Compare the work.

```python
from functools import cache

loads, k = [7, 2, 5, 10, 8, 3, 6, 4], 3

@cache
def lightest(i, parts):             # reuse
    if parts == 1:
        return sum(loads[i:])
    return min(max(sum(loads[i:j]), lightest(j, parts - 1))
               for j in range(i + 1, len(loads) - parts + 2))

def parts_needed(limit):            # greedy: fill up each part
    parts, load = 1, 0
    for x in loads:
        if load + x > limit:
            parts, load = parts + 1, 0
        load += x
    return parts

lo, hi, tests = max(loads), sum(loads), 0
while lo < hi:                      # discard half of the answers
    mid = (lo + hi) // 2
    tests += 1
    if parts_needed(mid) <= k:
        hi = mid
    else:
        lo = mid + 1

print("memo  ", lightest(0, k), lightest.cache_info().misses, "states")
print("search", lo, tests, "tests of", len(loads), "steps")
```

## say: A graph in disguise
Some array problems are about something else entirely. Think of dots joined by arrows: each dot is a **situation**, each arrow a **move** you are allowed to make.

- "From position i you may jump to i + a[i]": the positions are dots, the jumps are arrows.
- "Change one digit of the lock at a time": each code is a dot, with arrows to its neighbours.
- "Person i swaps seats with person p[i]": arrows from i to p[i].

No picture is given, and the word "graph" never appears. The signal is a question like *can I get from here to there*, *in how few moves*, or *which ones belong together*. The tools for this come in [[graph-basics]].

## predict: Follow the arrows
`nxt[i]` says where dot i points. The code counts the closed loops. What does it print?

```python
nxt = [2, 0, 1, 4, 3, 5]
seen = set()
loops = 0
for start in range(len(nxt)):
    if start not in seen:
        loops += 1
        i = start
        while i not in seen:
            seen.add(i)
            i = nxt[i]
print(loops)
```

- ( ) 6 :: Each dot starts a loop only if it has not been seen on an earlier one.
- (x) 3 :: 0 → 2 → 1 → 0, then 3 → 4 → 3, then 5 → 5. A list of numbers was three rings all along.
- ( ) 2 :: 5 points to itself. That is a loop too, with one member.

## order: Discard the shorter side
Two walls of a tank are chosen from a row of heights. The volume is the distance between them times the lower one. Put the lines in order. Why may the lower wall be dropped? With any wall further in, the distance is smaller and the level no higher.

```python
def largest_tank(walls):
    left, right = 0, len(walls) - 1
    best = 0
    while left < right:
        low = min(walls[left], walls[right])
        best = max(best, low * (right - left))
        if walls[left] < walls[right]:
            left += 1
        else:
            right -= 1
    return best
print(largest_tank([1, 8, 6, 2, 5, 4, 8, 3, 7]))
```

```distract
        if walls[left] > walls[right]:
        low = max(walls[left], walls[right])
```

## write: The widest rise
Return the largest distance `j - i` with `i < j` and `heights[i] <= heights[j]`, or 0 if there is none. For `[6, 0, 8, 2, 1, 5]` the answer is 4: from the 0 at index 1 to the 5 at index 5.

Do not search your memory for a pattern. Ask the question: which starts can never win?

- hint: If an earlier position is at least as low, a later one is a worse start in every way. Which positions remain, read from left to right?
- hint: The useful starts have strictly falling heights. Collect them in one pass on a stack.
- hint: Now take the ends from right to left. When an end works for the lowest start, record the distance and drop that start. Why can no later step need it?

```python
def widest_rise(heights):
    pass
```

```tests
entry = "widest_rise"
cases = [(([6, 0, 8, 2, 1, 5],), 4), (([9, 8, 1, 0, 1, 9, 4, 0, 4, 1],), 7), (([3, 2, 1],), 0, "falling"), (([5],), 0, "single"), (([2, 2, 2],), 2, "all equal"), (([],), 0, "empty")]
def big(rng, n): return (list(range(n, 0, -1)),)
sizes = [3000, 9000, 27000]
```

```solution
def widest_rise(heights):
    starts = []
    for i, h in enumerate(heights):
        if not starts or h < heights[starts[-1]]:
            starts.append(i)
    best = 0
    for j in range(len(heights) - 1, -1, -1):
        while starts and heights[starts[-1]] <= heights[j]:
            best = max(best, j - starts.pop())
    return best
```

## say: What to do with a problem you have never seen
1. Say the brute force and its cost. What are the candidates?
2. Take two neighbouring candidates. What do they share? That points to **reuse**.
3. Take one that failed. Which others fail for the same reason? That points to **discarding**.
4. If the task is about moves between situations, say what the dots and the arrows are.
5. Write down the one sentence that makes the step correct, and try to break it with a small example.

The sentence in step 5 is what you are paid for. The code follows from it.

## recall: Which two kinds of waste do the common patterns remove?
Looking at candidates that can no longer win, and computing the same thing again. Every pattern discards with a proof, or reuses a stored result.

## recall: What does a sliding window, a monotonic stack and a binary search on the answer have in common?
Each step proves that a whole group of candidates cannot win and drops it: later ends for one start, items behind a better one, or half of the possible answers.

## recall: How do you notice that a pattern does not fit, although the statement sounds right?
State the reason why its discarded candidates cannot win, and check it on the given input. With negative values, for example, a heavy window can become light again.

## recall: When can results of the past be reused?
When a small description of the past is enough for the future, such as a sum, a position or a remaining amount. Then the same description comes back and its answer is known.

## recall: Which questions hint that an array problem hides a graph?
"Can I get from here to there", "in how few moves", "which ones belong together". Situations are the nodes, and allowed moves are the edges.
