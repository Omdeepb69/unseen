---
id: raffle-drum
title: The raffle drum
level: 3
concepts: [hash-tables, dynamic-arrays]
lookalikes: [linked-lists, heaps, queues]
tier: interview
minutes: 30
signature: class RaffleDrum:\n    def __init__(self):\n        pass\n\n    def add(self, ticket: int) -> bool:\n        pass\n\n    def remove(self, ticket: int) -> bool:\n        pass\n\n    def pick(self, r: int) -> int:\n        pass
tell: Look-up by value and access by position are both wanted in O(1), and the order does not matter.
transfer: false
related: [tile-store]
---
# Statement
Tickets with numbers lie in a raffle drum. People join and leave until the last moment, and then a ticket is drawn.

Design the class `RaffleDrum`:

- `add(ticket)` puts a ticket in. It returns `True`, or `False` if this number is in the drum already.
- `remove(ticket)` takes a ticket out. It returns `True`, or `False` if it is not in the drum.
- `pick(r)` returns a ticket and leaves it in the drum. `r` is a number from 0 to (number of tickets − 1), and it was drawn at random by the caller.

For the raffle to be fair, each ticket must belong to exactly one r: **as long as nothing is added or removed, different values of r return different tickets**, and the same r returns the same ticket. Which ticket belongs to which r is up to you.

All operations must take O(1) time on average.

# Constraints
- 0 ≤ ticket ≤ 1,000,000,000
- At most 100,000 calls
- `pick` is only called when the drum is not empty, with 0 ≤ r < number of tickets

# Hints
1. Which structure answers "is this number in it?" in O(1)? Can it also give you "the r-th entry"?
2. Which structure gives you the r-th entry in O(1)? What makes removing slow there?
3. Use both. The dictionary stores the position of each ticket in the list. Removing still leaves a gap. Must the order of the others be preserved?
4. The order does not matter. Fill the gap with the last ticket of the list, and then remove the last place. Which dictionary entry has to change?

# Coach
## Why is a set alone not enough?
- ( ) Adding to a set is O(log n) :: It is O(1) on average.
- ( ) A set cannot report whether a ticket was new :: A test with `in` before adding tells you.
- (x) A set has no r-th element :: You would have to copy it to a list or walk through it: O(n) for each pick.

## Removing from the middle of a list is O(n). What freedom does the statement give you?
- (x) The order of the tickets is up to you :: So nobody has to move up. One ticket, the last one, can jump into the gap.
- ( ) You may leave the gap empty :: Then `pick` could hit a gap, and an r would have no ticket.
- ( ) You may remove tickets later, all at once :: `pick` could return tickets that have left in the meantime.

## You move the last ticket into the gap. What has to be updated?
- ( ) The positions of all tickets behind the gap :: They have not moved. That is the advantage over closing the gap.
- (x) The stored position of the ticket that jumped :: Its entry still contains the old place. If you forget it, a later removal hits the wrong ticket.
- ( ) Nothing, the dictionary finds the ticket by its value :: It finds the entry, but the position in it is out of date.

# Brute
time: O(n) for add and remove
space: O(n)
Keep the tickets in a list. Testing whether a ticket is there goes through the list, and removing closes the gap by moving all later tickets.

```python
class RaffleDrum:
    def __init__(self):
        self.tickets = []

    def add(self, ticket):
        if ticket in self.tickets:
            return False
        self.tickets.append(ticket)
        return True

    def remove(self, ticket):
        if ticket not in self.tickets:
            return False
        self.tickets.remove(ticket)
        return True

    def pick(self, r):
        return self.tickets[r]
```

# Optimal
time: O(1) per call on average
space: O(n)
The list has no gaps, so `pick` is an index. The dictionary knows the position of each ticket, so nothing has to be searched. To remove a ticket, the last one takes its place, its position is updated, and the list gets shorter at its end, where that is free of charge.

```python
class RaffleDrum:
    def __init__(self):
        self.tickets = []
        self.place = {}               # ticket -> index in tickets

    def add(self, ticket):
        if ticket in self.place:
            return False
        self.place[ticket] = len(self.tickets)
        self.tickets.append(ticket)
        return True

    def remove(self, ticket):
        if ticket not in self.place:
            return False
        gap, last = self.place[ticket], self.tickets[-1]
        self.tickets[gap] = last      # the last one fills the gap
        self.place[last] = gap
        self.tickets.pop()
        del self.place[ticket]        # after the update: may be last
        return True

    def pick(self, r):
        return self.tickets[r]
```

# Correctness
**Invariant.** `tickets` contains each ticket of the drum exactly once, and `place[t]` is the index of t for each of them.

`add` puts the new ticket at the end and stores this index. `remove` writes the last ticket into the gap and stores its new index. Then the last place, which is now a duplicate, disappears, and so does the entry of the removed ticket. If the ticket *is* the last one, the first two steps change nothing, and deleting the entry afterwards is still right.

`pick` returns the entry at index r. Because every ticket has exactly one index from 0 to n − 1, different r return different tickets. If r is drawn uniformly, each ticket has the same chance.

# Wrong turns
- Converting a set to a list in `pick`. Correct, but O(n) for each draw.
- Closing the gap with `tickets.pop(gap)`. That is O(n), and it makes all stored positions behind the gap wrong.
- Drawing again and again until a random number hits an existing ticket. If few tickets are left, that takes very long.

# Interview
- How is the caller supposed to choose r? => `random.randrange(n)`. With `randint(0, n)` the upper end would be included, and an index would be out of range.
- What if the same number may occur several times? => Store a set of positions for each number in the dictionary. The trick with the last ticket stays the same.
- Where else is "swap with the last one and pop" useful? => Whenever a list is used as an unordered collection, for example for the active objects in a game.

# Edge cases
- Removing the last ticket in the list
- Removing the only ticket, then adding it again
- Adding a ticket twice
- Removing a ticket that is not in the drum

# Bug
tag: wrong-order
The entry of the ticket is deleted first, and the position of the last ticket is stored afterwards. If the removed ticket *is* the last one, this puts its entry back. The drum then believes that the ticket is still there.

```python
class RaffleDrum:
    def __init__(self):
        self.tickets = []
        self.place = {}

    def add(self, ticket):
        if ticket in self.place:
            return False
        self.place[ticket] = len(self.tickets)
        self.tickets.append(ticket)
        return True

    def remove(self, ticket):
        if ticket not in self.place:
            return False
        gap, last = self.place.pop(ticket), self.tickets[-1]
        self.tickets[gap] = last
        self.place[last] = gap
        self.tickets.pop()
        return True

    def pick(self, r):
        return self.tickets[r]
```

# Tests
```tests
entry = "RaffleDrum"
kind = "class"
def check(args, got):
    # add and remove have one right answer. Picks must be members, one ticket per r.
    ops, params = args
    if len(got) != len(ops):
        return False
    inside, seen = set(), {}
    for op, p, g in zip(ops[1:], params[1:], got[1:]):
        if op == "pick":
            if isinstance(g, bool) or g not in inside or seen.setdefault(p[0], g) != g:
                return False
        else:
            t = p[0]
            right = (t not in inside) if op == "add" else (t in inside)
            if g is not right:
                return False
            if right:
                seen = {}
                inside.add(t) if op == "add" else inside.discard(t)
        if op == "pick" and len(set(seen.values())) != len(seen):
            return False
    return True
examples = [
    ((["RaffleDrum", "add", "add", "add", "remove", "pick", "pick"], [[], [7], [9], [7], [7], [0], [0]]),
     [None, True, True, False, True, 9, 9], "7 was in already, then it leaves. Only 9 can be drawn."),
    ((["RaffleDrum", "add", "add", "add", "remove", "pick", "pick"], [[], [1], [2], [3], [1], [0], [1]]),
     [None, True, True, True, True, 3, 2], "2 and 3 must both appear. The other order is right too."),
]
edges = [
    ((["RaffleDrum", "remove"], [[], [5]]), "empty"),
    ((["RaffleDrum", "add", "remove", "remove", "add", "pick"], [[], [5], [5], [5], [5], [0]]), "single"),
    ((["RaffleDrum", "add", "add", "remove", "add", "pick", "pick"], [[], [1], [2], [2], [2], [0], [1]]), "last one leaves"),
    ((["RaffleDrum", "add", "add", "add", "remove", "remove", "pick"], [[], [0], [1], [2], [0], [2], [0]]), "moved, then removed"),
]
def gen(rng):
    ops, params, inside = ["RaffleDrum"], [[]], set()
    for _ in range(rng.randint(2, 14)):
        op = rng.choice(["add", "add", "remove", "pick"])
        if op == "pick":
            if not inside:
                continue
            for r in range(len(inside)):
                ops.append("pick")
                params.append([r])
            continue
        t = rng.randint(0, 5)
        inside.add(t) if op == "add" else inside.discard(t)
        ops.append(op)
        params.append([t])
    return (ops, params)
def big(rng, n):
    order = rng.sample(range(n), n)
    ops = ["RaffleDrum"] + ["add"] * n + ["pick"] * 50 + ["remove"] * n
    params = [[]] + [[i] for i in range(n)] + [[r] for r in range(50)] + [[t] for t in order]
    return (ops, params)
sizes = [2000, 10000, 30000]
```
