---
id: dp-knapsack
claim: Fill capacities downwards and each item is used at most once. Fill them upwards and it can be used again.
minutes: 28
---
## say: Packing for the mountain
Your pack holds 10 kg. Each item has a weight and a value, and you take it or leave it:

- tent: 6 kg, value 30
- stove: 5 kg, value 20
- rope: 5 kg, value 20

Taking the item with the best value per kilogram first is tempting. The tent gives 5 per kg, the others 4.

## predict: Best value per kilogram
What does this greedy packing reach?

```python
items = [(6, 30), (5, 20), (5, 20)]
room, value = 10, 0
for w, v in sorted(items, key=lambda x: -x[1] / x[0]):
    if w <= room:
        room -= w
        value += v
print(value, room)
```

- ( ) 40 0 :: That is the best packing, stove and rope. The greedy rule takes the tent first and never gets there.
- (x) 30 4 :: After the tent only 4 kg are free, and nothing fits. The unused room is what the ratio did not see.
- ( ) 50 -1 :: Tent and stove weigh 11 kg together. The check `w <= room` prevents that.

## say: Find the state
Decide about the items one at a time. After some decisions, what must you remember?

Not which items you took. Two pasts that have used the same weight can take the same items from here on. So the state is: **how many items have been considered**, and **how much room is left**.

`best(i, room)` is the highest value from the first `i` items with at most `room` kilograms.

The last decision concerns item `i`:

- leave it: `best(i - 1, room)`
- take it, if it fits: `value + best(i - 1, room - weight)`

There are 2ⁿ packings, but only n × (capacity + 1) states.

## watch: One row per item
Follow one row per item. Each cell looks into the row above: straight up, and up and to the left by the item's weight.

```python
items = [(2, 3), (3, 4), (4, 6)]
capacity = 6
table = [[0] * (capacity + 1)]
for w, v in items:
    above = table[-1]
    row = above[:]
    for room in range(w, capacity + 1):
        row[room] = max(above[room], v + above[room - w])
    table.append(row)

for row in table:
    print(row)
```

## predict: The direction decides
One row is enough, as in [[dp-space]]. Here is a single item: weight 2, value 5, capacity 6. The same update runs once in each direction.

```python
down = [0] * 7
for room in range(6, 1, -1):
    down[room] = max(down[room], 5 + down[room - 2])
up = [0] * 7
for room in range(2, 7):
    up[room] = max(up[room], 5 + up[room - 2])
print(down[6], up[6])
```

- ( ) 5 5 :: Going up, cell 4 reads cell 2, which already contains the item. So it is packed a second time.
- ( ) 15 5 :: The other way round. Going down, the smaller cells are still untouched when they are read.
- (x) 5 15 :: Down reads old cells, without this item: one copy. Up reads new cells, which may contain it: three copies fit into 6.

## key: Old or new cell
`best[room - w]` read **before** its update means "without this item": each item at most once.

Read **after** its update it means "possibly with this item": as many copies as fit.

So: capacities **down** for single items, **up** for unlimited supply.

## order: Each item once
Assemble the one-row knapsack.

```python
def pack(items, capacity):
    best = [0] * (capacity + 1)
    for weight, value in items:
        for room in range(capacity, weight - 1, -1):
            take = value + best[room - weight]
            best[room] = max(best[room], take)
    return best[capacity]
print(pack([(6, 30), (5, 20), (5, 20)], 10))
```

```distract
        for room in range(weight, capacity + 1):
    return max(best) + capacity
```

## fix: One ticket, used twice
Each voucher may be used at most once. Return whether some of them add up to exactly `target`. For vouchers `[3, 5]` and target 6 the function says yes.

- hint: Which vouchers would make 6? How often does the 3 appear?
- hint: When cell 6 reads cell 3, has cell 3 already been changed by the same voucher?

```python
def exact(vouchers, target):
    reach = [True] + [False] * target
    for v in vouchers:
        for total in range(v, target + 1):
            if reach[total - v]:
                reach[total] = True
    return reach[target]
```

```tests
entry = "exact"
cases = [(([3, 5], 6), False, "one copy only"), (([3, 5, 1], 6), True), (([], 0), True, "nothing needed"), (([4], 8), False), (([2, 2, 2], 6), True, "three separate vouchers"), (([7], 3), False, "too large")]
```

```solution
def exact(vouchers, target):
    reach = [True] + [False] * target
    for v in vouchers:
        for total in range(target, v - 1, -1):
            if reach[total - v]:
                reach[total] = True
    return reach[target]
```

## say: One skeleton, many questions
The loops stay. What changes is what a cell holds and how the two options are combined:

- **Highest value:** `max`, start with 0.
- **Is an exact total possible:** `or`, start with `True` at 0.
- **How many ways:** `+`, start with 1 at 0.
- **Fewest items for an exact total:** `min`, start with 0 at 0 and infinity elsewhere.

"At most the capacity" and "exactly the capacity" differ only in the starting row. All zeros means that every amount of unused room is allowed. Zero at 0 and an impossible value elsewhere forces an exact fit.

## predict: Which loop is outside?
Ways to pay 3 with coins 1 and 2. The two versions swap the loops.

```python
a = [1, 0, 0, 0]
for coin in (1, 2):
    for total in range(coin, 4):
        a[total] += a[total - coin]
b = [1, 0, 0, 0]
for total in range(1, 4):
    for coin in (1, 2):
        if coin <= total:
            b[total] += b[total - coin]
print(a[3], b[3])
```

- (x) 2 3 :: Coins outside: 1+1+1 and 1+2, each combination once, since all 1s are placed before any 2. Totals outside: 1+2 and 2+1 count separately.
- ( ) 3 3 :: With coins outside, a 1 can never follow a 2, so 2+1 is not counted.
- ( ) 2 2 :: With totals outside, the last coin is chosen anew for every total. That counts orders.

## quiz: How large may the capacity be?
There are 40 items and the capacity is 1,000,000,000. Each item has a value between 1 and 50. What now?

- ( ) The usual table: 40 × 10⁹ cells is polynomial :: The time grows with the *size* of the capacity, not with its number of digits. 40 billion cells are out of reach.
- (x) Swap roles: least weight for each total value :: The table needs one dimension that is small. Total value is at most 40 × 50, so 40 × 2,000 steps are enough.
- ( ) Sort by value per weight and take greedily :: The first example of this lesson shows that this can miss the best packing.

## say: Bits as a row
For "which totals are reachable" each cell is one yes or no. Python integers can hold a whole row of them, one bit per total:

```python
reach = 1                      # only total 0
for w in (3, 5, 8):
    reach |= reach << w        # old totals, or plus w
print([t for t in range(17) if reach >> t & 1])
```

`reach << w` adds `w` to every reachable total at once. Because the shift reads the old number completely before the result is stored, each item is used once, with no loop direction to think about.

It is the same O(n · total) work, but done about 30 bits per machine step in C. In practice this is often a hundred times faster than a Python loop.

## lab: dp
Choose the knapsack and predict cells before they fill. For each cell, say which two cells it compares and which of the two wins.

## write: Weight and volume
A drone may carry at most `max_weight` and at most `max_volume`. Each parcel is `(weight, volume, value)` and can be taken once. Return the highest total value.

- hint: Two pasts are interchangeable only if they have the same weight left **and** the same volume left.
- hint: Use a table `best[weight][volume]`. Both must go downwards, so that every parcel is used once.
- hint: Take: `value + best[w - weight][v - volume]`. Leave: keep the cell as it is.

```python
def load(parcels, max_weight, max_volume):
    pass
```

```tests
entry = "load"
cases = [(([(2, 3, 10), (3, 2, 11), (4, 4, 15)], 5, 5), 21), (([(2, 3, 10), (3, 2, 11), (4, 4, 15)], 5, 4), 15, "volume is the limit"), (([], 5, 5), 0, "no parcels"), (([(1, 1, 4)], 9, 9), 4, "one copy only"), (([(6, 1, 9)], 5, 5), 0, "too heavy")]
def big(rng, n): return ([(rng.randint(1, 9), rng.randint(1, 9), rng.randint(1, 99)) for _ in range(n)], n, n)
sizes = [15, 40, 90]
```

```solution
def load(parcels, max_weight, max_volume):
    best = [[0] * (max_volume + 1) for _ in range(max_weight + 1)]
    for weight, volume, value in parcels:
        for w in range(max_weight, weight - 1, -1):
            row, source = best[w], best[w - weight]
            for v in range(max_volume, volume - 1, -1):
                take = value + source[v - volume]
                if take > row[v]:
                    row[v] = take
    return best[max_weight][max_volume]
```

## recall: Why does a one-row knapsack for single items loop the capacity downwards?
Then `best[room - weight]` has not been updated for this item yet, so it means "without this item" and no item is used twice.

## recall: Coins outside or totals outside: what does each count?
Coins outside counts combinations, because the coins are placed in a fixed order. Totals outside counts ordered sequences.

## recall: Why is a knapsack with capacity 10⁹ a problem although O(n · W) looks polynomial?
The time grows with the value of W, not with its length in digits. Use a table over total value if that is small, or another method.

## recall: How do you turn "at most the capacity" into "exactly the capacity"?
Start with a valid value only at 0 and "impossible" in all other cells, so that no unused room is accepted.

## recall: What is a small example where taking the best value per weight fails?
Capacity 10 with (6 kg, 30) and two of (5 kg, 20). The ratio picks the first and reaches 30, but the other two give 40.
