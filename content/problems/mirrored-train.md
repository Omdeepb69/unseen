---
id: mirrored-train
title: The mirrored train
level: 3
concepts: [fast-slow, linked-lists]
lookalikes: [dp-strings, sliding-window, queues]
tier: interview
minutes: 30
signature: def is_mirrored(head: ListNode | None) -> bool:
tell: You need the middle and the back half of a list that only goes forward.
transfer: false
related: [ring-road]
---
# Statement
Each wagon of a train knows only the wagon behind it, so the train is a linked list. `val` is the colour code of a wagon.

A train is **mirrored** if its colours read the same from the front and from the back. Return whether the train starting at `head` is mirrored. An empty train is mirrored.

Aim for one or two walks along the train and O(1) extra memory. You may reconnect wagons while you work.

# Constraints
- 0 ≤ number of wagons ≤ 100,000
- 0 ≤ val ≤ 1,000,000,000

# Hints
1. Which wagon must be compared with the first one? How far is it to get there each time?
2. You can only walk forward. If the second half were turned around, how would you compare the halves?
3. How do you find the middle if you do not know the length? Think of two walkers.
4. Find the middle with a slow and a fast pointer, reverse the list from there on, then walk from both ends at once until the back half runs out.

# Coach
## Why is comparing from both ends easy in a Python list and hard here?
- ( ) A linked list cannot store duplicates :: It can store anything.
- (x) A wagon has no link to the one before it :: In a Python list, `a[-1]` is one step. Here every wagon near the end costs a walk from the front.
- ( ) Comparing two values in a linked list is slower :: Comparing two values costs the same in both cases.

## Copying the values into a Python list solves it in O(n). What does it cost?
- (x) O(n) extra memory :: It is a good first answer. The follow-up is always whether you can do without the copy.
- ( ) O(n²) time :: One walk to copy, one pass to compare. That is O(n).
- ( ) Nothing worth mentioning :: 100,000 extra references are not free. If the memory limit matters, the copy is the first thing to go.

## The train has 5 wagons. After the slow and fast walk, `slow` stands on wagon 3. Is it a problem that the middle wagon ends up in the reversed half?
- ( ) Yes, it must be cut out first :: Extra code for nothing. Trace 1 2 3 2 1 and see what 3 is compared with.
- ( ) Yes, the halves then have different lengths :: They do, but the comparison only runs until the reversed half ends.
- (x) No, it is compared with itself :: The wagon before it still points to it, so both pointers reach it in the last round.

# Brute
time: O(n²)
space: O(1)
For each wagon i in the front half, walk from the start to wagon n − 1 − i and compare. The walks to the back cover the same wagons again and again.

```python
def is_mirrored(head):
    n, node = 0, head
    while node:
        n += 1
        node = node.next
    front = head
    for i in range(n // 2):
        back = head
        for _ in range(n - 1 - i):
            back = back.next
        if front.val != back.val:
            return False
        front = front.next
    return True
```

# Optimal
time: O(n)
space: O(1)
Three phases. A fast pointer finds the middle for a slow one. The second half is reversed, node by node. Then two pointers walk towards each other's end and compare. The reversed half is never longer than the front part, plus the shared middle wagon.

```python
def is_mirrored(head):
    slow = fast = head
    while fast and fast.next:        # slow -> middle
        slow = slow.next
        fast = fast.next.next

    back = None
    while slow:                      # reverse the rest
        slow.next, back, slow = back, slow, slow.next

    while back:                      # compare
        if head.val != back.val:
            return False
        head, back = head.next, back.next
    return True
```

# Idiomatic
time: O(n)
space: O(n)
Copy the values and let Python compare. In an interview, offer this first, state its memory cost, then improve it.

```python
def is_mirrored(head):
    values = []
    while head:
        values.append(head.val)
        head = head.next
    return values == values[::-1]
```

# Correctness
Let the train have n wagons, numbered from 0. When `fast` can go no further, `slow` stands on wagon ⌊n/2⌋.

Reversing from there on gives a list that visits wagons n − 1, n − 2, ..., ⌊n/2⌋. The third loop compares wagon i from the front with wagon n − 1 − i, for i = 0 up to n − 1 − ⌊n/2⌋. These are all the pairs that a mirrored train requires, plus the middle wagon compared with itself when n is odd.

The front pointer is still valid throughout: links before the middle were not changed, and wagon ⌊n/2⌋ − 1 still points to the middle.

# Wrong turns
- Joining the values into one text and comparing it with its reverse. The train 1, 21 gives "121", which looks mirrored, but the train is not.
- Reversing the whole list and comparing it with the original. After the reversal the original no longer exists.
- Writing the reversal as `slow, slow.next, back = slow.next, back, slow`. Targets are assigned from left to right, so `slow` has already moved when `slow.next` is written, and the wrong wagon is reconnected.

# Interview
- The caller still needs the train. What do you do? => Reverse the back half again after comparing, and return the result at the end instead of leaving early.
- Can recursion do it? => Yes, comparing on the way back, but it uses O(n) stack and Python stops at about 1,000 levels by default.
- What if the wagons were linked in both directions? => Then two pointers from the ends are enough, with O(1) memory and no reversal.

# Edge cases
- Empty train and a single wagon: mirrored.
- Two wagons, equal and different.
- An odd length, where the middle has no partner.
- The only difference is in the middle pair.

# Bug
tag: aliasing
The code reverses the whole list, then compares it with `head`. But the reversal changed the nodes themselves: `head` is now the last node, with nothing behind it. Only one pair is ever compared.

```python
def is_mirrored(head):
    back, node = None, head
    while node:
        node.next, back, node = back, node, node.next
    while head and back:
        if head.val != back.val:
            return False
        head, back = head.next, back.next
    return True
```

# Tests
```tests
entry = "is_mirrored"
takes = ["linked"]
examples = [
    (([3, 8, 8, 3],), True, "3 8 8 3 in both directions"),
    (([3, 8, 5],), False, "from the back it reads 5 8 3"),
    (([4, 7, 4],), True, "the middle wagon has no partner"),
]
edges = [(([],), "empty"), (([6],), "single"), (([1, 2],), "two-different"), (([1, 2, 3, 1],), "middle-differs"), (([9, 9, 9, 9, 9],), "all-equal")]
def gen(rng):
    half = [rng.randint(1, 3) for _ in range(rng.randint(0, 4))]
    row = half + [rng.randint(1, 3)] * rng.randint(0, 1) + half[::-1]
    if row and rng.random() < 0.5:
        row[rng.randrange(len(row))] = rng.randint(1, 3)
    return (row,)
def big(rng, n):
    half = [rng.randint(1, 10**9) for _ in range(n // 2)]
    return (half + half[::-1],)
sizes = [2000, 6000, 18000]
```
