---
id: two-lines-one-gate
title: Two lines, one gate
level: 2
concepts: [linked-lists, two-pointers]
lookalikes: [heaps, binary-search, stacks]
tier: core
minutes: 20
signature: def two_lines_one_gate(a: ListNode | None, b: ListNode | None) -> ListNode | None:
tell: Both inputs are sorted already, so the next item can only be one of two.
transfer: false
related: [return-journey, wagon-turntable]
---
# Statement
Two lines of visitors wait in front of a museum. In each line, the visitors stand in the order of their ticket numbers, smallest first. Now one of the two gates closes.

Join the lines into a single one that is again ordered by ticket number. Both lines are linked lists of nodes with `val` and `next`. Return the first node of the combined line.

Reuse the existing nodes: change only the `next` references. A number may occur in both lines.

# Constraints
- 0 ≤ length of each line ≤ 50,000
- 0 ≤ val ≤ 1,000,000,000
- Both lines are sorted in rising order

# Hints
1. Who can be the first in the combined line? How many candidates are there?
2. After the first one has gone through, the same question comes up again. What has changed?
3. You attach nodes to the end of a new line all the time. Which reference saves you from walking to its end?
4. One line will be empty first. What do you know about the rest of the other one?

# Coach
## How many visitors do you have to compare to find the next one?
- ( ) All that are still waiting :: The lines are sorted, so everybody else has a number at least as large as someone in front.
- (x) The two at the front :: Each is the smallest of its line, so the smaller of the two is the smallest of all.
- ( ) The last two :: They have the largest numbers.

## One line is empty. What happens with the rest of the other?
- (x) Attach it as a whole with one assignment :: It is sorted, and all its numbers are at least as large as the last one attached. The links inside are right already.
- ( ) Attach the nodes one at a time :: Correct, but unnecessary work.
- ( ) Leave it out, everybody has been compared :: These visitors would be missing from the result.

## What does a dummy node save here?
- ( ) It makes the comparison faster :: It takes no part in any comparison.
- ( ) It marks the end of the line :: The end is marked by `next = None`.
- (x) The special case for the very first node :: With a dummy there is always a node to attach to. Without it, the first attachment needs its own `if`.

# Brute
time: O(n²)
space: O(1)
Take each visitor of the second line and walk through the first line from the start until the right place is found. The next visitor has a larger number, yet the walk begins at the front again.

```python
def two_lines_one_gate(a, b):
    dummy = ListNode(0, a)
    while b:
        rest = b.next
        node = dummy
        while node.next and node.next.val <= b.val:
            node = node.next
        b.next = node.next
        node.next = b
        b = rest
    return dummy.next
```

# Optimal
time: O(n + m)
space: O(1)
Compare the two at the front, attach the smaller one to the combined line, and move on in the line it came from. `tail` always refers to the last attached node. When one line runs out, attach the rest of the other in one step.

```python
def two_lines_one_gate(a, b):
    dummy = tail = ListNode()
    while a and b:
        if a.val <= b.val:
            tail.next, a = a, a.next
        else:
            tail.next, b = b, b.next
        tail = tail.next
    tail.next = a or b            # one of them is empty
    return dummy.next
```

# Idiomatic
time: O(n + m)
space: O(n + m)
If you may create new nodes, `heapq.merge` does the comparing. It takes any number of sorted sequences and reads them lazily, so a small generator that walks a line is enough.

```python
from heapq import merge

def two_lines_one_gate(a, b):
    def values(node):
        while node:
            yield node.val
            node = node.next

    dummy = tail = ListNode()
    for v in merge(values(a), values(b)):
        tail.next = ListNode(v)
        tail = tail.next
    return dummy.next
```

# Correctness
**Invariant.** The combined line is sorted, and none of its numbers is larger than any number still waiting.

It holds at the start, when the combined line is empty. In each round the smaller of the two front numbers is attached. It is not smaller than what has been attached, by the invariant, and not larger than anything still waiting, because both lines are sorted. So the invariant remains true. At the end the rest is sorted and not smaller than the combined line, so attaching it is right.

# Wrong turns
- Moving `tail` forward only in one of the two branches. The next node then overwrites the link, and nodes get lost.
- Forgetting the rest after the loop. For [1, 5, 6] and [2] the visitors 5 and 6 would be missing.
- Recursion: "smaller head, then merge the rest". It is elegant, but 100,000 nodes mean 100,000 nested calls.

# Interview
- What if there are k lines? => Keep the front of each line in a heap: O(N log k) for N visitors in total. Or merge in pairs, with the same bound.
- Is your merge stable? => Yes. With `<=`, equal numbers from the first line go first.
- Where does this step occur in a famous algorithm? => In merge sort. For linked lists it needs no extra memory for the merging, which makes merge sort a good choice there.

# Edge cases
- One line or both lines are empty
- All numbers of one line come before those of the other
- Equal numbers in both lines
- Lines of very different length

# Bug
tag: boundary
The loop ends as soon as one line is empty, and the rest of the other line is never attached. All its visitors disappear.

```python
def two_lines_one_gate(a, b):
    dummy = tail = ListNode()
    while a and b:
        if a.val <= b.val:
            tail.next, a = a, a.next
        else:
            tail.next, b = b, b.next
        tail = tail.next
        tail.next = None
    return dummy.next
```

# Tests
```tests
entry = "two_lines_one_gate"
takes = ["linked", "linked"]
returns = "linked"
examples = [
    (([1, 4, 9], [2, 3, 10]), [1, 2, 3, 4, 9, 10], "The smaller front goes first each time."),
    (([5, 5], [5]), [5, 5, 5], "Equal numbers all stay."),
]
edges = [(([], []), "empty"), (([], [3, 4]), "one empty"), (([1, 2], [8, 9]), "one after the other"), (([7], [1, 2, 3]), "different lengths"), (([1, 5, 6], [2]), "rest remains")]
def gen(rng):
    def line():
        return sorted(rng.randint(0, 9) for _ in range(rng.randint(0, 6)))
    return (line(), line())
def big(rng, n):
    def line():
        return sorted(rng.randint(0, 10**6) for _ in range(n))
    return (line(), line())
sizes = [1500, 6000, 18000]
```
