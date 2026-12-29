---
id: same-crowd
title: The same crowd as before
level: 3
concepts: [prefix-sums, frequency]
lookalikes: [sliding-window, stacks, intervals]
tier: interview
minutes: 30
signature: def longest_balance(gate: str) -> int:
tell: Two counts must be equal, which is a difference of 0, and equal running differences enclose such a stretch.
transfer: true
related: [exact-runs, both-ends]
---
# Statement
A museum gate writes one letter per person: `"E"` when someone enters and `"L"` when someone leaves. The museum was open before the recording began, so people may leave who were never seen entering.

The manager looks for the longest stretch of the recording during which the museum ended up with **as many visitors as it had at the beginning of that stretch**.

Return the number of letters in the longest such stretch, or 0 if there is none.

# Constraints
- 0 ≤ len(gate) ≤ 100,000
- `gate` contains only the letters E and L

# Hints
1. What must be true of the number of E's and L's inside such a stretch?
2. A stretch has too many E's. Could making it longer repair that? What does this say about a sliding window?
3. Walk through the recording with one number: visitors now, compared with the start. What do you know if this number has the same value at two moments?
4. For each value of the counter, only one earlier moment matters for the longest stretch. Which one?
5. Store the first moment at which each value appears, including value 0 at moment 0.

# Coach
## Which property of the stretch are you looking for?
- ( ) It starts with E and ends with L :: "LE" also leaves the number of visitors unchanged.
- (x) It has as many E's as L's :: Each E adds one visitor, each L removes one. The change is 0 when they are equally many.
- ( ) E and L take turns :: "EELL" is balanced without taking turns.

## Why does a sliding window not work here?
- (x) Growing can repair a broken stretch :: "EE" is not balanced, "EELL" is. No left end can be given up for good.
- ( ) The recording may be very long :: 100,000 letters are no problem for a window.
- ( ) A window needs numbers, and these are letters :: Letters can be counted. The missing property is that growth pushes the condition one way.

## The counter is 3 after 10 letters and 3 again after 24 letters. What follows?
- ( ) Letters 11 to 24 contain three E's :: The number 3 compares with the very start of the recording, not with letter 10.
- ( ) The museum holds three visitors :: It holds three more than at the start, and that number is unknown.
- (x) Letters 11 to 24 are balanced :: The counter changed by 0 in between, so E's and L's cancel. The stretch has 24 − 10 = 14 letters.

# Brute
time: O(n²)
space: O(1)
Start at every letter, count upwards for E and downwards for L, and note the length each time the count is 0.

```python
def longest_balance(gate):
    best = 0
    for start in range(len(gate)):
        change = 0
        for end in range(start, len(gate)):
            change += 1 if gate[end] == "E" else -1
            if change == 0:
                best = max(best, end - start + 1)
    return best
```

# Optimal
time: O(n)
space: O(n)
Count E as +1 and L as −1. The question becomes "longest stretch with sum 0". A stretch has sum 0 when the running count is the same before and after it. So remember the first moment of each count, and measure back to it whenever the count returns.

```python
def longest_balance(gate):
    first = {0: 0}                # count -> letters read
    change = best = 0
    for i, letter in enumerate(gate, start=1):
        change += 1 if letter == "E" else -1
        if change in first:
            best = max(best, i - first[change])
        else:
            first[change] = i
    return best
```

# Idiomatic
time: O(n)
space: O(n)
`setdefault` stores the moment only if the count is new and returns the first moment either way, so one expression does both jobs.

```python
from itertools import accumulate

def longest_balance(gate):
    steps = (1 if letter == "E" else -1 for letter in gate)
    first = {}
    return max(i - first.setdefault(count, i)
               for i, count in enumerate(accumulate(steps, initial=0)))
```

# Correctness
Let C(i) be the number of E's minus the number of L's among the first i letters. The stretch of letters i + 1 to j is balanced exactly when C(j) − C(i) = 0.

So the longest balanced stretch ending at j starts after the smallest i with C(i) = C(j). `first` stores precisely this i, because an entry is written once and never overwritten. C(0) = 0 is stored at the beginning, which covers stretches that start with the first letter.

The best value over all j is the longest balanced stretch.

# Wrong turns
- Counting all E's and all L's and returning twice the smaller number. For "EELEE" that gives 2, which is right by luck. For "LEEEEL" it gives 4, but the longest balanced stretch has 2 letters.
- Using a stack to match E with a later L. "LE" is balanced as well, and a stack never matches it.
- Overwriting the stored moment. Then only the most recent equal count is used, and stretches come out too short.

# Interview
- What if you need the number of balanced stretches, not the longest one? => Store how often each count has occurred, and add that number at each letter.
- What if there were three kinds of letters, and all three had to occur equally often? => Use a pair of differences, such as (a − b, a − c), as the dictionary key.
- Can you avoid the dictionary? => Yes. The count lies between −n and n, so a list with 2n + 1 entries works and is faster.

# Edge cases
- An empty recording.
- Only one kind of letter: 0.
- The whole recording is balanced.
- The count goes negative at once.

# Bug
tag: stale-state
The stored moment is overwritten each time the count returns. The next stretch is then measured from the latest equal count instead of the first one, so long stretches fall apart into short ones.

```python
def longest_balance(gate):
    first = {0: 0}
    change = best = 0
    for i, letter in enumerate(gate, start=1):
        change += 1 if letter == "E" else -1
        if change in first:
            best = max(best, i - first[change])
        first[change] = i
    return best
```

# Tests
```tests
entry = "longest_balance"
examples = [
    (("EELEL",), 4, "\"ELEL\": two enter, two leave"),
    (("LEEL",), 4, "the whole recording"),
    (("EEE",), 0, "the crowd only grows"),
]
edges = [(("",), "empty"), (("L",), "single"), (("LE",), "leaves-first"), (("LEEEEL",), "ends-only"), (("ELELEL",), "alternating")]
def gen(rng):
    n = rng.randint(0, 11)
    return ("".join(rng.choice("EL") for _ in range(n)),)
def big(rng, n):
    return ("".join(rng.choice("EL") for _ in range(n)),)
sizes = [2000, 6000, 18000]
```
