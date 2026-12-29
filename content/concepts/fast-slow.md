---
id: fast-slow
claim: Two walkers at different speeds measure a path nobody told you the length of.
minutes: 24
---
## say: A list with no length
A linked list ([[linked-lists]]) gives you one node and a way to the next. There is no `len`, no index, no way back.

You want the middle node. The direct way walks to the end to count, then walks again to half of it. That reads the first half twice, and on a stream you may not get a second walk.

Here is a different question. If one person walks twice as fast as another on the same road, where is the slow one when the fast one reaches the end?

## watch: Half the speed, half the way
`fast` takes two steps for each step of `slow`. Step through a list of five nodes.

```python
head = None
for v in [5, 4, 3, 2, 1]:
    head = ListNode(v, head)

slow = fast = head
while fast and fast.next:
    slow = slow.next
    fast = fast.next.next
print(slow.val)
```

`ListNode(val, next)` is already defined in this app.

## predict: An even number of nodes
Now there are six nodes: 1, 2, 3, 4, 5, 6. Two nodes could claim to be the middle. Which one does this loop pick?

```python
head = None
for v in [6, 5, 4, 3, 2, 1]:
    head = ListNode(v, head)

slow = fast = head
while fast and fast.next:
    slow = slow.next
    fast = fast.next.next
print(slow.val)
```

- ( ) 3 :: That is the first middle. You get it with `while fast.next and fast.next.next`, which stops one round earlier.
- (x) 4 :: After three rounds `fast` has fallen off the end and `slow` has made three steps: the second middle.
- ( ) AttributeError :: The condition checks both `fast` and `fast.next` before the double step, so nothing is read from None.

## say: A road that never ends
Now suppose the last node points back into the list. A plain walk never stops. How would you notice?

You could store every visited node in a set. That is O(n) time and O(n) memory, and it is a good answer.

With two walkers you need no memory. Once both are inside the loop, `fast` is some number of steps behind `slow`, going round. Each round, `slow` moves 1 and `fast` moves 2. So the gap shrinks by exactly 1.

A gap that shrinks by 1 cannot skip over 0.

## key: Why they must meet
Inside a loop, the distance from `fast` forward to `slow` drops by exactly one per round. It reaches 0 in fewer rounds than the loop has nodes.

If there is no loop, `fast` runs off the end first. Either way the walk stops.

## quiz: What if fast took three steps?
Let `fast` move 3 steps for each step of `slow`. Is meeting still guaranteed by the same argument?

- (x) No, the gap shrinks by 2 and may jump over 0 :: In a loop of even length an odd gap stays odd. Whether they meet then depends on where they start, and you need a second argument. Speed 2 needs none.
- ( ) Yes, faster always catches up sooner :: Catching up means landing on the same node. A walker can pass the other without ever standing where it stands.
- ( ) No, because the pointers leave the list :: There is no end inside a loop, so nothing leaves.

## order: Is there a loop?
Build the test. One line matters most: compare **after** moving, because both start on the same node.

```python
def has_loop(head):
    slow = fast = head
    while fast and fast.next:
        slow = slow.next
        fast = fast.next.next
        if slow is fast:
            return True
    return False
a = ListNode(1, ListNode(2, ListNode(3)))
print(has_loop(a))
a.next.next.next = a.next
print(has_loop(a))
```

```distract
        if slow.val == fast.val:
    while slow and slow.next:
```

## say: Where does the loop begin?
Call the straight part a steps long. The walkers meet b steps after the loop's entry, and the loop has length L.

`slow` has walked a + b steps. `fast` has walked twice that. The extra a + b steps were spent going round in full laps, so **a + b is a multiple of L**.

Now stand at the meeting point, b steps past the entry. Walk a more steps. In total that is a + b past the entry: a whole number of laps. You are at the entry.

And someone starting at the head reaches the entry after a steps as well. So put one walker at the head, one at the meeting point, move both one step at a time. They meet at the entry.

## fill: Find the entry
Return the node where the loop begins, or None. The first phase is done. Fill in the second.

- hint: After the meeting, one walker restarts from the head.
- hint: From now on both move at the same speed, one step.

```python
def loop_entry(head):
    slow = fast = head
    while fast and fast.next:
        slow = slow.next
        fast = fast.next.next
        if slow is fast:
            slow = ___
            while slow is not fast:
                slow = slow.next
                fast = ___
            return slow
    return None
```

```tests
entry = "loop_entry"
takes = ["linked-cycle"]
returns = "node-value"
cases = [(([[3, 8, 5, 9], 1],), 8), (([[1, 2, 3], -1],), None, "no loop"), (([[7], 0],), 7, "points to itself"), (([[1, 2], 0],), 1, "whole list is the loop"), (([[], -1],), None, "empty")]
```

```solution
def loop_entry(head):
    slow = fast = head
    while fast and fast.next:
        slow = slow.next
        fast = fast.next.next
        if slow is fast:
            slow = head
            while slow is not fast:
                slow = slow.next
                fast = fast.next
            return slow
    return None
```

## run: No list in sight
Any rule that turns one state into exactly one next state is a linked list in disguise. If there are finitely many states, repeating the rule must end in a loop.

Here the state is a number and the rule is "square it, add 1, keep the remainder by 37".

```python
def step(x):
    return (x * x + 1) % 37

x, path = 5, []
while x not in path:
    path.append(x)
    x = step(x)
print(path, "then back to", x)
```

## quiz: Set or two walkers?
You must detect a loop in such a rule. States are huge tuples, and the path before repeating may have millions of steps. Why prefer two walkers here?

- ( ) They call the rule fewer times in total :: They call the rule more often: about three calls per round. A set needs one call per state.
- ( ) A set cannot hold tuples :: Tuples of hashable items are fine in a set.
- (x) They keep two states, not millions :: O(1) memory is the gain, paid for with some extra calls. If memory is no issue, the set is easier to get right.

## write: The k-th node from the end
Return the **value** of the k-th node from the end (k = 1 is the last node), in one walk. If the list is shorter than k, return None.

This time the walkers have the same speed. What should differ between them?

- hint: Two walkers that keep a fixed distance. When the front one falls off the end, where should the back one be?
- hint: Send the front walker k steps ahead first. If it runs out early, the list is too short.

```python
def from_end(head, k):
    pass
```

```tests
entry = "from_end"
takes = ["linked", None]
cases = [(([1, 2, 3, 4, 5], 2), 4), (([1, 2, 3], 3), 1, "the head itself"), (([1, 2], 3), None, "too short"), (([9], 1), 9, "single"), (([], 1), None, "empty")]
```

```solution
def from_end(head, k):
    front = back = head
    for _ in range(k):
        if front is None:
            return None
        front = front.next
    while front:
        front = front.next
        back = back.next
    return back.val
```

## say: The edge of validity
Meeting needs a rule with **one** next state for each state, the same every time. If a node has several outgoing links, that is a graph, and it needs the cycle search from [[cycles]].

Compare nodes with `is`, not by value. Two different nodes may both hold 7.

And on an ordinary Python list you have `len` and indexes, so `nums[len(nums) // 2]` is the middle. The trick is for when length is unknown.

## recall: Why are a slow and a fast walker guaranteed to meet inside a loop?
With speeds 1 and 2, the gap from fast to slow shrinks by exactly 1 each round, so it cannot skip 0. It reaches 0 within one loop length.

## recall: After the walkers meet, why does restarting one from the head find the loop's entry?
The slow walker's a + b steps are a multiple of the loop length. So walking a steps from the meeting point ends at the entry, and so does walking a steps from the head.

## recall: Why must the loop condition check both `fast` and `fast.next`?
`fast` jumps two nodes. With an even length `fast` becomes None, with an odd length `fast.next` is None. Missing either check raises AttributeError.

## recall: When is a visited set better than two walkers?
When memory is not a problem. It calls the rule fewer times, finds the entry directly, and also works when states are produced by several branches.

## recall: How can loop detection apply to a problem with no linked list?
Any deterministic rule next = f(state) over finitely many states forms a path that ends in a loop, so states are nodes and f is the next pointer.
