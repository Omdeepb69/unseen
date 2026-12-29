---
id: space
claim: Memory is counted like time, and recursion spends it even when you create nothing.
minutes: 20
---
## say: Two reversals
Reverse a list of 10,000,000 numbers. Here are two ways:

```python
def reversed_copy(nums):
    result = []
    for i in range(len(nums) - 1, -1, -1):
        result.append(nums[i])
    return result

def reverse_in_place(nums):
    i, j = 0, len(nums) - 1
    while i < j:
        nums[i], nums[j] = nums[j], nums[i]
        i += 1
        j -= 1
```

The first needs room for a second list. At 8 bytes per position that is 80 MB more, on a device that may allow your program 200 MB. The second needs two index variables, whatever the length.

Running out of time makes a program slow. Running out of memory kills it.

## watch: Two markers, no new list
Step through. `i` and `j` walk towards each other, and the list itself is changed.

```python
def reverse_in_place(nums):
    i, j = 0, len(nums) - 1
    while i < j:
        nums[i], nums[j] = nums[j], nums[i]
        i += 1
        j -= 1

row = [4, 8, 15, 16, 23]
reverse_in_place(row)
print(row)
```

## say: What gets counted
**Extra space** (also called auxiliary space) is the memory you use beyond the input. It is measured at the moment when you use the **most**, not added up over the run.

- A few variables: O(1).
- A new list as long as the input: O(n).
- An n × n grid: O(n²).

If the answer itself is a list, people usually do not count it as extra. Say so out loud: "O(1) extra, not counting the output".

This is the difference from time. Time is spent once and gone. Memory can be **reused**.

## quiz: A list inside the loop
Each round builds a list of length n and then forgets it. What is the extra space?

```python
for i in range(n):
    row = [0] * n
    row[i] = 1
```

- (x) O(n) :: Only one row is alive at a time. When `row` is reassigned, the old list has no name left and Python frees it.
- ( ) O(n²) :: That is the *time* spent filling rows. Space counts the peak, not the sum.
- ( ) O(1) :: One row alone already has n positions.

## predict: The hidden stack
This function creates no list at all. What does it print?

```python
def total(nums, i):
    if i == len(nums):
        return 0
    return nums[i] + total(nums, i + 1)

print(total([1] * 5000, 0))
```

- ( ) 5000 :: The logic is right. Python gives up before it gets there.
- ( ) MemoryError :: There is plenty of memory left. Python stops at a fixed call depth long before memory runs out.
- (x) RecursionError :: Each unfinished call waits for the next one. By default Python allows about 1,000 calls to wait at the same time.

## say: Recursion pays in frames
Every call that has not returned keeps a **frame**: its variables and the place to continue. The frames waiting at the same time form the call stack.

So a recursion of **depth** d uses O(d) space, even with no list in sight. Depth counts, not the number of calls: a function that makes a million calls, never more than 20 deep, uses 20 frames.

When the depth grows with n, write a loop. When it stays small, for example because each call halves the problem, recursion is fine. You met the depth limit in [[recursion]].

## watch: Frames pile up, then leave
Watch the stack while `countdown` goes down and comes back.

```python
def countdown(n):
    if n == 0:
        return 0
    below = countdown(n - 1)
    return below + 1

print(countdown(4))
```

## quiz: Slices are copies
What is the extra space of this version for a list of n numbers?

```python
def total(nums):
    if not nums:
        return 0
    return nums[0] + total(nums[1:])
```

- ( ) O(1) :: The slices are new lists, and each waiting call keeps its own.
- ( ) O(n) :: That would be right for the frames alone. But every frame also holds a shortened copy.
- (x) O(n²) :: The waiting calls hold lists of length n, n − 1, n − 2, ... at the same time. That is the staircase sum n(n + 1)/2.

## key: Peak, not total
Space is what is alive at the worst moment: new containers, copies made by slicing, and one frame for every call that is still waiting.

## order: One pass, one variable
Build a function that finds the largest drop from an earlier price to a later one. It stores only the highest price so far, not a list of all of them.

```python
def largest_drop(prices):
    highest = prices[0]
    drop = 0
    for p in prices:
        highest = max(highest, p)
        drop = max(drop, highest - p)
    return drop
print(largest_drop([5, 9, 4, 7, 1, 8]))
```

```distract
    highest = []
        highest.append(p)
```

## write: Close the gaps in place
Move every non-zero number to the front, keep their order, and fill the rest with zeros. Change `nums` itself and return nothing. Use O(1) extra space: two indexes, no second list.

- hint: Keep an index `slot` for the next place to fill. Read with another index that visits everything.
- hint: `slot` never runs ahead of the reading index, so you only overwrite what has been read.
- hint: When all numbers are read, the places from `slot` to the end must become 0.

```python
def close_gaps(nums):
    pass
```

```tests
entry = "close_gaps"
inplace = 0
cases = [(([0, 4, 0, 7, 9],), [4, 7, 9, 0, 0]), (([],), [], "empty"), (([0, 0],), [0, 0], "only zeros"), (([1, 2],), [1, 2], "nothing to do"), (([0, 1],), [1, 0]), (([5, 0, 0, 6],), [5, 6, 0, 0])]
```

```solution
def close_gaps(nums):
    slot = 0
    for x in nums:
        if x != 0:
            nums[slot] = x
            slot += 1
    for i in range(slot, len(nums)):
        nums[i] = 0
```

## say: Buying time with memory
Often you can choose. To find a repeated number among 1..n you could compare all pairs: O(n²) time, O(1) space. Or keep a list `seen` of n + 1 flags: O(n) time, O(n) space.

For n = 100,000 the flags take under 1 MB and save billions of comparisons. That is a good trade, and most fast solutions are trades like this.

In-place code has a price too: it destroys the input. If the caller still needs the original, that is a bug, not a saving. Ask before you overwrite.

## recall: Why does a recursion that creates no list still use memory?
Every call that is waiting for a result keeps a frame. The space is O(maximum depth), not O(number of calls).

## recall: A loop creates a new list of length n in each of n rounds and drops it. Why is the space not O(n²)?
Space is the peak that is alive at one moment. Only one list exists at a time, so it is O(n). The time is O(n²).

## recall: What is hidden in `total(nums[1:])`?
A slice copies. All the waiting calls hold their copies at once, so it uses O(n²) time and space. Pass an index instead.

## recall: When is an in-place algorithm the wrong choice?
When the caller still needs the original data, or when several parts of the program share the same list.
