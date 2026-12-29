---
id: floyd-warshall
claim: Allow one more stopover at a time, and every pair of vertices needs one comparison per stopover.
minutes: 18
---
## say: Every pair at once
A taxi company with 200 stands wants a table with the shortest distance between every two stands. [[dijkstra]] gives one row of it per run, so 200 runs fill the table. That works when no edge is negative.

There is another way, with three loops and no heap. It starts from a different question. Not "which vertex is closest?", but "**which stopovers am I allowed to use?**"

## predict: One stopover is opened
The table holds direct roads. Now vertex 1 may be used as a stopover. What does this print?

```python
inf = float("inf")
d = [[0, 4, inf],
     [4, 0, 3],
     [inf, 3, 0]]
through = d[0][1] + d[1][2]
d[0][2] = min(d[0][2], through)
print(d[0][2])
```

- (x) 7 :: 4 to the stopover and 3 from there. The old value was infinite.
- ( ) inf :: There is no direct road, but the way over 1 now counts, and it is finite.
- ( ) 3 :: That is only the second part of the trip.

## say: The question that shrinks
Call `best(k, i, j)` the shortest route from i to j whose stopovers all come from the vertices 0 to k. What happens to it when vertex k is opened?

The best route either ignores k or uses it. If it uses k, it passes k once, so it splits into i → k and k → j, and both halves use only stopovers below k.

best(k, i, j) = min(best(k−1, i, j), best(k−1, i, k) + best(k−1, k, j))

This is a DP from [[dp-transitions]]: the state is (allowed stopovers, start, end). When all vertices are allowed, the table holds the truth.

## key: The stopover loop is outermost
```python
for k in range(n):
    for i in range(n):
        for j in range(n):
            d[i][j] = min(d[i][j], d[i][k] + d[k][j])
```

After round k, `d[i][j]` is the shortest route from i to j with stopovers among 0 to k. The order of `i` and `j` does not matter. The place of `k` does.

## watch: Three stands
Direct roads: 0 to 2 costs 9, 0 to 1 costs 2, 1 to 2 costs 3. Watch the single cell that changes.

```python
inf = float("inf")
d = [[0, 2, 9],
     [inf, 0, 3],
     [inf, inf, 0]]
n = 3
for k in range(n):
    for i in range(n):
        for j in range(n):
            if d[i][k] + d[k][j] < d[i][j]:
                d[i][j] = d[i][k] + d[k][j]
print(d)
```

## quiz: The wrong nesting
You write the loops as `for i`, `for j`, `for k`. What do you get?

- ( ) The same result, only in a different order :: Each pair is then finished before later pairs have learned their stopovers, so it can miss routes with several stops.
- (x) Distances that are sometimes too large :: The pair (i, j) is decided once, using `d[i][k]` values that may not be final yet. Routes with two or more stopovers can be missed.
- ( ) Distances that are sometimes too small :: Every value written is the length of a real route, so nothing can fall below the truth.

## say: Why no second table?
The recurrence reads the previous round, yet the code overwrites a single table. Does round k ever read a value it has already changed?

It reads `d[i][k]` and `d[k][j]`. In round k these could change only through `d[i][k] + d[k][k]`, and `d[k][k]` is 0 as long as there is no negative cycle. So they stay as they were. One table is enough, and memory drops from n³ to n².

## quiz: What does it cost?
How large may n be for this in plain Python, within a few seconds?

- ( ) About 10,000, since the loops are so short :: n³ is 1,000,000,000,000. No short loop body rescues that.
- ( ) About 30 :: That is only 27,000 comparisons, a few milliseconds.
- (x) About 300 :: 27,000,000 comparisons take roughly two to four seconds. Fewer when the inner loop is a comprehension.

## order: Rows at a time
The inner loop can work on whole rows, which runs several times faster in Python. Assemble it.

```python
inf = float("inf")
d = [[0, 1, inf], [inf, 0, 1], [1, inf, 0]]
for k in range(3):
    through = d[k]
    for i in range(3):
        a = d[i][k]
        if a < inf:
            d[i] = [min(x, a + y) for x, y in zip(d[i], through)]
print(d)
```

```distract
        a = d[k][i]
    through = d[i]
```

## say: Negative edges and negative cycles
Nothing in the argument needed positive costs, so negative edges are fine.

A negative cycle shows itself on the diagonal: if `d[v][v]` falls below 0, there is a round trip from v that costs less than nothing. Then the distances of all pairs that can touch that cycle are meaningless.

So the check after the loops is one line: `any(d[v][v] < 0 for v in range(n))`.

## say: More than distances
"Allow one more stopover" fits any question where two halves combine into a whole:

- Reachability: `r[i][j] = r[i][j] or (r[i][k] and r[k][j])`. This is called the **transitive closure**.
- Smallest possible largest step: `min(d[i][j], max(d[i][k], d[k][j]))`.

And when is it the wrong tool? For one start vertex, use Dijkstra or Bellman-Ford. For 10,000 vertices with few edges, run Dijkstra from each vertex: O(n × m log n) is far below n³, and you can keep only the rows you need.

## fix: Preparing the table
The three loops are correct here. But roads go both ways, and the results are wrong when two different roads join the same stands. Repair the preparation.

- hint: What does the table contain after reading `(0, 1, 2)` and then `(0, 1, 8)`?
- hint: A later road must not overwrite a shorter one.
- hint: Use `min` when a road is entered, in both directions.

```python
def table(n, roads):
    inf = float("inf")
    d = [[inf] * n for _ in range(n)]
    for v in range(n):
        d[v][v] = 0
    for a, b, km in roads:
        d[a][b] = km
        d[b][a] = km
    for k in range(n):
        for i in range(n):
            for j in range(n):
                d[i][j] = min(d[i][j], d[i][k] + d[k][j])
    return [[-1 if x == inf else x for x in row] for row in d]
```

```tests
entry = "table"
cases = [((2, [(0, 1, 2), (0, 1, 8)]), [[0, 2], [2, 0]], "two roads, longer one last"), ((3, [(0, 1, 4), (1, 2, 3)]), [[0, 4, 7], [4, 0, 3], [7, 3, 0]]), ((2, []), [[0, -1], [-1, 0]], "no road"), ((2, [(0, 0, 5), (0, 1, 1)]), [[0, 1], [1, 0]], "a road back to the same stand")]
```

```solution
def table(n, roads):
    inf = float("inf")
    d = [[inf] * n for _ in range(n)]
    for v in range(n):
        d[v][v] = 0
    for a, b, km in roads:
        d[a][b] = min(d[a][b], km)
        d[b][a] = min(d[b][a], km)
    for k in range(n):
        for i in range(n):
            for j in range(n):
                d[i][j] = min(d[i][j], d[i][k] + d[k][j])
    return [[-1 if x == inf else x for x in row] for row in d]
```

## write: The best meeting place
Roads `(a, b, km)` go both ways and connect all n towns. Choose the town for a festival so that the **farthest** visitor has the shortest possible trip. Return the smallest such town number.

- hint: You need the distances between all pairs, and n is small.
- hint: The farthest visitor of town v is the largest value in row v.
- hint: `min(range(n), key=...)` returns the first town with the smallest key.

```python
def meeting_place(n, roads):
    pass
```

```tests
entry = "meeting_place"
cases = [((3, [(0, 1, 2), (1, 2, 2)]), 1, "the middle"), ((1, []), 0, "one town"), ((4, [(0, 1, 1), (1, 2, 1), (2, 3, 1)]), 1, "a tie takes the smaller number"), ((4, [(0, 1, 10), (0, 2, 1), (2, 3, 1), (3, 1, 1)]), 2)]
def big(rng, n): return (n, [(v, rng.randrange(v), rng.randint(1, 50)) for v in range(1, n)] + [(rng.randrange(n), rng.randrange(n), rng.randint(1, 200)) for _ in range(n)])
sizes = [15, 30, 60]
```

```solution
def meeting_place(n, roads):
    inf = float("inf")
    d = [[inf] * n for _ in range(n)]
    for v in range(n):
        d[v][v] = 0
    for a, b, km in roads:
        d[a][b] = min(d[a][b], km)
        d[b][a] = min(d[b][a], km)
    for k in range(n):
        through = d[k]
        for i in range(n):
            a = d[i][k]
            d[i] = [min(x, a + y) for x, y in zip(d[i], through)]
    return min(range(n), key=lambda v: max(d[v]))
```

## recall: What does d[i][j] mean after round k of Floyd-Warshall?
The length of the shortest route from i to j whose stopovers all have numbers 0 to k.

## recall: Why must the stopover loop be the outermost one?
Round k needs `d[i][k]` and `d[k][j]` to be final for all smaller stopovers. With k inside, a pair is decided once, using values that are not final.

## recall: How do you see a negative cycle after Floyd-Warshall?
A diagonal entry is below 0: there is a round trip from that vertex with a negative total.

## recall: When is running Dijkstra from every vertex better than Floyd-Warshall?
When the graph is sparse and no edge is negative. O(n × m log n) is then far smaller than n³.
