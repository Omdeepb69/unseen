---
id: joint-shopping
title: One trip to the market
level: 1
concepts: [dicts-sets, functions]
lookalikes: [sort-keys, grids, recursion]
tier: core
minutes: 12
signature: def join_lists(first: dict[str, int], second: dict[str, int]) -> dict[str, int]:
tell: Amounts have to be added for equal names, so the name is the key.
transfer: false
related: [second-visit]
---
# Statement
Two neighbours go to the market together. Each has a shopping list as a dictionary from item to amount, for example `{"egg": 6, "milk": 1}`.

Return one new dictionary for the shared trip. If an item is on both lists, the amounts are added. The two original lists must stay unchanged, because the neighbours need them to split the bill.

# Constraints
- 0 ≤ len(first), len(second) ≤ 50,000
- 1 ≤ amount ≤ 1,000

# Hints
1. Copy the first list onto a new sheet. What do you do for each item of the second list?
2. An item of the second list is either on the sheet already or not. What is the amount "so far" in each case?
3. `get` with a default of 0 covers both cases with the same line.

# Coach
## Why must you not start with `result = first`?
- ( ) A dictionary cannot be assigned to another name :: It can. That is the problem.
- (x) Both names would point at the same dictionary, and `first` would change :: `=` makes no copy. Use `dict(first)` to get a new one.
- ( ) The order of the items would be lost :: The order plays no role here.

## `result` is a copy of `first`. What does `result.update(second)` do for "egg" if both lists have it?
- (x) Replaces the amount by the one from `second` :: The neighbour's 6 eggs are lost. You have to add the two values yourself.
- ( ) Adds the amounts :: `update` knows nothing about amounts. It treats values as something to store.
- ( ) Raises a KeyError :: An existing key is no problem for `update`.

## What is the most direct way to find out whether an item is on the other list?
- (x) Ask the dictionary with the item as the key :: It goes straight to the place, no matter how long the list is.
- ( ) Loop over the other list and compare the names :: This is what makes the slow version slow: one full search per item.
- ( ) Sort both lists first :: It would work with some care, but costs more than asking for the key.

# Brute
time: O(n · m)
space: O(n + m)
For every item of the second list, look through all items of the result for the same name, as you would with two sheets of paper. The strength of a dictionary is not used.

```python
def join_lists(first, second):
    names = list(first)
    amounts = list(first.values())
    for item, amount in second.items():
        found = False
        for i in range(len(names)):
            if names[i] == item:
                amounts[i] += amount
                found = True
                break
        if not found:
            names.append(item)
            amounts.append(amount)
    return dict(zip(names, amounts))
```

# Optimal
time: O(n + m)
space: O(n + m)
Copy the first list. For each item of the second one, take what is already on the sheet, or 0, and add the new amount.

```python
def join_lists(first, second):
    result = dict(first)
    for item, amount in second.items():
        result[item] = result.get(item, 0) + amount
    return result
```

# Idiomatic
time: O(n + m)
space: O(n + m)
`Counter` is a dictionary made for amounts, and `+` adds two of them. It drops entries that are 0 or less. That cannot happen here, because every amount is at least 1.

```python
from collections import Counter

def join_lists(first, second):
    return dict(Counter(first) + Counter(second))
```

# Correctness
Take any item. If it is only on the first list, the copy brings it over and no later step touches it. If it is only on the second, `get` returns 0 and its own amount is stored. If it is on both, the copied amount is increased by the second one. A key occurs at most once in `second`, so nothing is added twice. The copy is a new dictionary, so `first` stays as it was, and `second` is only read.

# Wrong turns
- `result = first`: the caller's list changes without anyone noticing.
- `{**first, **second}`: for items on both lists only the second amount survives.
- `result[item] += amount` for an item that is not there yet: KeyError.

# Interview
- How do you join a hundred lists? => One `defaultdict(int)` or `Counter`, and add each list to it. Do not add Counters pairwise with `+`, because that builds a new dictionary each time.
- Why can a copy with `dict(first)` be dangerous for other data? => It copies only the outer level. If the values were lists, both dictionaries would share them.
- What if the same item is written "Egg" and "egg"? => Bring the keys into one form first, for example with `lower()`, and do it for both lists.

# Edge cases
- One list or both are empty.
- No common item.
- Exactly the same items on both lists.

# Bug
tag: lost-update
Building the result with `update` keeps only the second amount for a shared item. With 6 and 4 eggs you come home with 4.

```python
def join_lists(first, second):
    result = dict(first)
    result.update(second)
    return result
```

# Tests
```tests
entry = "join_lists"
examples = [
    (({"egg": 6, "milk": 1}, {"egg": 4, "salt": 1}), {"egg": 10, "milk": 1, "salt": 1}, "6 + 4 eggs"),
    (({}, {"tea": 2}), {"tea": 2}, "one list is empty"),
]
edges = [(({}, {}), "empty"), (({"a": 1}, {"a": 1}), "same-items"), (({"a": 1}, {"b": 2}), "nothing-shared"), (({"a": 3, "b": 1}, {}), "second-empty")]
def gen(rng):
    def one():
        return {k: rng.randint(1, 9) for k in rng.sample("abcdef", rng.randint(0, 5))}
    return (one(), one())
def big(rng, n):
    return ({"a%d" % i: 1 for i in range(n)}, {"b%d" % i: 2 for i in range(n)})
sizes = [1500, 4500, 13500]
```
