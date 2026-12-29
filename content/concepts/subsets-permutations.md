---
id: subsets-permutations
claim: Three questions, one tree: does order matter, may items repeat, and how do you stop the same answer twice?
minutes: 26
---
## say: Three questions about the same friends
Ann, Ben and Cem are free tonight.

- Who comes along? Anyone from nobody to all three: 8 answers.
- Which two get the spare tickets? 3 answers.
- In which order do all three present? 6 answers.

These are **subsets**, **combinations** and **permutations**. The search is nearly the same each time. What changes is one line: which items may be chosen next.

## quiz: Which kind is it?
A lock opens when you press 4 **different** digits in the right sequence. What are you counting?

- ( ) Subsets of 10 digits :: Subsets have any size, and pressing order would not matter.
- ( ) Combinations of 4 out of 10 :: That treats 1-2-3-4 and 4-3-2-1 as the same. There are 210 of those.
- (x) Orders of 4 out of 10 :: The sequence matters and digits do not repeat: 10 × 9 × 8 × 7 = 5,040.

## watch: Subsets: in or out
Each item gets one yes-or-no decision, so three items give 2 × 2 × 2 leaves. Look at how deep the stack of calls becomes.

```python
def subsets(items):
    found, path = [], []

    def go(i):
        if i == len(items):
            found.append(path[:])
            return
        go(i + 1)               # leave items[i] out
        path.append(items[i])   # take it
        go(i + 1)
        path.pop()

    go(0)
    return found

print(subsets(["Ann", "Ben", "Cem"]))
```

## say: The other shape: what comes next?
You can also ask at every step "which item do I add **next**?" and try each one in a loop. Then every node of the tree is a finished subset, not only the leaves.

But this finds Ann-Ben and Ben-Ann, the same pair twice. The cure is a rule: **only add items that stand later in the list**. That is what the `start` index does. Every group now has exactly one way to be built, in list order.

## order: Combinations of size k
Put the lines in order. The loop looks only at items from `start` on.

```python
def combinations(items, k):
    found, path = [], []
    def go(start):
        if len(path) == k:
            found.append(path[:])
            return
        for i in range(start, len(items)):
            path.append(items[i])
            go(i + 1)
            path.pop()
    go(0)
    return found
print(combinations("ABCD", 2))
```

```distract
            go(start + 1)
        for i in range(len(items)):
```

## predict: A small change to one argument
Here the recursive call gets `i` instead of `i + 1`. How many results are there for size 2?

```python
items, k = [1, 2, 3], 2
found, path = [], []

def go(start):
    if len(path) == k:
        found.append(tuple(path))
        return
    for i in range(start, len(items)):
        path.append(items[i])
        go(i)
        path.pop()

go(0)
print(len(found))
```

- (x) 6 :: With `i` the same item may be chosen again: 11, 12, 13, 22, 23, 33. This is the form for coins and stamps with unlimited supply.
- ( ) 3 :: That is the count when every item is used at most once: 12, 13, 23.
- ( ) 9 :: That would include 21, 31 and 32 as well. `start` still forbids going back.

## key: One line decides
- **Subsets, combinations**: continue at `i + 1`. Never look back.
- **Items may repeat**: continue at `i`.
- **Permutations**: look at all items, and skip those marked as used.

`start` makes each group appear in one order only. `used` allows every order.

## fill: Every order
For permutations each place can take any item that is not yet in use. Fill in the two missing pieces.

- hint: Which items must be skipped in the loop?
- hint: The undo step has to reverse both changes, the list and the mark.

```python
def permutations(items):
    found, path = [], []
    used = [False] * len(items)

    def go():
        if len(path) == len(items):
            found.append(path[:])
            return
        for i, x in enumerate(items):
            if ___:
                continue
            used[i] = True
            path.append(x)
            go()
            path.pop()
            ___

    go()
    return found
```

```tests
entry = "permutations"
compare = "unordered"
cases = [(([1, 2, 3],), [[1, 2, 3], [1, 3, 2], [2, 1, 3], [2, 3, 1], [3, 1, 2], [3, 2, 1]]), (([7],), [ [7] ], "single"), (([],), [[]], "empty"), (([0, 5],), [[0, 5], [5, 0]], "two")]
```

```solution
def permutations(items):
    found, path = [], []
    used = [False] * len(items)

    def go():
        if len(path) == len(items):
            found.append(path[:])
            return
        for i, x in enumerate(items):
            if used[i]:
                continue
            used[i] = True
            path.append(x)
            go()
            path.pop()
            used[i] = False

    go()
    return found
```

## predict: Python's own version and equal letters
`itertools` has `combinations`, `permutations` and `product`. What does this print?

```python
from itertools import permutations

orders = list(permutations("aab"))
print(len(orders), len(set(orders)))
```

- ( ) 3 3 :: The function goes by position, not by value. It does not notice that two letters are equal.
- (x) 6 3 :: 3! = 6 position orders, and each word appears twice, because swapping the two a's changes nothing.
- ( ) 6 6 :: The set removes equal tuples, and here every word occurs twice.

## say: Equal items without waste
Filtering with a set works for 3 letters. For ten equal letters you would build 3,628,800 orders to keep a single one.

Better: ask at each place "which **value** comes next?" instead of "which position?". Keep a `Counter` with how many of each value are left, and loop over its keys. Each value is tried once per place, so no word can appear twice.

With counts, the number of results is n! divided by the factorial of each count ([[combinatorics]]). For "aab" that is 6 / 2 = 3.

## write: All different words
Return every different word that uses all letters of `letters` exactly once, in any order.

- hint: Use Counter(letters). A choice is a letter whose count is above 0.
- hint: Choose: lower its count and append it. Undo: remove it and raise the count again.
- hint: You are done when the path is as long as the input.

```python
from collections import Counter

def words(letters):
    pass
```

```tests
entry = "words"
compare = "unordered"
cases = [(("aab",), ["aab", "aba", "baa"]), (("ab",), ["ab", "ba"]), (("zzzzzzzzzzzz",), ["zzzzzzzzzzzz"], "all equal"), (("x",), ["x"], "single"), (("abab",), ["aabb", "abab", "abba", "baab", "baba", "bbaa"], "two pairs")]
```

```solution
from collections import Counter

def words(letters):
    left = Counter(letters)
    found, path = [], []

    def go():
        if len(path) == len(letters):
            found.append("".join(path))
            return
        for ch in left:
            if left[ch] == 0:
                continue
            left[ch] -= 1
            path.append(ch)
            go()
            path.pop()
            left[ch] += 1

    go()
    return found
```

## quiz: What fits into one second?
Python manages roughly 10,000,000 simple steps per second. Which search is out of reach?

- ( ) All subsets of 18 items :: 2¹⁸ = 262,144. No problem.
- (x) All orders of 13 items :: 13! is about 6,200,000,000. Factorials outgrow powers of two quickly.
- ( ) All groups of 5 out of 40 :: 658,008 groups. The small group size keeps it cheap.

## say: Reading the limits
The size of the input often tells you which tree is expected.

- n up to about 20: subsets, 2ⁿ.
- n up to about 9 or 10: orders, n!.
- n up to 40: subsets of each half, combined cleverly.
- n larger, and "count" or "best" is asked for: probably not a search at all.

## recall: What does the `start` index prevent, and why does it work?
It prevents the same group in several orders. Only items later in the list may be added, so each group is built in list order, which is one way only.

## recall: What changes between "each item once" and "items may repeat" in a combination search?
The recursive call: `go(i + 1)` moves past the item, `go(i)` allows it to be chosen again.

## recall: Why do permutations need a `used` list and not a `start` index?
Every order counts as a separate answer. So at each place all items must be considered, except those already in the path.

## recall: How do you list the different orders of "aab" without building duplicates?
Loop over different values with their remaining counts. Each value is tried once per place, so two equal letters never create two branches.

## recall: Roughly how large may n be for all subsets, and for all orders?
About 20 for subsets (2²⁰ is a million) and about 9 or 10 for orders (10! is 3.6 million).
