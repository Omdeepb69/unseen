---
id: sort-keys
claim: You never tell Python how to sort. You tell it what to compare, and the key carries every rule.
minutes: 22
---
## say: Sorted by what?
A results table must show the most points first. On equal points, the name that comes first in the alphabet is on top.

```python
[("Cem", 40), ("Ann", 52), ("Bo", 40)]
```

`sorted` on this list puts Ann, Bo, Cem in that order: by name. That is not the question. You need a way to say **what** should be compared, and what decides a tie.

## run: A key is a question about each item
`sorted(items, key=f)` calls `f` once for every item and sorts by the results. The items themselves come back unchanged.

Any function with one parameter will do, including built-in ones. Note that you pass `len`, not `len()`: the function itself, not its result.

```python
words = ["plum", "fig", "banana", "kiwi"]
print(sorted(words))
print(sorted(words, key=len))
print(sorted([4, -7, 2], key=abs))
print(sorted([4, -7, 2], reverse=True))
```

## say: Small functions without a name
Often the question is tiny: "give me the second part". A `lambda` is a function written in place. The part after the colon is what it returns.

```python
def points(row):
    return row[1]

sorted(table, key=points)
sorted(table, key=lambda row: row[1])
```

Both calls sort in the same way. Use `def` as soon as the rule needs a line of explanation.

## predict: By the second part
What does this print?

```python
table = [("Cem", 40), ("Ann", 52), ("Bo", 31)]
print(sorted(table, key=lambda row: row[1])[0])
```

- ( ) ('Ann', 52) :: Sorting goes from small to large unless you say otherwise. Ann ends up last.
- ( ) 31 :: The key is only used for comparing. The result contains the original items.
- (x) ('Bo', 31) :: The key picks the points, and 31 is the smallest. You get the whole row back, not the key.

## say: How tuples are compared
Python compares tuples like words in a dictionary: first parts first. Only if they are equal does it look at the second parts, and so on.

`(3, 9) < (4, 0)` is true, decided by 3 < 4. `(3, 9) < (3, 2)` is false, decided by the second part.

So one tuple can carry a rule **and** its tie-breaker:

```python
key=lambda row: (first_rule(row), tie_breaker(row))
```

## predict: Which comes first?
What does this print?

```python
print(sorted([(2, "b"), (1, "z"), (2, "a")]))
```

- (x) [(1, 'z'), (2, 'a'), (2, 'b')] :: 1 comes before 2. The two tuples starting with 2 are decided by their letters.
- ( ) [(2, 'a'), (2, 'b'), (1, 'z')] :: That sorts by the letter first. The first part always has priority.
- ( ) [(1, 'z'), (2, 'b'), (2, 'a')] :: That keeps the original order of the two twos. But the tuples are not equal, so their letters decide.

## run: One rule down, one rule up
Now the table from the start. Points must go **down** and names must go **up**. `reverse=True` would turn both around.

For numbers there is a trick: sort by the negative. The largest number has the smallest negative.

```python
table = [("Cem", 40), ("Ann", 52), ("Bo", 40)]
ranked = sorted(table, key=lambda row: (-row[1], row[0]))
for name, points in ranked:
    print(name, points)
```

## quiz: When the key ties completely
Two items have equal keys. In which order do they come out of `sorted`?

- ( ) In no particular order :: Some languages leave it open. Python promises more.
- (x) In the order they had in the input :: Python's sort is **stable**. You can sort by the less important rule first and by the more important rule second, and ties keep the first order.
- ( ) By comparing the whole items :: Only the keys are compared. The items are never looked at.

## run: Sorting twice
You cannot write `-name` for a string. When one rule on text goes down and another goes up, use stability: sort by the **tie-breaker first**, then by the main rule.

Here: price up, and on equal prices the names from Z to A.

```python
items = [("cup", 5), ("bowl", 3), ("plate", 5), ("spoon", 3)]
items.sort(key=lambda it: it[0], reverse=True)
items.sort(key=lambda it: it[1])
print(items)
```

## run: When there is no key
Sometimes you only know how to compare **two** items. Example: arrange numbers so that joining them gives the largest number. For 9 and 30, "930" beats "309", so 9 goes first.

Write a function that returns a negative number if x goes first, a positive one if y does, and 0 if it makes no difference. `cmp_to_key` turns it into a key. Read the result from left to right: 9534330.

```python
from functools import cmp_to_key

def compare(x, y):
    if x + y > y + x:
        return -1
    if x + y < y + x:
        return 1
    return 0

parts = ["3", "30", "34", "5", "9"]
parts.sort(key=cmp_to_key(compare))
print(parts)
```

## order: Nearest first
Sort places by their distance from position 10. On equal distance, the smaller position comes first.

```python
spots = [4, 13, 7, 21, 9]
def rule(p):
    distance = abs(p - 10)
    return (distance, p)
spots.sort(key=rule)
print(spots)
```

```distract
    return (p, distance)
spots = spots.sort(key=rule)
```

## fix: Shortest word first
The words should be sorted by length, and words of equal length alphabetically. For `["pear", "fig", "kiwi", "egg"]` the result should be `["egg", "fig", "kiwi", "pear"]`.

- hint: What decides between "fig" and "egg" in the current version?
- hint: The key may return more than one value.

```python
def tidy(words):
    return sorted(words, key=len)
```

```tests
entry = "tidy"
cases = [((["pear", "fig", "kiwi", "egg"],), ["egg", "fig", "kiwi", "pear"]), (([],), [], "empty"), ((["b", "a", "c"],), ["a", "b", "c"], "same length"), ((["aaa", "bb", "c"],), ["c", "bb", "aaa"])]
```

```solution
def tidy(words):
    return sorted(words, key=lambda w: (len(w), w))
```

## write: Which task next?
Each task is a tuple `(name, urgent, minutes)`, where `urgent` is `True` or `False`. Return the **names** in working order: urgent tasks first, then shorter ones first, then by name.

- hint: In a sort, False counts as 0 and True as 1. Which of the two comes first, and is that what you want?
- hint: The key has three parts. `not urgent` is False for the urgent ones.
- hint: Sort the tasks, then collect the names with a comprehension.

```python
def plan(tasks):
    pass
```

```tests
entry = "plan"
cases = [(([("mail", False, 5), ("bug", True, 60), ("call", True, 10)],), ["call", "bug", "mail"]), (([],), [], "nothing to do"), (([("b", False, 5), ("a", False, 5)],), ["a", "b"], "tie on everything but the name"), (([("x", False, 1), ("y", True, 90)],), ["y", "x"], "urgent beats short")]
```

```solution
def plan(tasks):
    ranked = sorted(tasks, key=lambda t: (not t[1], t[2], t[0]))
    return [t[0] for t in ranked]
```

## key: Put the rules in a tuple
Turn "first by A, then by B" into the key `(A, B)`. Negate a number to turn its direction.

Equal keys keep their input order, so nothing is random and sorting twice is safe.

## recall: Sort by points from high to low, then by name from A to Z. What is the key, and why not reverse=True?
For rows `(name, points)` it is `key=lambda r: (-r[1], r[0])`: negate the number, leave the name. `reverse=True` would turn both rules around.

## recall: What does it mean that Python's sort is stable, and how can you use it?
Items with equal keys keep their input order. So you can sort by the tie-breaker first and by the main rule afterwards.

## recall: How does Python compare (3, 9) with (3, 2)?
Part by part. The first parts are equal, so the second parts decide: 9 > 2, so the first tuple is larger.

## recall: When do you need cmp_to_key instead of a key?
When an item has no value of its own to sort by and you can only say which of two should come first, for example when joining numbers into the largest number.

## recall: What does list.sort() return, and what mistake follows from it?
None. It sorts in place. `items = items.sort()` therefore throws the list away.
