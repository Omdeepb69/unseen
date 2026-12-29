---
id: two-pointers
claim: Two pointers work when one comparison proves that a whole group of pairs can be thrown away.
minutes: 26
---
## say: Too many pairs
You have rope lengths, sorted: `[1, 3, 4, 6, 8, 11]`. Two of them must add up to exactly 10.

Six ropes make 15 pairs. A hundred thousand ropes make about 5,000,000,000. A dictionary from [[frequency]] would solve it with extra memory, but it ignores something you were given: the list is **sorted**.

Try the smallest with the largest: 1 + 11 = 12. Too much. You have looked at one pair. How many pairs did that rule out?

## quiz: What one comparison proves
The list is sorted, and `smallest + largest` is already greater than the target. What follows?

- ( ) The smallest cannot be in any solution :: 1 may still pair with something shorter than 11. The sum has to come down, not up.
- (x) The largest cannot be in any solution :: 11 was given the smallest partner there is and still went over. Every other partner makes it worse.
- ( ) Only this one pair is ruled out :: That throws away what sorting tells you. Every pair with 11 is at least this big.

## key: Why discarding is safe
`left + right` too big: `right` with its **smallest** remaining partner already fails, so every pair using `right` fails. Drop `right`.

`left + right` too small: `left` with its **largest** remaining partner already fails. Drop `left`.

Each comparison removes one element for good. After at most n − 1 comparisons, nothing is left.

## watch: Closing in
Follow `left` and `right`. At each step, say which element is ruled out and why before you press on.

```python
def pair_sum(nums, target):
    left, right = 0, len(nums) - 1
    while left < right:
        total = nums[left] + nums[right]
        if total == target:
            return [left, right]
        if total > target:
            right -= 1       # right is too big for all
        else:
            left += 1        # left is too small for all
    return []

print(pair_sum([1, 3, 4, 6, 8, 11], 10))
```

## predict: The same code on an unsorted list
The first and third ropes make 10. The list is not sorted. What does the same function print?

```python
def pair_sum(nums, target):
    left, right = 0, len(nums) - 1
    while left < right:
        total = nums[left] + nums[right]
        if total == target:
            return [left, right]
        if total > target:
            right -= 1
        else:
            left += 1
    return []

print(pair_sum([2, 1, 8, 5], 10))
```

- ( ) [0, 2] :: That is the true answer, 2 + 8. The code never compares them.
- ( ) IndexError :: The pointers only move towards each other, so they never leave the list.
- (x) [] :: 2 + 5 = 7 is too small, so 2 is thrown away. But 5 was not the largest partner. The 8 was hidden behind it, and the proof needed sorted order.

## say: When two pointers are invalid
Sorting can repair the order, at O(n log n), if the question allows it. Watch for what sorting destroys.

- You must return **original positions**: sort pairs of `(value, index)`, or use a dictionary in O(n).
- The answer is a **contiguous piece** of the list: sorting destroys it. Think of [[sliding-window]] or [[prefix-sums]].
- **Neither move is provably safe.** For "find a pair whose product is a multiple of 7", a sorted list tells you nothing about which end to drop.

The test is always the same sentence: "this comparison proves that every remaining pair using this element is useless." If you cannot finish that sentence for one of the two ends, the pointers are guessing.

## fix: Count the pairs below a limit
`lengths` is sorted. Return how many pairs have a sum **strictly below** `limit`. The code finds good pairs but reports far too few.

- hint: Trace `[1, 2, 3, 4]` with limit 100. All six pairs qualify. How many are counted?
- hint: If the left one works with the one at `right`, it works with everything between them as well.
- hint: One comparison settles `right - left` pairs at once.

```python
def pairs_below(lengths, limit):
    left, right = 0, len(lengths) - 1
    count = 0
    while left < right:
        if lengths[left] + lengths[right] < limit:
            count += 1
            left += 1
        else:
            right -= 1
    return count
```

```tests
entry = "pairs_below"
cases = [(([1, 2, 3, 4], 100), 6, "all pairs"), (([1, 3, 4, 6, 8], 10), 6), (([5, 5], 10), 0, "equal is not below"), (([], 5), 0, "empty"), (([-4, -1, 0, 7], 0), 3, "negatives")]
```

```solution
def pairs_below(lengths, limit):
    left, right = 0, len(lengths) - 1
    count = 0
    while left < right:
        if lengths[left] + lengths[right] < limit:
            count += right - left
            left += 1
        else:
            right -= 1
    return count
```

## say: The other shape: a reader and a writer
Two pointers can also move in the **same** direction. Say you must delete all zeros from a list without a second list.

`nums.pop(i)` shifts everything after i, so doing it n times is O(n²). Instead, let `read` look at every item and let `write` mark where the next kept item goes.

The invariant: `nums[:write]` holds exactly the kept items seen so far, in order. And `write` is never ahead of `read`, so nothing unread is overwritten.

## order: Compact in place
Remove every zero, keep the order of the rest, use no second list.

```python
def drop_zeros(nums):
    write = 0
    for read in range(len(nums)):
        if nums[read] != 0:
            nums[write] = nums[read]
            write += 1
    del nums[write:]
nums = [0, 4, 0, 0, 7, 1]
drop_zeros(nums)
print(nums)
```

```distract
            nums.pop(read)
    del nums[write + 1:]
```

## quiz: Which pointer pattern?
You get a sorted list with positive and negative numbers and must produce the **squares** in sorted order in O(n). What do you use?

- ( ) Square everything in place, it stays sorted :: `[-5, 1, 2]` becomes `[25, 1, 4]`. Large negatives turn into the largest squares.
- ( ) A reader and a writer moving right :: The smallest square sits somewhere in the middle, so a walk from the left does not meet squares in order.
- (x) A pointer at each end, filling from the back :: The largest square is always at one of the ends. Compare the two, place the bigger one, move that pointer.

## write: The closest sum
`nums` is sorted and has at least two numbers. Return the pair sum that is **closest** to `target`. If two sums are equally close, return the smaller sum.

The discard argument still works here. Say it for "sum is too big" before you type.

- hint: Remember the best sum seen so far. Then move a pointer exactly as in the exact-sum version.
- hint: If the sum is too big, every pair with `right` and a larger left is even further away.
- hint: Compare candidates by the tuple `(abs(s - target), s)` to get the tie rule for free.

```python
def closest_sum(nums, target):
    pass
```

```tests
entry = "closest_sum"
cases = [(([1, 3, 4, 7, 10], 15), 14), (([1, 2], 100), 3, "only one pair"), (([1, 4, 6, 9], 11), 10, "tie goes to the smaller"), (([-8, -3, 0, 5], -4), -3), (([2, 2, 2], 4), 4, "duplicates")]
def big(rng, n): return (sorted(rng.randint(-10**9, 10**9) for _ in range(n)), 12345)
sizes = [2000, 6000, 18000]
```

```solution
def closest_sum(nums, target):
    left, right = 0, len(nums) - 1
    best = nums[left] + nums[right]
    while left < right:
        s = nums[left] + nums[right]
        best = min(best, s, key=lambda v: (abs(v - target), v))
        if s == target:
            return s
        if s > target:
            right -= 1
        else:
            left += 1
    return best
```

## recall: Sorted list, nums[left] + nums[right] is too big. Why is it safe to drop `right`?
`left` is the smallest remaining partner. If even that sum is too big, every other pair with `right` is at least as big, so none can be a solution.

## recall: What breaks if you run opposite-end pointers on an unsorted list?
The end element is no longer the largest or smallest partner, so one failed comparison proves nothing about the others, and valid pairs are discarded.

## recall: In the reader/writer pattern, what does the prefix before `write` hold, and why is overwriting safe?
It holds exactly the kept items seen so far, in order. `write` never passes `read`, so only already-read positions are overwritten.

## recall: Two pointers or a dictionary for a pair with a given sum?
Sorted input or O(1) memory needed: two pointers. Unsorted input, or original indexes needed: a dictionary in O(n) time and O(n) memory.

## recall: Counting pairs below a limit: why add `right - left` rather than 1?
If the left element works with the element at `right`, it also works with every smaller one between them, so all `right - left` pairs are settled at once.
