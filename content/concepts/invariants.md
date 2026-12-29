---
id: invariants
claim: A loop is correct when one sentence stays true through every round, and that sentence plus the stopping rule gives the answer.
minutes: 22
---
## say: It worked on my example
Here is a function that should return the largest number in a list.

```python
def largest(nums):
    best = 0
    for x in nums:
        if x > best:
            best = x
    return best
```

It works on [3, 9, 4]. It works on a thousand random lists of positive numbers. It is wrong.

Testing shows that some inputs work. To know that **all** inputs work you need a reason. This lesson is about finding that reason, and about how the search for it exposes bugs like this one.

## predict: The list that breaks it
What does it return here?

```python
def largest(nums):
    best = 0
    for x in nums:
        if x > best:
            best = x
    return best

print(largest([-5, -2, -9]))
```

- ( ) -2 :: That is the correct maximum, but no element is larger than the starting value.
- (x) 0 :: `best` starts as 0, a number that is not in the list, and nothing ever replaces it.
- ( ) -5 :: The function would have to start with the first element for that.

## say: One sentence about the middle
Do not think about the whole run. Stop the loop at some moment in the middle and describe what is true *right now*.

For a correct maximum: **"`best` is the largest of the items seen so far."**

A sentence that holds before the loop and after every round is an **invariant**. Check it in three places.

1. **Start.** Is it true before the first round?
2. **Step.** If it is true before a round, is it still true after it?
3. **Stop.** When the loop ends, does it give the answer?

`best = 0` fails at step 1: 0 is not one of the items. The proof does not go through, and the hole in the proof *is* the bug.

## watch: The sentence, live
Step through the repaired version. After every round, check that `best` is the largest of everything up to `i`.

```python
def largest(nums):
    best = nums[0]
    for i in range(1, len(nums)):
        if nums[i] > best:
            best = nums[i]
    return best

print(largest([-5, -2, -9, -1]))
```

## quiz: Which sentence does the job?
A loop adds up a list with `total += nums[i]`. Which invariant proves the final answer?

- ( ) `total` is the sum of the whole list :: Only true at the end. An invariant has to hold in the middle as well.
- ( ) `total` is a number :: True all the time, but at the stop it tells you nothing about the answer.
- (x) After round i, `total` is the sum of nums[0..i] :: True after each round, and at the last i it says exactly what you want.
- ( ) `total` grows in every round :: Not even true if there are zeros or negative numbers.

## key: Start, step, stop
True before the loop. Kept by every round. Together with the reason the loop ended, it gives the answer.

This is a chain of dominoes: the first one falls, and each one knocks over the next.

## say: The stop needs its own check
An invariant says the loop never tells a lie. It does not say the loop ends.

For that, find a whole number that **gets smaller in every round and cannot go below 0**. In `for i in range(n)` it is the number of rounds left. In a `while` loop you have to look for it. When two indexes walk towards each other, it is the distance between them.

If some path through the body leaves that number unchanged, you have found an infinite loop.

## fill: Negatives to the front
Move all negative numbers in front of the others, in place, by swapping. Order inside the groups does not matter.

The invariant is given. **Everything before `edge` is negative, and everything from `edge` to before `i` is not.** Fill the blanks so that each round keeps it.

- hint: A new negative number has to land directly behind the negatives you have. Which position is that?
- hint: After the swap the negative group is one longer.

```python
def negatives_first(nums):
    edge = 0
    for i in range(len(nums)):
        if nums[i] < 0:
            nums[i], nums[___] = nums[___], nums[i]
            edge ___
```

```tests
entry = "negatives_first"
inplace = 0
cases = [(([3, -1, 4, -2, 0],), None), (([],), None, "empty"), (([-1, -2],), None, "all negative"), (([1, 2],), None, "none negative"), (([0, -7],), None)]
def check(args, got):
    signs = [x < 0 for x in got]
    return sorted(got) == sorted(args[0]) and signs == sorted(signs, reverse=True)
```

```solution
def negatives_first(nums):
    edge = 0
    for i in range(len(nums)):
        if nums[i] < 0:
            nums[i], nums[edge] = nums[edge], nums[i]
            edge += 1
```

## say: Let the invariant write the code
You used the sentence in reverse. First decide what should be true in the middle, then write the only step that keeps it.

Take "second largest". One variable is not enough. A sentence with two is: **`first` and `second` are the two largest items seen so far, first ≥ second.**

Now a new x arrives. Three cases, and the sentence dictates each one: x above `first` pushes the old `first` down to `second`. x between them replaces `second`. Anything else changes nothing.

## fix: The lost runner-up
Return the second largest item (an equal value counts, so [5, 5] gives 5). Lists have at least 2 items. Find the round that breaks the invariant "first and second are the two largest so far".

- hint: Trace [3, 9, 4], then [9, 3, 4]. Which one goes wrong?
- hint: When a new item lies between `second` and `first`, does any branch react?

```python
def second_largest(nums):
    first, second = max(nums[0], nums[1]), min(nums[0], nums[1])
    for x in nums[2:]:
        if x > first:
            second = first
            first = x
    return second
```

```tests
entry = "second_largest"
cases = [(([3, 9, 4],), 4), (([9, 3, 4],), 4, "between the two"), (([5, 5],), 5, "equal"), (([1, 2, 3, 4],), 3, "rising"), (([-3, -1, -2],), -2, "negatives"), (([8, 1, 8],), 8, "tie at the top")]
```

```solution
def second_largest(nums):
    first, second = max(nums[0], nums[1]), min(nums[0], nums[1])
    for x in nums[2:]:
        if x > first:
            second = first
            first = x
        elif x > second:
            second = x
    return second
```

## run: Let Python check the sentence
An `assert` stops the program when its condition is false. Put the invariant inside the loop while you develop. Break the function on purpose and see how early the mistake shows.

```python
def total(nums):
    result = 0
    for i, x in enumerate(nums):
        result += x
        assert result == sum(nums[:i + 1]), i
    return result

print(total([4, -1, 7, 2]))
```

## quiz: Asserts in the final version
The `assert` above is correct. Why should it not stay in the finished program?

- ( ) Asserts change the result of the function :: A true assertion has no effect on the result.
- (x) It adds up the whole prefix in every round :: The check costs O(n) per round, so the function becomes O(n²). It is a scaffold for development.
- ( ) An invariant is only true while testing :: If it is an invariant, it is true in every run.

## write: Longest run of heads
`flips` is a list of 0 and 1. Return the length of the longest stretch of consecutive 1s.

Write the invariant first, as a comment. You need two variables and a sentence for each.

- hint: One variable for the best stretch seen so far. What must the other one know so that the next flip can be handled?
- hint: `current` is the length of the stretch of 1s that ends at the item read last.

```python
def longest_heads(flips):
    # current: ...
    # best: ...
    pass
```

```tests
entry = "longest_heads"
cases = [(([1, 1, 0, 1, 1, 1, 0],), 3), (([],), 0, "empty"), (([0, 0],), 0, "none"), (([1, 1, 1],), 3, "ends inside a run"), (([1, 0, 1],), 1)]
```

```solution
def longest_heads(flips):
    # current: length of the run of 1s ending at the last item
    # best: longest run of 1s seen so far
    current = best = 0
    for f in flips:
        current = current + 1 if f == 1 else 0
        best = max(best, current)
    return best
```

## say: When you cannot find the sentence
A missing invariant means one of two things. Either the state is too small, as with one variable for "second largest". Or the method is wrong and there is nothing to prove.

Both are worth knowing before you test for an hour. The same reasoning works for recursion: assume the smaller call is right, show that your step makes the bigger one right, and check the smallest case.

In an interview, one spoken sentence such as "at this point everything left of `i` is done" is a proof and an explanation at once.

## recall: What three things do you check to prove a loop with an invariant?
Start: it is true before the first round. Step: if true before a round, it is true after it. Stop: with the exit condition it gives the answer.

## recall: Why is "best is the maximum of the whole list" not an invariant?
It is only true at the end. An invariant must hold after every round, so it speaks about the part seen so far.

## recall: An invariant holds, yet the program hangs. What did the proof leave out?
Termination. Find a non-negative whole number that shrinks in every round, for example the distance between two indexes.

## recall: Why is starting a maximum with 0 a bug, in terms of invariants?
"best is the largest item seen so far" is false at the start, since 0 is not an item. With only negative numbers the lie survives to the end.

## recall: You cannot find an invariant for your loop. What are the two likely reasons?
The state remembers too little, so add a variable. Or the method itself is wrong.
