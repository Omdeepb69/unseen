---
id: bridge-load
title: Load on the bridge
level: 5
concepts: [lazy-segment, segment-trees]
lookalikes: [difference-arrays, sweep-line, monotonic-queue]
tier: contest
minutes: 45
signature: class Bridge:\n    def __init__(self, metres: int):\n        pass\n\n    def change(self, start: int, end: int, tons: int) -> None:\n        pass\n\n    def heaviest(self, start: int, end: int) -> int:\n        pass
tell: Whole ranges are raised or lowered, range maxima are asked for, and both are mixed.
transfer: false
related: [branch-budgets, every-kth-seat]
---
# Statement
Sensors on a long bridge watch the load on each metre. At first there is no load. Build a class `Bridge` for `metres` metres, numbered from 0:

- `change(start, end, tons)`: the metres `start` to `end - 1` each get `tons` more load. `tons` is negative when a vehicle leaves.
- `heaviest(start, end)`: return the largest load on any single metre from `start` to `end - 1`.

Calls come in any order, and each answer must be given before the next call.

# Constraints
- 1 ≤ metres ≤ 100,000
- 0 ≤ start < end ≤ metres
- −10,000 ≤ tons ≤ 10,000
- Up to 50,000 calls

# Hints
1. If all changes came first, you could note them at the ends of each range and add up once. Why does this not help here?
2. A segment tree gives range maxima. Changing thousands of leaves for one vehicle is too expensive. For which nodes do you know the new maximum without looking below them?
3. If all metres of a node get the same extra load, its maximum rises by exactly that. Write the extra load down at the node instead of handing it to every metre.
4. The value of a node is its own note plus the larger value of its children. A question adds the notes it passes on the way down.

# Coach
## Why not keep only the changes at the range ends and add up when asked?
- ( ) The loads can become negative :: Negative numbers do not disturb running sums.
- (x) Every question would need a new running sum over up to 100,000 metres :: This is ideal when all changes come before all questions. Here they are mixed.
- ( ) Two vehicles may overlap :: Overlaps add up correctly at the range ends.

## All metres below a node get 7 tons more. What happens to its maximum?
- (x) It rises by 7 :: The heaviest metre stays the heaviest. This can be done without visiting any metre.
- ( ) It can become a different metre, so the children must be asked :: All loads move by the same amount, so their order does not change.
- ( ) It rises by 7 times the number of metres :: That is what happens to the sum.

## A node covers the metres 0 to 7 and has the note +5. A question asks about 0 to 3 only. What must not be forgotten?
- ( ) To delete the note, since it is outdated :: The metres 4 to 7 still need it.
- ( ) Nothing, the left child knows its load :: The left child has never heard of the 5 tons.
- (x) To add the 5 to the answer from the left child :: The note holds for everything below the node.

# Brute
time: O(metres) per call
space: O(metres)
Store each metre's load in a list. A change touches every metre in its range, and a question reads every metre in its range.

```python
class Bridge:
    def __init__(self, metres):
        self.load = [0] * metres

    def change(self, start, end, tons):
        for i in range(start, end):
            self.load[i] += tons

    def heaviest(self, start, end):
        best = self.load[start]
        for i in range(start, end):
            if self.load[i] > best:
                best = self.load[i]
        return best
```

# Optimal
time: O(log n) per call
space: O(n)
A segment tree in which notes stay where they are written. `top[node]` is the maximum of the node's metres, counting the notes at the node and below, but not those above. A question adds the notes on its way down.

```python
class Bridge:
    def __init__(self, metres):
        self.n = metres
        self.top = [0] * (4 * metres)
        self.note = [0] * (4 * metres)

    def change(self, start, end, tons):
        top, note = self.top, self.note

        def visit(node, lo, hi):
            if start <= lo and hi <= end:
                top[node] += tons
                note[node] += tons
                return
            mid = (lo + hi) // 2
            if start < mid:
                visit(2 * node, lo, mid)
            if end > mid:
                visit(2 * node + 1, mid, hi)
            a, b = top[2 * node], top[2 * node + 1]
            top[node] = note[node] + (a if a > b else b)

        visit(1, 0, self.n)

    def heaviest(self, start, end):
        top, note = self.top, self.note

        def visit(node, lo, hi):
            if start <= lo and hi <= end:
                return top[node]
            mid = (lo + hi) // 2
            if end <= mid:
                best = visit(2 * node, lo, mid)
            elif start >= mid:
                best = visit(2 * node + 1, mid, hi)
            else:
                best = max(visit(2 * node, lo, mid),
                           visit(2 * node + 1, mid, hi))
            return note[node] + best

        return visit(1, 0, self.n)
```

# Idiomatic
time: O(√n) per call
space: O(n)
Blocks of a few hundred metres. A whole block gets its note in one step. The two blocks at the ends are rebuilt with slices, so C does the work. In Python this is about as fast as the tree and easier to check.

```python
class Bridge:
    def __init__(self, metres):
        self.load = [0] * metres
        self.B = B = max(1, int(2 * metres ** 0.5))
        blocks = (metres + B - 1) // B
        self.top = [0] * blocks          # without the note
        self.note = [0] * blocks

    def pieces(self, start, end):
        while start < end:
            b = start // self.B
            stop = min(end, (b + 1) * self.B)
            yield b, start, stop
            start = stop

    def change(self, start, end, tons):
        B, load = self.B, self.load
        for b, i, j in self.pieces(start, end):
            if j - i == B:
                self.note[b] += tons
            else:
                load[i:j] = [x + tons for x in load[i:j]]
                self.top[b] = max(load[b * B:(b + 1) * B])

    def heaviest(self, start, end):
        best = float("-inf")
        for b, i, j in self.pieces(start, end):
            whole = j - i == self.B
            top = self.top[b] if whole else max(self.load[i:j])
            best = max(best, top + self.note[b])
        return best
```

# Correctness
**Invariant.** For each node, `top[node]` plus all notes **above** the node is the largest true load among its metres.

At a change, consider the nodes that lie completely in the range. All their metres rise by `tons`, so their maximum does too, and adding to `top` is right. The note tells later visits that the metres below have received the same. For nodes on the way back up, the children are right, so note + max(children) is right. All other nodes keep their metres' loads.

A question splits its range into complete nodes. Each contributes `top`, and the notes above are added on the way back. The maximum over the parts is the answer.

**Cost.** On each level at most two nodes are entered that are only partly in the range. So a call visits O(log n) nodes.

# Wrong turns
- Forgetting the notes in the question: a part of a range that was changed as a whole reports the old load.
- Storing one maximum per block and adding to it when only a part of the block changes. If the raised part does not contain the heaviest metre, the maximum is too high.
- Starting the maximum at 0. After `change(0, 5, -3)`, the heaviest load is −3.

# Interview
- What if only single metres are asked for? => Two point updates per change in a Fenwick tree, and a prefix sum per question.
- What if "set to x" is also possible? => Notes then depend on their order. They must be pushed to the children before a new one is written.
- What if all calls are known in advance and each question asks about the whole bridge? => The root's value is enough. Changes stay O(log n).

# Edge cases
- A bridge of one metre.
- Changes that cover the whole bridge.
- Only negative loads.
- A question inside a range that was changed as a whole.

# Bug
tag: stale-state
The question returns the values of the children without the notes it passes. As soon as a large range has been changed and only a part of it is asked for, load is missing.

```python
class Bridge:
    def __init__(self, metres):
        self.n = metres
        self.top = [0] * (4 * metres)
        self.note = [0] * (4 * metres)

    def change(self, start, end, tons):
        def visit(node, lo, hi):
            if end <= lo or hi <= start:
                return
            if start <= lo and hi <= end:
                self.top[node] += tons
                self.note[node] += tons
                return
            mid = (lo + hi) // 2
            visit(2 * node, lo, mid)
            visit(2 * node + 1, mid, hi)
            below = max(self.top[2 * node], self.top[2 * node + 1])
            self.top[node] = self.note[node] + below
        visit(1, 0, self.n)

    def heaviest(self, start, end):
        def visit(node, lo, hi):
            if end <= lo or hi <= start:
                return float("-inf")
            if start <= lo and hi <= end:
                return self.top[node]
            mid = (lo + hi) // 2
            return max(visit(2 * node, lo, mid),
                       visit(2 * node + 1, mid, hi))
        return visit(1, 0, self.n)
```

# Tests
```tests
entry = "Bridge"
kind = "class"
examples = [
    ((["Bridge", "change", "change", "heaviest", "heaviest", "heaviest"], [[10], [0, 6, 4], [4, 8, 3], [0, 10], [0, 4], [6, 10]]), [None, None, None, 7, 4, 3], "metres 4 and 5 carry both vehicles"),
    ((["Bridge", "change", "change", "heaviest"], [[5], [0, 5, 9], [0, 5, -9], [1, 3]]), [None, None, None, 0], "the vehicle has left again"),
]
edges = [((["Bridge", "heaviest", "change", "heaviest"], [[1], [0, 1], [0, 1, 5], [0, 1]]), "single"), ((["Bridge", "change", "heaviest", "heaviest"], [[4], [0, 4, -3], [0, 4], [1, 2]]), "negatives"), ((["Bridge", "change", "heaviest"], [[8], [0, 8, 5], [2, 3]]), "part of a whole"), ((["Bridge", "change", "change", "heaviest"], [[3], [0, 1, 2], [2, 3, 1], [1, 3]]), "boundary")]
def ops(rng, n, calls, wide):
    names, params = ["Bridge"], [[n],]
    for i in range(calls):
        if wide:
            l, r = rng.randint(0, n // 4), rng.randint(3 * n // 4, n)
        else:
            l = rng.randrange(n)
            r = rng.randint(l + 1, n)
        if i % 2:
            names.append("heaviest")
            params.append([l, r])
        else:
            names.append("change")
            params.append([l, r, rng.randint(-9, 9)])
    return (names, params)
def gen(rng): return ops(rng, rng.randint(1, 9), rng.randint(1, 10), False)
def big(rng, n): return ops(rng, n, 1600, True)
sizes = [2000, 10000, 50000]
```
