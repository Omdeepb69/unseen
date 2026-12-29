---
id: frost-bands
title: Frost bands
level: 1
concepts: [conditions, functions]
lookalikes: [loops, dicts-sets, sort-keys]
tier: core
minutes: 8
signature: def frost_band(temp: int) -> str:
tell: One value has to land in exactly one of several ranges that touch each other.
transfer: false
related: [day-of-year]
---
# Statement
A greenhouse sends its keeper one word for the night temperature:

- below -10: `"severe"`
- from -10 up to and including 0: `"frost"`
- from 1 up to and including 12: `"cool"`
- above 12: `"mild"`

Return the word for the whole number `temp`.

# Constraints
- -60 ≤ temp ≤ 60

# Hints
1. Draw the temperatures as a line. Where exactly does one word stop and the next begin?
2. If you ask the questions from cold to warm, each question may assume that all earlier answers were no.
3. Three questions are enough for four bands. The last band is what remains.

# Coach
## Which temperatures should you test first?
- ( ) A few typical ones, such as -20, -5, 8 and 25 :: They show that every band can be reached, but not that the borders are right.
- (x) The borders: -11, -10, 0, 1, 12 and 13 :: Mistakes with < and ≤ only show at the exact border and one step beyond it.
- ( ) Only 0 :: It is the most famous border, but there are three of them.

## You already know that temp is not below -10. What is the shortest correct test for "frost"?
- ( ) `temp >= -10 and temp <= 0` :: Correct, but the first half repeats what is already known.
- ( ) `temp < 0` :: This leaves out 0, which belongs to frost.
- (x) `temp <= 0` :: The earlier question answered "below -10" with no, so only the upper end is open.

## You use four separate ifs that each set the word, without elif. When does that break?
- (x) When a condition relies on the earlier ones being false :: Without elif every question is asked. For -20, "temp <= 0" is true as well and overwrites "severe".
- ( ) Never, it is only slower :: It can work, but only if every test states both ends of its band.
- ( ) Always :: With both ends written out, exactly one of the four is true.

# Brute
time: O(1)
space: O(1)
Write every band with both of its ends, as in the statement. Each test stands on its own, so the order does not matter. The price is that every border appears twice and must agree with itself.

```python
def frost_band(temp):
    word = ""
    if temp < -10:
        word = "severe"
    if -10 <= temp <= 0:
        word = "frost"
    if 1 <= temp <= 12:
        word = "cool"
    if temp > 12:
        word = "mild"
    return word
```

# Optimal
time: O(1)
space: O(1)
Ask from cold to warm. When a question is reached, all colder bands are ruled out, so each band needs only its upper end. Every border is written once.

```python
def frost_band(temp):
    if temp < -10:
        return "severe"
    if temp <= 0:
        return "frost"
    if temp <= 12:
        return "cool"
    return "mild"
```

# Idiomatic
time: O(number of bands)
space: O(number of bands)
Keep the borders as data. With twenty bands you would add rows and not branches, and the rule can be loaded from a file.

```python
BANDS = [(-11, "severe"), (0, "frost"), (12, "cool")]

def frost_band(temp):
    for top, word in BANDS:
        if temp <= top:
            return word
    return "mild"
```

# Correctness
A line is reached only if every earlier `if` was false, because each branch returns. At the second test we know temp ≥ -10, at the third temp ≥ 1, at the last line temp ≥ 13. Together with the tested upper end, each branch covers exactly the band from the statement. The bands cover all whole numbers without overlap, so there is exactly one answer.

# Wrong turns
- Testing the widest range first: with `temp <= 12` on top, -20 is called "cool".
- Writing `temp < 0` for frost: 0 is then "cool".
- Printing the word and returning nothing. The caller then receives None.

# Interview
- What changes if temperatures have decimals? => The gap between 0 and 1 matters. You must ask which band 0.5 belongs to. The chain of upper ends already gives a definite answer: cool.
- What if there were 10,000 bands and many questions? => Keep the upper ends in a sorted list and use binary search to find the first one that is not below temp.
- How would you test this function? => Both sides of every border, plus one value deep inside the first and the last band.

# Edge cases
- Exactly -10 and 0 are frost, exactly 12 is cool.
- One step beyond each border: -11, 1 and 13.
- The extremes -60 and 60.

# Bug
tag: off-by-one
The first test uses `<=`, so -10 itself is reported as severe. The statement says "below -10", which leaves -10 to the frost band. Say each border aloud with its exact number.

```python
def frost_band(temp):
    if temp <= -10:
        return "severe"
    if temp <= 0:
        return "frost"
    if temp <= 12:
        return "cool"
    return "mild"
```

# Tests
```tests
entry = "frost_band"
examples = [
    ((-10,), "frost", "-10 is not below -10"),
    ((5,), "cool", "between 1 and 12"),
    ((-23,), "severe", "below -10"),
]
edges = [((0,), "boundary"), ((1,), "boundary"), ((12,), "boundary"), ((13,), "boundary"), ((-11,), "boundary"), ((60,), "largest")]
def gen(rng):
    return (rng.randint(-20, 20),)
```
