---
id: matching
claim: Someone without a place asks another to move over; if that chain succeeds, one more pair fits.
minutes: 24
---
## say: Shifts at the festival
Five helpers, five tasks. Each helper can do only some tasks, and each task needs one person. How many tasks can be covered?

Going through the helpers and giving each the first free task is quick. But Ana can do bar and stage, and Bo can only do the bar. If Ana takes the bar, Bo gets nothing.

A person at the table would ask: "Ana, could you take the stage?" That question is the algorithm.

## predict: First come, first served
What does the simple method print?

```python
can = {"Ana": ["bar", "stage"], "Bo": ["bar"],
       "Cy": ["stage", "door"]}
taken = {}
for person in can:
    for task in can[person]:
        if task not in taken:
            taken[task] = person
            break
print(len(taken))
```

- ( ) 3 :: That is possible: Bo bar, Ana stage, Cy door. But nobody asks Ana to move over.
- (x) 2 :: Ana takes the bar, Bo finds nothing, Cy takes the stage.
- ( ) 1 :: Cy still finds the stage free.

## say: The chain of requests
Bo wants the bar. Ana has it. Can Ana go elsewhere? The stage belongs to Cy. Can Cy go elsewhere? The door is free. So Cy moves to the door, Ana to the stage, and Bo gets the bar.

The chain began at a person without a task and ended at a task without a person. Along it, "could do" and "does" alternate. Swap all of them, and there is one more pair than before.

Such a chain is an **augmenting path**. A set of pairs in which nobody occurs twice is a **matching**.

## key: No chain, no improvement
A matching is as large as possible exactly when it has **no augmenting path**.

If a larger matching existed, lay both on top of each other. Every vertex has at most one edge from each, so chains and rings appear. Some chain must contain more edges of the larger one. This chain is an augmenting path.

## watch: Ask, and ask again
`place` returns `True` if the person can be given a task, moving others if needed. Watch the calls nest when Bo arrives.

```python
can = {"Ana": ["bar", "stage"], "Bo": ["bar"]}
does = {}                      # task -> person

def place(person, asked):
    for task in can[person]:
        if task in asked:
            continue
        asked.add(task)
        if task not in does or place(does[task], asked):
            does[task] = person
            return True
    return False

for person in can:
    print(person, place(person, set()))
print(does)
```

## quiz: What is `asked` for?
Why does each search need the set `asked`, and why does it start empty for each new person?

- ( ) It stores which tasks are taken for good :: Nothing is taken for good. That is the point of the method. `does` stores the current state.
- (x) It stops one search from asking for a task twice :: Without it, two people could send each other round for ever. The next person starts with a changed assignment, so earlier answers are outdated.
- ( ) It only makes the output nicer :: Two people who both want one single task would cause endless recursion without it.

## say: Why nobody has to be asked again
A person who gets a task may be moved later, but never loses out: the chain gives every person on it a new task. So the number of placed people only grows.

And a person who could not be placed never can be later. If a search fails, no chain starts at that person, and later improvements do not open one. So one pass over all people is enough.

Cost: one search per person, and each looks at every edge at most once. That is **O(n × m)**.

## order: The heart of it
Assemble the search. `can[p]` lists the tasks of person p by number.

```python
can = [[0, 1], [0], [1, 2]]
does = [-1] * 3
def place(p, asked):
    for t in can[p]:
        if t not in asked:
            asked.add(t)
            if does[t] == -1 or place(does[t], asked):
                does[t] = p
                return True
    return False
print(sum(place(p, set()) for p in range(3)), does)
```

```distract
            if does[t] == -1 and place(does[t], asked):
        return False
```

## quiz: Return too early
You indent the last `return False` one level deeper, so that it stands inside the `for`. What happens?

- ( ) Nothing, the loop ends anyway :: The loop now ends after the first task, whatever the result.
- ( ) The recursion never ends :: It ends sooner than before.
- (x) Each person tries only one task :: After the first failure the function gives up. Too few pairs are found, and only on some inputs.

## say: This is a flow
Draw a source with an edge to every person, an edge from each person to each possible task, and an edge from each task to a sink. All capacities are 1.

Every unit of flow is a pair. "Move over" is the backward edge of the residual graph from [[max-flow]]. The method above is the same algorithm, written without the source and the sink.

Because it is a flow, it can be extended. A task that needs 3 people gets capacity 3 to the sink. A person who takes 2 shifts gets capacity 2 from the source.

For large graphs, **Hopcroft-Karp** searches for many shortest chains at once and needs O(m × √n).

## quiz: Why did it get stuck?
Four helpers can together do only three different tasks. What follows?

- (x) At least one of them stays without a task :: Three tasks take at most three people. Hall's theorem says this kind of shortage is the **only** possible reason why not everyone can be placed.
- ( ) Nothing, it depends on who can do what :: Whatever the details are, three places cannot take four people.
- ( ) At most two of them are placed :: Up to three can be placed, if the possibilities are spread well.

## say: The other side of the coin
Think of a map where every edge is a corridor between a left room and a right room. Guards stand in rooms and watch all corridors that touch them. How few guards are enough?

Each pair of a matching needs its own guard, since the pairs share no room. So there are at least as many guards as pairs. In a [[bipartite]] graph this number is always **enough**: smallest vertex cover = largest matching. It is the max flow = min cut theorem in other words.

That gives one more tool: rooms without any corridor between two of them. The largest such set has n − matching rooms.

## fix: A memory that lies
This should return the largest number of filled tasks. It is sometimes too small. Find the reason.

- hint: Follow the case `[[1, 2], [0, 1], [0]]`: what is in `asked` when the last person arrives?
- hint: Which data must survive from one person to the next, and which must not?
- hint: `asked` belongs to a single search.

```python
def fill_tasks(can, tasks):
    does = [-1] * tasks
    asked = set()

    def place(p):
        for t in can[p]:
            if t not in asked:
                asked.add(t)
                if does[t] == -1 or place(does[t]):
                    does[t] = p
                    return True
        return False

    return sum(place(p) for p in range(len(can)))
```

```tests
entry = "fill_tasks"
cases = [(([[0, 1], [0]], 2), 2, "one has to move over"), (([[1, 2], [0, 1], [0]], 3), 3), (([[0], [0], [0]], 1), 1, "all want the same"), (([[], [0]], 1), 1, "one can do nothing"), (([], 2), 0, "nobody")]
```

```solution
def fill_tasks(can, tasks):
    does = [-1] * tasks

    def place(p, asked):
        for t in can[p]:
            if t not in asked:
                asked.add(t)
                if does[t] == -1 or place(does[t], asked):
                    does[t] = p
                    return True
        return False

    return sum(place(p, set()) for p in range(len(can)))
```

## say: The edge of validity
The method needs **two sides**. If five friends want to form chess pairs, there are no sides, and an odd ring can lead the search astray. General matching needs a more complicated algorithm (the blossom algorithm).

If each pair also has a **value** and the total value counts, the number of pairs is no longer the goal. Then you need the assignment problem: the Hungarian method, a flow with costs, or for up to about 20 people a DP over subsets.

And recursion: a chain can move over as many people as there are. For more than about 1,000 people, write the search with a queue.

## lab: graph
Draw four people on the left and four tasks on the right. Match them greedily by hand until you are stuck, then look for a chain that begins at a person without a task and ends at a free task.

## write: Dominoes on a damaged board
A board has some missing cells: `#` is missing, `.` is there. A domino covers two cells that share a side. Return the largest number of dominoes that fit without overlapping.

- hint: Colour the board like a chessboard. What are the colours of the two cells under a domino?
- hint: White cells are the people, black cells the tasks. A domino is a pair.
- hint: White cells have `(r + c) % 2 == 0`. Store for each black cell the white one it is paired with.

```python
def dominoes(board):
    pass
```

```tests
entry = "dominoes"
cases = [((["..", ".."],), 2), ((["#.", ".#"],), 0, "only corners touch"), ((["...", "...", "..."],), 4, "one cell stays free"), ((["#..", "...", "..#"],), 3), ((["."],), 0, "a single cell"), (([".#.", "..."],), 2, "five cells")]
def big(rng, n): return (["".join(rng.choice("....#") for _ in range(n)) for _ in range(n)],)
sizes = [5, 10, 20]
```

```solution
def dominoes(board):
    rows, cols = len(board), len(board[0])
    partner = {}

    def place(r, c, asked):
        for x, y in ((r+1, c), (r-1, c), (r, c+1), (r, c-1)):
            if not (0 <= x < rows and 0 <= y < cols):
                continue
            if board[x][y] == "#" or (x, y) in asked:
                continue
            asked.add((x, y))
            other = partner.get((x, y))
            if other is None or place(*other, asked):
                partner[x, y] = (r, c)
                return True
        return False

    count = 0
    for r in range(rows):
        for c in range(cols):
            if board[r][c] == "." and (r + c) % 2 == 0:
                count += place(r, c, set())
    return count
```

## recall: When is a matching the largest possible?
When there is no augmenting path: no chain from an unmatched vertex on one side to an unmatched one on the other in which unused and used edges alternate.

## recall: Why does swapping along an augmenting path never leave anyone worse off?
Every matched vertex on the chain gets a new partner, and both free ends get one too. The number of pairs grows by one.

## recall: Why must the set of asked tasks be emptied for each new person?
The assignment has changed since the last search. A task that led nowhere before may now be reachable through someone who can move.

## recall: How is bipartite matching a maximum flow?
Source to each person, person to each possible task, task to sink, all with capacity 1. A unit of flow is a pair, and a backward edge is the request to move over.

## recall: How do dominoes on a board become a bipartite graph?
Colour the cells like a chessboard. Each domino covers one white and one black cell, so cells are vertices and neighbouring cells are possible pairs.
