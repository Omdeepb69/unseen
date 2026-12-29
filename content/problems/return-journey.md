---
id: return-journey
title: The return journey
level: 2
concepts: [linked-lists]
lookalikes: [two-pointers, sort-patterns, queues]
tier: core
minutes: 18
signature: def return_journey(head: ListNode | None) -> ListNode | None:
tell: Every stop knows only the next one, and you need all of these links to point the other way.
transfer: false
related: [wagon-turntable, two-lines-one-gate]
---
# Statement
A bus route is stored as a linked list. Each stop is a node with a number `val` and a reference `next` to the following stop. The last stop has `next = None`.

For the way back, the same stops are needed in the opposite order. Turn the route around by changing the `next` references, and return the new first stop.

Create no new nodes, and use only a constant amount of extra memory.

# Constraints
- 0 ≤ number of stops ≤ 100,000
- 0 ≤ val ≤ 1,000,000,000

# Hints
1. Draw three stops with arrows. How should the arrows look afterwards, and where does the arrow of the old first stop lead?
2. Turning one arrow around means overwriting `node.next`. What do you lose at that moment?
3. Save the rest of the route first. Then you need two more references: the current stop and the part that is already turned.
4. In each round: save the rest, let the current stop point to the turned part, move both references one step on.

# Coach
## You set `node.next = prev` right away. What is lost?
- ( ) The stop `prev` :: You still hold it in a variable, and now `node.next` leads there as well.
- (x) The way to all stops after `node` :: `node.next` was the only reference to them. Save it before you overwrite it.
- ( ) Nothing, Python remembers the old value :: An assignment replaces the reference. The rest becomes unreachable and is freed.

## What is true in the middle of the loop?
- ( ) All arrows have been turned :: Only those of the stops before `node`.
- ( ) The route is still connected from front to back :: It consists of two separate parts at this moment.
- (x) `prev` leads through the finished stops backwards, `node` starts the untouched rest :: This is the invariant. When the rest is empty, `prev` is the whole answer.

## Why not reverse it with recursion?
- (x) 100,000 stops would need 100,000 waiting calls :: That is O(n) memory, and Python stops at about 1,000 nested calls by default.
- ( ) Recursion cannot change references :: It can. A recursive version is short and correct for small lists.
- ( ) Recursion would be O(n²) :: It visits each stop once, so the time is O(n).

# Brute
time: O(n²)
space: O(1)
Walk to the last stop, detach it, and attach it to the end of the new route. Repeat until nothing is left. Every round walks through all the remaining stops again.

```python
def return_journey(head):
    dummy = tail = ListNode()
    while head:
        before, last = None, head
        while last.next:
            before, last = last, last.next
        tail.next = last
        tail = last
        if before is None:
            head = None
        else:
            before.next = None
    return dummy.next
```

# Optimal
time: O(n)
space: O(1)
Go through the route once and turn each arrow as you pass. `prev` is the part that points backwards already. `rest` keeps hold of the stops not reached yet while the arrow between them and `node` is overwritten.

```python
def return_journey(head):
    prev, node = None, head
    while node:
        rest = node.next      # hold the rest
        node.next = prev      # turn the arrow
        prev = node
        node = rest
    return prev
```

# Idiomatic
time: O(n)
space: O(1)
With a multiple assignment the helper variable disappears. Python first evaluates everything on the right, then assigns from left to right. So `node.next` must be assigned before `node` gets its new value.

```python
def return_journey(head):
    prev, node = None, head
    while node:
        node.next, prev, node = prev, node, node.next
    return prev
```

# Correctness
**Invariant.** Before each round, `prev` is the beginning of a list with all stops visited so far, in reverse order. `node` is the beginning of the original rest.

At the start nothing has been visited, and `prev` is None, the empty list. A round takes the first stop of the rest and puts it in front of the reversed part, which keeps the statement true. The rest gets one stop shorter each time. When it is empty, `prev` begins a list with all stops in reverse order.

# Wrong turns
- Returning `head`. The old first stop is now the last one, so only one stop would be visible.
- Starting with `prev = head`. Then the first two stops point to each other, and any walk runs in a circle.
- Swapping the values from both ends. A single chain cannot walk backwards, so each step to the left costs O(n).

# Interview
- Reverse only the stops from position a to position b. => Walk to the stop before a, reverse b − a + 1 stops in the same way, and connect the two ends. A dummy helps when a is the first stop.
- How do you test whether a linked list is a palindrome with O(1) memory? => Find the middle, reverse the second half, and compare the halves. Then turn it back.
- What does it need if the list is doubly linked? => Swap `prev` and `next` in every node, and return the old last node.

# Edge cases
- Empty route: return None
- One stop: nothing changes
- Two stops: the old first one must end with `next = None`

# Bug
tag: wrong-init
The loop stops while one stop is left, and nobody turns its arrow. The last stop becomes the head of nothing: it is missing from the result.

```python
def return_journey(head):
    prev, node = None, head
    while node and node.next:
        rest = node.next
        node.next = prev
        prev = node
        node = rest
    return prev
```

# Tests
```tests
entry = "return_journey"
takes = ["linked"]
returns = "linked"
examples = [
    (([4, 8, 15],), [15, 8, 4], "All arrows turned around."),
    (([7, 7, 2],), [2, 7, 7], "Equal numbers are different stops."),
]
edges = [(([],), "empty"), (([1],), "single"), (([1, 2],), "two stops")]
def gen(rng):
    return ([rng.randint(0, 9) for _ in range(rng.randint(0, 9))],)
def big(rng, n):
    return ([rng.randint(0, 10**6) for _ in range(n)],)
sizes = [2000, 8000, 24000]
```
