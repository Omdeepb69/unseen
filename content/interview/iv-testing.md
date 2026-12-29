---
id: iv-testing
claim: Read your own code as if a stranger had written it: with values in a table, not with your intention in mind.
minutes: 20
---
## say: Why you do not see your own mistakes
You have written a function. You read it through, nod, and say: "Looks good." Then the interviewer enters an empty list, and it crashes.

You did read it. But you read what you **meant**. Your eye passes over `<=` because your head says "smaller".

In many interviews there is no Run button. Then you are the computer. A computer has no intentions. It knows only the values it has at that moment, and that is precisely the attitude you need for five minutes.

## say: The table
1. Choose a small input, 3 to 5 elements, and **write down the expected result first**.
2. Draw a column for each variable that changes.
3. Go through the program line by line. Write a new row whenever a value changes. Compute only with what stands in the table.
4. Compare the result with your expectation.

For the largest gap between neighbours in `[4, 9, 7]`:

```python
i | gap | best
1 |  5  |  5
2 |  2  |  5     -> 5, as expected
```

Speak while doing it: "i is 1, gap is 9 minus 4, so 5, best becomes 5." It takes less than a minute, and your listener can follow every step.

## predict: Be the computer
Do not read the name of the function. Work with the values only. What is printed?

```python
def total_of_last(nums, k):
    total = 0
    for i in range(len(nums) - k, len(nums) - 1):
        total += nums[i]
    return total

print(total_of_last([1, 2, 3, 4, 5], 2))
```

- ( ) 9 :: That is the intention: 4 + 5. But i runs from 3 to below 4, so it takes only the value 3.
- (x) 4 :: `range(3, 4)` contains only 3, and `nums[3]` is 4. The last element is missing because of the `- 1`.
- ( ) 7 :: That would be 3 + 4, a range shifted by one. The start is right here, and the end is wrong.

## say: Which inputs?
A normal case shows that the idea works. Mistakes sit at the edges. Go through this list, and take the two or three that are dangerous for **your** code:

- **Nothing**: an empty list, an empty string, k = 0
- **One**: a single element
- **All the same**: `[2, 2, 2]`
- **At the edge**: the answer is at the beginning or at the end
- **Already in order**, or exactly the wrong way round
- **Sign**: negative numbers and zero
- **No answer**: the thing you are looking for does not exist

You find out which ones are dangerous by looking at the code: each `[0]` asks about the empty list, each `+ 1` about the end, each `best = 0` about negative values, each `<` about equal ones.

## quiz: Which input exposes it?
The function returns the most frequent value. Which input is most likely to show a mistake?

```python
def most_frequent(nums):
    best = nums[0]
    for x in nums:
        if nums.count(x) > nums.count(best):
            best = x
    return best
```

- ( ) [3, 1, 3], with a clear winner :: This gives 3 and tests the main path. The mistake is elsewhere.
- (x) [], the empty list :: `nums[0]` raises an IndexError. You can see this from the first line alone, before you trace anything.
- ( ) [-2, -2, 5], with negative numbers :: The code only counts and compares counts. The sign has no influence.

## fix: Found while tracing
`second_largest` should return the second-largest **different** value, or `None` if there is none. Trace it with `[5, 3, 4]` in a table before you change anything. Then try `[-1, -2]`.

- hint: In the table for `[5, 3, 4]`, which column stays wrong when 3 and 4 arrive?
- hint: A value can be smaller than `first` and still larger than `second`. Which branch handles that?
- hint: What do the start values 0 mean for negative numbers? A start with None or minus infinity avoids it.

```python
def second_largest(nums):
    first = second = 0
    for x in nums:
        if x > first:
            second = first
            first = x
    return second
```

```tests
entry = "second_largest"
cases = [(([5, 3, 4],), 4, "largest comes first"), (([-1, -2],), -2, "negatives"), (([2, 2],), None, "all equal"), (([],), None, "empty"), (([1, 2, 3],), 2), (([4, 4, 1],), 1, "largest twice")]
```

```solution
def second_largest(nums):
    first = second = None
    for x in nums:
        if first is None or x > first:
            second = first
            first = x
        elif x < first and (second is None or x > second):
            second = x
    return second
```

## say: Finding a mistake in front of others
**You:** I trace it with 5, 3, 4 and expect 4. First is 5, second is 0. Then 3: not larger than 5, so nothing happens. The same for 4. The result is 0.

**Interviewer:** Hm.

**You:** The code updates second only when a new maximum appears. A value in between gets lost. I need a second branch: smaller than first, but larger than second.

*(adds two lines)*

**You:** Again from the start. 5: first is 5. 3: second is 3. 4: second is 4. That is right. The start value 0 is also wrong for negative numbers, so I take None.

Finding a mistake yourself is one of the best things that can happen in an interview. Hardly anything else shows so clearly how you work.

## quiz: After the repair
You have found a mistake and changed a condition. What comes next?

- ( ) Go on to the next test case, as the mistake has been repaired :: The change may have broken what worked before. You do not know yet whether it repairs this case.
- ( ) Read the function through once more :: Reading brought no result the first time either.
- (x) Trace the same input again from the start :: First show that the mistake is gone. After that, take a short look at a case that was right before.

## key: Expect before you trace
Write down the expected result **before** you run through the code. Otherwise you will explain to yourself why the wrong result makes sense.

## quiz: Three minutes left
The code is finished and nothing has been tested. Which test do you choose?

- (x) One small case of three elements that goes through every branch :: The main path is where a mistake would be worst. Then mention two edge cases in one sentence each.
- ( ) The empty list, because it is the quickest :: It often returns at once and leaves your loop untested.
- ( ) An input with 20 elements, so that the test is meaningful :: You will not finish it, and you will lose the thread.

## say: Repair with a reason
There is a bad habit under time pressure: a result is off by one, so you change `<` to `<=` and see whether it fits.

Such a change repairs one example and breaks another. Before you change anything, complete the sentence: "The result is wrong **because** ..." If you cannot, you do not know the cause yet. Go to the first row of the table that does not match your expectation. The cause is there and not at the end.

The procedure is the same as with a computer, see [[debugging]]: narrow it down, understand it, change it, check it.

## recall: Why does reading your code through not find your mistakes?
You read your intention instead of the text. A table forces you to compute with real values, as the computer does.

## recall: How do you see from the code which test inputs are dangerous?
`[0]` points to the empty list, `+ 1` to the end, `best = 0` to negative numbers, and `<` to equal values.

## recall: What do you do right after repairing a mistake?
Trace the same input again from the start, then look at one case that was right before.

## recall: Why write down the expected result before tracing?
Afterwards it is easy to talk yourself into a wrong result. A written expectation makes the deviation visible.
