---
id: method
claim: You find an algorithm by asking which work the slow solution repeats, not by waiting for an idea.
minutes: 30
---
## say: Stuck means a missing question
When an unfamiliar problem gives you nothing, the cause is rarely a lack of talent. It is that "think harder" is not an instruction anyone can follow.

This lesson replaces it with questions you can follow, in a fixed order. You will take one real problem from blank page to a fast, proven solution, and you will make every decision.

The problem: a theatre has one very long row of numbered seats. You get the numbers of the free seats, in no particular order. **What is the largest group that can sit side by side?**

## quiz: 1. Restate it in your own words
Which restatement loses nothing and adds nothing?

- ( ) Sort the numbers and find the longest run :: Sorting is a method, not a restatement. Fixing the method now hides every other one.
- ( ) Find the longest rising stretch in the list :: That reads the list's order as seat order. `[1, 8, 2]` has free seats 1 and 2 together, though 8 sits between them in the list.
- (x) Find the most listed numbers forming x, x+1, x+2, ... :: Nothing about order or method, only what counts as an answer.
- ( ) Count how many free seats have a free neighbour :: `[1, 2, 5, 6]` has four such seats, but the largest group is 2.

## quiz: 2. Input, output, constraints
The input has up to 200,000 seat numbers, each up to 1,000,000,000. Which question changes the program you will write?

- (x) Can a seat number appear twice? :: If it can, any method that counts list entries instead of distinct seats will over-count. Here the answer is yes, it can.
- ( ) Are the seats numbered from left to right? :: Either direction gives the same groups, so nothing depends on it.
- ( ) What is the theatre called? :: Story detail. Restating the problem was meant to remove it.

## predict: 3. An example by hand
Before any code, work one out. Free seats: 7, 2, 4, 3, 9, 3. What should the program answer?

```python
free = [7, 2, 4, 3, 9, 3]
groups = [[2, 3, 4], [7], [9]]
print(max(len(g) for g in groups))
```

- ( ) 4 :: That counts the repeated 3 twice. Two tickets for the same seat are still one seat.
- (x) 3 :: Seats 2, 3 and 4. They are scattered through the list, and 3 appears twice, which already tests two traps.
- ( ) 2 :: That looks only at list neighbours. Seats 2, 4 and 3 are all free, in whatever order they are listed.

## run: 4. Brute force, on purpose
Write the slowest thing that is clearly right. From every seat, walk right while the next seat is free. Run it, then try a list of your own.

```python
def longest_row(free):
    best = 0
    for x in free:
        length = 1
        while x + length in free:
            length += 1
        best = max(best, length)
    return best

print(longest_row([7, 2, 4, 3, 9, 3]))
```

It has two jobs from now on: a correct answer to test against, and a list of work to remove.

## quiz: What does the brute force cost?
Suppose all n seats form one long group, and `free` is a list. Remember what `in` costs on a list ([[python-costs]]).

- ( ) O(n) :: The outer loop alone is O(n), and there are two more costs inside it.
- ( ) O(n²) :: That counts the outer loop and the walk, but treats `in` as one step. On a list it scans.
- (x) O(n³) :: n starting seats, up to n steps in each walk, up to n comparisons for each `in`.

## run: 5. Find the bottleneck
Do not guess where the waste is. Print the work and look at it.

```python
free = [5, 3, 4, 6]
for x in free:
    walked = [x]
    while walked[-1] + 1 in free:
        walked.append(walked[-1] + 1)
    print("from", x, "walk", walked)
```

Two kinds of waste show up. Each `in` rescans the whole list. And three of the four walks are the tail of a walk that starts at 3.

## say: 6. Name the property
Repeated work can only be removed if something about the problem allows it. Check these one by one, and say the answer aloud.

- **Sorted**, or worth sorting? Then order lets you skip ([[two-pointers]], [[binary-search]]).
- **Contiguous** pieces? Then neighbours overlap ([[sliding-window]], [[prefix-sums]]).
- **Monotonic**? Does "too much" stay too much as something grows?
- **Repeated states**? Then store answers ([[memoization]]).
- **Repeated lookups**? Then pay once for a dictionary or set ([[frequency]]).
- **A hidden graph** of things and moves ([[graph-modelling]])?
- **A safe greedy choice**, one that can never hurt later ([[greedy]])?

You are looking for a fact about *this* problem, not the name of an algorithm.

## quiz: Which fact removes the repeated walks?
The walks from 4, 5 and 6 were wasted because the walk from 3 covered them. Which seats are worth starting from?

- ( ) Only the smallest free seat :: `[1, 5, 6, 7]` starts its longest group at 5. Each group has its own smallest seat.
- ( ) Any seat that has not been walked over yet :: That helps, but starting at 6 before 3 still walks the tail first and the full group later.
- (x) A seat x where x − 1 is not free :: Such a seat is the left end of its group, and every group has exactly one left end.

## quiz: 7. Choose the structure
You need to ask "is this seat number free?" about n times. Seat numbers go up to 1,000,000,000.

- ( ) A sorted list, searched by halving :: It works, at O(log n) per question plus the sort. Keep it as the runner-up.
- (x) A set of the free seat numbers :: O(1) per question on average, and it drops the repeated numbers for free.
- ( ) A list of 1,000,000,000 True/False flags :: O(1) per question, but gigabytes of memory for 200,000 seats.

## key: 8. Prove it before you code it
Every group has exactly one seat with no free seat to its left. We start a walk there and only there. So every group is measured in full, exactly once.

If you cannot say a sentence like this, you have a guess, not an algorithm.

## quiz: 9. Cost
There is a `while` inside a `for`. With the set and the left-end test, what is the total?

- (x) O(n) :: Each seat belongs to one group, and each group is walked once. All walks together take at most n steps.
- ( ) O(n²) :: One walk can take n steps, but then it used up every seat and no other walk is left.
- ( ) O(n log n) :: Nothing is sorted or halved here. That is the cost of the sorted-list version.

## fill: 10. Now write the code
Everything has been decided. Fill the three blanks.

- hint: The structure from step 7 goes in the first blank.
- hint: Skip x unless it is the left end of its group.
- hint: The walk asks about the seat right after the ones already counted.

```python
def longest_row(free):
    seats = ___
    best = 0
    for x in seats:
        if ___:
            continue
        length = 1
        while ___:
            length += 1
        best = max(best, length)
    return best
```

```tests
entry = "longest_row"
cases = [(([7, 2, 4, 3, 9, 3],), 3), (([],), 0, "empty"), (([5, 5, 5],), 1, "duplicates"), (([-1, 1, 0],), 3, "negatives"), (([1, 5, 6, 7],), 3, "not the first group")]
def big(rng, n): return (rng.sample(range(n), n),)
sizes = [3000, 9000, 27000]
```

```solution
def longest_row(free):
    seats = set(free)
    best = 0
    for x in seats:
        if x - 1 in seats:
            continue
        length = 1
        while x + length in seats:
            length += 1
        best = max(best, length)
    return best
```

## say: 11 and 12. Attack it, then improve it
Test the inputs your proof leaned on: empty, one element, all equal, all one group, nothing adjacent. For random small inputs, compare with the brute force. That comparison finds bugs you did not think of.

Then ask what is left to improve. O(n) time cannot be beaten, since an unread seat could change the answer. The memory could: sorting in place and scanning uses little extra space at O(n log n) time. Neither wins outright, and saying so is part of the answer.

The whole list, in order: **restate, constraints, example, brute force, bottleneck, property, structure, proof, cost, code, edges, improve.**

## optimise: Your turn, new problem
`prices[i]` is the price on day i. Return the largest rise from one day to a later day, or 0 if prices never rise. This brute force is correct and too slow.

Go down the list. For one selling day, which part of the inner loop's work was already done for the day before?

- hint: Fix the later day j. The best earlier day is the one with the lowest price.
- hint: The lowest price before day j + 1 is either the lowest before day j, or day j itself.

```python
def best_rise(prices):
    best = 0
    for j in range(len(prices)):
        for i in range(j):
            best = max(best, prices[j] - prices[i])
    return best
```

```tests
entry = "best_rise"
cases = [(([5, 8, 2, 4, 9, 3],), 7), (([9, 7, 4],), 0, "only falls"), (([],), 0, "empty"), (([3, 8, 1, 4],), 5, "lowest price is not used"), (([2],), 0, "single")]
def big(rng, n): return ([rng.randint(0, 10**6) for _ in range(n)],)
sizes = [2000, 6000, 18000]
```

```solution
def best_rise(prices):
    best = 0
    lowest = float("inf")
    for p in prices:
        lowest = min(lowest, p)
        best = max(best, p - lowest)
    return best
```

## recall: Why write a brute force you will not submit?
It pins down what "correct" means, gives something to test the fast version against, and shows the repeated work that a better algorithm must remove.

## recall: You have a correct slow solution. What is the next question?
Which work is repeated or useless? Then: what property of this problem (sorted, contiguous, monotonic, repeated states or lookups, hidden graph, safe greedy) allows me to skip it?

## recall: Longest group of adjacent numbers in an unsorted list: why is walking only from left ends O(n)?
Each group has one left end, so each group is walked once. Every number belongs to one group, so all walks together take at most n steps.

## recall: Why is "sort the list" a bad restatement of a problem?
It names a method, not the question. Once the method is in the restatement, you stop looking for others.

## recall: Which edge cases should you test first?
The ones your proof depends on, plus the empty input, a single element, all values equal, and the case where one answer covers the whole input.
