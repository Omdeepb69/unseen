---
id: fenwick
claim: Let the binary form of an index decide how much it sums. Then reading and updating both take log n steps.
minutes: 28
---
## say: Prefix sums that must change
A shop stores its sales per day. With [[prefix-sums]], the total of any period takes one subtraction.

Then someone corrects the sales of day 3. Every prefix from day 3 onwards is now wrong. With 100,000 days, one correction rewrites up to 100,000 numbers.

A plain list has the opposite problem: a correction is one write, but a total adds up to 100,000 numbers. If corrections and questions alternate, both are too slow.

## quiz: What do we want?
There are n days and n mixed operations, half corrections and half questions. Which costs do you pay in total?

- ( ) Plain list O(n), prefix sums O(n²) :: The list is fast only for corrections. Each question still adds up to n numbers.
- (x) Both O(n²) :: Each one is instant for one kind of operation and linear for the other. Half of n operations at n steps each is n² / 2.
- ( ) Both O(n log n) :: Nothing here takes log n steps yet. Reaching that is the goal of this lesson.

## say: A middle way
A plain cell covers 1 day. A prefix cell covers all days up to its own. Try something in between: let cells cover blocks of 1, 2, 4, 8, ... days.

How long should the block of cell `i` be? Count from 1 and look at `i` in binary. Take the **lowest bit that is set**:

- cell 5 is 101: lowest bit 1, so it covers day 5 alone
- cell 6 is 110: lowest bit 2, so it covers days 5 and 6
- cell 8 is 1000: lowest bit 8, so it covers days 1 to 8

Every cell `i` stores the sum of the last lowbit(i) days, ending at day `i`.

## predict: The lowest bit
In [[bits]] you met `i & -i`, which keeps only the lowest set bit. What does this print?

```python
print([i & -i for i in range(1, 9)])
```

- ( ) [1, 2, 3, 4, 5, 6, 7, 8] :: That would mean a block as long as the index: ordinary prefix sums.
- ( ) [1, 0, 1, 0, 1, 0, 1, 0] :: That is the *last* bit, `i & 1`. The lowest bit that is set can be 2, 4 or 8.
- (x) [1, 2, 1, 4, 1, 2, 1, 8] :: Odd numbers give 1. The more often you can halve a number, the longer its block.

## watch: Reading a prefix
To sum days 1 to 7, take cell 7 (day 7), then jump back over its block to cell 6 (days 5 and 6), then to cell 4 (days 1 to 4). Watch `i`.

```python
def prefix(tree, i):
    total = 0
    while i > 0:
        total += tree[i]
        i -= i & -i        # skip the block we took
    return total

# sales for days 1 to 8:  3 1 4 1 5 9 2 6
tree = [0, 3, 4, 4, 9, 5, 14, 2, 31]
print(prefix(tree, 7))
```

## quiz: Which cells?
13 is 1101 in binary. Which cells does `prefix(tree, 13)` read?

- (x) 13, 12, 8 :: 1101 loses its lowest bit and becomes 1100, then 1000, then 0. One cell per set bit.
- ( ) 13, 11, 7 :: That subtracts 2 and then 4. The rule removes bits that are set in the number itself.
- ( ) 8, 4, 1, with nothing else :: Those are the block *lengths* that are added. The cells are the places where the blocks end.
- ( ) All cells from 13 down to 1 :: That is the plain list. The blocks exist to avoid it.

## key: Two walks over the bits
**Read:** remove the lowest bit, `i -= i & -i`. The blocks you take are side by side and cover 1 to i exactly.

**Update:** add the lowest bit, `i += i & -i`. You visit exactly the cells whose block contains day i.

A number up to n has at most about log₂ n bits, so both walks are that short.

## say: Why the update finds every cell
Day 5 changes. Which blocks contain day 5?

Cell 5 does. Then 5 + 1 = 6, whose block is 5 to 6. Then 6 + 2 = 8, with block 1 to 8. Then 16, and so on.

Between 6 and 8 lies cell 7, with block 7 to 7, which does not contain day 5. In general, adding the lowest bit leads to the *next* index with a longer block that reaches back past where you are. Everything skipped has a block that starts after day i.

The lowest bit at least doubles with each step, so after at most about log₂ n steps you pass the end.

## order: Updating a day
Put the lines in order. The program adds 10 to day 3 and prints the cells.

```python
def add(tree, i, amount):
    while i < len(tree):
        tree[i] += amount
        i += i & -i
tree = [0] * 9
add(tree, 3, 10)
print(tree)
```

```distract
    while i > 0:
        i -= i & -i
```

## fill: Any period
Days are numbered from 1. Complete the total from day `a` to day `b`, both included, and the correction that **sets** a day to a new value.

- hint: Everything up to b, minus everything before a.
- hint: `add` changes a day *by* an amount. To set a value, add the difference between new and old.
- hint: The new value must also be remembered, or the next difference is wrong.

```python
class Sales:
    def __init__(self, n):
        self.tree = [0] * (n + 1)
        self.day = [0] * (n + 1)

    def _prefix(self, i):
        total = 0
        while i > 0:
            total += self.tree[i]
            i -= i & -i
        return total

    def set(self, i, value):
        change = ___
        self.day[i] = value
        while i < len(self.tree):
            self.tree[i] += change
            i += i & -i

    def total(self, a, b):
        return self._prefix(b) - self._prefix(___)
```

```tests
entry = "Sales"
kind = "class"
cases = [((["Sales", "set", "set", "total", "set", "total"], [[4], [2, 5], [3, 7], [2, 3], [2, 1], [1, 4]]), [None, None, None, 12, None, 8], "a day set twice"), ((["Sales", "set", "total", "total"], [[3], [1, 4], [1, 1], [2, 3]]), [None, None, 4, 0], "first day")]
```

```solution
class Sales:
    def __init__(self, n):
        self.tree = [0] * (n + 1)
        self.day = [0] * (n + 1)

    def _prefix(self, i):
        total = 0
        while i > 0:
            total += self.tree[i]
            i -= i & -i
        return total

    def set(self, i, value):
        change = value - self.day[i]
        self.day[i] = value
        while i < len(self.tree):
            self.tree[i] += change
            i += i & -i

    def total(self, a, b):
        return self._prefix(b) - self._prefix(a - 1)
```

## fix: The program that never ends
The caller counts positions from 0, as Python does. `add` runs for ever as soon as position 0 changes. Work out `0 & -0` and repair the function.

- hint: Zero has no set bit. What is `i += i & -i` when i is 0?
- hint: Keep 0-based positions outside and 1-based positions inside. Translate at the border.

```python
def prefix_after(values, changes, count):
    """Apply (position, amount) changes, then
    return the sum of the first `count` values."""
    tree = [0] * (len(values) + 1)

    def add(i, amount):
        while i < len(tree):
            tree[i] += amount
            i += i & -i

    for i, v in enumerate(values):
        add(i, v)
    for i, amount in changes:
        add(i, amount)
    total, i = 0, count
    while i > 0:
        total += tree[i]
        i -= i & -i
    return total
```

```tests
entry = "prefix_after"
cases = [(([3, 1, 4], [(0, 2)], 1), 5, "position 0"), (([3, 1, 4], [(2, 1)], 3), 9), (([3, 1, 4], [], 0), 0, "nothing summed"), (([7], [(0, -7)], 1), 0, "single")]
```

```solution
def prefix_after(values, changes, count):
    """Apply (position, amount) changes, then
    return the sum of the first `count` values."""
    tree = [0] * (len(values) + 1)

    def add(i, amount):
        i += 1                 # 0-based outside, 1-based inside
        while i < len(tree):
            tree[i] += amount
            i += i & -i

    for i, v in enumerate(values):
        add(i, v)
    for i, amount in changes:
        add(i, amount)
    total, i = 0, count
    while i > 0:
        total += tree[i]
        i -= i & -i
    return total
```

## lab: tree
Choose the Fenwick tree. Update position 5 and see which cells light up. Then read the prefix 7. The two walks meet in exactly one cell. Try other pairs: it is always one cell if the updated position lies inside the prefix, and none otherwise.

## say: The index can be a value
So far, the index was a day. It can also be a **value**. Then the tree counts how often each value has appeared, and `prefix(v)` answers: "how many numbers so far are at most v?"

Numbers can keep arriving, and the count stays correct at O(log n) each. That turns the structure into a ranking that grows.

If values are large or negative, replace each by its rank among the sorted distinct values first. See [[compression]].

## write: How disordered is the list?
`nums` contains each of the numbers 1 to n once. Count the pairs that stand in the wrong order, meaning a larger number somewhere before a smaller one.

For each number, ask how many *earlier* numbers are larger. Comparing all pairs is too slow for the large tests.

- hint: Go from left to right and record each number in a tree that is indexed by value.
- hint: Larger ones seen so far = all seen so far − those seen that are at most x.

```python
def disorder(nums):
    pass
```

```tests
entry = "disorder"
cases = [(([2, 4, 1, 3],), 3), (([1, 2, 3],), 0, "sorted"), (([3, 2, 1],), 3, "reversed"), (([],), 0, "empty"), (([1],), 0, "single")]
def big(rng, n):
    a = list(range(1, n + 1))
    rng.shuffle(a)
    return (a,)
sizes = [2000, 6000, 18000]
```

```solution
def disorder(nums):
    tree = [0] * (len(nums) + 1)
    pairs = 0
    for seen, x in enumerate(nums):
        at_most, i = 0, x
        while i > 0:
            at_most += tree[i]
            i -= i & -i
        pairs += seen - at_most
        i = x
        while i < len(tree):
            tree[i] += 1
            i += i & -i
    return pairs
```

## say: Limits, and what to use instead
A range is computed as one prefix **minus** another. So the operation must be reversible. Sums, counts and XOR are. A maximum is not: from the maximum of days 1 to 9 and of days 1 to 4 you cannot work out the maximum of days 5 to 9. For that, use [[segment-trees]].

If nothing ever changes, stay with [[prefix-sums]]: O(1) per question and less code.

What a Fenwick tree costs: one list of n + 1 numbers and about ten lines. It is the smallest structure that handles both changes and range sums.

## recall: What does cell i of a Fenwick tree store?
The sum of the last lowbit(i) values ending at position i, where lowbit(i) = i & −i is the lowest set bit of i.

## recall: Why does reading a prefix take at most about log₂ n steps?
Each step removes one set bit from i, and a number up to n has at most about log₂ n bits.

## recall: Why must Fenwick positions start at 1?
0 has no set bit, so i += i & −i leaves 0 unchanged and an update loops for ever. Translate 0-based positions by adding 1.

## recall: Why can a Fenwick tree give range sums but not range maximums in the usual way?
A range is a difference of two prefixes. Addition can be undone by subtraction. A maximum cannot be undone.

## recall: How do you use a Fenwick tree to count earlier numbers that are smaller than x?
Index the tree by value. Add 1 at each number as it arrives. The prefix up to x − 1 is the count. Compress large values to ranks first.
