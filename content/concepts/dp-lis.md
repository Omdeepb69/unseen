---
id: dp-lis
claim: For every length, only the smallest possible last value matters. One sorted list replaces the whole table.
minutes: 26
---
## say: Longest climb
A hiker writes down the height of every hut along a trail: `[4, 8, 2, 5, 3, 7, 6]`. She wants to sleep in as many huts as possible, going along the trail, each one **higher** than the last. She may skip huts.

This is the **longest increasing subsequence**: keep the order, skip what you like.

There are 2ⁿ selections. To extend one by a new hut, what must you remember about it? Only the height of its last hut, and how many huts it has.

## predict: Ending at each hut
`length[i]` is the longest climb that **ends** at hut `i`. The last decision is which hut came before. What is printed?

```python
h = [4, 8, 2, 5, 3, 7, 6]
length = []
for i, x in enumerate(h):
    before = [length[j] for j in range(i) if h[j] < x]
    length.append(1 + max(before, default=0))
print(length)
```

- ( ) [1, 2, 2, 2, 2, 3, 3] :: Hut 2 has height 2, lower than everything before it, so a climb ending there has length 1.
- (x) [1, 2, 1, 2, 2, 3, 3] :: Hut 5 (height 7) follows a climb of length 2, for example 4, 5 or 2, 3. So does hut 6.
- ( ) [1, 2, 1, 2, 1, 3, 2] :: Height 3 can follow height 2, so its value is 2. Then height 6 can follow it.

## quiz: Which cell is the answer?
You have filled `length`. What do you return?

- ( ) `length[-1]` :: That is the best climb ending at the last hut. For `[1, 2, 3, 0]` it would be 1.
- ( ) `sum(length)` :: The climbs overlap. Adding them has no meaning.
- (x) `max(length)` :: The sentence says "ending at i", so the best climb may end anywhere. This is the point from [[dp-1d]].

## say: What is wasted?
For every hut we search all earlier ones: O(n²). For 100,000 huts that is five billion comparisons.

Look at climbs of the **same length**. One ends at height 5, another at height 3. Which one would you rather extend?

Always the one ending at 3. Every hut that can follow 5 can also follow 3. So for each length we need to keep a single number: the **smallest last height** among all climbs of that length.

Call this list `tails`. `tails[0]` belongs to length 1, `tails[1]` to length 2, and so on.

## watch: The tails list
For each hut, find the first entry that is not smaller, and replace it. If there is none, append.

```python
def longest_climb(heights):
    tails = []
    for x in heights:
        i = 0
        while i < len(tails) and tails[i] < x:
            i += 1
        if i == len(tails):
            tails.append(x)          # a longer climb
        else:
            tails[i] = x             # same length, lower end
    return len(tails)

print(longest_climb([4, 8, 2, 5, 3, 7, 6]))
```

## key: Why tails stays sorted
A climb of length 4 contains a climb of length 3 that ends lower. So the smallest end for length 3 is below the smallest end for length 4.

`tails` is therefore strictly increasing, and [[binary-search]] finds the place in O(log n).

## predict: What is in the list?
After the whole trail has been read, what does `tails` contain?

```python
from bisect import bisect_left

tails = []
for x in [4, 8, 2, 5, 3, 7, 6, 1]:
    i = bisect_left(tails, x)
    if i == len(tails):
        tails.append(x)
    else:
        tails[i] = x
print(tails)
```

- ( ) [2, 3, 6] :: That was the state before the last hut. Height 1 replaces the smallest end for length 1.
- (x) [1, 3, 6] :: The length 3 is right, but 1, 3, 6 is not a climb on this trail: the hut with height 1 comes last. The entries belong to different climbs.
- ( ) [4, 5, 7] :: A valid climb, but the list stores the smallest ends, and lower ones turned up later.

## say: Why replacing is safe
Replacing `tails[i]` does not claim that the old climb continues with `x`. It says: "there is now a climb of length i + 1 that ends lower".

Is that true? All entries before position `i` are smaller than `x`, so some climb of length `i` ends below `x`. Append `x` to it, and you have length `i + 1` ending at `x`.

Can `x` do better than that? No. `tails[i]` was not smaller than `x`, and it was the lowest end for length i + 1. So no climb of that length could be extended by `x`.

So each step keeps the invariant: `tails[k]` is the smallest end of any climb of length k + 1 so far.

## order: The fast version
Put the lines in order.

```python
from bisect import bisect_left
def longest_climb(heights):
    tails = []
    for x in heights:
        i = bisect_left(tails, x)
        if i == len(tails):
            tails.append(x)
        else:
            tails[i] = x
    return len(tails)
print(longest_climb([4, 8, 2, 5, 3, 7, 6]))
```

```distract
            tails.insert(i, x)
    return max(tails)
```

## fix: Equal heights
The climb must be **strictly** increasing. For `[5, 5, 5]` the function returns 3 instead of 1. Repair it.

- hint: Where does `bisect_right` place a second 5, and where does `bisect_left` place it?
- hint: An equal height cannot extend the climb, so it must replace the equal entry, not go behind it.

```python
from bisect import bisect_right

def longest_climb(heights):
    tails = []
    for x in heights:
        i = bisect_right(tails, x)
        if i == len(tails):
            tails.append(x)
        else:
            tails[i] = x
    return len(tails)
```

```tests
entry = "longest_climb"
cases = [(([5, 5, 5],), 1, "all equal"), (([4, 8, 2, 5, 3, 7, 6],), 3), (([],), 0, "empty"), (([3, 2, 1],), 1, "falling"), (([1, 2, 2, 3],), 3), (([1, 2, 3, 4],), 4)]
```

```solution
from bisect import bisect_left

def longest_climb(heights):
    tails = []
    for x in heights:
        i = bisect_left(tails, x)
        if i == len(tails):
            tails.append(x)
        else:
            tails[i] = x
    return len(tails)
```

## quiz: "Never lower" instead of "always higher"
Now equal neighbours are allowed: the climb must never go down. What do you change?

- (x) Use `bisect_right` for the search :: An equal height may now extend the climb. `tails` is then sorted but may contain equal entries.
- ( ) Subtract 1 from every height first :: That moves all heights equally and changes no comparison.
- ( ) Sort the heights first :: The order along the trail is part of the question. After sorting, every trail would look like one long climb.

## run: Recovering the climb
`tails` is not the climb itself. Store indexes instead of heights, and for each hut remember which hut was the end of the next shorter climb. Then walk back as in [[dp-reconstruct]].

```python
from bisect import bisect_left

def climb(h):
    tails, ends, before = [], [], []
    for i, x in enumerate(h):
        k = bisect_left(tails, x)
        before.append(ends[k - 1] if k > 0 else -1)
        if k == len(tails):
            tails.append(x)
            ends.append(i)
        else:
            tails[k], ends[k] = x, i
    path, i = [], ends[-1] if ends else -1
    while i != -1:
        path.append(h[i])
        i = before[i]
    return path[::-1]

print(climb([4, 8, 2, 5, 3, 7, 6, 1]))
```

## say: Where it hides, and where it stops
Many questions become this one after a small change:

- **Pairs that must grow in both numbers:** sort by the first, then find the longest climb in the second.
- **Fewest removals until a list is sorted:** n minus the longest climb.

The fast version works because the last height alone decides what may follow, and lower is always better. If the next element must be a *multiple* of the last one, or the score is a **sum** instead of a length, no single best end per length exists. Then use the O(n²) table, or a range query structure.

## write: Up, then down
A row of posts should first rise strictly and then fall strictly. Posts may be removed, none may be moved. A row that only rises, only falls, or has a single post is fine too. Return the **fewest** posts to remove.

- hint: Fix the highest post. What do you need to know about the part to its left, and to its right?
- hint: `up[i]` is the longest rise ending at i. The longest fall starting at i is the same computation on the reversed list.
- hint: Post i is in both, so the kept row has `up[i] + down[i] - 1` posts. When a value is placed at position k of the tails list, its own `up` value is k + 1.

```python
def fewest_removed(posts):
    pass
```

```tests
entry = "fewest_removed"
cases = [(([2, 1, 1, 5, 6, 2, 3, 1],), 3), (([1, 3, 1],), 0), (([4, 4, 4],), 2, "all equal"), (([1, 2, 3],), 0, "only rising"), (([7],), 0, "one post"), (([5, 1, 5],), 1)]
def big(rng, n): return ([rng.randint(1, 10**6) for _ in range(n)],)
sizes = [500, 4000, 30000]
```

```solution
from bisect import bisect_left

def fewest_removed(posts):
    def rises(values):
        tails, up = [], []
        for x in values:
            k = bisect_left(tails, x)
            if k == len(tails):
                tails.append(x)
            else:
                tails[k] = x
            up.append(k + 1)
        return up

    up = rises(posts)
    down = rises(posts[::-1])[::-1]
    kept = max(a + b - 1 for a, b in zip(up, down))
    return len(posts) - kept
```

## recall: What does `tails[k]` mean in the fast longest increasing subsequence?
The smallest last value among all increasing subsequences of length k + 1 found so far. It is not an element of one particular solution.

## recall: Why is it enough to keep the smallest end for each length?
Anything that can follow a higher end can also follow a lower one, so the lower end is never worse.

## recall: Why is `tails` sorted?
Every subsequence of length k + 1 contains one of length k that ends lower. So the smallest ends grow with the length, which allows binary search.

## recall: `bisect_left` or `bisect_right`?
`bisect_left` for strictly increasing: an equal value replaces. `bisect_right` for "never decreasing": an equal value extends.

## recall: When does the tails method not apply?
When one best end per length does not exist, for example if each element must be a multiple of the last one, or if you maximise a sum of weights instead of a length.
