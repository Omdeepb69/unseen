---
id: binary-search
claim: Binary search does not look for a value. It looks for the place where False turns into True.
minutes: 30
---
## say: One question, half the answers
A log has 1,000,000 lines in time order. A machine broke at some point: every line before that moment is fine, every line after it is an error. You want the first bad line.

Reading from the top costs up to 1,000,000 checks. Now open the line in the middle. If it is fine, the break is later. If it is bad, the break is here or earlier.

One check removed 500,000 candidates. After 20 checks one line is left ([[logarithms]]).

Notice that you never looked **for** a line. You asked a yes/no question whose answer switches once.

## key: The shape you need
Write down the answer to a yes/no question at every position. If it reads

False False False True True

with one switch and never back, then half of the positions can be thrown away after each check. The goal is always the same: **the first True**.

## quiz: Which question switches once?
A list is sorted: `[2, 5, 5, 5, 9]`. You want the first 5. Which question has the right shape?

- ( ) nums[i] == 5 :: False True True True False switches twice. A False in the middle does not tell you which way to go.
- (x) nums[i] >= 5 :: False True True True True. The first True is the first 5, if there is a 5 at all.
- ( ) nums[i] < 5 :: True False False False False has one switch, but the interesting place is the last True. Turn the question around and you always hunt the first True.

## watch: First True, half-open
`lo` and `hi` mark what is still possible. Read the invariant before stepping: everything before `lo` is False, everything from `hi` on is True.

```python
def first_at_least(nums, x):
    lo, hi = 0, len(nums)
    while lo < hi:
        mid = (lo + hi) // 2
        if nums[mid] >= x:
            hi = mid          # mid could be the first True
        else:
            lo = mid + 1      # mid is False, skip it
    return lo

print(first_at_least([2, 5, 5, 5, 9, 12, 20], 5))
```

## say: Why each line is what it is
The invariant decides every detail. Nothing here needs to be memorised.

- `hi = len(nums)`: maybe no item is True. Then the answer is "one past the end", and that must be a possible result.
- `hi = mid`: the check at `mid` was True, so all from `mid` on is True. `mid` itself may still be the answer.
- `lo = mid + 1`: the check was False, so `mid` is out for good.
- `while lo < hi`: the unknown part is `lo` up to `hi`, without `hi`. When it is empty, `lo == hi` is the border.

## predict: The value is not there
There is no 6 in the list. What does the search return?

```python
def first_at_least(nums, x):
    lo, hi = 0, len(nums)
    while lo < hi:
        mid = (lo + hi) // 2
        if nums[mid] >= x:
            hi = mid
        else:
            lo = mid + 1
    return lo

nums = [2, 5, 5, 5, 9]
print(first_at_least(nums, 6), first_at_least(nums, 50))
```

- ( ) -1 -1 :: Nothing in this code ever returns −1. It returns a border, and a border always exists.
- ( ) 3 4 :: Index 3 holds a 5, and 5 ≥ 6 is False. For 50 no position is True, so the border lies after the last index.
- (x) 4 5 :: Index 4 is where a 6 would be inserted. For 50 the border is 5, one past the end. Check `i < len(nums)` before you read `nums[i]`.

## quiz: The loop that never ends
Someone writes `lo = mid` instead of `lo = mid + 1`. The range is lo = 3, hi = 4 and the check at mid is False. What happens?

- (x) mid is 3, lo stays 3, and the loop runs for ever :: `(3 + 4) // 2` rounds down to `lo`. If neither branch shrinks the range, nothing changes. Every branch must remove at least `mid`, or lower `hi`.
- ( ) lo becomes 4 and the loop ends normally :: That is what `lo = mid + 1` would do.
- ( ) The answer is one too small, but the loop ends :: The loop condition `3 < 4` stays true, so there is no answer at all.

## say: Two styles, do not mix them
**Half-open** `[lo, hi)`: start `hi = len(nums)`, loop `while lo < hi`, set `hi = mid`. It finds a border. Use it by default.

**Closed** `[lo, hi]`: start `hi = len(nums) - 1`, loop `while lo <= hi`, set `hi = mid - 1` and `lo = mid + 1`. It suits "find exactly x, else −1", where `mid` is checked and then removed on both sides.

Most broken searches take one line from each style. `while lo <= hi` with `hi = mid` runs for ever. `while lo < hi` with `hi = len(nums) - 1` never looks at the last item.

## lab: binary-search
Pick a target and predict the next `mid` before each step. Then choose a target that is not in the list and watch where `lo` and `hi` meet.

## fix: One line from each style
Return the index of `x` in the sorted list, or −1. It works for most values, but not for all of them.

- hint: Try a list with one item: `[7]`, looking for 7.
- hint: `hi` is the last index here, so the range is closed. When is a closed range empty?

```python
def find(nums, x):
    lo, hi = 0, len(nums) - 1
    while lo < hi:
        mid = (lo + hi) // 2
        if nums[mid] == x:
            return mid
        if nums[mid] < x:
            lo = mid + 1
        else:
            hi = mid - 1
    return -1
```

```tests
entry = "find"
cases = [(([7], 7), 0, "single"), (([1, 4, 6, 9], 9), 3, "last"), (([1, 4, 6, 9], 1), 0, "first"), (([1, 4, 6, 9], 5), -1, "missing"), (([], 3), -1, "empty")]
```

```solution
def find(nums, x):
    lo, hi = 0, len(nums) - 1
    while lo <= hi:
        mid = (lo + hi) // 2
        if nums[mid] == x:
            return mid
        if nums[mid] < x:
            lo = mid + 1
        else:
            hi = mid - 1
    return -1
```

## run: Python has it built in
`bisect_left(nums, x)` is the first index with `nums[i] >= x`. `bisect_right(nums, x)` is the first with `nums[i] > x`. Try values that are missing, too small and too large.

```python
from bisect import bisect_left, bisect_right

nums = [2, 5, 5, 5, 9]
a, b = bisect_left(nums, 5), bisect_right(nums, 5)
print("first", a, "one past last", b, "count", b - a)

people = [("Ana", 19), ("Bo", 25), ("Cy", 31)]
print(bisect_left(people, 20, key=lambda p: p[1]))
```

The second search uses `key`. The list must already be sorted by that key.

## order: The last True
Some questions run True True False: "is this ladder short enough?" You want the **last** True. Find the first False and step back one.

```python
def last_at_most(nums, x):
    lo, hi = 0, len(nums)
    while lo < hi:
        mid = (lo + hi) // 2
        if nums[mid] > x:
            hi = mid
        else:
            lo = mid + 1
    return lo - 1
print(last_at_most([10, 20, 20, 40], 25))
```

```distract
            hi = mid - 1
    return lo
```

## write: Where the row starts to fall
`heights` rises strictly and then falls strictly, like `[1, 4, 9, 7, 2]`. Either part may be missing. Return the **index** of the highest value in O(log n).

The list is not sorted. Find a yes/no question about position i that switches exactly once.

- hint: Compare each height with its right neighbour.
- hint: "Is heights[i] greater than heights[i + 1]?" is False on the way up and True from the top on.
- hint: Search i from 0 to n − 1. The last index has no right neighbour, so `hi = len(heights) - 1` is the fallback answer.

```python
def top(heights):
    pass
```

```tests
entry = "top"
cases = [(([1, 4, 9, 7, 2],), 2), (([1, 2, 3],), 2, "only rises"), (([5, 4, 1],), 0, "only falls"), (([8],), 0, "single"), (([3, 6],), 1, "two")]
```

```solution
def top(heights):
    lo, hi = 0, len(heights) - 1
    while lo < hi:
        mid = (lo + hi) // 2
        if heights[mid] > heights[mid + 1]:
            hi = mid
        else:
            lo = mid + 1
    return lo
```

## say: The edge of validity
Binary search needs two things: one switch, and cheap access to the middle.

On an unsorted list, "is nums[i] ≥ x" switches many times. The search still returns a number, without any warning. In a linked list the middle costs O(n) to reach.

And sorting only to search once is a loss: O(n log n) to save an O(n) scan. Sort when there are many searches.

Often there is no list at all, only a range of possible answers. That is [[search-answer]].

## recall: What must be true of a yes/no question before you can binary search on it?
Its answers must switch at most once, from False to True. Then one check rules out everything on one side of the middle.

## recall: State the invariant of the half-open "first True" search.
Everything before lo is False, everything from hi on is True. The loop ends when lo == hi, and that is the border.

## recall: What causes an infinite loop in binary search?
A branch that does not shrink the range. With mid rounding down, `lo = mid` changes nothing when hi = lo + 1. Use `lo = mid + 1`.

## recall: Why start with hi = len(nums) rather than len(nums) - 1 when searching for a border?
There may be no True at all. Then the answer is len(nums), and it must be reachable.

## recall: What do bisect_left and bisect_right return for a value that occurs three times?
bisect_left: the index of the first copy. bisect_right: one past the last copy. Their difference, 3, is the count.
