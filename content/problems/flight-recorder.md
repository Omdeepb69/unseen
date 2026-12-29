---
id: flight-recorder
title: The flight recorder
level: 2
concepts: [queues, arrays-memory]
lookalikes: [stacks, sliding-window, heaps]
tier: interview
minutes: 25
signature: class FlightRecorder:\n    def __init__(self, capacity: int):\n        pass\n\n    def record(self, value: int) -> int:\n        pass\n\n    def read(self, k: int) -> int:\n        pass\n\n    def drop(self) -> int:\n        pass
tell: A fixed amount of room, new values at one end, old values leaving at the other.
transfer: false
related: [tray-queue, tile-store]
---
# Statement
A flight recorder has memory for exactly `capacity` measurements. When it is full, each new measurement overwrites the oldest one.

Design the class `FlightRecorder`. Reserve the memory once, as a list of `capacity` places, and never change its length.

- `record(value)` stores a measurement. It returns the measurement that was overwritten, or -1 if there was free room.
- `read(k)` returns the k-th oldest stored measurement, where k = 0 is the oldest. It returns -1 if there are not that many.
- `drop()` removes the oldest measurement and returns it, or -1 if nothing is stored.

Every operation must take O(1) time.

# Constraints
- 1 ≤ capacity ≤ 100,000
- 0 ≤ value ≤ 1,000,000,000
- 0 ≤ k ≤ 1,000,000,000
- At most 100,000 calls

# Hints
1. If the oldest measurement always lay at index 0, what would have to happen at every `drop`?
2. Leave the values where they are. Which single number tells you where the oldest one lies?
3. Behind the last index, the row continues at index 0. Which operator does that?
4. Store the index of the oldest value and the number of values. The k-th oldest is at (oldest + k) % capacity.

# Coach
## The oldest value is removed. What is the cheapest way to do it?
- ( ) Move all the other values one place forward in the list :: Correct, but O(n) for each call.
- (x) Move the marker for the oldest value one place on :: The value may stay in memory. It no longer counts, and will be overwritten some time.
- ( ) Create a new list without the first value :: That copies everything and changes the reserved memory.

## You store only the indexes `oldest` and `next_free`. When they are equal, what does that mean?
- ( ) The recorder is empty :: That is one possibility.
- ( ) The recorder is full :: That is one possibility.
- (x) One or the other, you cannot tell :: After `capacity` records, the free index has come round to the oldest. Store the number of values instead.

## The recorder is full and a new value arrives. What changes?
- (x) The oldest is replaced and the marker moves on :: The next free place is exactly the place of the oldest one. The number of values stays the same.
- ( ) The number of values grows by one :: It cannot exceed the capacity.
- ( ) All values move one place to make room for it :: Avoiding that is the whole purpose of the ring.

# Brute
time: O(capacity) for record on a full recorder and for drop
space: O(capacity)
Keep the oldest value at index 0. Whenever it leaves, move each remaining value one place forward.

```python
class FlightRecorder:
    def __init__(self, capacity):
        self.slots = [0] * capacity
        self.count = 0

    def drop(self):
        if self.count == 0:
            return -1
        oldest = self.slots[0]
        for i in range(1, self.count):
            self.slots[i - 1] = self.slots[i]
        self.count -= 1
        return oldest

    def record(self, value):
        lost = self.drop() if self.count == len(self.slots) else -1
        self.slots[self.count] = value
        self.count += 1
        return lost

    def read(self, k):
        return self.slots[k] if k < self.count else -1
```

# Optimal
time: O(1) per call
space: O(capacity)
Treat the list as a ring. `oldest` is the index of the oldest value and `count` the number of values. All positions are calculated from these two, with a remainder that wraps around at the end. A full recorder writes to the place of its oldest value and moves the marker on.

```python
class FlightRecorder:
    def __init__(self, capacity):
        self.slots = [0] * capacity
        self.oldest = 0
        self.count = 0

    def record(self, value):
        size = len(self.slots)
        place = (self.oldest + self.count) % size
        if self.count < size:
            self.slots[place] = value
            self.count += 1
            return -1
        lost = self.slots[place]            # place == oldest
        self.slots[place] = value
        self.oldest = (self.oldest + 1) % size
        return lost

    def read(self, k):
        if k >= self.count:
            return -1
        return self.slots[(self.oldest + k) % len(self.slots)]

    def drop(self):
        if self.count == 0:
            return -1
        value = self.slots[self.oldest]
        self.oldest = (self.oldest + 1) % len(self.slots)
        self.count -= 1
        return value
```

# Idiomatic
time: O(1) for record and drop, O(k) for read in the middle
space: O(capacity)
`deque(maxlen=...)` throws the oldest value away by itself when a new one is appended. Reading in the middle is not O(1), but it moves in blocks of 64 and is quick in practice.

```python
from collections import deque

class FlightRecorder:
    def __init__(self, capacity):
        self.values = deque(maxlen=capacity)

    def record(self, value):
        full = len(self.values) == self.values.maxlen
        lost = self.values[0] if full else -1
        self.values.append(value)
        return lost

    def read(self, k):
        return self.values[k] if k < len(self.values) else -1

    def drop(self):
        return self.values.popleft() if self.values else -1
```

# Correctness
**Invariant.** The stored values from oldest to newest lie at (oldest + k) mod capacity for k = 0 to count − 1.

`read` follows directly from it. `drop` moves `oldest` by one and lowers the count, so the old value number k + 1 becomes number k. `record` with free room writes at k = count, the next place in the order. When the recorder is full, that place is `oldest` itself, because (oldest + capacity) mod capacity = oldest. After writing, the marker moves on. The second oldest becomes the oldest, and the new value is the last in the order.

# Wrong turns
- Forgetting the remainder in `read`. As long as nothing has been overwritten, the index stays in range and all tests pass.
- Testing for an empty recorder with `oldest == next_free`. That is also true for a full one.
- Using 0 as a mark for "nothing here". 0 is a valid measurement.

# Interview
- How can you let the ring grow instead of overwriting? => Create a list of twice the size, copy the values in order from oldest to newest, and set `oldest` to 0. Amortized O(1).
- Why do sound drivers and network cards use rings? => The memory is fixed and reserved in advance, no operation is ever slow, and one writer and one reader can work side by side.
- Why are capacities often powers of two? => Then `index & (capacity - 1)` replaces the remainder, which is cheaper on simple hardware.

# Edge cases
- Capacity 1: each new value overwrites the previous one
- `drop` and `read` on an empty recorder
- `read(k)` with k equal to the number of values
- Values of 0
- Several full turns around the ring

# Bug
tag: off-by-one
`read` accepts k equal to the number of values. For a recorder that is not full it returns a place that was never written or has been dropped, and for a full one it returns the oldest value.

```python
class FlightRecorder:
    def __init__(self, capacity):
        self.slots = [0] * capacity
        self.oldest = 0
        self.count = 0

    def record(self, value):
        size = len(self.slots)
        place = (self.oldest + self.count) % size
        if self.count < size:
            self.slots[place] = value
            self.count += 1
            return -1
        lost = self.slots[place]
        self.slots[place] = value
        self.oldest = (self.oldest + 1) % size
        return lost

    def read(self, k):
        if k > self.count:
            return -1
        return self.slots[(self.oldest + k) % len(self.slots)]

    def drop(self):
        if self.count == 0:
            return -1
        value = self.slots[self.oldest]
        self.oldest = (self.oldest + 1) % len(self.slots)
        self.count -= 1
        return value
```

# Tests
```tests
entry = "FlightRecorder"
kind = "class"
examples = [
    ((["FlightRecorder", "record", "record", "record", "read", "read"], [[2], [5], [6], [7], [0], [1]]),
     [None, -1, -1, 5, 6, 7], "The 7 overwrites the 5."),
    ((["FlightRecorder", "record", "record", "drop", "read", "read"], [[3], [8], [9], [], [0], [1]]),
     [None, -1, -1, 8, 9, -1], "After the drop, only the 9 is left."),
]
edges = [
    ((["FlightRecorder", "drop", "read"], [[2], [], [0]]), "empty"),
    ((["FlightRecorder", "record", "record", "read", "drop", "drop"], [[1], [4], [5], [0], [], []]), "capacity one"),
    ((["FlightRecorder", "record", "read", "read"], [[2], [0], [0], [1]]), "zero"),
    ((["FlightRecorder"] + ["record"] * 7 + ["read", "read", "read", "read"], [[3], [1], [2], [3], [4], [5], [6], [7], [0], [1], [2], [3]]), "two full turns"),
    ((["FlightRecorder", "record", "record", "drop", "record", "read", "drop", "drop"], [[2], [1], [2], [], [3], [1], [], []]), "wrap after drop"),
]
def gen(rng):
    ops, params = ["FlightRecorder"], [[rng.randint(1, 4)]]
    for _ in range(rng.randint(1, 16)):
        op = rng.choice(["record", "record", "read", "drop"])
        ops.append(op)
        params.append([rng.randint(0, 9)] if op == "record" else [rng.randint(0, 5)] if op == "read" else [])
    return (ops, params)
def big(rng, n):
    ops = ["FlightRecorder"] + ["record"] * (2 * n) + ["read"] * 50
    params = [(n,)] + [[i] for i in range(2 * n)] + [[rng.randrange(n)] for _ in range(50)]
    return (ops, params)
sizes = [1000, 4000, 16000]
```
