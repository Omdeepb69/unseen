---
id: mixed-doubles
title: Mixed doubles
level: 2
concepts: [combinatorics]
lookalikes: [two-pointers, grids, dp-1d]
tier: core
minutes: 15
signature: def pairings(clubs: list[int]) -> int:
tell: The question is how many pairs there are, not which ones. Counting needs no listing.
related: [shelf-zeros]
---
# Statement
A tournament invites players from several clubs. `clubs[i]` is the number of players from club `i`. A pair consists of two players from **different** clubs. The order within a pair does not matter.

Return how many different pairs are possible.

# Constraints
- 0 ≤ len(clubs) ≤ 100,000
- 0 ≤ clubs[i] ≤ 1,000,000

# Hints
1. For two clubs with a and b players, how many pairs are there?
2. Imagine the clubs arriving one after another. With whom can the players of the club that has just arrived be paired?
3. You need only one number about all the earlier clubs.
4. There is a second way: count all pairs, then take away the forbidden ones.

# Coach
## Three clubs have 2, 3 and 4 players. How many pairs are possible?
- ( ) 24 :: 2 × 3 × 4 counts teams of three, one from each club.
- (x) 26 :: 2·3 + 2·4 + 3·4 = 6 + 8 + 12.
- ( ) 36 :: That is every pair among 9 players, including those from the same club.

## Which number about the earlier clubs is enough when a new one arrives?
- (x) How many players there are in total so far :: Each new player can be paired with every one of them. Which club they belong to does not matter.
- ( ) The list of all earlier clubs :: You would go through it and add up the products. The sum is all that comes out of it.
- ( ) The largest club so far :: Players from the smaller clubs can be chosen too.

## Someone multiplies each club by all players from **other** clubs and adds up. What comes out?
- ( ) The right answer :: Test it with two clubs of 1 player each: it gives 2, but there is one pair.
- (x) Exactly twice the answer :: Each pair is counted once from each side. Dividing by 2 repairs it.
- ( ) Too little, because pairs are missing :: No pair is missing. Each one appears more than once.

# Brute
time: O(k²)
space: O(1)
Go through every two clubs and add the product of their sizes. That is already much better than listing players, but with 100,000 clubs there are 5,000,000,000 products.

```python
def pairings(clubs):
    total = 0
    for i in range(len(clubs)):
        for j in range(i):
            total += clubs[i] * clubs[j]
    return total
```

# Optimal
time: O(k)
space: O(1)
Let the clubs arrive in turn. The players of a new club can be paired with everyone already there, which gives `size * seen` pairs. Then they join the crowd.

```python
def pairings(clubs):
    seen = total = 0
    for size in clubs:
        total += size * seen
        seen += size
    return total
```

# Idiomatic
time: O(k)
space: O(1)
Count all pairs and subtract those within a club. `comb(n, 2)` is n(n − 1)/2.

```python
from math import comb

def pairings(clubs):
    return comb(sum(clubs), 2) - sum(comb(s, 2) for s in clubs)
```

# Correctness
Every allowed pair consists of two players from two different clubs, and one of those clubs arrived later. The pair is counted exactly when that later club is processed, and at no other time. So each pair counts once. No forbidden pair is counted, because the players of the arriving club join `seen` only afterwards.

# Wrong turns
- Adding the club to `seen` before multiplying. Then pairs within the club are included.
- Building the pairs as a list. Two clubs with a million players each give 10¹² pairs.
- Forgetting that the order does not matter, and so counting everything twice.

# Interview
- What if teams of three from three different clubs are wanted? => Keep three running numbers: single players, pairs, and triples so far. For a new club of size s: triples += s · pairs, pairs += s · players, players += s, in that order.
- Can the total overflow? => Not in Python. In Java or C++ it needs a 64-bit type, and with the largest limits here even that is too small.

# Edge cases
- No clubs, or only one: no pairs.
- Clubs with 0 players.
- All clubs with one player each.

# Bug
tag: wrong-order
The club joins the crowd before it is paired. Its players are then paired with each other and with themselves.

```python
def pairings(clubs):
    seen = total = 0
    for size in clubs:
        seen += size
        total += size * seen
    return total
```

# Tests
```tests
entry = "pairings"
examples = [
    (([2, 3, 4],), 26, "2·3 + 2·4 + 3·4"),
    (([5],), 0, "there is no second club"),
    (([1, 1, 1],), 3, "three clubs with one player each"),
]
edges = [(([],), "empty"), (([0, 0, 7],), "zeros"), (([4, 4],), "all-equal"), (([1000000, 1000000],), "large")]
def gen(rng):
    return ([rng.randint(0, 6) for _ in range(rng.randint(0, 7))],)
def big(rng, n):
    return ([rng.randint(0, 1000) for _ in range(n)],)
sizes = [2000, 6000, 18000]
```
