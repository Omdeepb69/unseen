---
id: wagon-turntable
title: Turning wagons in groups
level: 4
concepts: [linked-lists]
lookalikes: [sliding-window, stacks, two-pointers]
tier: interview
minutes: 35
signature: def wagon_turntable(head: ListNode | None, k: int) -> ListNode | None:
tell: The chain is changed piece by piece, and each piece has to be connected to its neighbours again.
transfer: false
related: [return-journey, two-lines-one-gate]
---
# Statement
A train is a linked list of wagons, each with a number `val` and a reference `next` to the wagon behind it. A turntable has room for exactly `k` wagons.

Starting at the front, uncouple `k` wagons at a time, turn that group around, and couple it in again at the same place. If fewer than `k` wagons remain at the end, they stay as they are.

Return the new first wagon. Rearrange the wagons themselves by changing `next`, and use constant extra memory.

# Constraints
- 0 ≤ number of wagons ≤ 100,000
- 1 ≤ k ≤ 100,000
- 0 ≤ val ≤ 1,000,000,000

# Hints
1. Turning one group is an ordinary reversal. Which two connections to the rest of the train have to be repaired afterwards?
2. Before you turn a group, how can you be sure that it has k wagons? Finding out halfway through is too late.
3. Keep a reference to the last wagon *before* the group. After the turn, it must lead to the group's old last wagon.
4. The wagon that was first in the group is last after the turn. It is also the "wagon before" for the next group.
5. If you start the reversal with `prev` set to the wagon after the group, the connection at the back is right without further work.

# Coach
## What do you need to know before turning a group?
- ( ) The total length of the train divided by k :: Helpful, but not necessary. It is enough to look k wagons ahead.
- (x) Whether k wagons are left, and which one follows the group :: An incomplete group must stay unchanged, and the turned group has to be coupled to its successor.
- ( ) The numbers of all wagons in the group :: The values play no role. Only the connections change.

## After turning, which wagon is the last of its group?
- (x) The one that was first :: You held it before the turn. The next group is coupled behind it.
- ( ) The one that was last :: That one leads the group now.
- ( ) You have to walk through the group to find out :: No search is needed if you remember the old first wagon.

## Looking ahead costs k steps per group. What is the total?
- ( ) O(n · k) :: That would need a look-ahead of k for every wagon. There is one per group.
- ( ) O(n²) :: Each wagon is passed once while looking ahead and once while turning.
- (x) O(n) :: n/k groups with about 2k steps each, so about 2n steps whatever k is.

# Brute
time: O(n² / k)
space: O(1)
For each group, walk from the front of the train to its beginning. Check that it is complete, turn it, and start from the front again for the next one. With small groups, the walking dominates everything else.

```python
def wagon_turntable(head, k):
    dummy = ListNode(0, head)
    done = 0
    while True:
        before = dummy
        for _ in range(done):          # from the front again
            before = before.next
        end = before
        for _ in range(k):
            end = end.next
            if end is None:
                return dummy.next
        prev, node = end.next, before.next
        for _ in range(k):
            rest = node.next
            node.next = prev
            prev, node = node, rest
        before.next = prev
        done += k
```

# Optimal
time: O(n)
space: O(1)
`before` is the last wagon that is finished. Look k wagons ahead to find `end`. If the train ends first, everything left stays as it is. Otherwise turn the group. The reversal starts with `prev` at the wagon after the group, so the old first wagon is coupled to the rest by its very first step. Then `before` leads to the new front of the group and moves on to its new end.

```python
def wagon_turntable(head, k):
    dummy = before = ListNode(0, head)
    while True:
        end = before
        for _ in range(k):             # is the group complete?
            end = end.next
            if end is None:
                return dummy.next
        first = before.next
        prev, node = end.next, first
        for _ in range(k):             # turn k arrows
            rest = node.next
            node.next = prev
            prev, node = node, rest
        before.next = prev             # front of the turned group
        before = first                 # now its last wagon
```

# Idiomatic
time: O(n)
space: O(n)
If extra memory is allowed, collect the wagons in a list. There, turning a group is a slice assignment, and coupling is one loop over neighbours. It is far easier to get right, and a good first version to mention.

```python
def wagon_turntable(head, k):
    wagons = []
    while head:
        wagons.append(head)
        head = head.next
    for i in range(0, len(wagons) - k + 1, k):
        wagons[i:i + k] = wagons[i:i + k][::-1]
    for a, b in zip(wagons, wagons[1:]):
        a.next = b
    if not wagons:
        return None
    wagons[-1].next = None
    return wagons[0]
```

# Correctness
**Invariant.** At the start of each outer round, the part from `dummy.next` to `before` is finished and correctly ordered, and `before.next` is the first wagon of the untouched rest.

The look-ahead changes nothing, so returning in the middle of it leaves an incomplete group intact. If the group is complete, the inner loop has this invariant: `prev` leads through the wagons already turned and then on to `end.next`. After k rounds it leads through the whole group in reverse order and on to the rest. Setting `before.next = prev` connects it at the front. The old first wagon is now last in the group, so it is the new `before`. Every round finishes k ≥ 1 wagons, so the loop ends.

# Wrong turns
- Turning while counting, and noticing too late that the group is incomplete. For [1, 2, 3] with k = 2 the 3 must stay, and for [1, 2, 3, 4, 5] with k = 3 both 4 and 5 keep their order.
- Losing the wagon before the group. The turned group then hangs in the air, and only the first group appears in the result.
- Recursion per group. With k = 1 and 100,000 wagons it passes Python's depth limit.

# Interview
- What if the incomplete group should be turned as well? => Drop the look-ahead check: turn up to k wagons and stop when the train ends.
- What if the groups are counted from the back of the train? => Find the length n first. The first n mod k wagons stay as they are, then the same loop starts after them.
- How would you test this? => With short trains of all lengths from 0 to 7 and all k from 1 to 8, compared to the version with a list.

# Edge cases
- k = 1: nothing changes
- k is larger than the train: nothing changes
- The length is an exact multiple of k
- Empty train

# Bug
tag: stale-state
After turning, `before` moves to the front of the turned group instead of its end. The next round begins inside a group that is finished already and turns it apart.

```python
def wagon_turntable(head, k):
    dummy = before = ListNode(0, head)
    while True:
        end = before
        for _ in range(k):
            end = end.next
            if end is None:
                return dummy.next
        prev, node = end.next, before.next
        for _ in range(k):
            rest = node.next
            node.next = prev
            prev, node = node, rest
        before.next = prev
        before = prev
```

# Tests
```tests
entry = "wagon_turntable"
takes = ["linked", None]
returns = "linked"
examples = [
    (([1, 2, 3, 4, 5], 2), [2, 1, 4, 3, 5], "The 5 is alone and stays."),
    (([1, 2, 3, 4, 5, 6, 7], 3), [3, 2, 1, 6, 5, 4, 7], "Two full groups of three."),
]
edges = [(([], 3), "empty"), (([1, 2, 3], 1), "groups of one"), (([1, 2, 3], 3), "whole train"), (([1, 2], 5), "k too large"), (([9], 1), "single"), (([1, 2, 3, 4], 2), "exact multiple")]
def gen(rng):
    n = rng.randint(0, 10)
    return ([rng.randint(0, 9) for _ in range(n)], rng.randint(1, 5))
def big(rng, n):
    return (list(range(n)), 2)
sizes = [3000, 12000, 36000]
```
