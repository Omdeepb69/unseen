---
id: volunteer-shifts
title: Volunteers and shifts
level: 4
concepts: [matching, max-flow]
lookalikes: [greedy, backtracking, intervals]
tier: cs
minutes: 40
signature: def filled_places(wishes: list[list[int]], places: list[int]) -> int:
tell: Two groups, a list of which pairs fit, and as many assignments as possible.
transfer: false
related: [quarrel-too-many, no-shared-village]
---
# Statement
For a street festival, each volunteer names the shifts that would suit them: `wishes[i]` lists the shifts for volunteer `i`. Shift `s` needs at most `places[s]` people. Every volunteer works one shift at most, and only one they have named.

Return the largest number of volunteers who can be given a shift.

# Constraints
- 0 ≤ len(wishes) ≤ 500
- 1 ≤ len(places) ≤ 200
- 0 ≤ places[s] ≤ 500
- No volunteer names a shift twice

# Hints
1. Give the volunteers a shift one after another. When does this run into trouble although a better plan exists?
2. A volunteer finds all their shifts full. Whom could they ask to move, and what would that person need?
3. That person may have to ask someone else in turn. The chain succeeds if it ends at a shift with a free place.
4. For each volunteer, search for such a chain. Ask about each shift only once during one search. If there is a chain, all people on it move, and one more is placed.

# Coach
## Does it help to serve volunteers with few wishes first?
- ( ) Yes, then the result is always best :: It often helps, but not always. With equal numbers of wishes the rule says nothing about which shift to choose.
- (x) Not reliably, moves can still be necessary :: The choice of the shift can be wrong too. Only the possibility to correct choices makes the method safe.
- ( ) No, the order must be random :: With correction, any order gives the same maximum number.

## All places of shift 3 are taken by Ana and Ben. Cem wants shift 3. What do you check?
- ( ) Only whether Ana has another free wish :: Perhaps Ana cannot move, but Ben can. All occupants have to be asked.
- ( ) Whether Cem named more shifts than Ana :: Number of wishes does not matter for the count.
- (x) Whether Ana or Ben can move, perhaps via others :: One success is enough, because then exactly one place is free for Cem.

## A volunteer could not be placed. Do you have to try again later?
- (x) No, later moves never open a chain for them :: If no chain starts at them now, none will after further successful chains either. That is a property of these chains.
- ( ) Yes, after every change :: That would be safe but useless work. The number of placed people would be the same.
- ( ) Yes, once at the end :: A second pass finds nothing new.

# Brute
time: O((w + 1)ᵛ) for v volunteers with w wishes
space: O(v)
Try for each volunteer every wish with a free place, and also the possibility of leaving them out. Keep the best count.

```python
def filled_places(wishes, places):
    free = places[:]

    def best(i):
        if i == len(wishes):
            return 0
        result = best(i + 1)             # without volunteer i
        for s in wishes[i]:
            if free[s] > 0:
                free[s] -= 1
                result = max(result, 1 + best(i + 1))
                free[s] += 1
        return result

    return best(0)
```

# Optimal
time: O(v × (w + v)) for v volunteers and w wishes in total
space: O(v + number of shifts)
Augmenting paths, with a list of occupants per shift. `place(p)` looks for a shift for p: either one with a free place, or one where an occupant can move elsewhere. `asked` ensures that each shift is examined once per search.

```python
def filled_places(wishes, places):
    team = [[] for _ in places]

    def place(p, asked):
        for s in wishes[p]:
            if s in asked:
                continue
            asked.add(s)
            if len(team[s]) < places[s]:
                team[s].append(p)
                return True
            for i, other in enumerate(team[s]):
                if place(other, asked):      # other moves away
                    team[s][i] = p
                    return True
        return False

    return sum(place(p, set()) for p in range(len(wishes)))
```

# Idiomatic
time: O(v × total places named)
space: O(total places)
Turn a shift with 3 places into 3 separate slots. Then it is a plain matching, and each slot has at most one occupant. Shorter, but slower if shifts are large, because every slot is asked individually.

```python
def filled_places(wishes, places):
    slots = [[(s, i) for i in range(min(p, len(wishes)))]
             for s, p in enumerate(places)]
    works = {}                           # slot -> volunteer

    def place(p, asked):
        for s in wishes[p]:
            for slot in slots[s]:
                if slot in asked:
                    continue
                asked.add(slot)
                if slot not in works or place(works[slot], asked):
                    works[slot] = p
                    return True
        return False

    return sum(place(p, set()) for p in range(len(wishes)))
```

# Correctness
**The plan always stays valid.** A volunteer is added to a shift only if there is a free place or if an occupant has found another shift before. Nobody who had a shift loses it.

**The result is the maximum.** Compare the plan with a larger one. Look at everyone whose shift differs, and draw for each a line from the old to the new shift. Since the larger plan places more people, one of the chains begins at someone without a shift and ends at a shift that has a free place in our plan. That is exactly a chain the search looks for.

A search that failed for p remains without success later: every successful chain changes shifts only within the part that it touches. If p could reach a shift of that part, p could already have reached its free place before the change.

# Wrong turns
- Giving each volunteer the first free wish and stopping there. With the wishes [0, 1] and [0] and one place each, only one is placed.
- Using one `asked` set for all volunteers. Shifts that led nowhere earlier may work after moves.
- Asking only one occupant of a full shift.

# Interview
- What if each volunteer may work two shifts? => Let each volunteer search twice, or see it as a flow with capacity 2 from the source.
- How do you tell which shifts are the bottleneck? => After a failed search, look at `asked`. These shifts are full, and all people in them want only shifts from this set.
- What if the volunteers rate their wishes? => Then it is an assignment problem with values. Use a flow with costs or the Hungarian method.

# Edge cases
- No volunteers: 0.
- A shift with 0 places.
- A volunteer without wishes.
- More places than volunteers.
- A chain that moves several people.

# Bug
tag: stale-state
`asked` is created once and never emptied. Shifts examined in earlier searches are skipped, although the plan has changed. Late volunteers are turned away without a real search.

```python
def filled_places(wishes, places):
    team = [[] for _ in places]
    asked = set()

    def place(p):
        for s in wishes[p]:
            if s in asked:
                continue
            asked.add(s)
            if len(team[s]) < places[s]:
                team[s].append(p)
                return True
            for i, other in enumerate(team[s]):
                if place(other):
                    team[s][i] = p
                    return True
        return False

    return sum(place(p) for p in range(len(wishes)))
```

# Tests
```tests
entry = "filled_places"
examples = [
    (([[0, 1], [0]], [1, 1]), 2, "the first volunteer takes shift 1, the second shift 0"),
    (([[0], [0], [0, 1], [1]], [2, 1]), 3, "three places in total"),
    (([[0, 1], [0, 2], [0]], [1, 1, 1]), 3, "two people make room for the last one"),
]
edges = [(([], [3]), "empty"), (([[0,]], [0]), "no-places"), (([[], [0]], [5]), "no-wishes"), (([[0], [0], [0], [0]], [2]), "all-the-same"), (([[0, 1], [1, 2], [2, 3], [0]], [1, 1, 1, 1]), "long-chain"), (([[0, 1], [0, 1], [0]], [2, 1]), "ask-every-occupant")]
def gen(rng):
    s = rng.randint(1, 4)
    return ([rng.sample(range(s), rng.randint(0, s)) for _ in range(rng.randint(0, 6))], [rng.randint(0, 2) for _ in range(s)])
def big(rng, n):
    s = n // 3
    return ([rng.sample(range(s), 4) for _ in range(n)], [rng.randint(1, 4) for _ in range(s)])
sizes = [18, 90, 360]
```
