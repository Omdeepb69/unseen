---
id: monotonic-stack
claim: Keep only the items still waiting for an answer, and they arrange themselves in sorted order.
minutes: 24
---
## say: The same days, read again and again
You have daily temperatures: `13, 12, 15, 11, 9, 12, 16`. For every day you want to know how many days pass until a warmer one.

The direct way stands on each day and walks forward until it finds a higher number. Day 3 (11 degrees) reads 9, then 12. Day 2 (15 degrees) had already read 11, 9, 12 and 16.

So day 2 walked across numbers that day 3 and day 4 will walk across again. How bad can that get?

## predict: Counting the walking
Every day is cooler than the one before, so nobody ever finds a warmer day. How many comparisons for 1,000 days?

```python
temps = list(range(1000, 0, -1))
looks = 0
for i in range(len(temps)):
    for j in range(i + 1, len(temps)):
        looks += 1
        if temps[j] > temps[i]:
            break
print(looks)
```

- ( ) 1000 :: That would need each day to look at one other day. Here every day walks to the last day.
- (x) 499500 :: 999 + 998 + ... + 1 = 1000 × 999 / 2. Falling input is the worst case, O(n²).
- ( ) 1000000 :: Close to n², but each day only looks at later days, which halves it.

## say: Turn the question round
Instead of asking "who answers day 3?", stand on a new day and ask **"whose question does today answer?"**

Keep a list of days that have not yet seen a warmer day. When today arrives, it answers some of them. Those can leave the list for good. Then today joins the list, because today is now waiting too.

Each day joins once and leaves at most once. The walking is gone, if you can find the answered days without searching the list.

## quiz: What can the waiting list look like?
These are temperatures of days still waiting for a warmer day, oldest first. Which list is impossible?

- ( ) 15, 11, 9 :: Fine. Each later day was cooler, so nobody has been answered yet.
- (x) 9, 11, 15 :: The 11 is warmer than the 9 and came later, so the 9 was answered and should have left.
- ( ) 15, 15, 12 :: Fine if you want strictly warmer. An equal day does not answer the question.

## key: The invariant
Everyone on the list is still waiting, so no later value beats an earlier one. **The list is always in decreasing order**, oldest and largest at the bottom.

A new value therefore answers a run of days at the newest end. Compare with the last item only, and stop at the first one that is too large.

## watch: One pass
`waiting` holds indexes, because the answer is a distance. Watch what 15 does when it arrives, and then what 16 does.

```python
def days_until_warmer(temps):
    answer = [0] * len(temps)
    waiting = []                  # indexes, temps decreasing
    for today, t in enumerate(temps):
        while waiting and temps[waiting[-1]] < t:
            day = waiting.pop()   # today answers this day
            answer[day] = today - day
        waiting.append(today)     # now today waits
    return answer

print(days_until_warmer([13, 12, 15, 11, 9, 12, 16]))
```

## quiz: A while loop inside a for loop
One new day can pop a thousand waiting days. Why is the whole thing still O(n)?

- ( ) Because popping from a list is O(1) :: True and needed, but it does not limit how many pops there are.
- ( ) Because on average only a few days are popped :: Averages depend on the input. The bound holds for every input.
- (x) Because a day is pushed once, so it can be popped at most once :: n pushes in total, so at most n pops in total, however unevenly they are spread. This is the argument from [[amortized]].

## predict: Who is left over?
The loop has finished. Which indexes are still on the stack?

```python
temps = [13, 12, 15, 11, 9]
waiting = []
for i, t in enumerate(temps):
    while waiting and temps[waiting[-1]] < t:
        waiting.pop()
    waiting.append(i)
print(waiting)
```

- (x) [2, 3, 4] :: 15, 11 and 9 never see a warmer day. They need a default answer, here 0.
- ( ) [] :: Only days that were answered leave. Nothing after 15 is warmer than 15.
- ( ) [0, 1, 2, 3, 4] :: The 15 answered both 13 and 12, so indexes 0 and 1 were popped.

## order: The next larger value
Same idea, but store the value instead of the distance, and -1 when there is none.

```python
def next_larger(nums):
    answer = [-1] * len(nums)
    stack = []
    for i, x in enumerate(nums):
        while stack and nums[stack[-1]] < x:
            answer[stack.pop()] = x
        stack.append(i)
    return answer
print(next_larger([4, 1, 3, 9, 2]))
```

```distract
        while stack and nums[stack[-1]] > x:
        if stack and nums[stack[-1]] < x:
```

## say: Looking left with the same stack
Popping answers "who is the next larger one?" for the items that leave. There is a second answer hiding in the same loop.

After the pops, look at what is now on top. Everything smaller than `x` has been removed, so the top is the **nearest earlier item that is at least as large** as `x`.

- Next larger, or previous larger: pop while the top is smaller. The stack decreases.
- Next smaller, or previous smaller: pop while the top is larger. The stack increases.

Decide what an item is waiting for, and pop when it arrives.

## fill: The nearest smaller value on the left
For each number, return the closest earlier number that is strictly smaller, or -1.

- hint: An earlier number that is larger than or equal to `x` can never be the answer for `x`.
- hint: Can it be the answer for anything after `x`? `x` is nearer and no larger, so no.
- hint: After the pops, the answer is on top, if there is a top.

```python
def previous_smaller(nums):
    answer = []
    stack = []
    for x in nums:
        while stack and stack[-1] ___ x:
            stack.pop()
        answer.append(___ if stack else -1)
        stack.append(x)
    return answer
```

```tests
entry = "previous_smaller"
cases = [(([4, 5, 2, 10, 8],), [-1, 4, -1, 2, 2]), (([3, 3, 3],), [-1, -1, -1], "equal values"), (([1, 2, 3],), [-1, 1, 2], "rising"), (([],), [], "empty")]
```

```solution
def previous_smaller(nums):
    answer = []
    stack = []
    for x in nums:
        while stack and stack[-1] >= x:
            stack.pop()
        answer.append(stack[-1] if stack else -1)
        stack.append(x)
    return answer
```

## lab: stack
Type a rising list, a falling list, and one with repeats. Predict the height of the stack before each step. Which input keeps it at one item, and which makes it grow to n?

## write: How far does each value rule?
For each number, find the length of the longest contiguous stretch that contains it and in which nothing is smaller. In `[2, 1, 5, 6, 2, 3]` the answer for 5 is 2, the stretch `5, 6`.

The stretch ends one step before the nearest smaller value on each side. If there is none on a side, it reaches the edge.

- hint: Compute two lists of indexes: nearest strictly smaller on the left (default -1) and on the right (default n).
- hint: The items strictly between two indexes a and b number b - a - 1.
- hint: For the right side, pop while the top is strictly larger than the newcomer. For the left side, pop while it is larger or equal.

```python
def reach(nums):
    pass
```

```tests
entry = "reach"
cases = [(([2, 1, 5, 6, 2, 3],), [1, 6, 2, 1, 4, 1]), (([4, 4, 4],), [3, 3, 3], "all equal"), (([7],), [1], "single"), (([3, 2, 1],), [1, 2, 3], "falling"), (([],), [], "empty")]
def big(rng, n): return (list(range(n)),)
sizes = [3000, 9000, 27000]
```

```solution
def reach(nums):
    n = len(nums)
    left, right = [-1] * n, [n] * n
    stack = []
    for i, x in enumerate(nums):
        while stack and nums[stack[-1]] > x:
            right[stack.pop()] = i
        stack.append(i)
    stack = []
    for i, x in enumerate(nums):
        while stack and nums[stack[-1]] >= x:
            stack.pop()
        if stack:
            left[i] = stack[-1]
        stack.append(i)
    return [r - l - 1 for l, r in zip(left, right)]
```

## say: Where it breaks
Change the question to "the first day at least 5 degrees warmer". Temperatures are `10, 12, 15`.

The 12 does not answer the 10, so both wait, and the list is `10, 12`: no longer decreasing. Now 15 arrives. The top is 12, which needs 17, so the loop stops. The 10 underneath needed exactly 15 and was missed.

The stack works because a newcomer that does not answer the top cannot answer anyone below it. When that sentence is false, keep the waiting items in a structure ordered by what they need, such as a heap ([[heaps]]).

## recall: Why is the stack in "next larger element" always in decreasing order?
Everyone on it is still waiting. If a later item were larger than an earlier one, it would have answered it, and the earlier one would have been popped.

## recall: How do you decide between popping on `<` and popping on `<=`?
By what counts as an answer for equal values. If the question asks for strictly larger, equals must keep waiting, so pop only on `<`.

## recall: One loop gives two facts about an item. When do you read each one?
When the item is popped, the newcomer is its next larger (or smaller) item. When the item is pushed, whatever is on top below it is its nearest earlier blocker.

## recall: What sentence must be true for a monotonic stack to be correct?
If the newcomer does not answer the item on top, it cannot answer anything further down. "At least 5 warmer" breaks this, because the stack is no longer sorted.

## recall: Why store indexes rather than values?
An index gives you the value by lookup, and also the distance or the slot to write the answer into. A value alone cannot tell you where it came from.
