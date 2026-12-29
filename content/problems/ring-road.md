---
id: ring-road
title: Where the ring road starts
level: 3
concepts: [fast-slow, linked-lists]
lookalikes: [graph-basics, binary-search, monotonic-stack]
tier: interview
minutes: 25
signature: def ring_start(head: ListNode | None) -> ListNode | None:
tell: A chain that may lead back into itself, and only constant memory allowed.
transfer: false
related: [pulse-loop, mirrored-train, misprinted-locker]
---
# Statement
A bus route is stored as a linked list: each stop knows only the next stop. Most routes end somewhere. Some lead back to an earlier stop, and from there the bus drives round and round.

Given the first stop `head`, return the **node** of the first stop that belongs to the ring. If the route ends normally, return `None`.

Use O(1) extra memory and do not change the list. In the examples a list is written as `[values, position]`: the last stop leads back to the stop at `position`, or nowhere if it is −1.

# Constraints
- 0 ≤ number of stops ≤ 50,000
- Values are shown to you for reading the examples. Compare nodes, not values.

# Hints
1. How could you find out that a route contains a ring at all, without writing down the stops you have passed?
2. Two buses start together, one at double speed. If there is a ring, they will be at the same stop at some moment.
3. Call the way to the ring a, and the way from the ring's start to the meeting stop b. How far has each bus driven when they meet?
4. The slow bus drove a + b, the fast one twice that. So a + b is a whole number of laps. What happens if you drive a more stops from the meeting stop?
5. Start one bus at `head` again, keep the other at the meeting stop, and move both one stop at a time.

# Coach
## Why not walk until a stop value repeats?
- (x) Different stops may have the same value :: Two stops can both be called 7 without any ring. Identity decides, so use `is`.
- ( ) Comparing values is slower than comparing nodes :: Speed is not the issue. The result can be wrong.
- ( ) Values may be negative :: That makes no difference to a comparison.

## The buses meet. Is the meeting stop the start of the ring?
- ( ) Yes, that is always the case :: Only when a is a multiple of the ring's length, for example when the ring begins at the head.
- ( ) Never, it cannot happen :: It can happen. With a = 0 they meet exactly at the head.
- (x) Not in general :: The slow bus is b stops past the start. The second phase makes up for that.

## From the meeting stop you drive a more stops. Where are you?
- ( ) At the meeting stop again :: Only if a is a whole number of laps.
- (x) At the start of the ring :: You are a + b stops past the start in total, and a + b is a whole number of laps.
- ( ) At the head :: The head lies before the ring, unless a is 0. Once inside, you never leave.

# Brute
time: O(n²)
space: O(n)
Keep a list of stops passed. The first stop that is already on it is the start of the ring. Every check reads the whole list again.

```python
def ring_start(head):
    passed = []
    node = head
    while node:
        if any(node is p for p in passed):
            return node
        passed.append(node)
        node = node.next
    return None
```

# Optimal
time: O(n)
space: O(1)
Phase one: a slow and a fast pointer. If the fast one falls off the end, there is no ring. If they meet, phase two: one pointer goes back to the head, and both move one step at a time. The stop where they meet now is the start of the ring.

```python
def ring_start(head):
    slow = fast = head
    while fast and fast.next:
        slow = slow.next
        fast = fast.next.next
        if slow is fast:
            break
    else:
        return None              # fell off the end

    slow = head
    while slow is not fast:
        slow = slow.next
        fast = fast.next
    return slow
```

# Idiomatic
time: O(n)
space: O(n)
A set of nodes is shorter and easy to defend if memory allows. Nodes hash by identity, so equal values cause no trouble.

```python
def ring_start(head):
    seen = set()
    node = head
    while node:
        if node in seen:
            return node
        seen.add(node)
        node = node.next
    return None
```

# Correctness
**Phase one ends.** Without a ring, `fast` reaches the end. With a ring of length L, the gap from fast to slow shrinks by one per round once both are inside, so they meet within L rounds.

**Phase two finds the start.** Let a be the number of steps from the head to the ring, and b the steps from its start to the meeting stop. Slow made a + b steps and fast 2(a + b). Both ended on the same stop, so the difference a + b is a multiple of L.

A pointer from the meeting stop has, after a steps, made b + a steps beyond the start: whole laps, so it stands at the start. A pointer from the head also stands there after a steps. Before that, one pointer is still outside the ring, so they cannot meet earlier.

# Wrong turns
- Returning the meeting stop. For `[[1, 2, 3, 4], 1]` the pointers meet at 4, but the ring starts at 2.
- Checking `fast.next` without checking `fast`. On an even number of stops without a ring, `fast` becomes None and the check raises an error.
- Restarting the wrong way: after moving `slow` to the head, `fast` must continue at speed one, not two.

# Interview
- How long is the ring? => Let one pointer stand at the meeting stop and count the steps the other needs to return.
- Could you mark visited nodes instead? => Only if you may change the list, and nobody else reads it at the same time. The two-pointer way leaves it untouched.
- How would you repair the list so that it ends? => Find the start, walk round the ring to the node whose `next` is the start, and set that `next` to None.

# Edge cases
- No stops.
- One stop without a ring, and one stop that leads to itself.
- The ring includes the head.
- A long way in, followed by a very short ring.

# Bug
tag: wrong-return
The function returns the stop where the two pointers first meet. That stop lies on the ring, but it is the start only when the way in happens to be a multiple of the ring's length.

```python
def ring_start(head):
    slow = fast = head
    while fast and fast.next:
        slow = slow.next
        fast = fast.next.next
        if slow is fast:
            return slow
    return None
```

# Tests
```tests
entry = "ring_start"
takes = ["linked-cycle"]
returns = "node-value"
examples = [
    (([[10, 20, 30, 40], 1],), 20, "40 leads back to 20"),
    (([[10, 20], 0],), 10, "the whole route is the ring"),
    (([[10, 20, 30], -1],), None, "the route ends"),
]
edges = [(([[], -1],), "empty"), (([[5], -1],), "single"), (([[5], 0],), "self-loop"), (([[1, 2, 3, 4, 5, 6], 5],), "tiny-ring"), (([[1, 2, 3, 4, 5, 6], 3],), "long-tail")]
def gen(rng):
    n = rng.randint(0, 9)
    return ([rng.sample(range(100), n), rng.randint(-1, n - 1)],)
def big(rng, n):
    return ([list(range(n)), n // 2],)
sizes = [2000, 6000, 18000]
```
