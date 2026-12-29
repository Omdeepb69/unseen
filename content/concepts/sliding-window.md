---
id: sliding-window
claim: A window may slide only if widening it can never fix what narrowing it is meant to fix.
minutes: 22
---
## say: The wasted work
You are given daily sales and asked for the best total over any 3 consecutive days. The direct way adds up every group of three.

Look at two neighbouring groups:

```python
[4, 2, 1], 7, 8      # 4 + 2 + 1
4, [2, 1, 7], 8      # 2 + 1 + 7
```

`2 + 1` was added twice. With groups of 1,000 days, 999 of the additions repeat. That repetition is the thing to remove.

## predict: Moving the window by one step
The sum of `[4, 2, 1]` is 7. Without adding three numbers, what is the sum of the next group? What does this print?

```python
sales = [4, 2, 1, 7, 8]
window = 4 + 2 + 1
window = window + sales[3] - sales[0]
print(window)
```

- (x) 10 :: One value came in (7) and one went out (4). The middle was never touched.
- ( ) 14 :: That adds 7 but forgets that 4 has left the window.
- ( ) 8 :: That is the next element on its own, not the updated sum.

## watch: Fixed width
Step through. `right` is the newest day, and `right - k` is the day that has just fallen out.

```python
def best_run(sales, k):
    window = sum(sales[:k])          # build the first window
    best = window
    for right in range(k, len(sales)):
        window += sales[right]       # one enters
        window -= sales[right - k]   # one leaves
        best = max(best, window)
    return best

print(best_run([4, 2, 1, 7, 8, 1], 3))
```

## quiz: What did we save?
There are `n` days and the window is `k` wide. How does the work change?

- ( ) From O(n) to O(log n) :: Every day must still be looked at once, so it cannot drop below O(n).
- (x) From O(n · k) to O(n) :: Each day enters once and leaves once: two operations per day, whatever k is.
- ( ) From O(n²) to O(n · k) :: The direct method costs k additions for each of about n windows, which is already O(n · k).

## say: When the width is not given
Now a different question: the **longest** stretch of days whose total stays at or below 10. Nobody tells you the width.

Let `right` move forward one day at a time. If the total passes 10, the window is broken. Move `left` forward until it is legal again. Whatever is left is the longest legal window *ending at* `right`.

The surprising part: `left` never needs to move back.

## key: Why left never goes back
If a window is too heavy, every wider window with the same right end is at least as heavy. So a start that failed once has failed for good, and can be thrown away.

This needs the sales to be **non-negative**. A negative day could make a wider window lighter, and the argument collapses.

## order: Build the variable window
Put the lines in order: longest stretch with total at most `limit`.

```python
def longest(sales, limit):
    left = total = best = 0
    for right, x in enumerate(sales):
        total += x
        while total > limit:
            total -= sales[left]
            left += 1
        best = max(best, right - left + 1)
    return best
print(longest([3, 4, 2, 5, 1, 1, 1], 8))
```

```distract
        if total > limit:
        best = max(best, right - left)
```

## quiz: A loop inside a loop
The `while` sits inside a `for`. Why is this still O(n)?

- ( ) Because the while loop usually runs only once :: "Usually" is not a bound. One step of `right` can trigger many steps of `left`.
- (x) Because left only moves forward, at most n times in total :: Count over the whole run instead of per step. This is the amortized argument from [[amortized]].
- ( ) Because it stops as soon as the window is legal :: True, but that alone does not limit how often it runs.

## lab: window
Choose a limit and step the window yourself. Then tap a bar until it turns negative and find an answer the window misses.

## fix: One character repeats
This should return the length of the longest stretch of `s` without a repeated character. It fails on `"abba"`. Find out where `left` moves the wrong way.

- hint: Trace "abba" and write down `left` after every step.
- hint: When the last "a" arrives, where was the previous "a", and is it still inside the window?
- hint: `left` may only move forward: combine the old value and the new one.

```python
def longest_unique(s):
    last = {}
    left = best = 0
    for right, ch in enumerate(s):
        if ch in last:
            left = last[ch] + 1
        last[ch] = right
        best = max(best, right - left + 1)
    return best
```

```tests
entry = "longest_unique"
cases = [(("abba",), 2, "repeat before the window"), (("abcabcbb",), 3), (("",), 0, "empty"), (("aaaa",), 1, "all same"), (("tmmzuxt",), 5)]
```

```solution
def longest_unique(s):
    last = {}
    left = best = 0
    for right, ch in enumerate(s):
        if ch in last:
            left = max(left, last[ch] + 1)
        last[ch] = right
        best = max(best, right - left + 1)
    return best
```

## write: Shortest instead of longest
All numbers are positive. Return the length of the **shortest** contiguous stretch whose sum is at least `target`, or 0 if there is none.

Before typing, decide: for "shortest", do you record the answer while the window is legal, or after repairing it?

- hint: A window is legal here when its sum is large enough. Shrinking is now something you want, not a repair.
- hint: While the sum is at least target, record the length, then drop the left element and check again.

```python
def shortest(nums, target):
    pass
```

```tests
entry = "shortest"
cases = [(([2, 3, 1, 2, 4, 3], 7), 2), (([1, 1, 1], 5), 0, "impossible"), (([5], 5), 1, "single"), (([1, 2, 3, 4], 10), 4, "whole array"), (([], 3), 0, "empty")]
def big(rng, n): return ([rng.randint(1, 9) for _ in range(n)], n)
sizes = [4000, 12000, 36000]
```

```solution
def shortest(nums, target):
    left = total = 0
    best = len(nums) + 1
    for right, x in enumerate(nums):
        total += x
        while total >= target:
            best = min(best, right - left + 1)
            total -= nums[left]
            left += 1
    return best if best <= len(nums) else 0
```

## say: Before you reach for it
Ask three things. Is the answer a **contiguous** piece? Can you update the window's state when one item enters or leaves? Does making the window larger push the condition in **one direction only**?

If the third answer is no, for example sums with negative numbers, look at [[prefix-sums]] instead.

## recall: What single property must hold for a variable sliding window to be correct?
Monotonicity: if a window breaks the condition, every wider window with the same right end breaks it too. Then a discarded left end never needs to return.

## recall: Why is a sliding window O(n) despite the nested while loop?
`left` and `right` each move forward at most n times over the whole run, so there are at most 2n moves.

## recall: Longest subarray with sum exactly k, and values may be negative. Why not a sliding window?
With negative values a wider window can have a smaller sum, so discarding a left end is unsafe. Use prefix sums with a dictionary.

## recall: For "longest legal" and "shortest legal", where do you record the answer?
Longest: after the repair loop, once the window is legal again. Shortest: inside the loop, while the window is still legal and before shrinking it.
