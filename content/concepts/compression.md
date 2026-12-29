---
id: compression
claim: When only the order of numbers matters, replace a billion possible values by their ranks.
minutes: 22
---
## say: A billion cells for six numbers
Three trenches are dug along a road: from metre 5 to 900,000,000, from 40 to 1,000, and from 1,000 to 900,000,007. How deep is the most crowded place, if each trench counts as one layer?

A difference array ([[difference-arrays]]) would answer this with six additions and one pass. But the array needs 900,000,008 cells, about 7 GB in Python, and almost all of them stay 0.

Only five different positions occur: 5, 40, 1,000, 900,000,000 and 900,000,007. Why pay for the rest?

## predict: What survives?
The answers to "which is larger?" are kept when each value is replaced by its rank. What is printed?

```python
values = [900, 5, 70000, 5, 900]
order = sorted(set(values))
rank = {v: i for i, v in enumerate(order)}
print([rank[v] for v in values])
```

- ( ) [2, 0, 4, 1, 3] :: That gives equal values different ranks. The set removes copies first, so equal values stay equal.
- ( ) [3, 1, 5, 2, 4] :: Ranks from 1 to 5 without ties. Here they begin at 0, and there are only three different values.
- (x) [1, 0, 2, 0, 1] :: 5 is the smallest, then 900, then 70000. Equal values share a rank.

## key: What compression keeps and what it loses
Ranks keep every comparison: a < b exactly when rank(a) < rank(b), and equal stays equal.

Ranks **lose distances**. 5 and 900 are neighbours after compression. Whenever a length, a sum or a difference counts, go back to the original values.

## watch: Five positions instead of a billion
Each position gets its place in a sorted list. The difference array has one cell per place.

```python
trenches = [(5, 900_000_000), (40, 1000), (1000, 900_000_007)]

xs = sorted({x for t in trenches for x in t})
place = {x: i for i, x in enumerate(xs)}

change = [0] * len(xs)
for start, end in trenches:
    change[place[start]] += 1
    change[place[end]] -= 1

depth = deepest = 0
for c in change:
    depth += c
    deepest = max(deepest, depth)
print(len(xs), deepest)
```

## quiz: What does one cell stand for now?
In the example, `xs` is `[5, 40, 1000, 900000000, 900000007]`. What does the depth at place 1 describe?

- ( ) The road at metre 40 only :: Metre 41 has the same depth, and it has no cell of its own.
- (x) The road from metre 40 up to metre 1000 :: Nothing begins or ends in between, so the depth is constant there. The cell stands for the whole stretch.
- ( ) The road at metre 1 :: Place 1 is a rank. The metre it belongs to is `xs[1]`.

## order: Total length covered
Lengths need the original values. Put the lines in order. `xs[i + 1] - xs[i]` is the real width of place `i`.

```python
trenches = [(10, 500), (300, 900), (2000, 2050)]
xs = sorted({x for t in trenches for x in t})
place = {x: i for i, x in enumerate(xs)}
change = [0] * len(xs)
for start, end in trenches:
    change[place[start]] += 1
    change[place[end]] -= 1
depth = total = 0
for i in range(len(xs) - 1):
    depth += change[i]
    if depth > 0:
        total += xs[i + 1] - xs[i]
print(total)
```

```distract
        total += 1
        total += place[xs[i + 1]] - place[xs[i]]
```

## say: Dictionary or binary search?
There are two ways to find the rank of a value.

- `rank[v]` with a dictionary: O(1), but only for values that were in the list.
- `bisect_left(order, v)`: O(log n), and it also works for a value that was not there. It gives the number of smaller values.

If queries mention positions that are not in the data, either use `bisect`, or add the query positions to the list before you sort. That second way needs all queries in advance.

## predict: A question between the values
The value 50 does not occur in the data. What is printed?

```python
from bisect import bisect_left, bisect_right

order = [10, 20, 40, 80]
print(bisect_left(order, 50), bisect_right(order, 40))
```

- (x) 3 3 :: Below 50 there are three values. bisect_right counts the values up to and including 40, also three.
- ( ) 2 3 :: Three values are smaller than 50, so the first number is 3.
- ( ) 3 2 :: 2 would be bisect_left(order, 40), the number of values strictly below 40.

## fix: When both ends belong
The function should return the largest number of closed intervals that share a point: both ends belong to the interval. For `[(1, 3), (3, 5)]` the answer is 2, at the point 3. It returns 1.

- hint: At which position does a closed interval stop covering? At its end, or after it?
- hint: With whole numbers, the first free position is end + 1.
- hint: That position must also be part of the sorted list of positions.

```python
def most_shared(intervals):
    xs = sorted({x for s, e in intervals for x in (s, e)})
    place = {x: i for i, x in enumerate(xs)}
    change = [0] * len(xs)
    for s, e in intervals:
        change[place[s]] += 1
        change[place[e]] -= 1
    depth = most = 0
    for c in change:
        depth += c
        most = max(most, depth)
    return most
```

```tests
entry = "most_shared"
cases = [(([(1, 3), (3, 5)],), 2, "sharing one point"), (([(1, 2), (3, 4)],), 1, "neighbours"), (([(7, 7)],), 1, "a single point"), (([],), 0, "empty"), (([(1, 1000000000), (5, 6), (6, 9)],), 3, "far apart")]
```

```solution
def most_shared(intervals):
    xs = sorted({x for s, e in intervals for x in (s, e + 1)})
    place = {x: i for i, x in enumerate(xs)}
    change = [0] * len(xs)
    for s, e in intervals:
        change[place[s]] += 1
        change[place[e + 1]] -= 1
    depth = most = 0
    for c in change:
        depth += c
        most = max(most, depth)
    return most
```

## write: Medals by rank
Return a list with the place of each score. The highest score has place 1. Equal scores share a place, and the next lower score gets the next number, without a gap: scores `[50, 90, 90, 20]` give `[2, 1, 1, 3]`.

- hint: Remove the copies first, then sort from high to low.
- hint: Build a dictionary from score to place, starting at 1.

```python
def places(scores):
    pass
```

```tests
entry = "places"
cases = [(([50, 90, 90, 20],), [2, 1, 1, 3]), (([],), [], "empty"), (([7, 7, 7],), [1, 1, 1], "all equal"), (([-5, 10**9, 0],), [3, 1, 2], "far apart"), (([1],), [1], "single")]
def big(rng, n): return ([rng.randint(-10**9, 10**9) for _ in range(n)],)
sizes = [2000, 6000, 18000]
```

```solution
def places(scores):
    order = sorted(set(scores), reverse=True)
    place = {s: i for i, s in enumerate(order, 1)}
    return [place[s] for s in scores]
```

## say: Where it leads
Compression turns "values up to 1,000,000,000" into "values up to n". Everything that needs an array over the values becomes possible: counting tables, difference arrays, and later tree structures over ranks.

It works in two dimensions as well. Compress the x and the y coordinates separately. With n rectangles you get a grid of at most 2n × 2n cells, and each cell stands for a block of equal content.

For one dimension you may not need it at all: sorting the events and sweeping over them ([[sweep-line]]) does the same work.

## recall: What does coordinate compression preserve, and what does it destroy?
It preserves order and equality. It destroys distances, so lengths and sums must use the original values.

## recall: After compression, what does cell i of a difference array stand for?
For the whole stretch from xs[i] up to xs[i + 1]. Nothing begins or ends inside it, so the value is constant there.

## recall: When is `bisect_left` better than a rank dictionary?
When you ask about values that are not in the data. It returns how many values are smaller, while the dictionary has no entry.

## recall: Closed whole-number intervals (s, e): which positions go into the compressed list?
s and e + 1. The interval stops covering after e, and that position needs a place of its own.

## recall: n rectangles with coordinates up to a billion. How large is the compressed grid?
At most 2n different x values and 2n different y values, so at most 4n² cells, whatever the coordinates are.
