---
id: tray-queue
title: A queue made of two piles
level: 2
concepts: [queues, stacks, amortized]
lookalikes: [heaps, monotonic-stack, two-pointers]
tier: interview
minutes: 20
signature: class TrayQueue:\n    def __init__(self):\n        pass\n\n    def add(self, sheet: int) -> None:\n        pass\n\n    def take(self) -> int:\n        pass\n\n    def peek(self) -> int:\n        pass\n\n    def empty(self) -> bool:\n        pass
tell: You may only touch the tops of piles, yet the oldest item has to come out first.
transfer: false
related: [crate-pile, flight-recorder]
---
# Statement
An office has two paper trays. From a tray you can only take the top sheet, and you can only lay a sheet on top. But the sheets must be handled in the order in which they arrived.

Design the class `TrayQueue` using two stacks only. That means lists on which you use nothing but `append`, `pop`, `[-1]` and a test for being empty.

- `add(sheet)`: a new sheet arrives.
- `take()`: remove the sheet that has waited longest and return it.
- `peek()`: return that sheet without removing it.
- `empty()`: return whether no sheet is waiting.

A sequence of n calls should take O(n) time in total.

# Constraints
- 0 ≤ sheet ≤ 1,000,000,000
- At most 100,000 calls
- `take` and `peek` are only called when a sheet is waiting

# Hints
1. Lay three sheets on a tray, then move them one by one to the other tray. In which order do they lie now?
2. Moving a pile turns it over. So the oldest sheet ends up on top of the second tray. Do you have to move the rest back afterwards?
3. Let new sheets go to one tray and take from the other. What do you do with a new sheet while the second tray still holds older ones?
4. Move sheets only when the second tray is **empty**, and then move all of them.

# Coach
## What happens to the order when a pile is moved sheet by sheet?
- ( ) It stays the same :: The top sheet goes first, so it ends up at the bottom.
- (x) It is reversed, so the oldest is on top :: One stack reverses the order. A second one reverses it again, which gives the order of a queue.
- ( ) It becomes sorted :: The values play no role at all.

## The out-tray still has sheets and a new one arrives. Where does it go?
- (x) On the in-tray, and nothing is moved :: All sheets in the out-tray are older. They have to leave first, and they lie there in the right order.
- ( ) On the out-tray, since that is the one being emptied :: Then the newest sheet would be on top and would leave next.
- ( ) Under the out-tray's sheets, by moving them back first :: Correct, but every arrival could then move everything: O(n) per call.

## One `take` may move thousands of sheets. Why is the total still O(n)?
- ( ) Because moving is a built-in operation :: Each moved sheet costs a pop and an append.
- ( ) Because it happens in half of the calls at most :: Half of n calls with O(n) each would still be O(n²).
- (x) Because each sheet is moved at most once :: In, across, out: at most 2 appends and 2 pops per sheet over its whole life.

# Brute
time: O(n) per take or peek
space: O(n)
Keep all sheets in one tray. To reach the oldest, move everything to the other tray, take the top one, and move everything back. The moving back is wasted: the next call turns the same sheets over again.

```python
class TrayQueue:
    def __init__(self):
        self.inbox = []

    def add(self, sheet):
        self.inbox.append(sheet)

    def _turn(self, a):
        b = []
        while a:
            b.append(a.pop())
        return b

    def take(self):
        other = self._turn(self.inbox)
        oldest = other.pop()
        self.inbox = self._turn(other)
        return oldest

    def peek(self):
        other = self._turn(self.inbox)
        oldest = other[-1]
        self.inbox = self._turn(other)
        return oldest

    def empty(self):
        return not self.inbox
```

# Optimal
time: O(1) amortized per call
space: O(n)
New sheets go on `inbox`. Old ones leave from `outbox`. Only when `outbox` is empty is the whole of `inbox` turned over into it. After that, `outbox` has the oldest sheet on top and serves many calls without any moving.

```python
class TrayQueue:
    def __init__(self):
        self.inbox = []
        self.outbox = []

    def add(self, sheet):
        self.inbox.append(sheet)

    def peek(self):
        if not self.outbox:      # turn over only when needed
            while self.inbox:
                self.outbox.append(self.inbox.pop())
        return self.outbox[-1]

    def take(self):
        self.peek()              # makes sure outbox is filled
        return self.outbox.pop()

    def empty(self):
        return not self.inbox and not self.outbox
```

# Correctness
**Invariant.** The waiting sheets from oldest to newest are: `outbox` from top to bottom, then `inbox` from bottom to top.

`add` puts the newest sheet at the end of that order. Turning over happens only when `outbox` is empty. It reverses `inbox`, so the sequence read from top to bottom equals the old one from bottom to top, and the order stays the same. `take` removes the top of `outbox`, which is the first sheet in the order, so the oldest.

For the cost, give each sheet 4 coins: append, pop, append, pop. No sheet needs more, so n calls cost O(n).

# Wrong turns
- Turning over as soon as a sheet arrives, although `outbox` still holds sheets. The newer sheet then lies above the older ones.
- Moving only one sheet instead of all. The rest stay in the wrong order.
- Using `pop(0)` or `insert(0, ...)`. That is not a stack operation, and it costs O(n).

# Interview
- What is the worst case of a single `take`? => O(n), when the entire in-tray has to be turned over. The bound O(1) is amortized.
- Can a stack be built from queues? => Yes. With one queue, rotate it after every push so that the newest is at the front. That makes push O(n).
- Where is this used? => In languages whose basic structure is an immutable linked list, this is the standard queue. It also turns a stack with minimum into a queue with minimum.

# Edge cases
- A sheet arrives while the out-tray still holds older ones
- The queue becomes empty and is filled again
- `peek` twice in a row must not remove anything
- `empty` has to look at both trays

# Bug
tag: wrong-order
The in-tray is turned over on every take, even when the out-tray still holds older sheets. The newer sheets land on top of them and leave too early.

```python
class TrayQueue:
    def __init__(self):
        self.inbox = []
        self.outbox = []

    def add(self, sheet):
        self.inbox.append(sheet)

    def peek(self):
        while self.inbox:
            self.outbox.append(self.inbox.pop())
        return self.outbox[-1]

    def take(self):
        self.peek()
        return self.outbox.pop()

    def empty(self):
        return not self.inbox and not self.outbox
```

# Tests
```tests
entry = "TrayQueue"
kind = "class"
examples = [
    ((["TrayQueue", "add", "add", "take", "peek", "empty"], [[], [1], [2], [], [], []]),
     [None, None, None, 1, 2, False], "1 arrived first."),
    ((["TrayQueue", "add", "add", "take", "add", "take", "take", "empty"], [[], [1], [2], [], [3], [], [], []]),
     [None, None, None, 1, None, 2, 3, True], "3 arrives while 2 is still waiting."),
]
edges = [
    ((["TrayQueue", "empty"], [[], []]), "empty"),
    ((["TrayQueue", "add", "peek", "peek", "take", "empty"], [[], [7], [], [], [], []]), "single"),
    ((["TrayQueue", "add", "take", "add", "take", "empty"], [[], [1], [], [2], [], []]), "empty in between"),
]
def gen(rng):
    ops, params, size = ["TrayQueue"], [[]], 0
    for _ in range(rng.randint(1, 16)):
        op = rng.choice(["add", "add", "take", "peek", "empty"]) if size else rng.choice(["add", "empty"])
        size += {"add": 1, "take": -1}.get(op, 0)
        ops.append(op)
        params.append([rng.randint(0, 99)] if op == "add" else [])
    return (ops, params)
def big(rng, n):
    ops = ["TrayQueue"] + ["add"] * n + ["take", "add"] * n
    params = [[]] + [[i] for i in range(n)] + [[], [5]] * n
    return (ops, params)
sizes = [500, 4000, 20000]
```
