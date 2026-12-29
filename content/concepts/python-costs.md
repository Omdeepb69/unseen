---
id: python-costs
claim: One short line of Python can hide a loop over everything you own. Know which lines do.
minutes: 22
---
## say: One loop, or two?
This code removes repeated visitors from a list. It has one loop, so it looks like O(n).

```python
def unique(visitors):
    seen = []
    for v in visitors:
        if v not in seen:
            seen.append(v)
    return seen
```

With 1,000 different visitors it is instant. With 100,000 it takes minutes. There is a second loop, and it hides in two letters: `in`.

## run: Catch the hidden loop
Both functions do the same job. Compare how the times grow when n doubles.

```python
import time

def with_list(n):
    seen = []
    for v in range(n):
        if v not in seen:
            seen.append(v)

def with_set(n):
    seen = set()
    for v in range(n):
        if v not in seen:
            seen.add(v)

def ms(job, n):
    start = time.perf_counter()
    job(n)
    return round((time.perf_counter() - start) * 1000, 1)

for n in [500, 1000, 2000, 4000]:
    print(n, "list", ms(with_list, n), "set", ms(with_set, n))
```

## say: Why a list has to look
A list only knows its items by **position**. To answer `v in seen` it compares with position 0, then 1, then 2, until it finds a match or runs out. That is a loop with n rounds in the worst case.

A set or a dictionary computes the place from the value itself and looks there directly. On average that takes the same time for ten items as for ten million.

So `in` costs O(n) on a list, a tuple or a deque, and O(1) on average on a set, a dictionary or a `range` of whole numbers.

## predict: Count what `in` does
`contains` does what `in` does on a list, and counts its comparisons. How many are made in total?

```python
checks = 0

def contains(items, target):
    global checks
    for x in items:
        checks += 1
        if x == target:
            return True
    return False

names = [4, 8, 15, 16, 23, 42]
contains(names, 15)
contains(names, 99)
print(checks)
```

- ( ) 2 :: One question each, but each question is a loop.
- (x) 9 :: 15 is found at the third comparison. 99 is missing, so all 6 are checked.
- ( ) 12 :: The search for 15 stops early, it does not visit all 6.

## say: The price list for lists
For a list of n items:

- **O(1)**: `a[i]`, `a[i] = x`, `len(a)`, `a.append(x)`, `a.pop()`
- **O(n)**: `x in a`, `a.index(x)`, `a.count(x)`, `min(a)`, `max(a)`, `sum(a)`, `a.copy()`, `a == b`
- **O(n)**: `a.insert(0, x)`, `a.pop(0)`, `del a[0]`, because every later item moves one place
- **O(k)**: a slice `a[i:i + k]` copies k items
- **O(n log n)**: `a.sort()`, `sorted(a)`

`append` is O(1) *on average over many appends*. The reason has its own lesson.

## quiz: Which line is the expensive one?
`queue` is a list with 100,000 entries. Which line costs far more than the others?

- ( ) `queue.append(x)` :: Goes into the free place at the end. Nothing moves.
- ( ) `queue[50_000] = x` :: The address of any position is computed directly, first or middle.
- ( ) `queue.pop()` :: Removes the last item. Nothing has to move.
- (x) `queue.pop(0)` :: The 99,999 items behind it all move one place forward. In a loop that becomes O(n²).

## say: The price list for the others
**Dictionary and set**, on average: `d[k]`, `k in d`, `d[k] = v`, `del d[k]`, `s.add(x)` are O(1). Making one from n items is O(n). `a & b` costs the size of the smaller set.

**String**: `s[i]` and `len(s)` are O(1). `s + t`, `s[::-1]`, `s.replace(...)`, `s == t` are O(length).

**From the standard library**: `deque.popleft()` is O(1). `heapq.heappush` and `heappop` are O(log n). `bisect_left(a, x)` is O(log n) on a sorted list, but `insort` is O(n), because it still has to make room.

Hashing a string or a tuple reads all of it once. A key of length L costs O(L), not O(1).

## fill: Ask a set instead
Return the numbers from `wanted` that appear in `stock`, in the order of `wanted`. The loop is fine. The question inside it needs a better place to look.

- hint: Convert `stock` once, before the loop.
- hint: If you convert inside the loop, you copy all of `stock` on every round and gain nothing.

```python
def available(wanted, stock):
    lookup = ___
    return [w for w in wanted if w in ___]
```

```tests
entry = "available"
cases = [(([5, 1, 9], [1, 2, 3, 9]), [1, 9]), (([], [1]), [], "nothing wanted"), (([1], []), [], "empty stock"), (([2, 2], [2]), [2, 2], "asked twice")]
def big(rng, n): return (list(range(n)), list(range(n, 2 * n)))
sizes = [2000, 8000, 20000]
```

```solution
def available(wanted, stock):
    lookup = set(stock)
    return [w for w in wanted if w in lookup]
```

## predict: A slice is a copy
What does this print?

```python
a = [1, 2, 3, 4]
b = a[:]
c = a
b[0] = 100
c[1] = 200
print(a)
```

- ( ) [100, 200, 3, 4] :: `b` is a slice, so it is a new list. Changing it leaves `a` alone.
- ( ) [1, 2, 3, 4] :: `c = a` copies nothing. Both names point to the same list.
- (x) [1, 200, 3, 4] :: `a[:]` built a new list in O(n). `c = a` gave the old list a second name in O(1).

## key: Multiply by the hidden loop
The cost of a loop is the number of rounds times the cost of **one round**, including every loop hidden inside `in`, a slice, `min`, `sum`, `insert(0, ...)` or `sorted`.

## optimise: Three hidden loops
For every day, return the total sales of **that day and all days before it**. The code is correct and O(n²).

- hint: `sum(sales[:i + 1])` copies the start of the list and then adds it up. How much of that work was already done for the previous day?
- hint: Today's total is yesterday's total plus today's sales. Carry it in a variable.

```python
def running_total(sales):
    result = []
    for i in range(len(sales)):
        result = result + [sum(sales[:i + 1])]
    return result
```

```tests
entry = "running_total"
cases = [(([3, 1, 4],), [3, 4, 8]), (([],), [], "empty"), (([5],), [5], "single"), (([2, -2, 7],), [2, 0, 7], "a refund")]
def big(rng, n): return ([rng.randint(0, 50) for _ in range(n)],)
sizes = [4000, 12000, 30000]
```

```solution
def running_total(sales):
    result = []
    total = 0
    for x in sales:
        total += x
        result.append(total)
    return result
```

## order: Count first, ask later
Build a function that returns the first item that appears only once. Calling `items.count(x)` in the loop would be O(n²). Counting everything once keeps it O(n).

```python
from collections import Counter
def first_single(items):
    counts = Counter(items)
    for x in items:
        if counts[x] == 1:
            return x
    return None
print(first_single([4, 7, 4, 9, 7, 2]))
```

```distract
        if items.count(x) == 1:
        counts = Counter(items)
```

## write: Do they share anything?
Return `True` if the lists `a` and `b` have at least one item in common. The judge uses two lists of 20,000 items with nothing in common, so comparing every pair is too slow.

- hint: One of the lists can be turned into something that answers `in` quickly.
- hint: Sets have a method that asks precisely this question. Its opposite is `isdisjoint`.

```python
def share(a, b):
    pass
```

```tests
entry = "share"
cases = [(([1, 2, 3], [3, 4]), True), (([1, 2], [3, 4]), False), (([], [1]), False, "empty"), (([7], [7]), True, "single")]
def big(rng, n): return (list(range(0, 2 * n, 2)), list(range(1, 2 * n, 2)))
sizes = [2000, 8000, 20000]
```

```solution
def share(a, b):
    return not set(a).isdisjoint(b)
```

## say: Constant factors you can use
Loops written in C run far faster than loops written in Python. `sum(a)` is many times faster than adding in a `for` loop, although both are O(n). The same holds for `max`, `sorted`, `Counter(a)` and `"".join(parts)`.

Use them where they fit. But they do not repair a bad growth rate: `sum(...)` inside a loop over n items is still O(n²), and a larger input finds it.

Building a set has a price as well: O(n) time and several times the memory of the list. For a single question, `x in a` is the cheaper choice.

## recall: Why is `x in a_list` O(n) but `x in a_set` O(1) on average?
A list knows items only by position, so it compares one after another. A set computes the place to look from the value's hash.

## recall: Why is `a.pop(0)` slow and `a.pop()` fast?
After removing the first item, all others move one place forward, which is O(n). Removing the last moves nothing. Use a `deque` if you need to remove from the front.

## recall: You write `set(stock)` inside the loop condition. What goes wrong?
The set is rebuilt in every round, which costs O(n) each time. The program is O(n²) again. Build it once, before the loop.

## recall: What does a slice `a[i:j]` cost?
O(j − i) time and space, because it copies those items into a new list. Inside a loop or a recursion this often adds a hidden factor of n.

## recall: Is a dictionary lookup with a string key of length L really O(1)?
It does not depend on the number of entries, but the string has to be hashed and compared, which reads up to L characters.
