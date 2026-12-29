---
id: dp-interval
claim: Choose the decision that splits a range into two parts that never touch again. Sometimes that is the last one.
minutes: 28
---
## say: Sawing a plank
A plank is 10 units long, with marks at 2, 4 and 7. The saw mill cuts at every mark. One cut costs the length of the piece being cut. In which order should you cut?

The set of cuts is fixed. Only the order is yours, and with 20 marks there are more than 10¹⁸ orders.

## predict: Does the order matter?
Two orders: from left to right, and starting with the middle mark.

```python
from bisect import bisect, insort

def price(length, order):
    ends, total = [0, length], 0
    for mark in order:
        k = bisect(ends, mark)
        total += ends[k] - ends[k - 1]
        insort(ends, mark)
    return total

print(price(10, [2, 4, 7]), price(10, [4, 2, 7]))
```

- ( ) 24 24 :: The first cut always costs 10. The later ones depend on how long the remaining pieces are.
- ( ) 30 30 :: Only the first cut goes through the full length. After that the pieces are shorter.
- (x) 24 20 :: Left to right: 10 + 8 + 6. Middle first: 10, then 4 for the left part and 6 for the right part.

## say: What does the first cut do?
Suppose the first cut is at 4. Now there are two planks: 0 to 4 and 4 to 10. They never touch again. Cuts on one have no effect on the cost of the other.

So the best total is

`10 + best(0 to 4) + best(4 to 10)`

And if you cut at 2 first? The same pattern. You do not know which first cut is best, so try all of them.

What appears in the recursion are always planks **between two marks**. That is the state: a range `(left, right)`. With n marks there are only about n²/2 ranges.

## watch: Ranges and splits
`marks` includes both ends of the plank. `mid` is the first cut inside the range.

```python
marks = [0, 2, 4, 7, 10]
memo = {}

def best(left, right):
    if right - left < 2:
        return 0                      # no mark inside
    if (left, right) not in memo:
        cheapest = float("inf")
        for mid in range(left + 1, right):
            parts = best(left, mid) + best(mid, right)
            cheapest = min(cheapest, parts)
        memo[left, right] = marks[right] - marks[left] + cheapest
    return memo[left, right]

print(best(0, 4))
```

## key: Interval DP
**State:** a range.

**Decision:** one position that splits the range into two **independent** parts.

**Order:** short ranges before long ones.

**Cost:** n² ranges × up to n splits = O(n³). That suits n up to a few hundred.

## quiz: Filling a table
`best[left][right]` reads `best[left][mid]` and `best[mid][right]` with mid strictly between them. Which loops are correct?

- ( ) left ascending, right ascending :: `best[mid][right]` has a larger left end, so its row would not be filled yet.
- (x) By width: narrow ranges before wide :: Both parts are strictly narrower than the whole. Left descending with right ascending also works.
- ( ) right descending, left ascending :: Then `best[left][mid]`, which ends earlier, would come too late.

## fill: The plank as a table
Fill in the loops and the split.

- hint: Neighbouring marks have no cut between them, so the smallest interesting width is 2.
- hint: A range of the given width that starts at `left` ends at `left + width`, which must be a valid index.
- hint: Add the length of the current piece once per range.

```python
def cut_cost(length, cuts):
    marks = [0] + sorted(cuts) + [length]
    n = len(marks)
    best = [[0] * n for _ in range(n)]
    for width in range(2, n):
        for left in range(___):
            right = left + width
            parts = min(___ for mid in range(left + 1, right))
            best[left][right] = parts + ___
    return best[0][n - 1]
```

```tests
entry = "cut_cost"
cases = [((10, [2, 4, 7]), 20), ((7, [1, 3, 4, 5]), 16), ((5, []), 0, "no cuts"), ((9, [4]), 9, "one cut"), ((9, [5, 6, 1, 4, 2]), 22, "unsorted")]
```

```solution
def cut_cost(length, cuts):
    marks = [0] + sorted(cuts) + [length]
    n = len(marks)
    best = [[0] * n for _ in range(n)]
    for width in range(2, n):
        for left in range(n - width):
            right = left + width
            parts = min(best[left][mid] + best[mid][right]
                        for mid in range(left + 1, right))
            best[left][right] = parts + marks[right] - marks[left]
    return best[0][n - 1]
```

## say: When the first step ruins the split
Now a different game. Cards lie in a row. Remove a card, and you earn something that depends on its **current neighbours**. Then the gap closes.

Try "which card is removed first?" The cards left and right of it become neighbours. The two sides now touch, so they influence each other. No independent parts.

Turn the question round: which card is removed **last**? While it is still there, it stands between the two sides like a wall. The left side never meets the right side. And when its turn comes, everything else in the range is gone, so its neighbours are known: the borders of the range.

## quiz: First or last?
For which task should you fix the **last** action in a range?

- ( ) Splitting a chocolate bar, where each break costs the length of the piece :: A break separates the parts for good, so the first action already gives independent parts.
- (x) Removing books from a row, where each costs the sum of its two neighbours :: After a removal the neighbours change. Only the last book of a range has neighbours you can name in advance.
- ( ) Neither matters, both always give the same recurrence :: With the first removal, the two sides touch and the state would have to describe both of them together.

## say: Ranges that shrink at the ends
Not every range problem has a split. Sometimes you take from one of the two **ends**, and a shorter range remains.

Two players take turns. Each takes the first or the last number of a row and adds it to their score. Both play as well as possible. By how much does the first player win?

Let `lead(i, j)` be the best lead for **whoever is to move** on the range i to j. If I take `row[i]`, my opponent moves on `(i + 1, j)` and gets the lead `lead(i + 1, j)`. For me that is a minus.

No split means constant work per range, so O(n²).

## order: The take-from-the-ends game
Put the lines in order.

```python
from functools import cache
def first_wins_by(row):
    @cache
    def lead(i, j):
        if i > j:
            return 0
        take_left = row[i] - lead(i + 1, j)
        take_right = row[j] - lead(i, j - 1)
        return max(take_left, take_right)
    return lead(0, len(row) - 1)
print(first_wins_by([3, 9, 1, 2]))
```

```distract
        take_left = row[i] + lead(i + 1, j)
        return take_left + take_right
```

## predict: The larger end
What if both players always take the larger end? For `[3, 9, 1, 2]`, with optimal play the first player wins by 7: take the 2, and the opponent must then uncover the 9. What does greedy play give?

```python
row, lead, sign = [3, 9, 1, 2], 0, 1
while row:
    k = 0 if row[0] >= row[-1] else -1
    lead += sign * row.pop(k)
    sign = -sign
print(lead)
```

- (x) -5 :: The first player takes 3, which uncovers the 9. Then 9, 2 and 1 follow: 3 − 9 + 2 − 1.
- ( ) 7 :: That is the result of looking ahead. The greedy first move uncovers the 9 for the opponent.
- ( ) 3 :: The 3 is only the first move. Three more moves follow.

## fix: The wrong wall
This computes the cheapest order of cuts top-down, but it never returns. The split lets a range call itself. Repair the range of `mid`.

- hint: What are the two parts if `mid` equals `left`?
- hint: The cut must lie strictly inside. Neither border may be chosen.

```python
from functools import cache

def cut_cost(length, cuts):
    marks = [0] + sorted(cuts) + [length]

    @cache
    def best(left, right):
        if right - left < 2:
            return 0
        parts = min(best(left, mid) + best(mid, right)
                    for mid in range(left, right))
        return parts + marks[right] - marks[left]

    return best(0, len(marks) - 1)
```

```tests
entry = "cut_cost"
cases = [((10, [2, 4, 7]), 20), ((5, []), 0, "no cuts"), ((9, [4]), 9, "one cut"), ((7, [1, 3, 4, 5]), 16)]
```

```solution
from functools import cache

def cut_cost(length, cuts):
    marks = [0] + sorted(cuts) + [length]

    @cache
    def best(left, right):
        if right - left < 2:
            return 0
        parts = min(best(left, mid) + best(mid, right)
                    for mid in range(left + 1, right))
        return parts + marks[right] - marks[left]

    return best(0, len(marks) - 1)
```

## write: Cutting a polygon into triangles
A convex polygon has a number at each corner, listed in order round the shape. Cut it into triangles along lines between corners. Each triangle costs the product of the numbers at its three corners. Return the smallest total cost.

For four corners there are two ways to cut, for ten corners there are 1,430.

- hint: Look at the side between the first and the last corner. It belongs to exactly one triangle. Which corners can be the third?
- hint: That triangle separates the polygon into two smaller ones, and each is again a range of corners.
- hint: `best(i, j)` is the least cost for the polygon with corners i to j. If j − i < 2 there is no triangle.

```python
def triangles(corners):
    pass
```

```tests
entry = "triangles"
cases = [(([1, 2, 3],), 6, "one triangle"), (([3, 7, 4, 5],), 144), (([1, 3, 1, 4, 1, 5],), 13), (([2, 2, 2, 2],), 16, "all equal"), (([5, 1, 5, 1],), 10)]
def big(rng, n): return ([rng.randint(1, 100) for _ in range(n)],)
sizes = [14, 40, 90]
```

```solution
def triangles(corners):
    n = len(corners)
    best = [[0] * n for _ in range(n)]
    for i in reversed(range(n - 2)):
        for j in range(i + 2, n):
            side = corners[i] * corners[j]
            best[i][j] = min(
                best[i][mid] + best[mid][j] + side * corners[mid]
                for mid in range(i + 1, j))
    return best[0][n - 1]
```

## recall: What must be true of the decision you pick in an interval DP?
It splits the range into parts that no longer influence each other.

## recall: When do you fix the last action instead of the first?
When removing something makes its neighbours touch. The item removed last separates both sides until the end, and its neighbours at that moment are the borders of the range.

## recall: What does an interval DP cost, and which n does it allow?
About n² ranges with up to n splits each: O(n³). That is fine for a few hundred items, not for thousands.

## recall: In which order are ranges filled?
Shorter ranges first, either by width or with the left end descending and the right end ascending.

## recall: In a two-player game on a range, why is the opponent's value subtracted?
The state means "best lead for whoever moves". After my move the opponent is that player, so their lead counts against me.
