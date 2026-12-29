---
id: every-kth-seat
title: Every k-th seat
level: 5
concepts: [sqrt-decomposition]
lookalikes: [prefix-sums, segment-trees, number-theory]
tier: contest
minutes: 35
signature: def collect(coins: list[int], events: list[tuple[str, int, int]]) -> list[int]:
tell: Sums over positions with a fixed step, with updates, where small steps are the expensive ones.
transfer: true
related: [stall-variety, bridge-load]
---
# Statement
In a long row of theatre seats, `coins[i]` coins lie on seat `i`. During the evening, `events` of two kinds take place:

- `("put", i, x)`: x more coins are put on seat `i`
- `("ask", k, r)`: how many coins lie on the seats r, r + k, r + 2k, ... up to the end of the row? It is always 0 ≤ r < k.

Return the answers to all `"ask"` events in order.

# Constraints
- 1 ≤ len(coins) ≤ 100,000
- 0 ≤ len(events) ≤ 100,000
- 1 ≤ k ≤ len(coins)
- 0 ≤ coins[i], x ≤ 10,000

# Hints
1. Answer a question by jumping from seat to seat. How many seats is that for k = 50,000? How many for k = 2?
2. So only small k are expensive. How many different answers are there for one small k, and can you keep them all up to date?
3. For each small k store a table with one sum per remainder r. How many of these tables must change when coins are put on one seat?
4. Choose the limit between small and large so that both costs are about equal: k tables on one side, n / k jumps on the other.

# Coach
## How many seats does the question ("ask", k, r) touch if you jump?
- ( ) k :: k is the distance between the seats, not their number.
- (x) About n / k :: So a large k is cheap by itself, and only small k need preparation.
- ( ) n, always :: Only for k = 1.

## You prepare the answers for one fixed k. What does the table look like?
- ( ) One number per seat :: Seats with the same remainder belong to the same answer.
- ( ) One number for the whole k :: The answers differ for r = 0, 1, ..., k − 1.
- (x) k sums, one per remainder r :: Seat i belongs to the sum with r = i mod k.

## You prepare tables for all k up to a limit K. What does one "put" cost, and one question?
- (x) K table entries for the put, at most n / K jumps for the question :: With K = √n both are √n. A larger K makes the put dearer, a smaller K the question.
- ( ) One table entry for the put, n / K jumps for the question :: The seat belongs to one remainder in **each** table.
- ( ) K² entries for the put, one step for the question :: In each table only one entry changes.

# Brute
time: O(n / k) per question, O(n) for k = 1
space: O(n)
Jump through the row for each question. A put changes one number.

```python
def collect(coins, events):
    coins = coins[:]
    out = []
    for kind, a, b in events:
        if kind == "put":
            coins[a] += b
        else:
            total = 0
            for i in range(b, len(coins), a):
                total += coins[i]
            out.append(total)
    return out
```

# Optimal
time: O((n + q) · √n)
space: O(n)
Split by the size of k. For each k up to K, keep a table of sums per remainder. All tables together have about K²/2 entries. A put corrects one entry per table. Questions with a larger k jump, at most n / K seats. The slice `coins[r::k]` lets C do the jumping, so K can be chosen well below √n.

```python
def collect(coins, events):
    coins = coins[:]
    n = len(coins)
    K = int(n ** 0.5 / 4) + 1
    table = [None]                       # table[k][r]
    for k in range(1, K + 1):
        table.append([sum(coins[r::k]) for r in range(k)])
    out = []
    for kind, a, b in events:
        if kind == "put":
            coins[a] += b
            for k in range(1, K + 1):
                table[k][a % k] += b
        elif a <= K:
            out.append(table[a][b])
        else:
            out.append(sum(coins[b::a]))
    return out
```

# Idiomatic
time: O((n + q) · √n)
space: O(n + q)
If the events are known in advance, build tables only for the small k that are really asked for. Often these are few, and then a put is much cheaper.

```python
def collect(coins, events):
    coins = coins[:]
    limit = len(coins) ** 0.5
    small = {k for kind, k, _ in events
             if kind == "ask" and k <= limit}
    table = {k: [sum(coins[r::k]) for r in range(k)]
             for k in small}
    out = []
    for kind, a, b in events:
        if kind == "put":
            coins[a] += b
            for k, sums in table.items():
                sums[a % k] += b
        elif a in table:
            out.append(table[a][b])
        else:
            out.append(sum(coins[b::a]))
    return out
```

# Correctness
**Invariant.** After each event, `table[k][r]` is the sum of coins[i] over all i with i mod k = r, for every k up to K.

It holds after the preparation. A put on seat a changes the sum with r = a mod k in each table, by the same amount, and no other. Questions change nothing. The seats r, r + k, r + 2k, ... are exactly those with remainder r, since r < k. So both ways of answering give the same sum.

**Cost.** A put costs K steps. A question costs 1 step or at most n / K. For K near √n everything is O(√n).

# Wrong turns
- A running total per k for all k up to n. The tables would have n²/2 entries.
- A segment tree over the seats. The seats of a question are not neighbours, so almost no node lies completely inside.
- Updating only the table of the k asked for last. The other tables then hold old sums.

# Interview
- Why is the limit not exactly √n in the code? => A step in a table costs a Python operation, and a jump in a slice costs only a fraction of it. So fewer tables and longer slices are faster.
- What if there are no puts? => Compute each asked pair (k, r) once and remember it. For each k this costs at most n in total.
- Where else does this split appear? => Values that occur more than √n times: there are fewer than √n of them, so each may cost O(n). The rest have short lists.

# Edge cases
- One seat, k = 1, r = 0.
- k = 1: the sum of the whole row.
- k = n: a single seat.
- Several puts on the same seat.

# Bug
tag: stale-state
The tables are prepared once, but a put changes only the row. Questions with a small k then receive the sums from the beginning of the evening.

```python
def collect(coins, events):
    coins = coins[:]
    n = len(coins)
    K = int(n ** 0.5) + 1
    table = [None] + [[sum(coins[r::k]) for r in range(k)]
                      for k in range(1, K + 1)]
    out = []
    for kind, a, b in events:
        if kind == "put":
            coins[a] += b
        elif a <= K:
            out.append(table[a][b])
        else:
            out.append(sum(coins[b::a]))
    return out
```

# Tests
```tests
entry = "collect"
examples = [
    (([1, 2, 3, 4, 5], [("ask", 2, 0), ("put", 4, 10), ("ask", 2, 0), ("ask", 2, 1)]), [9, 19, 6], "seats 0, 2, 4, then again with 10 more coins, then seats 1 and 3"),
    (([5, 0, 7], [("ask", 1, 0), ("ask", 3, 2)]), [12, 7], "the whole row, then only seat 2"),
]
edges = [(([3], [("ask", 1, 0), ("put", 0, 1), ("ask", 1, 0)]), "single"), (([3, 4], []), "empty"), (([0, 0, 0, 0], [("ask", 3, 0)]), "zeros"), (([1, 1, 1, 1, 1, 1], [("put", 5, 2), ("ask", 6, 5), ("ask", 5, 0), ("ask", 1, 0)]), "boundary")]
def gen(rng):
    n = rng.randint(1, 12)
    events = []
    for _ in range(rng.randint(0, 8)):
        if rng.random() < 0.4:
            events.append(("put", rng.randrange(n), rng.randint(0, 9)))
        else:
            k = rng.randint(1, n)
            events.append(("ask", k, rng.randrange(k)))
    return ([rng.randint(0, 9) for _ in range(n)], events)
def big(rng, n):
    events = []
    for i in range(n // 4):
        if i % 4 == 0:
            events.append(("put", rng.randrange(n), rng.randint(0, 9)))
        else:
            k = rng.randint(1, 4)
            events.append(("ask", k, rng.randrange(k)))
    return ([rng.randint(0, 99) for _ in range(n)], events)
sizes = [2000, 8000, 24000]
```
