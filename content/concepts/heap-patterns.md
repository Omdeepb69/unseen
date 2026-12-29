---
id: heap-patterns
claim: Put the item you would give up first on top of the heap, and every decision becomes one comparison.
minutes: 26
---
## say: Sorting a million to read three
A game has 1,000,000 scores and shows the best 3. Sorting them costs about 20,000,000 comparisons, and then 999,997 sorted scores are ignored.

Picture doing it by hand. You would hold three cards. For each new score you would ask one question: does it beat my worst card? If not, it goes to the bin.

What you need is quick access to the **worst of the best**.

## quiz: Which heap keeps the k largest?
You keep the 3 largest scores seen so far in a heap. Which item should be on top?

- ( ) The largest, because you want large scores :: The largest is the last one you would throw away. To find the weakest you would have to search the heap.
- (x) The smallest of the three :: That is the one a newcomer has to beat, and the one that leaves if it does.
- ( ) The newest :: Age does not matter here. A score from the first minute can still be the best.

## watch: Three seats
Python's `heapq` is a min-heap, so the smallest of the kept scores sits at index 0. Watch the seats fill, and then watch which newcomers get in.

```python
from heapq import heappush, heapreplace

def top_scores(scores, k):
    seats = []
    for s in scores:
        if len(seats) < k:
            heappush(seats, s)
        elif s > seats[0]:         # beats the weakest
            heapreplace(seats, s)  # one out, one in
    return sorted(seats, reverse=True)

print(top_scores([50, 20, 70, 10, 60, 90, 30], 3))
```

## key: The weakest guards the door
To keep the k **largest**, use a **min**-heap of size k. To keep the k smallest, use a max-heap.

Its top is always the k-th best item so far. Whoever does not beat it can never be among the k best, because k items are already better.

## predict: What does the top tell you?
The heap never holds more than two items. What is printed?

```python
from heapq import heappush, heappop

heap = []
for x in [5, 9, 1, 7, 3]:
    heappush(heap, x)
    if len(heap) > 2:
        heappop(heap)
print(heap[0])
```

- ( ) 9 :: 9 is in the heap, but not on top. The top of a min-heap is its smallest item.
- ( ) 1 :: 1 entered as the third item and was popped at once.
- (x) 7 :: The heap ends with 7 and 9, the two largest. Its top is the second largest of all.

## order: The k-th largest
Put the lines in order. `heappushpop` pushes first and then pops the smallest, in one step.

```python
from heapq import heapify, heappushpop

def kth_largest(nums, k):
    heap = nums[:k]
    heapify(heap)
    for x in nums[k:]:
        heappushpop(heap, x)
    return heap[0]

print(kth_largest([4, 1, 8, 6, 3, 9], 2))
```

```distract
    return heap[-1]
    heap = nums[k:]
```

## quiz: What did we gain?
n scores, k seats. Compare with sorting everything.

- ( ) O(n log n) time, but less memory :: The time drops too, because the heap never grows beyond k.
- (x) O(n log k) time and O(k) memory :: Each score costs at most one heap operation on k items. It also works when the scores arrive as a stream.
- ( ) O(k log n) time :: Every score must be read, so the time cannot be below n.

## say: Merging: only the front runners compete
Five servers each have a log sorted by time. You want one sorted log.

The next entry overall is the first remaining entry of **some** log. The others in each log are later than their own front. So there are only five candidates at any moment, however long the logs are.

Keep the five fronts in a min-heap. Take the smallest, and replace it with the next entry from the same log. With n entries in k logs that is O(n log k).

## predict: Two entries with the same time
Entries are pushed as `(time, details)`, where `details` is a dictionary. Two servers wrote something at time 7. What happens?

```python
from heapq import heappush

heap = []
heappush(heap, (7, {"server": "a"}))
heappush(heap, (7, {"server": "b"}))
print(len(heap))
```

- ( ) 2 :: It would be 2 if the times differed. Then Python never looks at the second part.
- ( ) 1 :: A heap keeps duplicates. It is not a set.
- (x) TypeError :: Tuples are compared from left to right. The times tie, so Python compares two dictionaries, which have no order.

## write: Merge k sorted lists
Return one sorted list with all items. Put a tie-breaker into each tuple so that Python never has to compare anything beyond numbers.

- hint: A heap entry needs three things: the value, which list it came from, and its position in that list.
- hint: Start with the first item of every list that is not empty.
- hint: After popping (value, which, i), push the item at i + 1 of the same list if it exists.

```python
from heapq import heappush, heappop

def merge(lists):
    pass
```

```tests
entry = "merge"
cases = [(([[1, 4, 9], [2, 3], [5]],), [1, 2, 3, 4, 5, 9]), (([[], [1], []],), [1], "empty lists"), (([],), [], "no lists"), (([[2, 2], [2]],), [2, 2, 2], "ties"), (([[-3, 0], [-5, 7]],), [-5, -3, 0, 7], "negatives")]
```

```solution
from heapq import heappush, heappop

def merge(lists):
    heap = [(items[0], which, 0)
            for which, items in enumerate(lists) if items]
    heap.sort()                       # a sorted list is a heap
    merged = []
    while heap:
        value, which, i = heappop(heap)
        merged.append(value)
        if i + 1 < len(lists[which]):
            heappush(heap, (lists[which][i + 1], which, i + 1))
    return merged
```

## say: Two heaps for the middle
Numbers arrive one by one, and after each you need the **median**. One heap only shows an extreme. But the median is an extreme, twice: it is the largest of the lower half and the smallest of the upper half.

So split the numbers. `low` is a max-heap with the smaller half, `high` is a min-heap with the larger half. Two promises keep it working:

- Everything in `low` is at most everything in `high`.
- `low` has the same size as `high`, or one item more.

`heapq` is built around min-heaps, so the common trick is to store negated numbers in `low`. Python 3.14 also has `heappush_max` and `heappop_max`, but negation works in every version.

## watch: Keeping the halves balanced
Every number goes through `low` first, then the largest of `low` moves over. That keeps the first promise without any case analysis. Then the sizes are repaired.

```python
from heapq import heappush, heappop, heappushpop

low, high = [], []             # low holds negated numbers
for x in [5, 2, 8, 9, 1]:
    largest_low = -heappushpop(low, -x)
    heappush(high, largest_low)
    if len(high) > len(low):
        heappush(low, -heappop(high))
    if len(low) > len(high):
        median = -low[0]
    else:
        median = (high[0] - low[0]) / 2
    print(x, median)
```

## fill: Closest to a point
Return the `k` numbers closest to `target`, in any order. When two are equally close, prefer the smaller number. All numbers are different.

- hint: You keep the k best. The one to give up first is the one farthest away.
- hint: heapq puts the smallest entry on top. Negate the distance to have the farthest there.
- hint: At equal distance the larger number should leave first, so negate that as well.

```python
from heapq import heappush, heappop

def closest(nums, target, k):
    heap = []
    for x in nums:
        heappush(heap, (___, ___))
        if len(heap) > k:
            heappop(heap)
    return [-x for _, x in heap]
```

```tests
entry = "closest"
compare = "unordered"
cases = [(([10, 2, 14, 4, 7], 5, 2), [4, 7]), (([1, 9], 5, 1), [1], "equally close"), (([3], 100, 1), [3], "single"), (([1, 2, 3], 2, 3), [1, 2, 3], "all of them"), (([-4, 6, -1], 0, 2), [-1, -4], "negatives")]
```

```solution
from heapq import heappush, heappop

def closest(nums, target, k):
    heap = []
    for x in nums:
        heappush(heap, (-abs(x - target), -x))
        if len(heap) > k:
            heappop(heap)
    return [-x for _, x in heap]
```

## say: When a heap is the wrong tool
- **You need everything in order.** Sort. `sort` runs in C and beats n heap operations by a wide margin.
- **You need only the best one.** Use `max` or `min`, O(n) and no structure.
- **You need to look inside.** A heap knows its top and nothing else. Finding or deleting an item in the middle takes O(n). The usual way out is to leave it in and ignore it when it reaches the top.

For a quick answer in Python there are `heapq.nlargest(k, items)`, `heapq.nsmallest` and `heapq.merge`.

## recall: Why does keeping the k largest items need a min-heap?
You must find the weakest of the kept items quickly, because a newcomer has to beat that one and replaces it. A min-heap has it on top.

## recall: When merging k sorted lists, why is it enough to keep k items in the heap?
Within one list everything after the front is at least as large. So the overall smallest remaining item is always one of the k fronts.

## recall: Which two promises do the heaps of a running median keep?
Everything in the lower heap is at most everything in the upper heap, and their sizes differ by at most one. Then the median is on top of one or both.

## recall: Why add a counter or an index to a heap tuple?
On a tie Python compares the next part of the tuple. If that part has no order, such as a node or a dictionary, it raises TypeError. A unique number stops the comparison before that.

## recall: When is sorting better than a heap of size k?
When you need all items in order, or when k is close to n. Then log k is no smaller than log n, and `sort` has a much smaller constant.
