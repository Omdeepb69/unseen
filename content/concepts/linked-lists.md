---
id: linked-lists
claim: If every item knows where the next one is, inserting moves nothing. The price is that you can no longer jump.
minutes: 26
---
## say: Making room without moving
Inserting at the front of a list with a million items moves a million references. The reason was the rule "no gaps": neighbours in order must be neighbours in memory.

Drop that rule. Let each item live anywhere, and give it a note that says **where the next one is**.

It works like a treasure hunt. Every clue leads to the next place. To add a clue in the middle, you rewrite one note and write one new one. Nobody has to move.

## say: The node
An item together with its note is a **node**. A chain of them is a **linked list**.

```python
class ListNode:
    def __init__(self, val=0, next=None):
        self.val = val
        self.next = next
```

This class is already available in every editor of this app. The last node has `next = None`.

You hold the whole list by holding its first node, the **head**. An empty list is `None`. If you lose the head, you lose the chain.

## watch: Walk the chain
`node` moves along the notes until there is none left. This loop is the base of nearly everything you do with linked lists.

```python
head = ListNode(3, ListNode(8, ListNode(5)))

total = 0
node = head
while node is not None:
    total += node.val
    node = node.next
print(total)
```

## quiz: What did we give up?
How do you get the 500th item of a linked list?

- ( ) `head[500]`, in one step :: Nodes are scattered in memory. There is no formula for the address of node 500.
- (x) Follow `next` 499 times from the head :: The only way to a node leads through all nodes before it. Access by position is O(n).
- ( ) Halve the distance until you reach it :: Halving needs a jump to the middle, and jumping is what you gave up.

## say: Two notes, in the right order
Insert a new node after `spot`. Two notes change:

```python
new.next = spot.next     # 1. new points to the rest
spot.next = new          # 2. spot points to new
```

Try it the other way round. After `spot.next = new`, the only reference to the rest of the chain is gone. Then `new.next = spot.next` makes `new` point to itself: an endless circle.

The rule for all rewiring: **save or use a note before you overwrite it.**

Both steps are O(1), however long the list is.

## predict: Remove a neighbour
What does this print?

```python
head = ListNode(1, ListNode(2, ListNode(3, ListNode(4))))
head.next = head.next.next

values = []
node = head
while node:
    values.append(node.val)
    node = node.next
print(values)
```

- ( ) [2, 3, 4] :: `head` itself was not changed. It still refers to the node with 1.
- (x) [1, 3, 4] :: The note of node 1 now leads to node 3. Nobody refers to node 2 any more, so it is out of the chain, and Python frees it.
- ( ) [1, 2, 4] :: The skipped node is the one directly behind the head, not the one after it.

## key: Before you cut, hold the rest
A linked list is only references. To **remove** a node you need the node **before** it.

Never overwrite a `next` that is your only way to the remaining nodes.

## fix: The first one stays
Remove every node with the value `target` and return the head. The code handles matches in the middle, but not all of them.

- hint: Try [7, 7, 1] with target 7. Which node does the loop never examine?
- hint: The head has no node before it. Give it one: a helper node in front, whose `next` is the head.
- hint: Return `helper.next`, because the old head may be gone.

```python
def remove_all(head, target):
    node = head
    while node and node.next:
        if node.next.val == target:
            node.next = node.next.next
        else:
            node = node.next
    return head
```

```tests
entry = "remove_all"
takes = ["linked", None]
returns = "linked"
cases = [(([1, 7, 2, 7], 7), [1, 2]), (([7, 7, 1], 7), [1], "at the front"), (([7, 7], 7), [], "all of them"), (([], 7), [], "empty"), (([1, 2], 7), [1, 2], "none")]
```

```solution
def remove_all(head, target):
    helper = ListNode(0, head)
    node = helper
    while node.next:
        if node.next.val == target:
            node.next = node.next.next
        else:
            node = node.next
    return helper.next
```

## say: The dummy node
That helper is called a **dummy** or sentinel. It carries no data. It exists so that every real node has one before it, and the special case "it is the head" disappears.

Use a dummy whenever the head may change: removing, merging, splitting, building a new list. Return `dummy.next`.

You also need it when you build a list from left to right. Keep a `tail` that starts at the dummy, attach with `tail.next = node`, then move `tail`.

## watch: Turn the arrows around
Reversing a list means that each note has to lead backwards. Three names are enough: `prev`, `node` and `rest`. Watch the order of the four lines in the loop.

```python
def reverse(head):
    prev, node = None, head
    while node:
        rest = node.next     # hold the rest
        node.next = prev     # turn the arrow
        prev = node          # both move on
        node = rest
    return prev

result = reverse(ListNode(1, ListNode(2, ListNode(3))))
print(result.val, result.next.val, result.next.next.val)
```

## quiz: Why return prev?
At the end of the reversal, why is the answer `prev` and not `node`?

- (x) `node` is None by then, and `prev` is the last node that was turned :: The loop ends when `node` has run off the end. The new head is the one directly before that.
- ( ) Because the head never changes :: The old head is now the last node.
- ( ) Both would work, they refer to the same node :: They are always neighbours, never equal.

## fill: Insert in order
The list is sorted in rising order. Insert `value` so that it stays sorted, and return the head.

- hint: Stop at the last node whose successor is still smaller. That is the node *before* the gap.
- hint: `ListNode(value, X)` creates the node and connects it to the rest in one go.

```python
def insert_sorted(head, value):
    dummy = ListNode(0, head)
    node = dummy
    while node.next and node.next.val < ___:
        node = ___
    node.next = ListNode(value, ___)
    return dummy.next
```

```tests
entry = "insert_sorted"
takes = ["linked", None]
returns = "linked"
cases = [(([1, 4, 9], 5), [1, 4, 5, 9]), (([1, 4], 0), [0, 1, 4], "new head"), (([1, 4], 8), [1, 4, 8], "at the end"), (([], 3), [3], "empty"), (([2, 2], 2), [2, 2, 2], "equal")]
```

```solution
def insert_sorted(head, value):
    dummy = ListNode(0, head)
    node = dummy
    while node.next and node.next.val < value:
        node = node.next
    node.next = ListNode(value, node.next)
    return dummy.next
```

## lab: memory
Choose “Linked nodes” and step through it. One assignment removes a node from the chain. Which line is it, and what still points at the removed node? Then edit the code to insert a new node at the front, and count the names and fields that change.

## order: From list to chain
Build a function that turns a Python list into a linked list, using a dummy and a tail. The program prints 5 7 9.

```python
def build(values):
    dummy = tail = ListNode()
    for v in values:
        tail.next = ListNode(v)
        tail = tail.next
    return dummy.next
node = build([5, 7, 9])
while node:
    print(node.val, end=" ")
    node = node.next
```

```distract
    return dummy
        tail = dummy.next
```

## write: Every second one
Keep the 1st, 3rd, 5th, ... node and drop the others. Return the head. Change only `next` references, create no new nodes.

- hint: Stand on a node you keep. Which node should its `next` lead to?
- hint: Before you use `node.next.next`, make sure that `node.next` exists.

```python
def every_second(head):
    pass
```

```tests
entry = "every_second"
takes = ["linked"]
returns = "linked"
cases = [(([1, 2, 3, 4, 5],), [1, 3, 5]), (([1, 2, 3, 4],), [1, 3], "even length"), (([1],), [1], "single"), (([],), [], "empty"), (([1, 2],), [1], "two")]
```

```solution
def every_second(head):
    node = head
    while node and node.next:
        node.next = node.next.next
        node = node.next
    return head
```

## say: When is it worth it?
On paper a linked list inserts in O(1). In practice you first have to **find** the place, and that is O(n).

It also pays for its freedom: every node is an object of its own, several times the size of a list place, and its neighbours are scattered. Walking 1,000,000 nodes is slower than walking a list.

So use it when you **already hold the node**: queues, or a cache that moves an entry to the front on every access. For that you also want a `prev` reference, a **doubly linked list**, so that a node can remove itself without a search.

If you only need order and random access, take a normal list.

## say: Typical ways to fail
- `node.next.val` where `node.next` is None: AttributeError. Test `node.next` first.
- Changing `head` while walking, and then returning the wrong end. Walk with a second name.
- Forgetting to cut the last node loose. After rearranging, an old `next` can lead back and create a circle, and the next loop never ends.
- Recursion over a long list. Each node costs a frame, so 1,000 nodes reach Python's limit.

Draw three nodes on paper and move the arrows before you type.

## recall: Why is access by position O(n) in a linked list?
Nodes are scattered in memory, so no address can be calculated. The only way is to follow `next` from the head.

## recall: In which order do you set the two references when inserting after `spot`, and why?
First new.next = spot.next, then spot.next = new. The other way round loses the rest of the list and makes the new node point to itself.

## recall: What problem does a dummy node solve?
The head has no predecessor, so changes at the front would need special handling. A dummy gives every node one. Return dummy.next.

## recall: Which three references does an in-place reversal keep, and what is each for?
prev, the part already turned. node, the one being turned. rest, the part not yet reached, saved before node.next is overwritten.

## recall: Inserting in a linked list is O(1). Why is it often O(n) in practice?
You have to find the position first, by walking. It is only O(1) if you already hold the neighbouring node.
