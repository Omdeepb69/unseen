---
id: queues
claim: Serving the oldest first needs two ends: join at one, leave at the other, and let nobody else move.
minutes: 22
---
## say: First come, first served
Print jobs arrive from many people. Which one goes next? The one that has waited longest.

New jobs join at the **back**, the next job leaves from the **front**. A container used like this is a **queue**. It is the opposite of a stack, which would print the newest job first and let the first person wait for ever.

A list can add at its end cheaply. Taking from the front is the hard part.

## run: The queue that slows down
Both programs put n jobs in and take them out in order. Watch the growth from line to line.

```python
import time
from collections import deque

def with_list(n):
    jobs = list(range(n))
    while jobs:
        jobs.pop(0)

def with_deque(n):
    jobs = deque(range(n))
    while jobs:
        jobs.popleft()

for n in [10_000, 20_000, 40_000, 80_000]:
    row = [n]
    for job in (with_list, with_deque):
        start = time.perf_counter()
        job(n)
        row.append(round((time.perf_counter() - start) * 1000, 1))
    print(row)
```

## say: Nobody has to move
`pop(0)` moves everyone one place forward. In a real queue people do that. In memory it is a waste.

Leave the items where they are and move the **marker** instead: `front` is the index of the next job. Taking one means reading `jobs[front]` and adding 1 to `front`. O(1).

The places before `front` are then empty and useless. In a queue that runs for days they add up. What could you do with them?

## watch: The ring
Use the empty places again. When the end is reached, go on at index 0, as on a clock: `(i + 1) % size`. Watch where the job "E" ends up.

```python
size = 4
ring = [None] * size
front, count = 0, 0

for job in ["A", "B", "C", "D"]:
    ring[(front + count) % size] = job
    count += 1
for _ in range(2):              # A and B leave
    ring[front] = None
    front = (front + 1) % size
    count -= 1
ring[(front + count) % size] = "E"
count += 1
print(ring, front, count)
```

## quiz: Why store the count?
A ring could store `front` and `back` (the next free index) instead of `front` and `count`. What is the trap?

- ( ) `back` would have to be moved in O(n) :: Moving an index is one addition and a remainder.
- ( ) The ring could no longer wrap around :: Both indexes can wrap with `%` equally well.
- (x) `front == back` could mean empty or full :: In both cases the two indexes are equal. Store a count, or always leave one place free.

## key: Move the marker, not the items
A ring uses its places again: index `(front + k) % size` holds the k-th waiting item.

Joining and leaving are O(1). Only when the ring is full must it grow, or refuse.

## say: What Python offers
`collections.deque` is a queue with two open ends ("deck", double-ended queue):

- `append(x)` and `pop()` on the right
- `appendleft(x)` and `popleft()` on the left

All four are O(1). Inside it is a **linked list of small blocks** with 64 places each, a mix of the two structures you know. There is no moving, and neighbours are still close together.

What it cannot do well: `d[i]` in the middle is O(n), and there are no slices. With `deque(maxlen=k)` the oldest item drops out by itself when a new one joins.

## predict: Both ends
```python
from collections import deque

d = deque([1, 2, 3])
d.append(4)
d.appendleft(0)
d.pop()
d.popleft()
print(list(d))
```

- (x) [1, 2, 3] :: 4 joined and left on the right, 0 joined and left on the left.
- ( ) [0, 1, 2] :: That takes both from the right. `popleft` removes the 0.
- ( ) [2, 3, 4] :: That takes both from the left. `pop` without an argument works on the right.

## fill: Take turns
Tasks run in turns. The front task gets one unit of time. If it needs more, it goes to the back. `needs[i]` is the number of units task i needs, at least 1. Return the task numbers in the order in which they **finish**.

- hint: Store pairs: task number and remaining units.
- hint: After one unit, `left - 1` remain. If that is 0, the task is finished.

```python
from collections import deque

def finish_order(needs):
    queue = deque(enumerate(needs))
    done = []
    while ___:
        task, left = queue.___()
        if left == 1:
            done.append(task)
        else:
            queue.append((task, ___))
    return done
```

```tests
entry = "finish_order"
cases = [(([3, 1, 2],), [1, 2, 0]), (([1, 1],), [0, 1], "one round"), (([5],), [0], "alone"), (([],), [], "empty"), (([2, 2, 1],), [2, 0, 1])]
```

```solution
from collections import deque

def finish_order(needs):
    queue = deque(enumerate(needs))
    done = []
    while queue:
        task, left = queue.popleft()
        if left == 1:
            done.append(task)
        else:
            queue.append((task, left - 1))
    return done
```

## say: A queue made of nodes
A linked list makes a queue too. Leave at the head, join at the tail, and keep a reference to both ends.

Why not the other way round? Leaving at the tail would need the node **before** it, and a simple chain cannot give you that in O(1).

The delicate case is the last item. When the queue becomes empty, `tail` must be reset as well. Otherwise the next item is attached to a node that is no longer in the queue, and it disappears.

## fix: The lost customer
Here is that queue. `serve` handles a list of events: a number joins, `None` means that the front one leaves. It returns who left, in order. Someone disappears.

- hint: Try [1, None, 2, None]. Where is the 2 attached?
- hint: After the last one has left, `head` is None. What does `tail` still refer to?

```python
def serve(events):
    head = tail = None
    left = []
    for e in events:
        if e is not None:
            node = ListNode(e)
            if tail is None:
                head = tail = node
            else:
                tail.next = node
                tail = node
        elif head is not None:
            left.append(head.val)
            head = head.next
    return left
```

```tests
entry = "serve"
cases = [(([1, 2, None, None],), [1, 2]), (([1, None, 2, None],), [1, 2], "empty in between"), (([None, 5, None],), [5], "nobody there"), (([],), [], "no events"), (([1, 2, None, 3, None, None],), [1, 2, 3])]
```

```solution
def serve(events):
    head = tail = None
    left = []
    for e in events:
        if e is not None:
            node = ListNode(e)
            if tail is None:
                head = tail = node
            else:
                tail.next = node
                tail = node
        elif head is not None:
            left.append(head.val)
            head = head.next
            if head is None:
                tail = None
    return left
```

## quiz: Queue or stack?
You explore a maze. All open junctions wait in a container, and you always continue with the next one from it. Which statement is right?

- ( ) It makes no difference, all junctions get visited anyway :: All get visited, but the order decides what you learn. Shortest paths depend on it.
- (x) With a queue you visit junctions in order of distance from the start :: Older junctions are nearer, and they go first. This is breadth-first search, which you will build later.
- ( ) With a stack you visit the nearest first :: A stack continues with the newest junction and runs deep into one corridor.

## order: The last k readings
A display shows the average of the last 3 readings. Build it. A deque with `maxlen` drops old readings by itself.

```python
from collections import deque
last = deque(maxlen=3)
averages = []
for reading in [3, 6, 9, 12]:
    last.append(reading)
    averages.append(sum(last) / len(last))
print(averages)
```

```distract
    averages.append(sum(last) / 3)
    last.appendleft(reading)
```

## optimise: Every k-th leaves
n children stand in a circle, numbered 1 to n. Counting starts at child 1, and every k-th child leaves. Return the number of the last one.

The program is correct, but `pop(0)` moves the whole circle at each count.

- hint: A circle is a queue in which whoever is counted goes to the back.
- hint: `deque.rotate(-1)` does the same as `d.append(d.popleft())`.

```python
def last_child(n, k):
    circle = list(range(1, n + 1))
    while len(circle) > 1:
        for _ in range(k - 1):
            circle.append(circle.pop(0))
        circle.pop(0)
    return circle[0]
```

```tests
entry = "last_child"
cases = [((5, 2), 3), ((1, 7), 1, "alone"), ((6, 1), 6, "no counting"), ((7, 3), 4), ((2, 2), 1)]
def big(rng, n): return (n, 3)
sizes = [10000, 40000, 120000]
```

```solution
from collections import deque

def last_child(n, k):
    circle = deque(range(1, n + 1))
    while len(circle) > 1:
        for _ in range(k - 1):
            circle.append(circle.popleft())
        circle.popleft()
    return circle[0]
```

## write: Too many requests
A server receives requests at the given `times`, in seconds, in rising order. For each request, return how many requests arrived in the last `span` seconds, itself included. That means times t with now − span < t ≤ now.

- hint: Old requests are no longer needed. Which ones become too old first?
- hint: Append the new time, then remove from the front as long as the front is too old. The answer is the length.

```python
def load(times, span):
    pass
```

```tests
entry = "load"
cases = [(([1, 2, 3, 11], 10), [1, 2, 3, 3], "1 is exactly 10 old"), (([5], 1), [1], "single"), (([], 5), [], "empty"), (([1, 1, 1], 1), [1, 2, 3], "same moment"), (([1, 100, 200], 10), [1, 1, 1], "far apart")]
def big(rng, n): return (list(range(n)), n)
sizes = [5000, 20000, 60000]
```

```solution
from collections import deque

def load(times, span):
    recent = deque()
    result = []
    for now in times:
        recent.append(now)
        while recent[0] <= now - span:
            recent.popleft()
        result.append(len(recent))
    return result
```

## recall: Why is a Python list a bad queue, and what do you use instead?
pop(0) moves all remaining items, which is O(n). collections.deque removes from the left in O(1).

## recall: How does a ring buffer avoid moving items?
It moves the index of the front and lets positions wrap around with % size, so freed places are used again.

## recall: What ambiguity arises if a ring stores only the front and back index?
front == back can mean empty or full. Store the number of items, or leave one place unused.

## recall: What does a deque do slowly?
Access and insertion in the middle: O(n). It also has no slices. Only the two ends are O(1).

## recall: In a queue made of linked nodes, which case is easy to forget?
When the last node leaves, the tail reference must be reset to None too. Otherwise the next item is attached to a node that has left.
