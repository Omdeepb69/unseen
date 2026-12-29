---
id: merge-tills
title: One receipt roll
level: 4
concepts: [heap-patterns, linked-lists]
lookalikes: [two-pointers, sort-patterns, union-find]
tier: interview
minutes: 30
signature: def merge_rolls(rolls: list[ListNode]) -> ListNode:
tell: Several sequences that are already sorted must become one. At each step only their first items compete.
transfer: false
related: [loudest-errors]
---
# Statement
A shop has several tills. Each till keeps a linked list of receipt times in seconds, already sorted from early to late.

Join all lists into **one** sorted linked list and return its first node. Some tills may have sold nothing, in which case their list is `None`. Reuse the existing nodes.

# Constraints
- 0 ≤ number of tills ≤ 10,000
- 0 ≤ receipts in total ≤ 100,000
- 0 ≤ val ≤ 86,400

# Hints
1. Which receipts can possibly be the earliest of all? Do you have to look at every one?
2. Only the first node of each list is a candidate. After you take one, a single new candidate appears.
3. You need the smallest of k candidates again and again, with one replacement each time. Which structure does that in O(log k)?
4. Push (value, till number, node) for each front. The till number prevents Python from comparing nodes when two values are equal.

# Coach
## There are k tills and n receipts in total. How many receipts compete for the next place?
- ( ) n, all remaining ones :: A receipt behind another one in the same till cannot be earlier than it.
- (x) At most k, the fronts :: Each list is sorted, so its front is its earliest receipt.
- ( ) 2, the two smallest :: You do not know which two without looking at all fronts.

## You merge the tills one after another into a growing list. What is the problem?
- (x) The first receipts are walked over again in every merge :: With k lists of equal length, a receipt is visited about k/2 times on average, O(n · k) in total.
- ( ) The result is not sorted :: Merging two sorted lists gives a sorted list. It is correct, but slow.
- ( ) It needs O(n · k) memory :: The nodes are reused. Only time is wasted.

## Two fronts have the value 300. The heap holds (300, node_a) and (300, node_b). What happens in Python?
- ( ) The one pushed first wins :: heapq does not remember the order of insertion.
- ( ) Nothing bad, equal values are fine :: Equal values make the tuple comparison go on to the nodes.
- (x) TypeError, because nodes cannot be compared :: Put a unique number between value and node, and the comparison never reaches the nodes.

# Brute
time: O(n · k)
space: O(1)
For each place in the result, look at the front of every till and take the smallest. Correct, but every step reads all k fronts, although only one of them has changed.

```python
def merge_rolls(rolls):
    fronts = [r for r in rolls]
    head = tail = ListNode()
    while True:
        best = -1
        for i, node in enumerate(fronts):
            if node and (best < 0 or node.val < fronts[best].val):
                best = i
        if best < 0:
            return head.next
        tail.next = fronts[best]
        tail = tail.next
        fronts[best] = tail.next
```

# Optimal
time: O(n log k)
space: O(k)
Keep the k fronts in a min-heap. Take the smallest, hang it on the end of the result, and push its successor. Each receipt enters and leaves the heap once, and the heap never holds more than k entries.

```python
from heapq import heapify, heappop, heapreplace

def merge_rolls(rolls):
    heap = [(node.val, i, node)
            for i, node in enumerate(rolls) if node]
    heapify(heap)
    head = tail = ListNode()          # dummy in front
    while heap:
        _, i, node = heap[0]
        tail.next = tail = node
        if node.next:
            heapreplace(heap, (node.next.val, i, node.next))
        else:
            heappop(heap)
    return head.next
```

# Idiomatic
time: O(n log k)
space: O(1)
Merge the lists in pairs, then the results in pairs, like the upper half of a merge sort. There are about log₂ k rounds, and each round touches every node once. No heap and no tie problem.

```python
def merge_two(a, b):
    head = tail = ListNode()
    while a and b:
        if b.val < a.val:
            a, b = b, a
        tail.next = tail = a
        a = a.next
    tail.next = a or b
    return head.next

def merge_rolls(rolls):
    step = 1
    while step < len(rolls):
        for i in range(0, len(rolls) - step, 2 * step):
            rolls[i] = merge_two(rolls[i], rolls[i + step])
        step *= 2
    return rolls[0] if rolls else None
```

# Correctness
**Invariant.** Before each step, the result holds the smallest receipts so far in sorted order, and the heap holds the front of every till that is not empty.

Every remaining receipt is a front or stands behind one that is no larger. So the smallest front is a smallest remaining receipt, and it may come next. After the step its successor takes its place, and the invariant holds again. When the heap is empty, no till has any receipts left.

The last node taken is the end of its own list, so the result also ends correctly with `None`.

# Wrong turns
- Merging one list after another. With 10,000 lists of 10 receipts the early nodes are passed thousands of times.
- Pushing `(node.val, node)`. It works in small tests and fails with TypeError at the first equal pair.
- Pushing all n receipts at once. The result is right, but the heap holds n entries instead of k, and the given order is wasted.

# Interview
- Why not collect all values and sort? => That is O(n log n) time and O(n) memory. Python's sort finds existing sorted runs, so it is fast in practice. It is worth saying, followed by the reason the heap scales better: only k items in memory.
- The rolls are files too large for memory. => The same algorithm. Read a block of each file, keep one entry per file in the heap, and write the output as you go. This is external merge sort.
- How do you keep equal receipts in the order of the tills? => The till number in the tuple already does that.

# Edge cases
- No tills at all
- All tills empty, or some of them
- One till: its list is returned unchanged
- Equal times in different tills

# Tests
```tests
entry = "merge_rolls"
takes = ["linked-many"]
returns = "linked"
examples = [
    (([[10, 40, 90], [20, 30], [50]],), [10, 20, 30, 40, 50, 90], "The three rolls take turns."),
    (([[], [7, 7], [7]],), [7, 7, 7], "An empty till, and equal times."),
]
edges = [(([],), "empty"), (([[]],), "one-empty-roll"), (([[1, 2, 3]],), "single"), (([[5], [4], [3], [2]],), "reversed"), (([[0, 86400], [0, 86400]],), "duplicates")]
def gen(rng):
    return ([sorted(rng.randint(0, 9) for _ in range(rng.randint(0, 4))) for _ in range(rng.randint(0, 5))],)
def big(rng, n):
    return ([sorted(rng.randint(0, 86400) for _ in range(4)) for _ in range(n)],)
sizes = [500, 1500, 4500]
```
