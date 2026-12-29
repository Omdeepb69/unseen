---
id: podium-ties
title: Shared places
level: 2
concepts: [sort-keys, pythonic]
lookalikes: [heap-patterns, dicts-sets, greedy]
tier: interview
minutes: 22
signature: def standings(results: list[tuple[str, int, int]]) -> list[tuple[int, str]]:
tell: An order with several rules in different directions is a tuple key, and ties are found by comparing neighbours after the sort.
transfer: false
related: [scrambled-labels]
---
# Statement
In a quiz league each team has points and used some number of seconds. `results` holds one tuple `(team, points, seconds)` per team, and all team names are different.

More points are better. On equal points, fewer seconds are better. Teams that are equal in **both** share a place and are listed in alphabetical order. After a shared place, the next places are left out: two teams on place 1 are followed by place 3.

Return the standings as a list of `(place, team)` from best to worst.

# Constraints
- 0 ≤ len(results) ≤ 50,000
- 0 ≤ points ≤ 1,000
- 0 ≤ seconds ≤ 100,000

# Hints
1. There are three rules for the order. Which one decides first, and which direction does each have?
2. Can one tuple per team express all three? How do you turn "more is better" into "smaller comes first"?
3. After sorting, where do you find the teams that share a place with the current one?
4. A team that is not tied with the one before it gets the place "number of teams listed before it, plus 1".

# Coach
## Which key puts the teams into the right order?
- (x) `(-points, seconds, team)` :: The negative turns only the points around. Seconds and names stay ascending.
- ( ) `(points, seconds, team)` with `reverse=True` :: This turns all three rules around. More seconds would win a tie, and names would run from Z to A.
- ( ) `(-points, -seconds, team)` :: This prefers the slower team on equal points.

## Places after sorting: A and B are equal, C is behind them. Which places are right?
- ( ) 1, 1, 2 :: That is a different convention, in which no place is left out. The statement asks for the other one.
- ( ) 1, 2, 3 :: A and B are equal in points and seconds, so they share the place.
- (x) 1, 1, 3 :: Two teams are ahead of C, so C is third.

## Two neighbours in the sorted list are compared to detect a tie. What do you compare?
- (x) Points and seconds only :: The name decides the order in the list but not the place.
- ( ) The whole key including the name :: Names are always different, so no tie would ever be found.
- ( ) Points only :: Teams with the same points and different times do not share a place.

# Brute
time: O(n²)
space: O(n)
Use the meaning of a place: it is 1 plus the number of teams that are strictly better. Count them for every team by going through all others, then sort by place and name.

```python
def standings(results):
    table = []
    for team, points, seconds in results:
        better = 0
        for _, p, s in results:
            if p > points or (p == points and s < seconds):
                better += 1
        table.append((better + 1, team))
    return sorted(table)
```

# Optimal
time: O(n log n)
space: O(n)
Sort once with a key that carries all rules. Then walk through the list. If points and seconds equal those of the team before, copy its place. Otherwise the place is the position in the list, counted from 1.

```python
def standings(results):
    ranked = sorted(results, key=lambda r: (-r[1], r[2], r[0]))
    table = []
    place, before = 0, None
    for i, (team, points, seconds) in enumerate(ranked, start=1):
        if (points, seconds) != before:
            place = i
            before = (points, seconds)
        table.append((place, team))
    return table
```

# Idiomatic
time: O(n log n)
space: O(n)
`groupby` collects the teams that share a place. The place of a group is 1 plus the number of teams already listed.

```python
from itertools import groupby

def standings(results):
    def merit(r):
        return (-r[1], r[2])
    ranked = sorted(results, key=lambda r: (merit(r), r[0]))
    table = []
    for _, group in groupby(ranked, key=merit):
        place = len(table) + 1
        table.extend([(place, r[0]) for r in group])
    return table
```

# Correctness
Tuples are compared part by part, so the key orders by points downwards, then seconds upwards, then name. All teams strictly better than a given team therefore stand before it, and all teams equal to it stand directly next to it. For the first team of a group of equals at position i, exactly i - 1 teams are strictly better, so its place is i. The other members of the group have the same number of better teams and get the same place.

# Wrong turns
- `reverse=True` for a mixture of directions.
- Raising the place by 1 for every new group: 1, 1, 2 instead of 1, 1, 3.
- Comparing whole tuples to detect a tie. The names differ, so no place is ever shared.

# Interview
- What if you only need the best three teams of a million? => `heapq.nsmallest(3, results, key=...)` avoids sorting everything. You still have to decide what happens if a tie crosses the third place.
- How would you sort the names from Z to A within a tie? => A string has no negative. Sort by name in reverse first, then by points and seconds. Python's sort keeps the earlier order for equal keys.
- What if results change all the time and you need places after every change? => Sorting again costs O(n log n) per change. With points up to 1,000, count how many teams have each score, and use [[fenwick]] for quick sums.

# Edge cases
- No teams.
- All teams equal: everybody is on place 1, in alphabetical order.
- Equal points with different times: no shared place.
- A tie at the very end.

# Bug
tag: wrong-condition
The place goes up by one per group, so nothing is left out after a tie. Two teams on place 1 are followed by place 2, although two teams are ahead.

```python
def standings(results):
    ranked = sorted(results, key=lambda r: (-r[1], r[2], r[0]))
    table = []
    place, before = 0, None
    for team, points, seconds in ranked:
        if (points, seconds) != before:
            place += 1
            before = (points, seconds)
        table.append((place, team))
    return table
```

# Tests
```tests
entry = "standings"
examples = [
    (([("Owls", 40, 90), ("Foxes", 52, 70), ("Bees", 40, 90), ("Ants", 40, 95)],), [(1, "Foxes"), (2, "Bees"), (2, "Owls"), (4, "Ants")], "Bees and Owls share place 2, so place 3 is left out"),
    (([("Elks", 10, 30), ("Cats", 10, 20)],), [(1, "Cats"), (2, "Elks")], "equal points, less time wins"),
]
edges = [(([],), "empty"), (([("A", 0, 0)],), "single"), (([("C", 5, 5), ("A", 5, 5), ("B", 5, 5)],), "all-equal"), (([("A", 1, 9), ("B", 3, 9), ("C", 3, 9), ("D", 2, 1)],), "tie-on-top")]
def gen(rng):
    names = rng.sample("ABCDEFGHIJ", rng.randint(0, 7))
    return ([(n, rng.randint(0, 3), rng.randint(0, 3)) for n in names],)
def big(rng, n):
    return ([("t%06d" % i, rng.randint(0, 1000), rng.randint(0, 100000)) for i in range(n)],)
sizes = [1500, 4500, 13500]
```
