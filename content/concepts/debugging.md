---
id: debugging
claim: A bug sits at the first moment when the program's values differ from the ones you expected.
minutes: 25
---
## say: Three ways to be wrong
A program can fail in three ways, and each calls for a different first move.

- It **stops with an error**. Python tells you the line. Read the message.
- It **gives a wrong answer**. Python has nothing to complain about. You have to find the moment where it went wrong.
- It **never ends**. A loop's condition never becomes false.

Changing lines at random until it works teaches you nothing, and it often hides the fault instead of removing it.

## run: Read the error from the bottom
Run this. The report has a list of lines called a **traceback**. Read its **last line** first: the kind of error and a message. The line above says where it happened. The lines further up say who called it.

```python
def average(nums):
    return sum(nums) / len(nums)

def report(days):
    for day in days:
        print(average(day))

report([[4, 6], [], [5]])
```

```raises
ZeroDivisionError
```

## quiz: Where is the mistake?
The error above is a ZeroDivisionError in `average`. What is the most useful next question?

- ( ) How do I stop Python from raising errors? :: The error is information. Without it you would get a wrong average and never know.
- (x) Which argument did `average` get, and may that happen? :: `len(nums)` was 0, so `nums` was empty. Now decide: should `average` handle an empty day, or should `report` never pass one?
- ( ) What is wrong with the `/` sign? :: The line is where it showed. The cause is the value that arrived there.

## say: Common errors, common causes
- **NameError**: a name is misspelt, or used before it was given a value.
- **TypeError**: the wrong kind of value. If the message mentions `NoneType`, look for a function without `return`, or `x = x.sort()`.
- **IndexError**: a position past the end. Suspect `i + 1`, or an empty list.
- **KeyError**: a key that is not in the dictionary.
- **ValueError**: the right type with an impossible value, such as `int("four")`.
- **IndentationError** and **SyntaxError**: Python could not read the text. The real mistake is often on the line **above** the marked one.

## predict: Which error?
What happens here?

```python
nums = [3, 1, 2]
nums = nums.sort()
print(nums[0])
```

- ( ) 1 :: The list was sorted, but the name `nums` no longer points at it.
- (x) TypeError :: `sort` returns None, so `nums` is None, and None has no position 0. The error shows on line 3 and the mistake is on line 2.
- ( ) IndexError :: That needs a list that is too short. Here there is no list left.

## say: Hunting a wrong answer
Without an error message, use this routine.

1. **Shrink the input.** Find the smallest one that still gives a wrong answer. Three items are easier than three hundred.
2. **Write down what you expect** after each round, by hand.
3. **Compare step by step.** Stop at the first difference. Everything before it is fine, and the fault is in that step.
4. **Explain it** in one sentence before you change anything.
5. **Keep the input as a test**, so that the bug cannot come back.

## watch: Find the first wrong step
This should return the largest gap between two neighbours. For `[5, 2, 9]` the gaps are 3 and 7, so the answer is 7. For `[9, 1, 2]` it answers 1, but 8 is right.

Write down the gaps by hand. Then step until a value differs.

```python
def largest_gap(nums):
    best = 0
    for i in range(1, len(nums)):
        gap = nums[i] - nums[i - 1]
        if gap > best:
            best = gap
    return best

print(largest_gap([9, 1, 2]))
```

## run: Print what you believe
When you cannot step, print. An f-string with `=` after the name shows both the name and the value.

Print inside the loop and look for the first line that surprises you. Here the gap is -8 where you expected 8: the sign was forgotten, and `abs` is the repair.

```python
nums = [9, 1, 2]
best = 0
for i in range(1, len(nums)):
    gap = nums[i] - nums[i - 1]
    print(f"{i=} {gap=} {best=}")
    if gap > best:
        best = gap
```

## predict: A default that remembers
What does this print?

```python
def add(item, box=[]):
    box.append(item)
    return box

add("pen")
print(add("cup"))
```

- ( ) ['cup'] :: This expects a fresh empty list for every call. Python creates the default only **once**, when it reads the `def`.
- ( ) ['pen'] :: The second call appends as well, and it returns the list after appending.
- (x) ['pen', 'cup'] :: Both calls share the one list made with the function. Never use a list, dictionary or set as a default value.

## run: The usual repair
Use `None` as the default and create the list inside the body, where it happens on every call.

`is` asks whether two names point at the very same object. It is the right test for `None`. For comparing values use `==`.

```python
def add(item, box=None):
    if box is None:
        box = []
    box.append(item)
    return box

print(add("pen"))
print(add("cup"))
print([1, 2] == [1, 2], [1, 2] is [1, 2])
```

## predict: Removing while walking
What does this print?

```python
nums = [2, 2, 3, 2]
for x in nums:
    if x == 2:
        nums.remove(x)
print(nums)
```

- (x) [3, 2] :: After the first removal, the second 2 moves to index 0 while the loop goes on to index 1. Build a new list instead: collect the items you want to keep.
- ( ) [3] :: This is the intention. But the list slides to the left under the loop, so items are skipped.
- ( ) [2, 3] :: `remove` deletes the first match it finds, so what survives is at the end.

## quiz: Which test finds the most?
You wrote a function that returns the largest number in a list. You may run one more test. Which one is most likely to reveal a mistake?

- ( ) `[1, 2, 3, 4, 5]` :: It resembles the cases you had in mind while writing. It will pass.
- ( ) A list of 1,000 random positive numbers :: Large, but not different in kind. And you cannot check the answer by eye.
- (x) `[-4, -9, -2]` :: It breaks every version that starts with `best = 0`. Good tests are small and **different**: empty, one item, equal items, negatives, the answer first, the answer last.

## order: Remove without skipping
Return the numbers of a list without the value `bad`, leaving the original list alone. An assert checks each claim.

```python
def without(nums, bad):
    keep = []
    for x in nums:
        if x != bad:
            keep.append(x)
    return keep
data = [2, 2, 3, 2]
assert without(data, 2) == [3]
assert data == [2, 2, 3, 2]
print("checks passed")
```

```distract
            nums.remove(x)
    keep = nums
```

## fix: The streak that will not break
Return the length of the longest stretch in which every number is larger than the one before it. `[1, 2, 1, 2, 3]` should give 3 and gives 4.

Shrink the input first. Which is the smallest list with a wrong answer?

- hint: Try [1, 2, 1, 2]. Write down `run` after every step and compare.
- hint: What should `run` be when a number is not larger than the one before? What is it here?

```python
def climb(nums):
    if not nums:
        return 0
    run = best = 1
    for i in range(1, len(nums)):
        if nums[i] > nums[i - 1]:
            run += 1
            best = max(best, run)
    return best
```

```tests
entry = "climb"
cases = [(([1, 2, 1, 2, 3],), 3), (([],), 0, "empty"), (([5],), 1, "one number"), (([3, 3, 3],), 1, "equal is not larger"), (([1, 2, 3, 0, 1],), 3, "best run comes first")]
```

```solution
def climb(nums):
    if not nums:
        return 0
    run = best = 1
    for i in range(1, len(nums)):
        if nums[i] > nums[i - 1]:
            run += 1
            best = max(best, run)
        else:
            run = 1
    return best
```

## write: Where do they part?
Build a small debugging tool. `got` is the list of values your program had after each round. `want` is the list you wrote by hand. Return the index of the **first** difference, or -1 if the lists are the same.

If one list ends earlier and everything before that agrees, the first difference is the index right after the shorter list.

- hint: How many positions can you compare safely? The shorter length.
- hint: After the loop without a difference, two cases are left: equal lengths or not.

```python
def first_difference(got, want):
    pass
```

```tests
entry = "first_difference"
cases = [(([1, 3, 5], [1, 3, 6]), 2), (([1, 2], [1, 2]), -1, "no difference"), (([1, 2], [1, 2, 3]), 2, "one is shorter"), (([], []), -1, "both empty"), (([], [4]), 0, "nothing was recorded"), (([9, 2], [1, 2]), 0)]
```

```solution
def first_difference(got, want):
    shorter = min(len(got), len(want))
    for i in range(shorter):
        if got[i] != want[i]:
            return i
    if len(got) != len(want):
        return shorter
    return -1
```

## key: The first surprise is the bug
Take the smallest failing input, write down what you expect, and walk until a value differs. The step before that moment contains the fault.

Do not change a line until you can say in one sentence why it is wrong.

## recall: In which order do you read a traceback?
From the bottom: first the kind of error and its message, then the line where it happened, then the calls above it that led there.

## recall: What is the routine for a wrong answer without an error?
Shrink the input, write the expected values by hand, step or print until the first difference, explain it in one sentence, repair it, and keep the input as a test.

## recall: Why is def f(x, box=[]) dangerous, and what is the repair?
The default list is created once, when the function is defined, and shared by all calls. Use `box=None` and create the list inside the function.

## recall: Why does removing items from a list during a for loop skip some?
After a removal the later items move one place to the left, while the loop moves one place to the right. Build a new list of the items to keep.

## recall: Which small inputs do you test every time?
Empty, one item, all equal, negative values or zero, the answer at the very start, the answer at the very end, and values exactly on a limit.
