---
id: sorting
claim: Sorting by comparisons cannot beat n log n, because each comparison answers only one yes/no question.
minutes: 34
---
## say: How you sort a hand of cards
You pick up cards one at a time. The cards in your hand are already in order. Each new card slides left until it meets a smaller one.

That is **insertion sort**, and most people invent it on their own. It is right, and its invariant is easy to say: before step i, the first i items are in order.

What does it waste? A card that belongs at the far left passes every card in your hand, one by one. In the worst case, a list in reverse, that is 1 + 2 + ... + (n − 1) moves: about n²/2.

## watch: Insertion sort
Follow `j` as the new item walks left. Count how many items each step moves.

```python
def insertion_sort(a):
    for i in range(1, len(a)):
        x = a[i]
        j = i
        while j > 0 and a[j - 1] > x:
            a[j] = a[j - 1]      # make room
            j -= 1
        a[j] = x

nums = [5, 2, 4, 6, 1]
insertion_sort(nums)
print(nums)
```

## predict: Almost sorted already
This counts the moves insertion sort makes on a list with a single pair out of place.

```python
def moves(a):
    count = 0
    for i in range(1, len(a)):
        j = i
        while j > 0 and a[j - 1] > a[j]:
            a[j - 1], a[j] = a[j], a[j - 1]
            j -= 1
            count += 1
    return count

print(moves([1, 2, 3, 5, 4, 6, 7]))
```

- ( ) 21 :: That is 6 + 5 + ... + 1, the count for a list in reverse order.
- ( ) 6 :: That is the number of outer steps. Most of them check one neighbour and move nothing.
- (x) 1 :: Each move repairs exactly one pair that is out of order. On nearly sorted data insertion sort is about O(n), and real libraries use that.

## say: Buying order in bulk
Moving an item one place at a time repairs one pair per move. To be faster, one step must settle many pairs.

Suppose the left half and the right half are each sorted. Compare the two front items. The smaller one goes out first. That single comparison proves it is smaller than **everything** left in both halves.

So two sorted halves merge in O(n). Where do sorted halves come from? Sort them the same way ([[recursion]]). This is **merge sort**: T(n) = 2 T(n/2) + O(n), which is O(n log n) by [[recurrences]].

## order: The merge step
Assemble the merge. The two lists are sorted. `<=` matters, and you will see why soon.

```python
def merge(a, b):
    out = []
    i = j = 0
    while i < len(a) and j < len(b):
        if a[i] <= b[j]:
            out.append(a[i])
            i += 1
        else:
            out.append(b[j])
            j += 1
    return out + a[i:] + b[j:]
print(merge([1, 4, 9], [2, 4, 7, 10]))
```

```distract
    while i < len(a) or j < len(b):
    return out
```

## say: Quicksort splits before, not after
Merge sort splits blindly and works while joining. **Quicksort** works while splitting. Pick a pivot, put smaller items left and larger ones right. Then the pivot is in its final place, and the two sides never meet again.

If pivots land near the middle, that is O(n log n), and it needs no second list. If the pivot is always the smallest item, one side is empty and the other has n − 1 items. That sums to O(n²).

The classic way to get there: take the first item as pivot, and feed in a list that is already sorted. A **random** pivot makes every input behave well on average.

## quiz: Which one fails, and when?
You sort 1,000,000 distinct numbers that are already in order, with quicksort using the first item as pivot. What happens?

- (x) About n²/2 comparisons, or a recursion error :: Every split is empty versus the rest, so there are n levels. Python's default recursion limit of 1,000 stops it long before.
- ( ) It is the fastest case, since nothing moves :: That is true for insertion sort. Quicksort still compares every item with the pivot at each level.
- ( ) The usual O(n log n), the same as for any other input :: That is the average over random pivots. This pivot rule turns sorted input into the worst case.

## say: Heapsort: always take the smallest
A third idea: repeatedly remove the smallest remaining item. Finding it by scanning costs O(n) each time, O(n²) in all.

A **heap** hands out the smallest item in O(log n) ([[heaps]]). That gives O(n log n) in every case. Done inside the list itself, it needs O(1) extra memory.

```python
from heapq import heapify, heappop
heapify(a)                          # O(n)
out = [heappop(a) for _ in range(len(a))]
```

It is slower in practice than the others, because it jumps around in memory. Its value is the guarantee.

## lab: sorting
Run insertion, merge, quick and heap sort on the same bars. Then try a sorted list, a reversed one and one with many equal bars, and see which algorithm cares.

## quiz: How many orders are there?
Three items can be arranged in 3! = 6 orders. Each comparison has two outcomes. What is the least number of comparisons that can tell all 6 apart in the worst case?

- ( ) 2 :: Two yes/no answers give 2 × 2 = 4 different results. Two of the 6 orders would look the same to the program.
- (x) 3 :: Three answers give 8 results, enough for 6. You need 2ʰ ≥ n!, where h is the number of comparisons.
- ( ) 6 :: One comparison does not test one order. It cuts the set of possible orders into two groups.

## key: The n log n wall
A sort that only compares must tell n! orders apart. h comparisons give at most 2ʰ outcomes, so h ≥ log₂(n!), which grows like n log₂ n.

This limits **every** comparison sort, including those not invented yet. To go faster, you must use something other than comparisons.

## say: Sorting without comparing
Exam grades from 0 to 100, a million of them. Do not compare them. **Count** them: 101 counters, one pass, then write out each grade as often as it occurred. That is **counting sort**, O(n + k) for k possible values.

If the values reach 1,000,000,000 the counters no longer fit. **Radix sort** handles one digit at a time: sort by the last digit, then by the next one, up to the first. With d digits that costs O(d · (n + 10)).

It works only if sorting by the tens keeps the order that the ones created. That property has a name.

## predict: Equal keys
Two people are 25. Python sorts by age. In which order do Ana and Cem come out?

```python
people = [("Cem", 25), ("Bo", 31), ("Ana", 25)]
people.sort(key=lambda p: p[1])
print([name for name, age in people])
```

- (x) ['Cem', 'Ana', 'Bo'] :: Python's sort is **stable**: items with equal keys keep their earlier order. In merge sort, `<=` in the merge gives this for free.
- ( ) ['Ana', 'Cem', 'Bo'] :: That would need the name as a second key: `key=lambda p: (p[1], p[0])`. The sort never looks at the name here.
- ( ) ['Bo', 'Cem', 'Ana'] :: That is largest age first, which needs `reverse=True`.

## say: What Python does
`sorted` and `list.sort` use **Timsort**, a merge sort that looks for order already in the data. It finds stretches that are rising or falling, extends short ones with insertion sort, and merges the stretches.

- Sorted or reversed input: O(n). Any input: O(n log n).
- Stable, with up to n/2 items of extra memory.
- It is written in C, so your own Python version will be many times slower. Write a sort to learn, and call `sort` in real code.

So why learn the others? Because merging, partitioning and counting solve problems that are not about sorting.

## fix: Merge sort that loses items
This returns fewer items than it was given. Find out which ones disappear.

- hint: Sort `[2, 1]` by hand. What does the merge loop do once one side is empty?
- hint: When the loop ends, one side may still have items. They are all larger than everything written so far.

```python
def merge_sort(a):
    if len(a) <= 1:
        return a
    mid = len(a) // 2
    left, right = merge_sort(a[:mid]), merge_sort(a[mid:])
    out, i, j = [], 0, 0
    while i < len(left) and j < len(right):
        if left[i] <= right[j]:
            out.append(left[i])
            i += 1
        else:
            out.append(right[j])
            j += 1
    return out
```

```tests
entry = "merge_sort"
cases = [(([2, 1],), [1, 2]), (([5, 3, 9, 3, 1],), [1, 3, 3, 5, 9], "duplicates"), (([],), [], "empty"), (([4],), [4], "single"), (([3, 2, 1, 0],), [0, 1, 2, 3], "reversed")]
```

```solution
def merge_sort(a):
    if len(a) <= 1:
        return a
    mid = len(a) // 2
    left, right = merge_sort(a[:mid]), merge_sort(a[mid:])
    out, i, j = [], 0, 0
    while i < len(left) and j < len(right):
        if left[i] <= right[j]:
            out.append(left[i])
            i += 1
        else:
            out.append(right[j])
            j += 1
    return out + left[i:] + right[j:]
```

## write: Quicksort without extra lists
`quicksort(a)` must sort `a` in place. Pick a random pivot. Rearrange the range so that smaller items come first, then all items equal to the pivot, then the larger ones. Recurse on the two outer parts.

The tests include a list with many equal values. Splitting into only two parts is quadratic there.

- hint: Keep three borders. `a[:lt]` is smaller, `a[lt:i]` equal, `a[gt:]` larger, and `a[i:gt]` still unknown.
- hint: A larger item is swapped with `a[gt - 1]`. The item that arrives at i is unknown, so do not advance i.
- hint: Use `random.choice` for the pivot value, and recurse on the two outer parts only.

```python
import random

def quicksort(a, lo=0, hi=None):
    if hi is None:
        hi = len(a)
    pass
```

```tests
entry = "quicksort"
inplace = 0
cases = [(([5, 2, 9, 2, 7, 1],), [1, 2, 2, 5, 7, 9]), (([],), [], "empty"), (([3, 3, 3, 3],), [3, 3, 3, 3], "all equal"), (([4, 3, 2, 1],), [1, 2, 3, 4], "reversed"), ((list(range(1500)),), list(range(1500)), "already sorted")]
def big(rng, n): return ([rng.randint(0, 3) for _ in range(n)],)
sizes = [2000, 6000, 18000]
```

```solution
import random

def quicksort(a, lo=0, hi=None):
    if hi is None:
        hi = len(a)
    if hi - lo <= 1:
        return
    pivot = a[random.randrange(lo, hi)]
    lt, i, gt = lo, lo, hi
    while i < gt:
        if a[i] < pivot:
            a[lt], a[i] = a[i], a[lt]
            lt += 1
            i += 1
        elif a[i] > pivot:
            gt -= 1
            a[i], a[gt] = a[gt], a[i]
        else:
            i += 1
    quicksort(a, lo, lt)
    quicksort(a, gt, hi)
```

## recall: Why can no comparison sort beat O(n log n) in the worst case?
It must distinguish n! orders, and h comparisons have at most 2ʰ outcomes. So h ≥ log₂(n!), which grows like n log n.

## recall: What input makes quicksort quadratic, and what prevents it?
Input where the pivot is always the smallest or largest item, such as sorted input with the first item as pivot. A random pivot prevents it. Many equal items also need a three-way partition.

## recall: What does a stable sort promise, and when do you rely on it?
Items with equal keys keep their earlier order. Radix sort depends on it, and so does sorting by a second key first and the main key afterwards.

## recall: When is counting sort better than comparing, and when is it useless?
Better when the keys are integers from a small range k, at O(n + k). Useless when k is far larger than n, or the keys are not small integers.

## recall: Why is insertion sort still used inside real sorting libraries?
On short or nearly sorted pieces it does about one step per item and has almost no overhead. Timsort uses it to extend short runs.

## recall: What single fact makes merging two sorted lists O(n)?
The smaller of the two front items is smaller than or equal to everything remaining in both lists, so each comparison places one item for good.
