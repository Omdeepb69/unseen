---
id: sort-patterns
claim: Sorting is rarely the answer. It is a cheap way to make neighbours meaningful.
minutes: 24
---
## say: A tidy list answers more questions
You get 100,000 race times in no order and must find the two closest ones. Comparing all pairs takes about 5,000,000,000 steps.

Sort first. Now think about the closest pair. Could another time lie between the two? No, since it would be closer to one of them. So in sorted order, the closest pair are **neighbours**. Only n − 1 pairs are left to check.

Sorting cost O(n log n) and turned a question about all pairs into a question about neighbours. This lesson is about noticing when that trade is on offer.

## predict: Two uses of the same sort
What does this print?

```python
times = [53, 48, 61, 50, 48]
s = sorted(times)
gaps = [b - a for a, b in zip(s, s[1:])]
print(min(gaps), s[len(s) // 2])
```

- ( ) 2 50 :: 48 appears twice, so the smallest gap is 0. Equal values become neighbours too, which is how sorting finds duplicates.
- (x) 0 50 :: Sorted: 48, 48, 50, 53, 61. The duplicates touch, and the middle item is the median.
- ( ) 0 61 :: `times[2]` is 61, but the median is the middle of the **sorted** list.

## key: What sorting buys
- Equal items stand together.
- The closest value is a neighbour.
- Everything up to x is one block at the front.
- One comparison can rule out a whole side.

What it costs: O(n log n) time, and the original order.

## quiz: When sorting destroys the question
For which question must you **not** sort the list?

- ( ) Are there three numbers with sum 0? :: The positions do not matter, so sorting is safe and helps.
- (x) What is the longest run of days with rising prices? :: "Stretch of days" is about the original order. After sorting, the whole list rises and the answer is meaningless.
- ( ) How many numbers are smaller than each number? :: Sorting is safe if you keep each number's index. The sorted position is almost the answer.

## say: Pattern 1: fix one, squeeze the rest
Do any three numbers add up to 0? All triples cost O(n³).

Sort, then fix the first number. What remains is "find a pair with a known sum in a sorted list", which [[two-pointers]] does in O(n). Total: O(n²).

Sorting pays twice. It makes the squeeze valid, and it puts equal values together, so you can skip repeated answers by comparing with the previous item, without a set of triples.

## order: Is there a trio?
Assemble it: can three different positions add up to `target`?

```python
def has_trio(nums, target):
    nums = sorted(nums)
    for i in range(len(nums) - 2):
        left, right = i + 1, len(nums) - 1
        while left < right:
            s = nums[i] + nums[left] + nums[right]
            if s == target:
                return True
            if s < target:
                left += 1
            else:
                right -= 1
    return False
print(has_trio([8, 1, 5, 12, 3], 16))
```

```distract
        left, right = 0, len(nums) - 1
    while left < right:
```

## say: Pattern 2: sort, then hand out greedily
Children need shoes of at least size `need[i]`, and shoes come in sizes `have[j]`. Serve as many children as possible.

Sort both. Give the smallest shoe that fits to the child with the smallest need. If the smallest shoe does not fit the smallest need, it fits nobody. Throw it away.

Why is this never worse than another plan? Take any best plan. If it gives the smallest-need child a bigger shoe, swap in the smallest fitting one. Whoever had that shoe takes the bigger one instead. Nobody loses a shoe. This is an **exchange argument**, and [[greedy]] is built on it.

## watch: Both lists move forward
`i` is the next child, `j` the next shoe. Before each step, say whether the shoe is used or thrown away.

```python
def served(need, have):
    need, have = sorted(need), sorted(have)
    i = 0
    for j in range(len(have)):
        if i < len(need) and have[j] >= need[i]:
            i += 1
    return i

print(served([31, 28, 35], [30, 27, 36, 29]))
```

## say: Pattern 3: the key is the idea
Sometimes everything depends on **what** you sort by. For meetings: by start, by end or by length? Each gives a different algorithm, and usually only one can be proven.

When no key per item exists, only a rule for two items, use `cmp_to_key`. Example: join the numbers 7, 72, 71, 8 into the largest number. Neither the value nor the text gives the right order.

```python
from functools import cmp_to_key

def rule(a, b):              # negative: a goes first
    if a + b > b + a:
        return -1
    return 1 if a + b < b + a else 0

sorted(["7", "72", "71", "8"], key=cmp_to_key(rule))
```

Compare the two ways to join, and place the better one first: 8, 7, 72, 71. The 7 goes before 72 because 772 is larger than 727.

## quiz: Which key?
You want the names ordered by score, highest first, and by name from A to Z when scores are equal. Which key does it in one sort?

- ( ) `key=lambda p: (p.score, p.name), reverse=True` :: `reverse` turns the whole tuple around, so equal scores come out from Z to A.
- ( ) `key=lambda p: p.score, reverse=True` :: Ties then keep the input order, because the sort is stable. That is A to Z only by luck.
- (x) `key=lambda p: (-p.score, p.name)` :: Negating the number reverses only that part. For values you cannot negate, sort twice: by name, then by score reversed.

## fix: Keep the way back
Return the indexes of the list items in order of size, smallest first. Equal items keep their original order. For `[30, 10, 20]` the answer is `[1, 2, 0]`. The code breaks when values repeat.

- hint: Try `[5, 5]`. What does `index` return for the second 5?
- hint: Do not sort values and search for them later. Sort the indexes themselves.
- hint: `key` may be any function of the thing you sort, including "the value at this index".

```python
def order_of(nums):
    result = []
    for x in sorted(nums):
        result.append(nums.index(x))
    return result
```

```tests
entry = "order_of"
cases = [(([30, 10, 20],), [1, 2, 0]), (([5, 5],), [0, 1], "duplicates"), (([],), [], "empty"), (([2, 1, 2, 1],), [1, 3, 0, 2])]
```

```solution
def order_of(nums):
    return sorted(range(len(nums)), key=lambda i: nums[i])
```

## write: Smaller than me
For each number, return how many numbers in the list are **strictly smaller**. Keep the original order of the answers: `[6, 2, 9, 2, 5]` gives `[3, 0, 4, 0, 2]`.

- hint: In the sorted list, how many items stand before the first copy of x?
- hint: Walk the sorted list once and remember, for each value, the index where it first appears.
- hint: `dict.setdefault(x, i)` writes only the first time.

```python
def smaller_counts(nums):
    pass
```

```tests
entry = "smaller_counts"
cases = [(([6, 2, 9, 2, 5],), [3, 0, 4, 0, 2]), (([7, 7, 7],), [0, 0, 0], "all equal"), (([],), [], "empty"), (([3, -1],), [1, 0], "negative")]
def big(rng, n): return ([rng.randint(0, n) for _ in range(n)],)
sizes = [2000, 6000, 18000]
```

```solution
def smaller_counts(nums):
    first = {}
    for i, x in enumerate(sorted(nums)):
        first.setdefault(x, i)
    return [first[x] for x in nums]
```

## say: Do you need the whole order?
Sorting settles every pair. Often you need less.

- Only the largest or smallest: `max` or `min`, O(n).
- The k largest: a heap of size k, O(n log k). See [[heap-patterns]].
- Duplicates, or a partner with an exact value: a set, O(n). See [[frequency]].

But O(n log n) is close to O(n) in practice, `sort` runs in C, and sorted code is often shorter. If n is 100,000 and the order may be destroyed, sorting first is a good default.

## recall: Why are the two closest numbers always neighbours after sorting?
Anything between them would be closer to one of them than they are to each other. So checking n − 1 neighbouring pairs is enough.

## recall: How does sorting take the three-number sum from O(n³) to O(n²)?
Fix one number, then find the other two with opposite-end pointers in O(n), which is only valid on sorted data. Sorting also puts duplicates together, so they can be skipped.

## recall: When must you not sort?
When the question depends on original positions: contiguous stretches, order of events, or indexes in the answer, unless you carry the index along.

## recall: What is an exchange argument?
Take any best solution and change it step by step into the greedy one, showing that no step makes it worse. Then the greedy solution is also best.

## recall: How do you sort by one field descending and another ascending?
Negate the numeric field: key=(-score, name). If it cannot be negated, sort by the second field first, then by the main field with reverse=True, relying on stability.
