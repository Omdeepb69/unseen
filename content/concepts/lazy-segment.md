---
id: lazy-segment
claim: Note a change on the largest blocks that fit, and pass it down only when someone looks inside.
minutes: 28
---
## say: One order, 50,000 changes
A cinema chain raises the price of seats 1,000 to 51,000 by 2. Later someone asks for the highest price between seats 40,000 and 60,000. Such orders and questions alternate all day.

A segment tree changes **one** value in O(log n) steps, see [[segment-trees]]. Changing 50,000 values that way costs 50,000 · log n. That is worse than a plain list.

But the order itself is short: "add 2 to this range". Must it really reach every seat today?

## say: Where you will need it
Range updates with range queries are rare in interviews. If they come up, a booking calendar for example, a sorted list of boundaries or a sweep is nearly always enough.

In contests this is one of the most used structures. If all updates come **before** all questions, you do not need it: mark the start and the end of each range, and build the values once with a running sum.

## predict: What does the parent need?
A node covers four seats with prices 3, 9, 4, 5. All four rise by 2. How do the maximum and the sum of the node change?

```python
seats = [3, 9, 4, 5]
top, total = max(seats), sum(seats)
seats = [x + 2 for x in seats]
print(max(seats) - top, sum(seats) - total)
```

- ( ) 2 2 :: The sum receives 2 from each of the four seats.
- ( ) 8 8 :: The largest value itself rises by 2 only.
- (x) 2 8 :: The maximum moves by x, the sum by x · length. Both follow without looking at a single seat.

## say: A debt note
So a node that lies **completely inside** the updated range can fix its own result in O(1). For its children it leaves a note: "everything below me still has to receive +2".

This note is the **lazy tag**. If nobody ever looks below the node, the work is never done.

An update touches the same O(log n) blocks as a query. They together make up the range, and each gets a corrected value and a note.

## say: Paying when someone looks
A later query may need only a part of a tagged block. Its children have stale values. So before you go down, **push** the note:

- Give the tag to both children: correct their values, and add it to their own tags.
- Clear the tag of the node.

This is O(1) per visited node, and queries visit O(log n) nodes. Every value you read on the way is up to date.

## watch: Add on a range, ask for the maximum
Four seats. Watch `tag[1]` appear in the first update and move down when the second operation enters node 1.

```python
top = [0] * 8
tag = [0] * 8

def add(node, lo, hi, left, right, x):
    if right <= lo or hi <= left:
        return
    if left <= lo and hi <= right:
        top[node] += x               # correct me
        tag[node] += x               # owe the children
        return
    for child in (2 * node, 2 * node + 1):
        top[child] += tag[node]      # push the note
        tag[child] += tag[node]
    tag[node] = 0
    mid = (lo + hi) // 2
    add(2 * node, lo, mid, left, right, x)
    add(2 * node + 1, mid, hi, left, right, x)
    top[node] = max(top[2 * node], top[2 * node + 1])

add(1, 0, 4, 0, 4, 2)
add(1, 0, 4, 1, 2, 5)
print(top, tag)
```

## quiz: Which value may be read?
A node has a tag that has not been pushed. Which numbers in the tree are correct?

- (x) The node's own value; those of its children are stale :: The tag was applied to the node when it was written. It is a debt towards the children only.
- ( ) The children's values; the node's own is stale :: It is the other way round. The update stopped at the node and never saw the children.
- ( ) Neither, until the tag is pushed :: Then even a query for exactly this block would have to go down.

## key: The invariant
A node's value is correct if you add the tags of all nodes **above** it. Its own tag is already included.

So on the way down, push before you read a child. On the way up, recompute the value from the two children.

## fill: Push
`total` holds sums here, not maxima. Fill the blanks of `push`, which hands a pending "+x to everyone" to both children.

- hint: How much does a sum grow if each of `half` elements grows by x?
- hint: A child may already owe something to its own children. Do not overwrite that.

```python
def run(n, ops):
    """n is a power of two; ops: ("add", l, r, x) or ("sum", l, r)"""
    total, tag = [0] * (2 * n), [0] * (2 * n)

    def push(node, half):
        x = tag[node]
        for child in (2 * node, 2 * node + 1):
            total[child] += ___
            tag[child] ___ x
        tag[node] = 0

    def visit(node, lo, hi, l, r, x):
        if r <= lo or hi <= l:
            return 0
        if l <= lo and hi <= r:
            total[node] += x * (hi - lo)
            tag[node] += x
            return total[node]
        mid = (lo + hi) // 2
        push(node, mid - lo)
        got = visit(2 * node, lo, mid, l, r, x)
        got += visit(2 * node + 1, mid, hi, l, r, x)
        total[node] = total[2 * node] + total[2 * node + 1]
        return got

    out = []
    for kind, l, r, *x in ops:
        got = visit(1, 0, n, l, r, x[0] if x else 0)
        if kind == "sum":
            out.append(got)
    return out
```

```tests
entry = "run"
cases = [((4, [("add", 0, 4, 2), ("sum", 1, 3), ("add", 1, 2, 5), ("sum", 0, 2), ("sum", 1, 2)]), [4, 9, 7]), ((8, [("add", 0, 8, 1), ("add", 0, 4, 10), ("sum", 0, 1), ("sum", 3, 5)]), [11, 12], "two notes on one path"), ((1, [("add", 0, 1, 3), ("sum", 0, 1)]), [3], "one element")]
```

```solution
def run(n, ops):
    """n is a power of two; ops: ("add", l, r, x) or ("sum", l, r)"""
    total, tag = [0] * (2 * n), [0] * (2 * n)

    def push(node, half):
        x = tag[node]
        for child in (2 * node, 2 * node + 1):
            total[child] += x * half
            tag[child] += x
        tag[node] = 0

    def visit(node, lo, hi, l, r, x):
        if r <= lo or hi <= l:
            return 0
        if l <= lo and hi <= r:
            total[node] += x * (hi - lo)
            tag[node] += x
            return total[node]
        mid = (lo + hi) // 2
        push(node, mid - lo)
        got = visit(2 * node, lo, mid, l, r, x)
        got += visit(2 * node + 1, mid, hi, l, r, x)
        total[node] = total[2 * node] + total[2 * node + 1]
        return got

    out = []
    for kind, l, r, *x in ops:
        got = visit(1, 0, n, l, r, x[0] if x else 0)
        if kind == "sum":
            out.append(got)
    return out
```

## say: Notes must combine
Two notes on one node have to become one. For "+2" then "+5" that is "+7". For "set all to 4" then "set all to 9" the later one wins.

With both kinds, order matters. A "set" deletes any earlier "add". An "add" after a "set" changes the value that is set. A useful form that covers both is **x → a·x + b**: set to 9 is (0, 9), add 5 is (1, 5). First (a, b), then (c, d), gives (c·a, c·b + d).

Three questions decide whether a lazy tree is possible:

1. Can a block's result be updated from the tag alone?
2. Can two tags be merged into one?
3. Can two blocks' results be joined?

## quiz: Which one does not work?
Every update has the form "for all i in the range". Which pair cannot use this lazy tag approach directly?

- ( ) Update: multiply by x. Query: sum :: The sum is multiplied by x as well, and tags multiply.
- (x) Update: replace each value v by v² + 1. Query: maximum of values that may be negative :: From the maximum alone you cannot tell the new maximum: −9 beats 3 after squaring.
- ( ) Update: set to x. Query: minimum :: The new minimum is x, and the later tag wins.

## say: Leaving the notes in place
For "add" and "maximum" there is a shorter version without push. A note stays where it was written for ever. The value of a node is then

`top[node] = tag[node] + max(top[left], top[right])`

A query adds the tags it passes on the way down. No child is ever corrected, so there is less to write and less to get wrong.

This works because additions can be done in any order. For "set" the order matters, so push is required.

## write: Highest price in a range
Return the answers to all `("max", l, r)` operations. `("add", l, r, x)` adds x to the seats l to r − 1. Prices start at 0, ranges are never empty and x may be negative.

Use either version. n is not always a power of two.

- hint: `mid = (lo + hi) // 2` works for any n, if you give the arrays 4 · n places.
- hint: Without push: after both recursive calls, `top[node] = tag[node] + max(children)`.
- hint: The query returns `tag[node] + max(results of the children)`, and minus infinity for a block outside the range.

```python
def prices(n, ops):
    pass
```

```tests
entry = "prices"
cases = [((5, [("add", 0, 4, 2), ("max", 0, 5), ("add", 2, 5, 3), ("max", 0, 2), ("max", 1, 5), ("max", 4, 5)]), [2, 2, 5, 3]), ((1, [("max", 0, 1), ("add", 0, 1, -4), ("max", 0, 1)]), [0, -4], "negative"), ((3, [("add", 0, 3, -5), ("add", 1, 2, 1), ("max", 0, 3), ("max", 0, 1)]), [-4, -5])]
def big(rng, n):
    ops = []
    for i in range(1200):
        l = rng.randint(0, n // 4)
        r = rng.randint(3 * n // 4, n)
        ops.append(("max", l, r) if i % 2 else ("add", l, r, rng.randint(-9, 9)))
    return (n, ops)
sizes = [2000, 10000, 50000]
```

```solution
def prices(n, ops):
    top, tag = [0] * (4 * n), [0] * (4 * n)

    def add(node, lo, hi, l, r, x):
        if r <= lo or hi <= l:
            return
        if l <= lo and hi <= r:
            top[node] += x
            tag[node] += x
            return
        mid = (lo + hi) // 2
        add(2 * node, lo, mid, l, r, x)
        add(2 * node + 1, mid, hi, l, r, x)
        below = max(top[2 * node], top[2 * node + 1])
        top[node] = tag[node] + below

    def ask(node, lo, hi, l, r):
        if r <= lo or hi <= l:
            return float("-inf")
        if l <= lo and hi <= r:
            return top[node]
        mid = (lo + hi) // 2
        return tag[node] + max(ask(2 * node, lo, mid, l, r),
                               ask(2 * node + 1, mid, hi, l, r))

    out = []
    for kind, l, r, *x in ops:
        if kind == "add":
            add(1, 0, n, l, r, x[0])
        else:
            out.append(ask(1, 0, n, l, r))
    return out
```

## say: Speed in Python
Each operation visits up to 4 · log₂ n nodes, and each visit is a Python function call. Count on 20 to 50 microseconds per operation for n = 100,000. So 100,000 operations take several seconds.

Cheaper options, in this order:

- All updates first: mark the range ends and take running sums.
- Only point queries: a range add is two point updates in a structure for prefix sums.
- n up to a few thousand: a plain list with slices.
- Otherwise blocks of about √n elements, whose inner loops run in C.

## recall: What does a lazy tag on a node mean?
The update has been applied to this node's own value, but its children have not received it yet.

## recall: Why does a range update cost only O(log n)?
The range is made of O(log n) complete blocks. Each is corrected in O(1) and gets a note, and nothing below them is touched.

## recall: When must a tag be pushed to the children?
Before you read or change anything below the node. Otherwise you would see stale values, or recompute the node from children that lack the update.

## recall: Which three things must be possible for a lazy segment tree?
Updating a block's result from the tag alone, merging two tags into one, and joining the results of two blocks.

## recall: When can range updates be done without a lazy tree?
If all updates come before all queries, mark the ends of the ranges and use one running sum. If only single positions are read, two point updates per range are enough.
