---
id: difference-arrays
claim: To change a whole range, record only where the change starts and where it stops.
minutes: 20
---
## say: Painting the same cells again and again
A hall has 12 lamps in a row. Orders arrive: "lamps 2 to 9, two steps brighter", "lamps 4 to 11, one step brighter".

The direct way touches every lamp in the range for every order. With 100,000 lamps and 100,000 orders, most of them wide, that is up to 10,000,000,000 updates.

But nobody reads a lamp until all orders are in. So the values in between are wasted work. What is the least you must write down per order?

## predict: Only the edges change
Brightness after one order: 0 0 2 2 2 2 0 0. Compare each lamp with the one before it. How many places show a change?

```python
lamps = [0, 0, 2, 2, 2, 2, 0, 0]
steps = [b - a for a, b in zip([0] + lamps, lamps)]
print(steps)
```

- ( ) [0, 0, 2, 2, 2, 2, 0, 0] :: That is the brightness itself, not the change from the lamp before.
- (x) [0, 0, 2, 0, 0, 0, -2, 0] :: Up by 2 where the range starts, down by 2 right after it ends. Everything between is 0.
- ( ) [0, 0, 2, 0, 0, -2, 0, 0] :: The last bright lamp is still bright. The drop belongs to the first lamp after the range.

## say: Two writes per order
The list of steps is called the **difference array**. A range update of any width changes two entries of it.

```python
diff[lo] += amount      # the change begins
diff[hi] -= amount      # first index after the range
```

To get the lamps back, add up the steps from the left. That running total is the prefix sum from [[prefix-sums]]. Differences and prefix sums undo each other.

## watch: Orders first, one sweep at the end
Watch `diff` while orders arrive, then the sweep.

```python
n = 6
orders = [(1, 4, 2), (2, 6, 1), (0, 2, 5)]  # lo, hi, amount
diff = [0] * (n + 1)
for lo, hi, amount in orders:
    diff[lo] += amount
    diff[hi] -= amount

lamps, level = [], 0
for i in range(n):
    level += diff[i]
    lamps.append(level)
print(lamps)
```

## key: What an entry means
`diff[i]` is how much the value jumps when you step from i − 1 to i.

A range update changes the jump into the range and the jump out of it. No jump inside the range changes, so nothing inside has to be touched.

## quiz: Why n + 1 entries?
The list has n lamps, but `diff` has n + 1 entries. When is the extra one needed?

- ( ) To hold the total brightness :: No entry of `diff` holds a total. The running sum at the end is where levels appear.
- ( ) To make the first lamp's jump come from 0 :: The first jump sits at index 0. That works without extra room.
- (x) When a range reaches the last lamp :: Then the drop lands at index n. Without the entry you need an `if`, or you get an IndexError.

## quiz: The cost
There are q orders and n lamps. What is the total time?

- ( ) O(q · n) :: That is the direct method, which touches each lamp in each range.
- (x) O(q + n) :: Two writes per order, then one sweep.
- ( ) O(q · log n) :: Nothing is halved. A cost like this belongs to a structure that also answers questions between the orders.

## order: Total weight on a lift
Each group `(people, start, stop)` rides from floor `start` to floor `stop` and gets off there. Return the largest number of people inside at once.

```python
def busiest(groups, floors):
    diff = [0] * (floors + 1)
    for people, start, stop in groups:
        diff[start] += people
        diff[stop] -= people
    inside = most = 0
    for change in diff:
        inside += change
        most = max(most, inside)
    return most
print(busiest([(2, 1, 5), (3, 3, 7), (4, 5, 6)], 8))
```

```distract
        diff[stop + 1] -= people
    most = max(diff)
```

## say: Inclusive or half-open?
In the lift, people who leave at floor 5 are not inside from 5 on. So the drop is at `stop`. That is a half-open range, like a Python slice.

In "lamps 2 to 9, both included", lamp 9 is still bright. The drop is at 10, which is `hi + 1`.

Most bugs with this technique are that one index. Decide by asking: **what is the first position that no longer feels this update?** That is where the subtraction goes.

## fix: Bookings, both ends included
Days are numbered from 1 to n. A booking `[first, last, rooms]` uses that many rooms on every day from first to last, **both included**. Return the rooms used on each day.

- hint: Test one booking `[1, 1, 5]` on 2 days. Which day loses its rooms?
- hint: Days start at 1, list indexes at 0. Write down the index of the first day after the booking.

```python
def rooms_used(bookings, n):
    diff = [0] * (n + 1)
    for first, last, rooms in bookings:
        diff[first - 1] += rooms
        diff[last - 1] -= rooms
    result, level = [], 0
    for i in range(n):
        level += diff[i]
        result.append(level)
    return result
```

```tests
entry = "rooms_used"
cases = [(([[1, 1, 5]], 2), [5, 0], "one day"), (([[1, 3, 4], [2, 2, 1], [3, 4, 6]], 4), [4, 5, 10, 6]), (([], 3), [0, 0, 0], "no bookings"), (([[3, 3, 4]], 3), [0, 0, 4], "last day")]
```

```solution
def rooms_used(bookings, n):
    diff = [0] * (n + 1)
    for first, last, rooms in bookings:
        diff[first - 1] += rooms
        diff[last] -= rooms
    result, level = [], 0
    for i in range(n):
        level += diff[i]
        result.append(level)
    return result
```

## write: Turning letters
A lock shows lowercase letters. Each order `[lo, hi, step]` turns the letters at indexes `lo` to `hi`, both included, by `step` places. Steps may be negative, and "z" turned by 1 becomes "a".

Return the final text. The text and the list of orders can both be 100,000 long.

- hint: Turning by 3 and then by 5 is turning by 8. So first find the total turn at each index.
- hint: The total turns are range updates read once at the end.
- hint: `chr((ord(ch) - 97 + turn) % 26 + 97)` turns one letter and wraps around.

```python
def turn_letters(text, orders):
    pass
```

```tests
entry = "turn_letters"
cases = [(("abc", [[0, 1, 1], [1, 2, 1]]), "bdd"), (("az", [[0, 1, 1]]), "ba", "wraps"), (("a", [[0, 0, -1]]), "z", "backwards"), (("quiet", []), "quiet", "no orders"), (("", []), "", "empty")]
def big(rng, n): return ("m" * n, [[rng.randint(0, n // 4), rng.randint(3 * n // 4, n - 1), rng.randint(-9, 9)] for _ in range(n)])
sizes = [1500, 4500, 13500]
```

```solution
def turn_letters(text, orders):
    diff = [0] * (len(text) + 1)
    for lo, hi, step in orders:
        diff[lo] += step
        diff[hi + 1] -= step
    out, turn = [], 0
    for ch, change in zip(text, diff):
        turn += change
        out.append(chr((ord(ch) - 97 + turn) % 26 + 97))
    return "".join(out)
```

## say: The edge of validity
The method is for **all updates first, all reading after**. If someone asks for lamp 5 between two orders, you must sweep up to 5 again. For mixed updates and questions, use [[fenwick]].

It also needs updates that add up. "Set lamps 2 to 9 to exactly 4" depends on the order of the updates, and adding steps loses that order.

And if positions run up to 1,000,000,000 with few orders, do not build the list. Keep the jumps in a dictionary and visit its keys in sorted order. That is the start of [[sweep-line]].

## recall: Why does a range update need only two writes in a difference array?
Each entry is the jump between neighbours. Adding a constant to a range changes only the jump into it and the jump out of it.

## recall: At which index do you subtract, for a range with both ends included?
At hi + 1, the first position that no longer feels the update. For a half-open range it is hi itself.

## recall: When is a difference array the wrong tool?
When questions come between updates, or when updates overwrite instead of add. Use a Fenwick or segment tree there.

## recall: How are difference arrays and prefix sums related?
They undo each other. The prefix sums of the difference array are the original values. Prefix sums make range questions cheap, differences make range updates cheap.
