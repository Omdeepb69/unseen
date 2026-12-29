---
id: water-ledger
title: The water ledger
level: 5
concepts: [fenwick, segment-trees]
lookalikes: [prefix-sums, heaps, sliding-window]
tier: contest
minutes: 50
signature: class WaterLedger:\n    def __init__(self, stored: list[int]):\n        pass\n\n    def set(self, i: int, amount: int) -> None:\n        pass\n\n    def total(self, lo: int, hi: int) -> int:\n        pass\n\n    def reach(self, need: int) -> int:\n        pass
tell: Range sums are asked for while single values keep changing, so neither a plain list nor prefix sums will do.
transfer: false
related: [cheaper-later, shallow-water]
---
# Statement
Along a canal stand water tanks, numbered from 0. Their contents change all day. The control room needs three kinds of operation, in any order.

Implement the class `WaterLedger`:

- `WaterLedger(stored)` takes the initial contents of all tanks in litres.
- `set(i, amount)` records that tank `i` now holds `amount` litres.
- `total(lo, hi)` returns the sum of the tanks `lo` to `hi`, both included.
- `reach(need)` answers: if you empty the tanks one after another, starting with tank 0, with which tank do you reach at least `need` litres? Return its number, or −1 if all tanks together do not hold enough.

# Constraints
- 1 ≤ len(stored) ≤ 100,000
- 0 ≤ contents ≤ 1,000,000
- 0 ≤ i < len(stored), 0 ≤ lo ≤ hi < len(stored)
- 1 ≤ need ≤ 10¹²
- At most 10,000 calls in total

# Hints
1. A plain list makes `set` instant and `total` slow. With prefix sums it is the other way round. What would lie in between?
2. Let some cells hold sums of 1, 2, 4, 8, ... neighbouring tanks. A Fenwick tree does this with one list.
3. `set` gives you the new amount, but the tree wants a change. What do you need to remember?
4. `reach` could try prefixes with binary search. That costs log n prefix sums of log n steps each. Which cells does the tree offer if you want to take the largest possible step first?
5. Start at position 0 with the largest power of two. If the block behind you holds less than what is still missing, step over it and subtract it. Halve the step and repeat.

# Coach
## There are 10,000 calls on 100,000 tanks, half of them `set`. What does a prefix sum list cost?
- ( ) About 10,000 steps, since each call takes O(1) :: Only `total` does. After `set`, every prefix behind the tank is out of date.
- (x) Up to about 500,000,000 steps :: 5,000 changes with up to 100,000 corrected prefixes each.
- ( ) About 85,000 steps :: That would be 17 per change. It is the number for a tree, not for a prefix list.

## Why may `reach` use binary search or a descent at all?
- (x) Prefix sums never fall :: Contents are not negative. Once the need is met it stays met. There is one tank where "not enough" turns into "enough".
- ( ) Because the contents are sorted :: They are in arbitrary order. Only their running totals rise.
- ( ) Because the tree has a height of log n :: That explains the speed, not why the answer is correct.

## In the descent you stand at position `pos` and test the block of length `step` behind it. When do you step over it?
- ( ) If its sum is at most the missing amount :: If it is *equal*, the need is met inside this block, and its last filled tank would be skipped.
- ( ) If its sum is larger than the missing amount :: Then the tank you want lies inside. Stay and halve the step.
- (x) If its sum is less than the missing amount :: Then even the complete block is not enough, and the tank lies further on.

# Brute
time: O(1) for set, O(n) for total and reach
space: O(n)
Keep the contents in a list and add up on demand. `sum` runs in C and is quick, but 100,000 additions per question remain 100,000 additions.

```python
class WaterLedger:
    def __init__(self, stored):
        self.now = list(stored)

    def set(self, i, amount):
        self.now[i] = amount

    def total(self, lo, hi):
        return sum(self.now[lo:hi + 1])

    def reach(self, need):
        for i, amount in enumerate(self.now):
            need -= amount
            if need <= 0:
                return i
        return -1
```

# Optimal
time: O(n) to build, O(log n) per call
space: O(n)
A Fenwick tree with positions from 1. It is built in O(n): every cell passes its finished sum on to the next larger block. `total` is the difference of two prefixes. `reach` walks over the powers of two from large to small and steps over each block that does not suffice. In the end `pos` counts the tanks that are not enough, which is the number of the tank wanted.

```python
class WaterLedger:
    def __init__(self, stored):
        self.now = list(stored)
        self.n = len(stored)
        self.tree = [0] + self.now
        for i in range(1, self.n + 1):
            j = i + (i & -i)
            if j <= self.n:
                self.tree[j] += self.tree[i]

    def set(self, i, amount):
        change = amount - self.now[i]
        self.now[i] = amount
        i += 1
        while i <= self.n:
            self.tree[i] += change
            i += i & -i

    def _prefix(self, i):            # sum of the first i tanks
        total = 0
        while i > 0:
            total += self.tree[i]
            i -= i & -i
        return total

    def total(self, lo, hi):
        return self._prefix(hi + 1) - self._prefix(lo)

    def reach(self, need):
        pos = 0
        step = 1 << self.n.bit_length()
        while step:
            nxt = pos + step
            if nxt <= self.n and self.tree[nxt] < need:
                pos = nxt
                need -= self.tree[nxt]
            step >>= 1
        return pos if pos < self.n else -1
```

# Idiomatic
time: O(n) to build, O(√n) per question, O(1) for set
space: O(√n)
Blocks of fixed length, each with its sum. Whole blocks are added from the block list, the edges from the contents. There are no bit tricks, and `sum` over short slices runs in C. For 100,000 tanks this handles about 300 blocks of about 300 tanks. It is easy to get right under time pressure.

```python
class WaterLedger:
    def __init__(self, stored):
        self.now = list(stored)
        self.w = w = max(1, int(len(stored) ** 0.5))
        self.block = [sum(self.now[i:i + w])
                      for i in range(0, len(stored), w)]

    def set(self, i, amount):
        self.block[i // self.w] += amount - self.now[i]
        self.now[i] = amount

    def total(self, lo, hi):
        w, end = self.w, hi + 1
        a, b = lo // w + 1, end // w     # whole blocks a .. b - 1
        if a >= b:
            return sum(self.now[lo:end])
        return (sum(self.now[lo:a * w]) + sum(self.block[a:b])
                + sum(self.now[b * w:end]))

    def reach(self, need):
        for b, amount in enumerate(self.block):
            if amount >= need:
                i = b * self.w
                while self.now[i] < need:
                    need -= self.now[i]
                    i += 1
                return i
            need -= amount
        return -1
```

# Correctness
**The cells.** Cell `i` holds the sum of the last lowbit(i) tanks up to position `i`. While building, cell `i` is finished when the loop reaches it, because all smaller blocks inside it have lower positions and have been passed on. `set` corrects exactly the cells whose block contains the tank.

**The descent.** Invariant: the first `pos` tanks hold less than the original need, and `need` is what is still missing. If the next block holds less than that, stepping over it keeps the invariant. Otherwise the wanted tank lies within this block, and the smaller steps continue the search inside it.

The step sizes run through all powers of two. So at the end `pos` is the *largest* number of tanks that is not enough. The next tank, with number `pos` counted from 0, reaches the need. If `pos` equals n, all tanks together are not enough.

# Wrong turns
- Adding `amount` to the tree in `set`. The tree then holds old and new contents together. Only the difference may be added.
- Using binary search over `total(0, mid)`. That is correct, in O(log² n), but the descent does the same in one pass.
- Forgetting that a need can be met exactly. With contents 3, 4 and need 3, the answer is tank 0.

# Interview
- Why not a segment tree? => It works as well, with twice the memory. It becomes necessary if you need the fullest tank of a range, because a maximum cannot be computed as a difference.
- What if whole ranges change by the same amount? => Two Fenwick trees handle range additions with range sums. A segment tree with lazy propagation is more general, see [[lazy-segment]].
- What if contents could be negative, as debts? => `total` stays right. `reach` breaks, because running totals no longer rise and a descent can jump over the first tank that suffices.

# Edge cases
- A single tank.
- Empty tanks at the beginning: `reach` skips them.
- The need equals the total of all tanks exactly.
- `set` with an unchanged value, and several times on the same tank.

# Bug
tag: stale-state
`set` computes the change from the contents, but does not store the new amount. The first change of a tank is right. The second is computed from the amount at the start of the day.

```python
class WaterLedger:
    def __init__(self, stored):
        self.now = list(stored)
        self.n = len(stored)
        self.tree = [0] * (self.n + 1)
        for i, amount in enumerate(stored):
            self._add(i + 1, amount)

    def _add(self, i, change):
        while i <= self.n:
            self.tree[i] += change
            i += i & -i

    def set(self, i, amount):
        self._add(i + 1, amount - self.now[i])

    def _prefix(self, i):
        total = 0
        while i > 0:
            total += self.tree[i]
            i -= i & -i
        return total

    def total(self, lo, hi):
        return self._prefix(hi + 1) - self._prefix(lo)

    def reach(self, need):
        lo, hi = 0, self.n
        while lo < hi:
            mid = (lo + hi) // 2
            if self._prefix(mid + 1) >= need:
                hi = mid
            else:
                lo = mid + 1
        return lo if lo < self.n else -1
```

# Tests
```tests
entry = "WaterLedger"
kind = "class"
examples = [
    ((["WaterLedger", "total", "reach", "set", "total", "reach"], [[[4, 0, 6, 5]], [1, 3], [10], [0, 1], [0, 2], [10]]), [None, 11, 2, None, 7, 3], "first 4 + 0 + 6 = 10 suffices, later only 1 + 0 + 6 + 5"),
    ((["WaterLedger", "set", "set", "total", "reach"], [[[2, 2]], [1, 9], [1, 3], [0, 1], [6]]), [None, None, None, 5, -1], "tank 1 changes twice, and 6 litres are out of reach"),
]
edges = [((["WaterLedger", "total", "reach", "reach"], [[[7 ]], [0, 0], [7], [8]]), "single"), ((["WaterLedger", "reach", "reach"], [[[0, 0, 3, 0]], [1], [3]]), "empty-tanks"), ((["WaterLedger", "reach", "total"], [[[0, 0, 0]], [1], [0, 2]]), "all-zero"), ((["WaterLedger", "reach", "reach", "reach"], [[[3, 4, 5]], [3], [4], [12]]), "exact"), ((["WaterLedger", "set", "set", "total"], [[[1, 1, 1]], [2, 5], [2, 5], [2, 2]]), "same-value")]
def gen(rng):
    n = rng.randint(1, 9)
    ops, params = ["WaterLedger"], [[[rng.randint(0, 5) for _ in range(n)]]]
    for _ in range(rng.randint(1, 10)):
        op = rng.choice(["set", "total", "reach"])
        ops.append(op)
        if op == "set":
            params.append([rng.randrange(n), rng.randint(0, 5)])
        elif op == "total":
            lo = rng.randrange(n)
            params.append([lo, rng.randint(lo, n - 1)])
        else:
            params.append([rng.randint(1, 25)])
    return ops, params
def big(rng, n):
    m = 10 * n
    ops, params = ["WaterLedger"], [[[rng.randint(1, 9) for _ in range(m)]]]
    for i in range(n):
        if i % 2:
            ops.append("set")
            params.append([rng.randrange(m), rng.randint(1, 9)])
        elif i % 4:
            ops.append("reach")
            params.append([rng.randint(3 * m, 4 * m)])
        else:
            ops.append("total")
            params.append([rng.randrange(m // 8), rng.randrange(m - m // 8, m)])
    return ops, params
sizes = [1000, 3000, 10000]
```
