---
id: heaps
claim: A heap promises one thing, that the smallest item is on top. Promising so little is what makes it cheap.
minutes: 27
---
## say: Always the smallest, again and again
A repair shop always takes the most urgent job next. New jobs arrive all the time.

You could sort the list after each arrival. Or keep it sorted and shift items to make room. Both keep **all** jobs in perfect order, although you only ever ask for the first one. The order among the other 9,999 jobs is work nobody requested.

So ask for less: only the top must be right, and it must be cheap to find the next top.

## quiz: What do the simple ways cost?
You keep n jobs in an unsorted list. Adding is an `append`. What does taking the smallest one cost?

- ( ) O(1), because min() is a single built-in call :: A built-in still has to do its work. `min` looks at every item.
- (x) O(n), because every job must be examined :: Without any order, the smallest can be anywhere. Doing this n times costs O(n²).
- ( ) O(log n), by halving the list until one job is left :: Halving needs an order that tells you which half to drop.

## key: The heap rule
Every parent is smaller than or equal to its children.

Nothing is promised about siblings, or about left and right. Follow the rule upwards from any node and the values only fall, so the root is the minimum.

## say: A tree without links
A heap fills its levels from left to right with no gaps. Such a tree does not need nodes. Write the levels one after another into a list, and arithmetic replaces the links:

- children of position `i`: `2 * i + 1` and `2 * i + 2`
- parent of position `i`: `(i - 1) // 2`

A linked node costs about 56 bytes, a list slot 8. And because there are no gaps, a heap of n items is always about log₂ n levels tall. It never needs rebalancing.

## predict: Find the children
The root is 1, at position 0. What are the children of position 1?

```python
heap = [1, 3, 2, 7, 4, 5]
i = 1
print(heap[2 * i + 1], heap[2 * i + 2])
```

- (x) 7 4 :: Positions 3 and 4. Both are larger than their parent 3, as the rule demands.
- ( ) 2 7 :: Those are positions 2 and 3, the next two items. Position 2 is the sibling of position 1, not its child.
- ( ) 3 2 :: Those are the children of the root, position 0.

## watch: Adding an item
The new item goes to the end, where there is no gap. Then it swaps with its parent as long as it is smaller. Watch `i` and `parent`.

```python
def push(heap, x):
    heap.append(x)
    i = len(heap) - 1
    while i > 0:
        parent = (i - 1) // 2
        if heap[parent] <= heap[i]:
            break                   # rule holds again
        heap[parent], heap[i] = heap[i], heap[parent]
        i = parent

heap = [2, 5, 3, 9, 6]
push(heap, 1)
print(heap)
```

## quiz: Is this a heap?
`[1, 6, 2, 7, 8, 3]` is not sorted. Does it satisfy the heap rule?

- ( ) No, since 6 stands before 2 :: They are siblings. The heap rule says nothing about siblings.
- (x) Yes :: 1 is above 6 and 2, 6 is above 7 and 8, and 2 is above 3. Every parent is small enough.
- ( ) No, since 3 is deeper than 6 :: They are on different branches. A small value may sit deep, as long as everything above it is smaller still.

## order: Taking the smallest
The root is the answer. The **last** item fills the hole, so no gap appears. Then it sinks: swap it with its *smaller* child until the rule holds. Put `sink` in order.

```python
def sink(heap, i):
    n = len(heap)
    while 2 * i + 1 < n:
        child = 2 * i + 1
        if child + 1 < n and heap[child + 1] < heap[child]:
            child += 1
        if heap[i] <= heap[child]:
            return
        heap[i], heap[child] = heap[child], heap[i]
        i = child
heap = [9, 3, 2, 7, 4]
sink(heap, 0)
print(heap)
```

```distract
        if heap[i] >= heap[child]:
```

## quiz: Why the smaller child?
During `sink`, the item is larger than both children, 3 and 2. What goes wrong if you swap it with the 3?

- (x) 3 would become the parent of 2 :: The child that moves up becomes the parent of its sibling, so it must be the smaller one.
- ( ) Nothing, as the item sinks to the bottom either way :: The item is fine. The broken pair is the 3 and the 2 that it left behind.
- ( ) The tree gets a gap on the last level :: A swap exchanges two values. It never creates or removes a position.

## say: Costs
- Look at the smallest: O(1). It is `heap[0]`.
- Add or remove the smallest: O(log n), one path up or down. For 1,000,000 items at most about 20 swaps up.
- Turn a list into a heap: **O(n)** with `heapify`, not O(n log n).

The last one is surprising. `heapify` sinks every item, starting from the bottom. Half of the items are leaves and do not move. A quarter sink at most 1 level, an eighth at most 2. The sum n/4 × 1 + n/8 × 2 + n/16 × 3 + ... stays below n. Pushing items one by one is worse, because there the many items at the bottom have the long way.

## run: The heapq module
In Python a heap is a plain list plus functions. All functions put the **smallest** on top. For the largest first, store negated numbers, or use the `_max` functions, which are new in Python 3.14.

```python
import heapq

jobs = [7, 2, 9, 4]
heapq.heapify(jobs)              # O(n), in place
heapq.heappush(jobs, 1)
print(heapq.heappop(jobs), jobs[0])

print(heapq.heappushpop(jobs, 3))     # push, then pop
print(heapq.nsmallest(2, jobs))

big = [7, 2, 9, 4]
heapq.heapify_max(big)           # Python 3.14
print(heapq.heappop_max(big))

neg = [-x for x in [7, 2, 9, 4]]      # works everywhere
heapq.heapify(neg)
print(-heapq.heappop(neg))
```

## predict: Pairs in a heap
Tasks are stored as (priority, details). Two priorities are equal. What happens?

```python
import heapq

heap = []
heapq.heappush(heap, (2, {"name": "wash"}))
heapq.heappush(heap, (2, {"name": "paint"}))
print(heap[0][0])
```

- ( ) 2 :: It would, if the priorities were different. Equal ones force Python to compare the second fields.
- ( ) KeyError :: No key is looked up here. The dictionaries themselves are compared.
- (x) TypeError :: Tuples compare field by field. On a tie, two dictionaries meet `<`, which they do not support. Put a unique counter between them.

## fix: First come, first served
Jobs have a priority, and smaller is more urgent. Jobs with equal priority must run in the order they arrived. This version gets ties wrong.

- hint: What does the heap compare when two priorities are equal?
- hint: Arrival order is a number you already have: the position in the input.
- hint: Put that position into the tuple, between the priority and the name.

```python
import heapq

def run_order(jobs):
    heap = []
    for name, priority in jobs:
        heapq.heappush(heap, (priority, name))
    out = []
    while heap:
        out.append(heapq.heappop(heap)[1])
    return out
```

```tests
entry = "run_order"
cases = [(([("wash", 2), ("paint", 2), ("fix", 1)],), ["fix", "wash", "paint"], "tie"), (([],), [], "empty"), (([("b", 1), ("a", 1)],), ["b", "a"], "arrival beats alphabet"), (([("x", 3), ("y", 2), ("z", 1)],), ["z", "y", "x"])]
```

```solution
import heapq

def run_order(jobs):
    heap = []
    for order, (name, priority) in enumerate(jobs):
        heapq.heappush(heap, (priority, order, name))
    out = []
    while heap:
        out.append(heapq.heappop(heap)[2])
    return out
```

## lab: tree
Choose the heap and empty it. Push 5, 4, 3, 2, 1 and count the swaps each one needs. Then pop twice and watch the last item travel down.

## write: Merging parcels
A machine repeatedly takes the **two lightest** parcels and ties them into one. The new parcel weighs as much as both together, and tying costs that weight. It goes back to the others. Return the total cost until one parcel is left.

Re-sorting after each step is too slow for the large tests.

- hint: Which two operations happen in every round: finding the smallest, and adding one item.
- hint: Copy and heapify the list. Then loop while it holds at least two parcels.

```python
def tie_cost(weights):
    pass
```

```tests
entry = "tie_cost"
cases = [(([4, 3, 2, 6],), 29), (([5],), 0, "single"), (([],), 0, "empty"), (([1, 1, 1, 1],), 8, "all equal"), (([10, 1, 1],), 14)]
def big(rng, n): return ([rng.randint(1, 10**6) for _ in range(n)],)
sizes = [4000, 12000, 36000]
```

```solution
import heapq

def tie_cost(weights):
    heap = weights[:]
    heapq.heapify(heap)
    total = 0
    while len(heap) > 1:
        both = heapq.heappop(heap) + heapq.heappop(heap)
        total += both
        heapq.heappush(heap, both)
    return total
```

## say: What a heap cannot do
- **Search**: a value can be on any branch, so `x in heap` is O(n).
- **Give the second smallest by position**: it is at position 1 *or* 2.
- **List everything in order**: iterating the list shows heap order. Pop repeatedly, for O(n log n).
- **Remove from the middle**: the usual trick is to leave the item in place, remember that it is dead, and throw it away when it reaches the top.

If you need the minimum once, use `min`. If all items are there from the start and you need them all in order, use `sorted`. A heap pays when adding and taking are **mixed**. More uses follow in [[heap-patterns]].

## recall: What does the heap rule promise, and what does it leave open?
Every parent is at most as large as its children, so the root is the minimum. It says nothing about siblings or different branches, so the list is not sorted.

## recall: Why can a heap live in a plain list without links?
It fills levels from left to right without gaps. So the children of position i are at 2i + 1 and 2i + 2, and the parent is at (i − 1) // 2.

## recall: Why does a sinking item swap with its smaller child?
The child that moves up becomes the parent of the other child. Only the smaller one satisfies the rule there.

## recall: Why is heapify O(n) while n pushes are O(n log n)?
Heapify sinks items, and most items are near the bottom with almost no way to go. Pushing lifts items, and the many items at the bottom have the longest way up.

## recall: How do you store items with equal priorities safely in heapq?
As (priority, counter, item). The counter is unique, so the item is never compared, and ties come out in order of arrival.
