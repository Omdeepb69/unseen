---
id: dynamic-arrays
claim: A list keeps spare places at its end, and grows by a factor so that appending stays cheap.
minutes: 20
---
## say: Where does the next item go?
An array is a block of places without gaps. What lies directly behind it in memory? Probably something else that belongs to somebody else.

So when the block is full, `append` cannot put the new item behind it. It has to ask for a **new block**, copy everything over and give the old one back.

If every append did that, building a list of n items would cost 1 + 2 + ... + n copies. For 100,000 items that is 5 billion. But it is fast in practice. Something is going on.

## run: Watch the steps
`getsizeof` shows how much memory the list holds. It should grow by 8 bytes for each item. Does it?

```python
import sys

a = []
last = sys.getsizeof(a)
for i in range(60):
    a.append(i)
    size = sys.getsizeof(a)
    if size != last:
        places = (size - sys.getsizeof([])) // 8
        print("item", i + 1, "-> room for", places)
        last = size
```

## say: Length and capacity
The list has two numbers. The **length** is how many items are in it, and you see it with `len(a)`. The **capacity** is how many places the block has, and Python keeps it to itself.

While the length is below the capacity, `append` writes into a free place: O(1), nothing moves. Only when they are equal does it get a larger block.

In the output, the jumps get wider: 4, 8, 16, 24, 32, 40, 52, 64. The new block is always about **an eighth larger** than needed, plus a little for short lists.

## quiz: Why a factor?
A colleague suggests: "Always add 1,000 places. That is more generous than an eighth." What happens for a list of 10,000,000 items?

- ( ) It is faster, because it moves less often :: For short lists yes. An eighth of a large list is far more than 1,000 places.
- (x) It copies about 50 billion references in total :: 10,000 moves of 5,000,000 references on average. A fixed amount leads to O(n²).
- ( ) It is the same up to a constant :: Growth by a factor gives O(n) copies in total. A fixed step gives O(n²).

## say: The bill for all appends
You know the argument from [[amortized]]. With a factor of 2, moves cost 1 + 2 + 4 + ... which is less than 2n.

Python's factor of about 1.125 is smaller. The moves are 1/1.125 of each other going backwards, and that sum is about 9n. More copying, but less unused memory: at most about an eighth instead of up to a half.

Any factor above 1 gives O(1) amortized per append. The factor chooses the trade between **copying** and **wasted space**.

## watch: Build your own
A list of fixed `slots` plays the memory block. Watch `slots` get replaced when it is full, and the free places that appear.

```python
def grow(slots):
    bigger = [None] * (2 * len(slots))
    for i in range(len(slots)):
        bigger[i] = slots[i]
    return bigger

slots, length = [None], 0
for x in [7, 3, 9, 4, 1]:
    if length == len(slots):
        slots = grow(slots)
    slots[length] = x
    length += 1
print(slots, length)
```

## predict: Room after five
In this program, how many free places are left in the end?

```python
capacity, length = 1, 0
for _ in range(5):
    if length == capacity:
        capacity *= 2
    length += 1
print(capacity - length)
```

- ( ) 0 :: That happens after 4 items. The fifth item forces a move to 8 places.
- ( ) 1 :: The block does not grow by one place. It doubles.
- (x) 3 :: 1, 2, 4, 8. The fifth item sits in a block of 8.

## key: Spare room at one end
All spare places are at the **end**. So `append` and `pop()` are O(1), amortized, and anything at the front moves all items: O(n).

Length is what you use. Capacity is what you have.

## fill: Shrink, but not too early
When many items are removed, the block should get smaller. Halving it as soon as it is half empty causes a full move on every step if someone alternates between append and pop at the border.

Return the new capacity after a pop: halve it when the block is only **a quarter** full, never go below 1.

- hint: "A quarter full" compares length and capacity. Multiply instead of dividing to avoid rounding.
- hint: After halving, the block is half full. There is room to add and room to remove before the next move.

```python
def capacity_after_pop(length, capacity):
    if capacity > 1 and ___ <= capacity:
        return ___
    return capacity
```

```tests
entry = "capacity_after_pop"
cases = [((4, 16), 8, "a quarter full"), ((5, 16), 16, "slightly more"), ((8, 16), 16, "half full"), ((0, 1), 1, "never below 1"), ((0, 2), 1), ((1, 4), 2)]
```

```solution
def capacity_after_pop(length, capacity):
    if capacity > 1 and length * 4 <= capacity:
        return capacity // 2
    return capacity
```

## quiz: Two ways to add
`a` has a million items. What is the difference between these lines inside a loop?

```python
a = a + [x]
a.append(x)
```

- ( ) None, both add x at the end :: The resulting values are equal, the work is not.
- ( ) The first is faster because it needs no method call :: A method call costs far less than a microsecond. The first line does a million times more.
- (x) The first copies the whole list every time :: `a + [x]` builds a new list with a million and one references. In a loop that is O(n²). `append` uses the free place.

## fix: Changing while walking
Remove all numbers below `limit` from the list, in place. Some small numbers survive. Find out which ones and why.

- hint: Trace [1, 2, 9] with limit 5. Which index does the loop visit after removing the 1?
- hint: Removing moves the next item into the current place, but the loop goes on to the next index.
- hint: Instead of removing, collect what stays, then replace the content with `a[:] = ...`.

```python
def drop_small(a, limit):
    for x in a:
        if x < limit:
            a.remove(x)
```

```tests
entry = "drop_small"
inplace = 0
cases = [(([1, 2, 9], 5), [9], "two in a row"), (([9, 1, 8], 5), [9, 8]), (([], 5), [], "empty"), (([1, 1, 1], 5), [], "all go"), (([7, 8], 5), [7, 8], "none go")]
```

```solution
def drop_small(a, limit):
    a[:] = [x for x in a if x >= limit]
```

## order: Reserve in advance
If you know the final length, you can create all places at once and avoid every move. Build a program that stores the squares of 0 to 4 this way.

```python
n = 5
squares = [0] * n
for i in range(n):
    squares[i] = i * i
print(squares)
```

```distract
squares = []
    squares[n] = i * i
```

## write: Total copies for a growth rule
A list starts with `capacity` 1 and `length` 0. When it is full, the new capacity is `capacity + capacity // k + 1`. Return how many items are copied while appending `n` items.

Compare k = 1 with k = 8 for n = 100,000. How many copies per item is that?

- hint: Before each append, check whether the block is full. If so, add `length` to the count and enlarge.
- hint: The loop runs n times, and everything in it is constant work.

```python
def copies(n, k):
    pass
```

```tests
entry = "copies"
cases = [((0, 1), 0, "nothing"), ((1, 1), 0, "fits"), ((2, 1), 1), ((8, 1), 11), ((9, 8), 36, "small lists move often")]
```

```solution
def copies(n, k):
    capacity, length, count = 1, 0, 0
    for _ in range(n):
        if length == capacity:
            count += length
            capacity += capacity // k + 1
        length += 1
    return count
```

## say: What this means in daily use
`append`, `pop()` and `a[i]` are safe in any loop. `extend(b)` costs the length of b.

A comprehension is faster than a loop with `append`, by a constant factor. `[0] * n` is the fastest way to create a known length.

If you need cheap adding and removing at **both** ends, a list is the wrong tool. That is what `collections.deque` is for, and you will meet it with queues.

And if one slow append is unacceptable, for example in audio processing, reserve the places beforehand.

## recall: What is the difference between length and capacity?
Length is the number of items in the list. Capacity is the number of places in its memory block. Appending is instant while length is below capacity.

## recall: Why must a dynamic array grow by a factor and not by a fixed number of places?
With a factor the copies add up to O(n) over n appends. With a fixed step, moves come at regular intervals and grow larger, which adds up to O(n²).

## recall: What does a larger growth factor cost, and what does it save?
It wastes more unused memory and saves copying. Doubling may leave half of the block empty. CPython grows by about an eighth.

## recall: Why should a block shrink at a quarter full, not at half full?
After shrinking at half full it would be completely full, so alternating append and pop would trigger a full move each time.

## recall: What goes wrong when you remove items from a list while looping over it?
The following items move one place forward while the loop index advances, so the item after each removed one is skipped.
