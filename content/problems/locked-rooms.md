---
id: locked-rooms
title: Keys behind locked doors
level: 2
concepts: [dfs, graph-basics]
lookalikes: [topological, dp-1d, greedy]
tier: core
minutes: 15
signature: def still_locked(keys: list[list[int]]) -> list[int]:
tell: Opening one thing gives access to others: what can be reached from the start?
transfer: false
related: [deadlocked-forms, consistent-witnesses]
---
# Statement
An old house has rooms numbered 0 to n − 1. Room 0 is open, all others are locked. In room `i` lie the keys `keys[i]`, each with the number of the room it opens. You may walk between opened rooms as you like and keep every key.

Return the numbers of all rooms you can never open, in increasing order.

# Constraints
- 1 ≤ n ≤ 10,000
- At most 50,000 keys in total
- A room may contain several copies of a key, and even its own

# Hints
1. Which rooms can you open right at the beginning? What changes after you have entered one of them?
2. Draw an arrow from room a to room b if a key to b lies in a. What does "can be opened" mean in this picture?
3. Keep a list of rooms you have opened but not yet searched. Search one, and add every room that is newly opened.
4. When the list is empty, all rooms without a mark stay closed. Return them in order.

# Coach
## Does it matter in which order you search the opened rooms?
- (x) No, in the end the same rooms are open :: No key is used up, and no door closes again. Every reachable room is found sooner or later.
- ( ) Yes, a wrong order can lock you out :: You keep all keys and all opened rooms.
- ( ) Yes, only breadth-first search is right :: That would matter if you wanted the fewest doors. Here the question is only whether a room can be reached.

## Room 4 contains a key to room 2, and you can reach room 2. Does that open room 4?
- ( ) Yes, they are connected :: The arrow runs from 4 to 2. From 2 you do not get back unless a key to 4 lies somewhere you can reach.
- (x) No, a key helps only where it lies :: The graph is directed. You would have to be in room 4 first to use its keys.
- ( ) Only if room 2 is next to room 4 :: The positions of the rooms do not occur in the task.

## Why do you mark a room when its key is found, and not when you search it?
- ( ) Otherwise its keys would be lost :: The keys lie in `keys` and stay there.
- ( ) Because the answer has to be sorted :: The order of the answer comes from the final pass over all rooms.
- (x) So that a second copy does not add it again :: There may be many keys for the same room. Each should cause one search only.

# Brute
time: O(n × (n + k)) for k keys
space: O(n)
Go through all rooms in order and search each open one. If a new room was opened during the pass, start another pass. In the worst case, each pass opens one more room.

```python
def still_locked(keys):
    is_open = [False] * len(keys)
    is_open[0] = True
    changed = True
    while changed:
        changed = False
        for room in range(len(keys)):
            if is_open[room]:
                for k in keys[room]:
                    if not is_open[k]:
                        is_open[k] = True
                        changed = True
    return [r for r in range(len(keys)) if not is_open[r]]
```

# Optimal
time: O(n + k)
space: O(n)
A walk from room 0. Every opened room is searched exactly once, and every key is looked at once.

```python
def still_locked(keys):
    is_open = [False] * len(keys)
    is_open[0] = True
    stack = [0]
    while stack:
        for k in keys[stack.pop()]:
            if not is_open[k]:
                is_open[k] = True
                stack.append(k)
    return [r for r in range(len(keys)) if not is_open[r]]
```

# Idiomatic
time: O(n + k)
space: O(n)
With sets, one line finds the new rooms. `fresh` contains those that have been opened but not searched.

```python
def still_locked(keys):
    opened = {0}
    fresh = {0}
    while fresh:
        found = {k for room in fresh for k in keys[room]}
        fresh = found - opened
        opened |= fresh
    return sorted(set(range(len(keys))) - opened)
```

# Correctness
Every marked room can really be opened: its key was found in a room that had been opened before.

Conversely, suppose a room can be opened but is never marked. Take a sequence of rooms in which it can be opened, and the first unmarked one in it. Its key lies in an earlier room of the sequence, which is marked. Each marked room is taken from the list and all its keys are examined, so this room would have been marked. Contradiction.

# Wrong turns
- Going through the rooms once from 0 to n − 1. A key to room 1 may lie in room 5.
- Counting how many rooms have a key somewhere. Two locked rooms can contain each other's keys.
- Searching a room each time one of its keys is found. Two rooms with keys to each other then keep you busy for ever.

# Interview
- What is the smallest number of doors to open on the way to room x? => Use BFS from room 0. The ring number is the answer.
- What if a key breaks after one use? => Each room needs to be opened only once and you keep the open room, so nothing changes.
- What is the smallest number of extra keys that opens the whole house? => Shrink strongly connected components. Count those without an incoming arrow, leaving out the one with room 0.

# Edge cases
- A single room: the answer is empty.
- Room 0 has no key: all others stay locked.
- Rooms that contain their own key.
- Two locked rooms that contain each other's keys.

# Bug
tag: wrong-order
One pass over the rooms in the order of their numbers. If room 5 contains the key to room 1, room 1 has already been passed when it is opened, and its keys are never looked at.

```python
def still_locked(keys):
    is_open = [False] * len(keys)
    is_open[0] = True
    for room in range(len(keys)):
        if is_open[room]:
            for k in keys[room]:
                is_open[k] = True
    return [r for r in range(len(keys)) if not is_open[r]]
```

# Tests
```tests
entry = "still_locked"
examples = [
    (([[2], [3], [1], [], [0]],), [4], "0 opens 2, 2 opens 1, 1 opens 3. Nobody has the key to 4."),
    (([[], [2], [1]],), [1, 2], "1 and 2 hold each other's keys"),
]
edges = [(([[],],), "single"), (([[0,], [1,]],), "own-key"), (([[1, 1, 1], [0, 0]],), "duplicates"), (([[1, 2, 3], [], [], []],), "star"), (([[4], [], [1], [2], [3]],), "backwards")]
def gen(rng):
    n = rng.randint(1, 7)
    return ([[rng.randrange(n) for _ in range(rng.choice([0, 1, 1, 2]))] for _ in range(n)],)
def big(rng, n):
    return ([[n - 1]] + [[]] + [[v - 1] for v in range(2, n)],)
sizes = [1000, 3000, 9000]
```
