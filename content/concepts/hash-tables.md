---
id: hash-tables
claim: Compute from the key itself where it should be stored, and searching turns into calculating.
minutes: 32
---
## say: Finding without searching
A cloakroom with 10,000 coats. If they hang in order of arrival, finding yours means looking through them.

An array finds item i in one step, because the address can be **calculated**. But your key is not a small number. It is a name, a date, a pair of coordinates.

So the idea is: turn the key into a number, and use the number as the index. The dictionary has done this for you since [[dicts-sets]]. Here you build one.

## say: From key to index
A **hash function** turns a key into a whole number. The same key always gives the same number. Different keys should give numbers that look unrelated.

The number is usually huge, and the table has perhaps 8 places. The remainder brings it into range:

**index = hash(key) % size**

Python has `hash()` built in. For small whole numbers it returns the number itself, which makes examples easy to follow by hand.

## predict: Where do they go?
A table with 8 places. Where do these four keys land?

```python
size = 8
print([key % size for key in [3, 11, 20, 8]])
```

- (x) [3, 3, 4, 0] :: 11 leaves a remainder of 3, so 3 and 11 want the same place.
- ( ) [3, 11, 20, 8] :: Without the remainder, 11 and 20 would lie outside the table.
- ( ) [3, 4, 4, 0] :: 11 = 8 + 3. The remainder is 3. Nobody has moved it on yet.

## say: Two keys, one place
When two different keys get the same index, it is a **collision**. You cannot avoid them. There are endlessly many possible keys and only a few places.

They come sooner than you might think. With 365 places, 23 random keys are enough for an even chance of a collision. This is the birthday problem.

So a hash table is not a method *without* collisions. It is a method that **handles** them well. There are two main ways:

- **Chaining**: each place holds a small list of entries, a *bucket*.
- **Open addressing**: each place holds one entry. If it is taken, look at another place.

## watch: Buckets
Keys with the same index share a bucket. A lookup calculates the bucket and compares only the entries inside it. Watch 3 and 11 meet.

```python
size = 4
buckets = [[] for _ in range(size)]
for key, value in [(3, "ann"), (11, "bo"), (4, "cy")]:
    buckets[key % size].append((key, value))

def get(key):
    for k, v in buckets[key % size]:
        if k == key:
            return v
    return None

print(get(11), get(7))
```

## quiz: Why store the key as well?
Each entry holds the key **and** the value. Why is the value alone not enough?

- ( ) To be able to sort the table later :: Nothing in a hash table needs an order.
- (x) Several keys can share a bucket, and only comparing keys tells them apart :: The hash says where to look. The comparison with `==` decides whether it is the right one.
- ( ) Because the hash cannot be computed twice :: It can be computed as often as you like, and it is always the same.

## fill: Store a pair
Write `put` for a table with buckets. If the key exists, replace its value. Otherwise add the pair. The judge looks at `buckets` afterwards.

- hint: The bucket is the one that a lookup would search.
- hint: Only after the whole bucket has been checked do you know that the key is new.

```python
def put(buckets, key, value):
    bucket = buckets[___]
    for i, (k, v) in enumerate(bucket):
        if k == key:
            bucket[i] = ___
            return
    bucket.append(___)
```

```tests
entry = "put"
inplace = 0
cases = [(([[], [], []], 4, "x"), [[], [(4, "x")], []]), (([[], [(4, "x")], []], 4, "y"), [[], [(4, "y")], []], "replace"), (([[], [(4, "x")], []], 7, "z"), [[], [(4, "x"), (7, "z")], []], "collision"), (([[(0, "a"), (3, "b")]], 3, "c"), [[(0, "a"), (3, "c")]], "one bucket")]
```

```solution
def put(buckets, key, value):
    bucket = buckets[hash(key) % len(buckets)]
    for i, (k, v) in enumerate(bucket):
        if k == key:
            bucket[i] = (key, value)
            return
    bucket.append((key, value))
```

## say: The load factor
With n entries in m places, there are n/m entries per place on average. This is the **load factor**.

If the keys spread well, a lookup compares about n/m entries. Keep this number below a constant, and a lookup costs O(1), however large n gets.

So when the table gets too full, build a **larger** one, about twice the size, and insert everything again. Every key gets a new index, because `% size` has changed.

That is O(n), but it happens rarely. It is the same bargain as with a growing list: amortized O(1) per insertion.

## key: Two conditions for O(1)
The keys must **spread** over the places, and the table must stay **roomy**.

If either fails, many keys share one place, and a lookup becomes a linear search: O(n).

## watch: Open addressing
No buckets this time. If the place is taken, try the next one, and wrap around at the end. Follow `i` for the key 19, which finds two places taken.

```python
slots = [None] * 8
for key in [3, 11, 6, 19]:
    i = key % 8
    while slots[i] is not None and slots[i] != key:
        i = (i + 1) % 8
    slots[i] = key
print(slots)
```

## say: How Python does it
Python's dictionary uses open addressing, with three refinements.

**It jumps instead of stepping.** Trying the direct neighbour builds long clusters. Python computes the next place from the old index and the *remaining digits* of the hash, so keys that collide once soon go separate ways.

**It stays at most two thirds full.** A new dictionary has 8 places and takes 5 entries. The sixth makes it grow.

**It keeps the order.** The table contains only small index numbers. The entries themselves lie in a separate array in the order of insertion. That is why a dictionary remembers its order. A `set` does not.

## fix: The broken trail
In open addressing a search follows the trail until it finds the key or an **empty** place. Now something is removed.

`remove` should make sure that all other keys can still be found. Setting the place to `None` breaks the trail. Mark it with the word `"gone"` instead, which a search passes over.

- hint: Slots [8, 16, None, None]: 16 wanted place 0 and moved on to 1. Remove 8, then search for 16.
- hint: The search in this function must also be able to walk past `"gone"`. Does it?

```python
def remove(slots, key):
    i = key % len(slots)
    while slots[i] is not None:
        if slots[i] == key:
            slots[i] = None
            return
        i = (i + 1) % len(slots)
```

```tests
entry = "remove"
inplace = 0
cases = [(([8, 16, None, None], 8), ["gone", 16, None, None], "others on the trail"), (([8, 16, None, None], 16), [8, "gone", None, None]), ((["gone", 16, None, None], 16), ["gone", "gone", None, None], "past a mark"), (([None, 5, None, None], 9), [None, 5, None, None], "not there")]
```

```solution
def remove(slots, key):
    i = key % len(slots)
    while slots[i] is not None:
        if slots[i] == key:
            slots[i] = "gone"
            return
        i = (i + 1) % len(slots)
```

## lab: hash
Insert keys until the table grows, and watch where they move. Then insert 8, 16, 24 and 32, which all want slot 0, and search for 40. Count the looks and see what remains of O(1).

## run: Break the promise
Python's hash of a whole number is its remainder modulo 2⁶¹ − 1. So all multiples of that number have the hash 0. Compare normal keys with these.

```python
import time

def build(keys):
    start = time.perf_counter()
    table = {}
    for k in keys:
        table[k] = True
    return round((time.perf_counter() - start) * 1000, 1)

P = 2**61 - 1
for n in [500, 1000, 2000]:
    print(n, "normal", build(range(n)), "ms,",
          "all colliding", build([i * P for i in range(n)]), "ms")
```

## say: Average O(1), worst case O(n)
So "O(1)" for dictionaries is a statement about keys that spread. The worst case is O(n) per operation, and an opponent can produce it.

For text, Python defends itself: the hash of a string contains a random number chosen at each program start. Nobody can prepare colliding strings in advance. This is also the reason why the order of a set of strings can change from run to run.

In interviews, say "O(1) on average". If the worst case must be bounded, a balanced search tree guarantees O(log n).

## say: What may be a key?
A key must be **hashable**: its hash must never change as long as it is in the table. If a key changed after it was stored, its index would change too, and the entry would sit in a place where nobody looks.

So numbers, strings and tuples of such values are allowed. Lists, dictionaries and sets are not.

- Instead of a list use `tuple(a)`.
- Instead of a set use `frozenset(s)`.
- A position in a grid: the tuple `(row, col)`.

The second rule: **keys that are equal must have equal hashes.** Otherwise the search for an equal key would begin in the wrong place.

## predict: One key or three?
```python
d = {}
d[1] = "a"
d[1.0] = "b"
d[True] = "c"
print(d)
```

- ( ) {1: 'a', 1.0: 'b', True: 'c'} :: They look different, but `1 == 1.0 == True`, and equal keys have equal hashes.
- ( ) {True: 'c'} :: The value is replaced, but the key that was stored first remains.
- (x) {1: 'c'} :: One entry. Each assignment finds the equal key 1 and changes the value only.

## predict: A list as a key
```python
seen = set()
seen.add((1, 2))
seen.add([1, 2])
print(len(seen))
```

- ( ) 1 :: A list is not converted to a tuple by itself.
- (x) TypeError :: Lists can change, so they have no hash. Convert with `tuple(...)` first.
- ( ) 2 :: The second `add` never succeeds.

## order: Build a growing table
Build the function that moves all entries to a table with twice as many buckets. It prints the new buckets: 3 and 7 shared one before and now live apart.

```python
def grow(buckets):
    size = 2 * len(buckets)
    bigger = [[] for _ in range(size)]
    for bucket in buckets:
        for key in bucket:
            bigger[hash(key) % size].append(key)
    return bigger
print(grow([[4], [], [], [3, 7]]))
```

```distract
    bigger = [[]] * size
            bigger[hash(key) % len(buckets)].append(key)
```

## write: Count the steps
Insert the different whole numbers `keys` one after another into a table with `size` places, by open addressing: start at `key % size`, and move to the next place while it is taken. Return how many places were **looked at** in total, including the free one where each key ends up.

Then compare the same keys with a size of 10 and of 20. That is the load factor at work.

- hint: Each key looks at one place at least.
- hint: Count at the start of every look, not only when the place is taken.

```python
def looks(keys, size):
    pass
```

```tests
entry = "looks"
cases = [(([3, 11, 6, 19], 8), 7), (([1, 2, 3], 8), 3, "no collision"), (([], 4), 0, "empty"), (([0, 8, 16, 24], 8), 10, "all want place 0"), (([3, 7], 4), 3, "wraps around")]
```

```solution
def looks(keys, size):
    slots = [None] * size
    count = 0
    for key in keys:
        i = key % size
        count += 1
        while slots[i] is not None:
            i = (i + 1) % size
            count += 1
        slots[i] = key
    return count
```

## say: When not to use one
A hash table answers "is exactly this key here?". It cannot answer "which key is the next larger one?" or "all keys between 10 and 20". Neighbouring keys end up in unrelated places. For such questions, keep the data sorted or use a search tree.

It also needs room: several times the memory of a list with the same items. If the keys are small whole numbers from 0 to k, use a plain list with the key as the index. That is a hash table without collisions.

## recall: Why does every hash table have to handle collisions?
There are far more possible keys than places, so different keys must sometimes get the same index. With 365 places, 23 random keys already have an even chance.

## recall: What two conditions make a lookup O(1) on average?
The hash spreads the keys well, and the load factor stays below a constant because the table grows in time.

## recall: Why does growing a hash table mean inserting everything again?
The index is hash % size. With a new size, nearly every key gets a different index.

## recall: In open addressing, why must a removed place be marked and not set to empty?
A search stops at an empty place. Keys that moved past the removed one would no longer be found.

## recall: Why can a list not be a dictionary key?
It can change. Its hash would change too, and the entry could never be found again in its old place.

## recall: When is a dictionary the wrong structure although you look things up?
When you need order: the next larger key, the smallest key, or a range. Hashing destroys all neighbourhood.
