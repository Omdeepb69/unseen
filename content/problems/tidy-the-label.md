---
id: tidy-the-label
title: The smallest label
level: 3
concepts: [components, union-find, sorting]
lookalikes: [greedy, monotonic-stack, backtracking]
tier: interview
minutes: 25
signature: def smallest_label(label: str, arms: list[list[int]]) -> str:
tell: Swaps may be repeated as often as you like, so what counts is which positions are connected, not the single swap.
transfer: true
related: [consistent-witnesses, matching-tiles]
---
# Statement
A machine holds a row of letter tiles, the string `label`. It has several robot arms. Arm `[i, j]` can swap the tiles at the positions `i` and `j`. Each arm may be used as often as you like, in any order.

Return the alphabetically smallest text the machine can produce.

# Constraints
- 1 ≤ len(label) ≤ 50,000
- 0 ≤ len(arms) ≤ 50,000
- 0 ≤ i, j < len(label)
- Only lowercase letters occur

# Hints
1. There are arms for the positions 0 and 2, and for 2 and 5. Can the tile from position 0 get to position 5? Where can tile 2 end up?
2. With these two arms, which orders of the three tiles are possible? Try it with "cba".
3. Within a set of positions connected by arms, every order can be reached. So the arms only decide which positions belong together.
4. Find the connected groups of positions. In each group, put the smallest letters at the smallest positions.

# Coach
## Arms join 0-1 and 1-2. Which arrangements of the three tiles can be reached?
- ( ) Only those with one or two swaps :: Arms can be used as often as you like.
- (x) All 6 :: Swapping 0-1, 1-2 and 0-1 again exchanges tiles 0 and 2 and leaves 1 in place. So every pair in the group can be exchanged.
- ( ) All in which tile 1 has moved :: The three swaps bring tile 1 back to its place.

## Why is it wrong to use each arm once, whenever this makes the text smaller?
- (x) A useful move may first make the text worse :: To bring an `a` forward over two arms, it may be necessary to move another letter back for a while.
- ( ) The result could get larger :: You use an arm only if it helps. The result is never worse, but it can fall short of the best.
- ( ) An arm may be used only once :: The statement allows any number of uses.

## Which picture fits this problem?
- ( ) The tiles are vertices, equal letters are joined :: The letters say nothing about which exchanges are possible.
- ( ) Each text is a vertex, each swap an edge :: That is correct but far too large: up to n! texts.
- (x) Positions are vertices, arms are edges :: Then "can be exchanged" means "in the same component".

# Brute
time: O(n! × a) for a arms
space: O(n!)
Search through all texts that can be reached: each text is a vertex, each arm an edge. Finally, take the smallest text seen.

```python
def smallest_label(label, arms):
    seen = {label}
    stack = [label]
    while stack:
        text = stack.pop()
        for i, j in arms:
            tiles = list(text)
            tiles[i], tiles[j] = tiles[j], tiles[i]
            new = "".join(tiles)
            if new not in seen:
                seen.add(new)
                stack.append(new)
    return min(seen)
```

# Optimal
time: O(n log n + a)
space: O(n + a)
Union find merges positions joined by arms. Then collect the letters of each group in sorted order. Go through the positions from left to right and give each the smallest letter left in its group.

```python
from collections import defaultdict

def smallest_label(label, arms):
    parent = list(range(len(label)))

    def find(v):
        while parent[v] != v:
            parent[v] = parent[parent[v]]
            v = parent[v]
        return v

    for i, j in arms:
        parent[find(i)] = find(j)
    letters = defaultdict(list)
    for i, ch in enumerate(label):
        letters[find(i)].append(ch)
    for group in letters.values():
        group.sort(reverse=True)         # smallest at the end
    return "".join(letters[find(i)].pop()
                   for i in range(len(label)))
```

# Idiomatic
time: O(n log n + a)
space: O(n + a)
Walk through each group of positions, then use two sorted lists side by side: the positions and their letters. `zip` assigns the smallest letter to the first position.

```python
def smallest_label(label, arms):
    near = [[] for _ in label]
    for i, j in arms:
        near[i].append(j)
        near[j].append(i)
    result = list(label)
    seen = set()
    for start in range(len(label)):
        if start in seen:
            continue
        seen.add(start)
        group = [start]
        for v in group:                  # grows while we read it
            for w in near[v]:
                if w not in seen:
                    seen.add(w)
                    group.append(w)
        tiles = sorted(label[v] for v in group)
        for v, tile in zip(sorted(group), tiles):
            result[v] = tile
    return "".join(result)
```

# Correctness
**No tile leaves its group**, because every arm joins two positions of the same group.

**Within a group, every order is possible.** Take two positions joined by a path of arms p₀, p₁, ..., pₖ. Use the arms along the path forwards and then backwards, without the last one. This exchanges the tiles at both ends and leaves all others in place. So any two tiles of the group can be exchanged, and every order arises from such exchanges.

So each group may be arranged freely and independently. The text is smallest if the first position has the smallest possible letter, then the second, and so on. For each position that is the smallest letter left in its group, and that is what the method assigns.

# Wrong turns
- Sorting the whole text. Tiles cannot move between groups.
- Going through the arms once and swapping when it helps. With `"cba"` and the arms 0-1, 1-2 this gives `"bac"` instead of `"abc"`.
- Swapping again and again until no single arm helps. That works if the arms join neighbouring positions in a chain, but with the arms 0-2 and 1-2, `"cab"` gets stuck at `"bac"`.

# Interview
- What if each arm works only once? => Then the order and the choice of arms matter, and the groups no longer describe what can be reached. That is a different and much harder problem.
- What if an arm has a cost and you want the smallest text at the lowest price? => The arms used would have to form at least a spanning tree of the groups that change, and the number of uses counts too. Clarify exactly what is paid for before solving it.
- Can you avoid sorting? => Yes. With 26 letters, count them per group: O(n + a + 26 × groups).

# Edge cases
- No arms: the text stays as it is.
- All positions in one group: the sorted text.
- An arm with `i == j` does nothing.
- The same arm several times.

# Bug
tag: single-pass
Each arm is used at most once, in the given order, if it improves the text. A letter that has to travel over several arms gets only part of the way.

```python
def smallest_label(label, arms):
    tiles = list(label)
    for i, j in arms:
        i, j = min(i, j), max(i, j)
        if tiles[j] < tiles[i]:
            tiles[i], tiles[j] = tiles[j], tiles[i]
    return "".join(tiles)
```

# Tests
```tests
entry = "smallest_label"
examples = [
    (("dcab", [[0, 3], [1, 2]]), "bacd", "positions 0 and 3 hold d and b, positions 1 and 2 hold c and a"),
    (("dcab", [[0, 3], [1, 2], [0, 2]]), "abcd", "the third arm joins all positions"),
    (("cba", []), "cba", "no arms"),
]
edges = [(("z", []), "single"), (("aaaa", [[0, 1], [2, 3]]), "all-equal"), (("cba", [[0, 1], [1, 2]]), "travel"), (("ba", [[0, 0], [1, 1]]), "self-arms"), (("ba", [[0, 1], [1, 0], [0, 1]]), "duplicates"), (("cab", [[0, 2], [1, 2]]), "stuck-when-greedy")]
def gen(rng):
    n = rng.randint(1, 6)
    return ("".join(rng.choice("abcd") for _ in range(n)), [[rng.randrange(n), rng.randrange(n)] for _ in range(rng.randint(0, 6))])
def big(rng, n):
    return ("".join(rng.choice("abcdefghijklmnopqrstuvwxyz") for _ in range(n)), [[rng.randrange(v), v] for v in range(1, n) if rng.random() < 0.95])
sizes = [14, 3000, 15000]
```
