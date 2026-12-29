---
id: graph-modelling
claim: If a situation can change by one move, the situations are vertices and the moves are edges.
minutes: 28
---
## say: No graph in sight
You have a 5-litre jug, a 3-litre jug and a tap. You may fill a jug, empty it, or pour one into the other until one is empty or full. What is the fewest moves to get exactly 4 litres in a jug?

There are no roads and no friends in this story. But look at what changes: the pair (litres in the big jug, litres in the small one). From (5, 0) one move leads to (2, 3), (0, 0) or (5, 3).

Situations with moves between them are vertices with edges between them. "Fewest moves" is a shortest path with equal costs, and you know how to find that: [[bfs]].

## run: Solve the jugs
The graph is never stored. `moves` computes the neighbours of a state when they are needed. Try other sizes and goals, for example 6, 4 and 3.

```python
from collections import deque

def moves(x, y, X, Y):
    p, q = min(x, Y - y), min(y, X - x)
    return [(X, y), (x, Y), (0, y), (x, 0),
            (x - p, y + p), (x + q, y - q)]

def fewest(X, Y, goal):
    dist = {(0, 0): 0}
    queue = deque([(0, 0)])
    while queue:
        x, y = queue.popleft()
        if goal in (x, y):
            return dist[x, y]
        for state in moves(x, y, X, Y):
            if state not in dist:
                dist[state] = dist[x, y] + 1
                queue.append(state)
    return -1

print(fewest(5, 3, 4))
```

## key: What makes a state
A state must hold everything that decides **which moves are possible next** and **whether you are done**, and nothing else.

Too little, and two different situations share a vertex: wrong answers. Too much, such as the history of moves, and one situation becomes many vertices: too slow.

## quiz: Count before you code
A puzzle is a 3 × 3 tray with tiles 1 to 8 and one hole. A move slides a tile into the hole. Is a BFS over all trays realistic?

- ( ) No, 9 cells with 9 values each gives 9⁹ states :: That is 387,420,489, but it counts trays with repeated tiles. Each tile exists once.
- (x) Yes, there are at most 9! = 362,880 trays :: Each tray is an ordering of 9 distinct items, with at most 4 moves from each. That is under 1.5 million steps.
- ( ) Yes, because the hole has only 9 positions :: The hole's position does not describe the tray. The other tiles matter too.

## say: Neighbours without comparing everyone
Change one letter at a time: cold → cord → card → ward → warm. Every step must be a known word. Words are vertices, and an edge joins words that differ in one letter.

Finding edges by comparing all pairs costs n² comparisons. For 5,000 words that is 12,500,000 comparisons of whole words.

A cheaper way: two words are neighbours exactly when they agree after blanking out one position. `cord` and `card` both give `c_rd`. Put every word into a bucket for each of its patterns. Then the neighbours of a word are the words in its buckets.

For words of length L that is n × L bucket entries: 20,000 for 5,000 four-letter words, instead of 12,500,000 comparisons.

## fill: Buckets of patterns
Return a dictionary from each pattern to the list of words that match it, in input order. The pattern of `"cat"` at position 1 is `"c_t"`.

- hint: The part before position `i` is `word[:i]`.
- hint: The part after position `i` starts at `i + 1`.

```python
from collections import defaultdict

def buckets(words):
    found = defaultdict(list)
    for word in words:
        for i in range(len(word)):
            pattern = word[:i] + "_" + ___
            found[pattern].append(___)
    return dict(found)
```

```tests
entry = "buckets"
cases = [((["cat", "cot"],), {"_at": ["cat"], "c_t": ["cat", "cot"], "ca_": ["cat"], "_ot": ["cot"], "co_": ["cot"]}), (([],), {}, "no words"), ((["a", "b"],), {"_": ["a", "b"]}, "one letter")]
```

```solution
from collections import defaultdict

def buckets(words):
    found = defaultdict(list)
    for word in words:
        for i in range(len(word)):
            pattern = word[:i] + "_" + word[i + 1:]
            found[pattern].append(word)
    return dict(found)
```

## say: Position plus something
A corridor has a locked door `D` and a key `k`. If you see each cell as one vertex and mark it seen, you can never walk back over a cell after fetching the key. Yet the shortest solution may need exactly that.

Standing at the same cell **with** and **without** the key are different situations, since different moves are possible. The state is `(row, col, has_key)`. That gives 2 copies of the map, joined where the key lies.

The pattern is general: state = position + what else matters. With 3 kinds of keys, the extra part is one of 2³ = 8 sets. With "at most k walls broken", it is a number from 0 to k.

## predict: The key behind you
Cells in a row: `D` is the goal and needs the key. Start at S. Moves go one cell left or right. The first search ignores the key in its `seen` set, the second includes it. What is printed?

```python
from collections import deque
row = "DSk"

def steps(with_key):
    queue, seen = deque([(1, False, 0)]), set()
    while queue:
        i, key, d = queue.popleft()
        key = key or row[i] == "k"
        if row[i] == "D" and key:
            return d
        mark = (i, key) if with_key else i
        if mark in seen or (row[i] == "D" and not key):
            continue
        seen.add(mark)
        for j in (i - 1, i + 1):
            if 0 <= j < len(row):
                queue.append((j, key, d + 1))
    return -1

print(steps(False), steps(True))
```

- ( ) 3 3 :: The first search cannot re-enter S after fetching the key, because S is already in `seen`.
- ( ) 1 3 :: The door is one step away, but it does not open without the key in either search.
- (x) -1 3 :: Position alone says S was visited. With the key in the state, S-with-key is new, and the way back is open.

## say: Many starts at once
Several fires break out, and each minute fire spreads to neighbouring cells. When does each cell burn?

A BFS from each fire, keeping the smallest distance, repeats the whole map per fire. With 1,000 fires on 1,000,000 cells that is 1,000,000,000 steps.

Imagine one extra vertex with an edge to every fire. A BFS from it would put all fires into the queue in its first round. So skip the extra vertex and begin with **all sources in the queue at distance 0**. Everything else stays the same, and each cell is settled once, by its nearest fire.

## order: Nearest fire
One BFS with several sources. Print each cell's distance to the nearest `F`.

```python
from collections import deque
street = "..F....F."
dist = {i: 0 for i, c in enumerate(street) if c == "F"}
queue = deque(dist)
while queue:
    i = queue.popleft()
    for j in (i - 1, i + 1):
        if 0 <= j < len(street) and j not in dist:
            dist[j] = dist[i] + 1
            queue.append(j)
print([dist[i] for i in range(len(street))])
```

```distract
queue = deque([0])
            dist[j] = 0
```

## say: Edges that cost nothing
A robot moves along arrows for free but pays 1 to go against them. Costs are 0 or 1, so plain BFS is wrong: a longer route may be cheaper.

The BFS queue held distances d, then d + 1. Keep that property with a deque:

- An edge of cost 0 leads to distance d. Put it at the **front**.
- An edge of cost 1 leads to d + 1. Put it at the **back**.

```python
if dist[v] + cost < dist[w]:
    dist[w] = dist[v] + cost
    if cost == 0:
        queue.appendleft(w)
    else:
        queue.append(w)
```

This is **0-1 BFS**. A vertex may be improved after its first discovery, so compare distances instead of asking "seen?".

## quiz: Seen on discovery?
In 0-1 BFS, why is "skip w if it was already discovered" wrong?

- (x) A later route to w may use a free edge and be cheaper :: w can be discovered at d + 1 and, before it is settled, be reached again at d. The first discovery is not final here.
- ( ) Zero-cost edges always create cycles :: They can, but a cycle of cost 0 never improves a distance, so the strict comparison stops it.
- ( ) The deque holds a vertex at most once :: It can hold it more than once, with only the best distance recorded. That is harmless.

## write: Break through at most k walls
In the grid, `.` is open and `#` is a wall. You move up, down, left or right. You start at the top left cell and want the bottom right cell, both open. On the way you may enter at most `k` wall cells. Return the fewest steps, or -1.

- hint: What must you know besides your position to decide whether you may enter the next wall?
- hint: The state is `(row, col, walls used)`. There are rows × cols × (k + 1) of them.
- hint: Entering a cell costs one step in any case, so all edges are equal and plain BFS works.

```python
from collections import deque

def break_through(grid, k):
    pass
```

```tests
entry = "break_through"
cases = [((["..", ".."], 0), 2), (([".#.", ".#.", "..."], 0), 4), (([".#", "#."], 0), -1, "closed in"), (([".#", "#."], 1), 2, "one wall is enough"), ((["."], 0), 0, "already there"), (([".#...", ".#.#.", ".#.#.", "...#."], 1), 7, "shortcut through a wall")]
def big(rng, n): return (["." + "".join(rng.choice("...#") for _ in range(n - 2)) + "." for _ in range(n)], 3)
sizes = [12, 24, 48]
```

```solution
from collections import deque

def break_through(grid, k):
    rows, cols = len(grid), len(grid[0])
    seen = {(0, 0, 0)}
    queue = deque([(0, 0, 0, 0)])
    while queue:
        r, c, used, steps = queue.popleft()
        if (r, c) == (rows - 1, cols - 1):
            return steps
        for x, y in ((r+1, c), (r-1, c), (r, c+1), (r, c-1)):
            if 0 <= x < rows and 0 <= y < cols:
                u = used + (grid[x][y] == "#")
                if u <= k and (x, y, u) not in seen:
                    seen.add((x, y, u))
                    queue.append((x, y, u, steps + 1))
    return -1
```

## recall: How do you decide what belongs in the state?
Include exactly what determines the possible next moves and whether you are finished. If two histories allow the same future, they must be the same state.

## recall: Why does "position only" fail in a maze with a key?
The same cell with and without the key allows different moves. Marking the cell as seen forbids walking back over it after picking up the key.

## recall: How do you find the distance from every cell to its nearest source in one BFS?
Put all sources into the queue at distance 0 before starting. It behaves like one extra start vertex joined to all of them.

## recall: How does 0-1 BFS keep the frontier ordered?
A free edge leads to the same distance, so its end goes to the front of the deque. An edge of cost 1 goes to the back. The deque then always holds distances d followed by d + 1.

## recall: What do you calculate before running BFS over puzzle states?
The number of possible states and moves per state. Up to a few million in total is realistic in Python. Beyond that, shrink the state or find another idea.
