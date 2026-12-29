---
id: stepping-stones
title: Across the stepping stones
level: 3
concepts: [greedy]
lookalikes: [two-pointers, binary-search, sliding-window]
tier: interview
minutes: 30
signature: def fewest_jumps(reach: list[int]) -> int:
tell: From each position you can reach a whole range ahead, and you want the fewest steps.
transfer: false
related: [one-projector, charging-loop]
---
# Statement
Stones lie in a line across a river. You stand on stone 0 and want to get to the last stone. From stone `i` you can jump forward to any of the next `reach[i]` stones. If `reach[i]` is 0, you cannot jump on from there.

Return the smallest number of jumps to the last stone, or `-1` if you cannot get there.

# Constraints
- 1 ≤ len(reach) ≤ 100,000
- 0 ≤ reach[i] ≤ 100,000

# Hints
1. Which stones can you stand on after exactly one jump? After two?
2. The stones you can reach with at most j jumps form one unbroken block from stone 0. Why?
3. You do not have to decide which stone to jump to. You only need to know how far the next block extends.
4. Scan from the left. Remember the end of the current block and the farthest stone reachable from inside it. At the end of the block, add one jump and move the end.

# Coach
## With reach 2, 3, 1, 1, 4 you always jump as far as possible. What happens?
- ( ) 2 jumps, the best possible :: The best way is 0 to 1 to 4. The long first jump goes past stone 1.
- (x) 3 jumps, one too many :: 0 to 2 to 3 to 4. The farthest stone is not the one with the best reach.
- ( ) You get stuck :: Every stone on that way still has a reach of at least 1.

## Stones up to 6 are reachable with at most 2 jumps. What do you need to know for 3 jumps?
- (x) The largest i + reach[i] over stones 0 to 6 :: The third jump starts on one of them, so this maximum is the end of the next block.
- ( ) The largest reach[i] over stones 0 to 6 :: A large reach far back may still land before stone 6. The position counts too.
- ( ) The reach of stone 6 only :: Any stone in the block may be the starting point.

## You are at the end of the block, stone 6, and the farthest reachable stone is also 6. What does it mean?
- ( ) One more jump is needed :: No jump leads past stone 6.
- ( ) The last stone was reached :: Only if stone 6 is the last one.
- (x) If stones remain, the answer is -1 :: No stone in the block reaches beyond it.

# Brute
time: O(n²)
space: O(n)
For every stone, find the best earlier stone that can reach it. All pairs are checked, although the answers never fall from left to right.

```python
def fewest_jumps(reach):
    n = len(reach)
    jumps = [0] + [n] * (n - 1)       # n means unreachable
    for i in range(1, n):
        for j in range(i):
            if j + reach[j] >= i:
                jumps[i] = min(jumps[i], jumps[j] + 1)
    return jumps[-1] if jumps[-1] < n else -1
```

# Optimal
time: O(n)
space: O(1)
Think in blocks. `end` is the last stone reachable with the jumps counted so far, and `far` is the farthest stone reachable with one more. When the scan arrives at `end`, another jump is needed, and the block grows to `far`.

```python
def fewest_jumps(reach):
    last = len(reach) - 1
    jumps = end = far = 0
    for i in range(last):
        far = max(far, i + reach[i])
        if i == end:                  # block used up
            if far == end:
                return -1             # no way forward
            jumps += 1
            end = far
    return jumps
```

# Correctness
**Claim.** The stones reachable with at most j jumps are exactly 0 to E(j) for some E(j).

This holds for j = 0 with E(0) = 0. If it holds for j, the next jump starts anywhere in 0 to E(j), and stone i reaches everything up to i + reach[i]. All these ranges begin inside or directly after the block, so together they form one block that ends at the largest i + reach[i].

The code computes that maximum in `far` and replaces `end` by it after the last stone of the block. The number of jumps grows only when the scan has to leave the block, so when the last stone is inside for the first time, `jumps` is minimal. If a block does not grow, later ones will not either, and the last stone is out of reach.

# Wrong turns
- Always taking the longest jump. `[2, 3, 1, 1, 4]` needs 2 jumps, not 3.
- Counting a jump at the last stone. For one stone the answer is 0, so the loop must end before the last stone.
- Assuming that a 0 blocks the way. In `[3, 0, 0, 1]` you jump over both zeros.

# Interview
- This looks like a graph. What is the connection? => Stones are nodes and jumps are edges. The blocks are the levels of a breadth-first search. Because each level is a range, two numbers replace the queue.
- How would you return the stones themselves? => Remember for each block the stone that gave `far`. Those are the stones you jump from.
- What if each stone has a cost and you want the cheapest way? => Then the block argument fails, because reaching a stone earlier may cost more. Use DP with a monotonic queue or a heap.

# Edge cases
- One stone: 0 jumps
- Stone 0 has reach 0 and there are more stones: -1
- Reach goes beyond the last stone
- Zeros that can be jumped over

# Bug
tag: greedy-too-early
The code jumps to the farthest stone every time. The farthest stone may have a short reach itself. The choice has to be the stone from which the **next** jump gets farthest.

```python
def fewest_jumps(reach):
    last = len(reach) - 1
    here = jumps = 0
    while here < last:
        if reach[here] == 0:
            return -1
        here += reach[here]
        jumps += 1
    return jumps
```

# Tests
```tests
entry = "fewest_jumps"
examples = [
    (([2, 3, 1, 1, 4],), 2, "0 to 1, then 1 to 4."),
    (([3, 1, 0, 0, 5],), -1, "Nothing reaches past stone 3."),
    (([3, 0, 0, 1],), 1, "One jump over both zeros."),
]
edges = [(([0],), "single"), (([0, 1],), "stuck-at-once"), (([1, 1, 1, 1],), "all-ones"), (([9, 0, 0],), "beyond-the-end"), (([1, 2, 0, 0, 1],), "dead-end")]
def gen(rng):
    return ([rng.randint(0, 4) for _ in range(rng.randint(1, 9))],)
def big(rng, n):
    return ([rng.randint(1, 10) for _ in range(n)],)
sizes = [2000, 6000, 18000]
```
