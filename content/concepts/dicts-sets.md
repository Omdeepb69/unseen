---
id: dicts-sets
claim: A dictionary goes straight to the answer for a key, where a list has to look at item after item.
minutes: 25
---
## say: Searching the guest list
You check names at a door against a list of 10,000 guests. `name in guests` compares with the first guest, then the second, and so on. For a name that is not there it makes 10,000 comparisons.

With 10,000 visitors that is 100,000,000 comparisons for one evening.

A paper dictionary does not work like that. You do not read it from page one. The word itself tells you where to look. Python has a container that works from the thing you look up.

## run: Look up by key
A **dictionary** (type `dict`) stores pairs: a **key** and its **value**, written `key: value` in curly brackets. You ask with the key, not with a position.

A key occurs at most once. Assigning to an existing key replaces its value.

```python
stock = {"apple": 5, "pear": 2}
print(stock["apple"])
stock["plum"] = 9
stock["pear"] = 7
print(stock)
print(len(stock))
```

## predict: A key that is not there
What does this print?

```python
stock = {"apple": 5, "pear": 2}
print(stock["fig"])
```

- ( ) 0 :: Python does not know that a missing fruit means none. You have to say so.
- ( ) None :: `stock.get("fig")` would give None. Square brackets insist that the key exists.
- (x) KeyError :: Reading a missing key with square brackets is an error. Assigning to one creates it.

## run: Asking safely
- `key in stock` asks whether the key exists. It checks **keys**, not values.
- `stock.get(key, 0)` gives the value, or 0 if the key is missing. It does not add the key.
- `del stock[key]` removes a pair.

```python
stock = {"apple": 5, "pear": 2}
print("fig" in stock)
print(5 in stock)
print(stock.get("fig", 0))
print(stock.get("pear", 0))
del stock["pear"]
print(stock)
```

## watch: Count everything in one pass
How often does each colour occur? A list would need a search for every item. With a dictionary, each colour goes straight to its own counter.

`get(c, 0) + 1` means: what I had so far, or 0 if this is the first one, plus 1.

```python
colours = ["red", "blue", "red", "green", "red"]
count = {}
for c in colours:
    count[c] = count.get(c, 0) + 1
print(count)
```

## run: Walking through a dictionary
Looping over a dictionary gives its keys, in the order in which they were first added. With `.items()` you get key and value together, and two names catch the two parts.

Do not add or delete keys while you loop over the same dictionary. Python stops with an error.

```python
votes = {"Ann": 4, "Bo": 7, "Cem": 2}
for name in votes:
    print(name)
for name, n in votes.items():
    print(name, "has", n)
print(sum(votes.values()))
```

## run: Only the question "is it there?"
Sometimes you do not need a value, only whether you have seen something. A **set** stores keys without values. Nothing occurs twice in it.

`set()` makes an empty one, because `{}` is already an empty dictionary. A set has no positions, so `seen[0]` does not work, and you must not rely on its order.

```python
seen = set()
seen.add("Ann")
seen.add("Bo")
seen.add("Ann")
print(len(seen))
print("Bo" in seen)
print(len(set([3, 1, 3, 3])))
a = {1, 2, 3}
b = {2, 3, 4}
print(a & b == {2, 3})   # in both
print(a | b == {1, 2, 3, 4})   # in either
print(a - b == {1})   # in a, not in b
```

## quiz: List or set?
You read a million ticket numbers one after another and must answer "was this number used before?" each time. What should hold the used numbers?

- ( ) A list, because `in` works on lists too :: It works, but it compares item by item. The later tickets would each cost up to a million comparisons.
- ( ) A sorted list, sorted again after every ticket :: Sorting again and again costs even more than searching.
- (x) A set, because `in` goes straight to the place :: The cost of one question stays about the same however many tickets are stored, on average. [[hash-tables]] shows how that works.

## predict: What may be a key?
What does this do?

```python
visits = {}
visits[[2, 5]] = 1
print(visits)
```

- (x) TypeError :: A list can change. If it changed after being stored, its place in the dictionary would be wrong. So Python refuses lists, dictionaries and sets as keys.
- ( ) {[2, 5]: 1} :: This is what you want for a position on a map, but the key has to be something that never changes.
- ( ) KeyError :: That is for reading a missing key. Here the key itself is not allowed.

## run: Positions as keys
Round brackets make a **tuple**: like a list, but it can never change. That makes it a legal key, and the usual choice for "row and column" or "x and y".

```python
visits = {}
visits[(2, 5)] = 1
visits[(2, 5)] += 1
visits[(0, 3)] = 1
print(visits)
print(visits[(2, 5)])
print((3, 2) in visits)
```

## order: First letter that repeats
Return the first letter that already occurred earlier in the word. The order of the test and the `add` matters.

```python
def first_repeat(word):
    seen = set()
    for letter in word:
        if letter in seen:
            return letter
        seen.add(letter)
    return None
print(first_repeat("banana"))
print(first_repeat("cat"))
```

```distract
    seen = {}
        seen.append(letter)
```

## fill: Group by length
Return a dictionary from length to the list of words with that length. Words keep their order.

`["to", "cat", "is"]` gives `{2: ["to", "is"], 3: ["cat"]}`.

- hint: Before you can append to a list, that list has to exist.
- hint: The first blank is a test: is this length missing from the dictionary?

```python
def by_length(words):
    groups = {}
    for w in words:
        n = len(w)
        if ___:
            groups[n] = ___
        groups[n].append(w)
    return groups
```

```tests
entry = "by_length"
cases = [((["to", "cat", "is"],), {2: ["to", "is"], 3: ["cat"]}), (([],), {}, "no words"), ((["a", "a"],), {1: ["a", "a"]}, "same word twice")]
```

```solution
def by_length(words):
    groups = {}
    for w in words:
        n = len(w)
        if n not in groups:
            groups[n] = []
        groups[n].append(w)
    return groups
```

## write: Two prices, one voucher
You have a voucher worth exactly `target` and want two items at **different positions** in `prices` that add up to it. Return `True` if there are two such items.

Comparing every pair is n(n - 1)/2 tests. Do it in one pass: standing at a price, which other price would you need, and have you already seen it?

- hint: If the current price is x, its partner must be target - x.
- hint: Keep the earlier prices in a set. Ask first, then add the current one.

```python
def has_pair(prices, target):
    pass
```

```tests
entry = "has_pair"
cases = [(([5, 9, 3, 8], 11), True, "3 + 8"), (([5, 9, 3], 10), False, "5 may not be used twice"), (([5, 5], 10), True, "two different fives"), (([], 4), False, "empty"), (([-2, 7], 5), True, "negative")]
def big(rng, n): return ([rng.randint(1, 10**9) for _ in range(n)], -1)
sizes = [3000, 9000, 27000]
```

```solution
def has_pair(prices, target):
    seen = set()
    for x in prices:
        if target - x in seen:
            return True
        seen.add(x)
    return False
```

## key: Remember what you will ask for
Whenever a loop searches backwards for something, ask what the search is looking for, and make that the **key**.

One pass that remembers replaces a second loop that searches. You pay with memory.

## recall: Why is `x in some_set` fast while `x in some_list` gets slower as the list grows?
The set works out from x itself where it would be stored and looks there. The list compares item by item, up to its full length.

## recall: Why can a list not be a dictionary key, and what do you use instead?
A key must never change, or its stored place would no longer match. Use a tuple with the same values, for example `(row, col)`.

## recall: What is the difference between d[k], d.get(k, 0) and k in d?
`d[k]` raises KeyError if k is missing. `d.get(k, 0)` returns 0 instead and does not add the key. `k in d` only says whether the key exists.

## recall: In a "have I seen this?" loop, why do you test before adding?
If you add first, the item always finds itself, so every item looks repeated. The set must hold only the earlier items when you ask.

## recall: When is a dictionary the wrong choice compared with a list?
When you need items by position, in sorted order, or as neighbours. A dictionary knows nothing about "the next larger key", and it uses more memory per item.
