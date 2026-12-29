---
id: components
claim: Start a walk from every vertex that is still unseen; the number of starts is the number of separate pieces.
minutes: 20
---
## say: How many islands of people?
Ten people, and a list of who knows whom. A rumour started by one person reaches everyone connected to them, directly or through others. How many people must you tell so that everybody hears it?

One walk from Ana finds everyone in her piece. It says nothing about the rest. But it leaves evidence: whoever is still **unseen** cannot be in Ana's piece.

So tell one of them, walk again, and repeat until nobody is unseen.

## predict: Count the starts
What does this print?

```python
graph = [[1], [0, 2], [1], [4], [3], []]
seen = set()
starts = 0
for v in range(len(graph)):
    if v not in seen:
        starts += 1
        seen.add(v)
        stack = [v]
        while stack:
            for w in graph[stack.pop()]:
                if w not in seen:
                    seen.add(w)
                    stack.append(w)
print(starts)
```

- ( ) 2 :: Vertex 5 has no neighbours. It is still a piece of its own and needs its own start.
- (x) 3 :: The pieces are {0, 1, 2}, {3, 4} and {5}. Each one triggers exactly one start.
- ( ) 6 :: That would be one start per vertex. The walk from 0 already marks 1 and 2.

## key: One start, one component
A **connected component** is a largest group of vertices that can all reach each other.

A walk from v marks all of v's component and nothing else. So the outer loop starts a walk exactly once per component, and each vertex gets exactly one label.

## quiz: Is this n walks?
The outer loop runs n times and a walk can cost O(n + m). Is the total O(n × (n + m))?

- ( ) Yes, a loop around a search multiplies :: That would be right if every search could cover the whole graph again. Here `seen` is shared.
- (x) No, all walks together cost O(n + m) :: Each vertex is pushed once in the entire run and its neighbour list is read once. The walks share one budget.
- ( ) No, because there are few components :: With n isolated vertices there are n walks, and the total is still O(n).

## watch: Label the pieces
A number per component answers "same piece?" for any two vertices with one comparison. Watch `label` fill up.

```python
def label_pieces(graph):
    label = [-1] * len(graph)
    piece = 0
    for v in range(len(graph)):
        if label[v] != -1:
            continue
        label[v] = piece
        stack = [v]
        while stack:
            u = stack.pop()
            for w in graph[u]:
                if label[w] == -1:
                    label[w] = piece
                    stack.append(w)
        piece += 1
    return label

print(label_pieces([[2], [3], [0, 4], [1], [2]]))
```

## say: A grid is a graph already
A map with land `#` and water `.` hides a graph. Each land cell is a vertex. Two land cells that share a side have an edge. An island is a component.

Do not build the neighbour lists. Compute them when you need them:

```python
for x, y in ((i+1, j), (i-1, j), (i, j+1), (i, j-1)):
    if 0 <= x < rows and 0 <= y < cols:
        ...
```

A grid with r rows and c columns has n = r × c vertices and at most about 2n edges, so one full pass costs O(r × c).

## order: Count the islands
Each start wipes out one island by turning its cells into water.

```python
grid = [list("##.."), list("...#"), list("#..#")]
count = 0
for i in range(3):
    for j in range(4):
        if grid[i][j] == "#":
            count += 1
            grid[i][j], stack = ".", [(i, j)]
            while stack:
                a, b = stack.pop()
                for x, y in ((a+1, b), (a-1, b), (a, b+1), (a, b-1)):
                    if 0 <= x < 3 and 0 <= y < 4 and grid[x][y] == "#":
                        grid[x][y] = "."
                        stack.append((x, y))
print(count)
```

```distract
                    if grid[x][y] == "#":
                        count += 1
```

## quiz: The forgotten lower bound
You check `x < rows and y < cols` but forget `0 <= x`. In Python, what happens at the top row?

- ( ) An IndexError, so you notice at once :: `grid[-1]` is legal in Python. It is the last row.
- ( ) Nothing, negative indexes are skipped :: They are not skipped. They count from the end.
- (x) The top row is treated as touching the bottom row :: The map silently wraps around, and islands on opposite sides are merged. There is no error to warn you.

## say: When the edges arrive one at a time
Suppose friendships are added during the day, and after each one you must report the number of groups. Walking the whole graph after every new edge costs O(m × (n + m)).

[[union-find]] handles this. Start with n groups. For each new edge, merge the two groups; if they were different, the count drops by one. Each edge costs almost constant time.

Which one to use?

- The graph is complete and you need one answer or a label per vertex: walk it.
- Edges arrive over time and pieces only **merge**: union find.
- Edges are **removed**: union find cannot split. Try processing the removals backwards, as additions.

## fill: Groups after every friendship
Return a list with the number of separate groups after each friendship is added.

- hint: At the start everyone is alone, so there are n groups.
- hint: The count changes only when the two people had different roots.

```python
def groups_over_time(n, pairs):
    parent = list(range(n))

    def find(v):
        while parent[v] != v:
            parent[v] = parent[parent[v]]
            v = parent[v]
        return v

    groups = ___
    result = []
    for a, b in pairs:
        ra, rb = find(a), find(b)
        if ___:
            parent[ra] = rb
            groups -= 1
        result.append(groups)
    return result
```

```tests
entry = "groups_over_time"
cases = [((4, [(0, 1), (2, 3), (1, 0), (1, 2)]), [3, 2, 2, 1]), ((3, []), [], "no pairs"), ((2, [(0, 0), (0, 1)]), [2, 1], "a pair with itself")]
```

```solution
def groups_over_time(n, pairs):
    parent = list(range(n))

    def find(v):
        while parent[v] != v:
            parent[v] = parent[parent[v]]
            v = parent[v]
        return v

    groups = n
    result = []
    for a, b in pairs:
        ra, rb = find(a), find(b)
        if ra != rb:
            parent[ra] = rb
            groups -= 1
        result.append(groups)
    return result
```

## quiz: One-way streets
A graph is **directed**. You run the "count the starts" loop, following edges forwards. Vertices 0 and 1, one edge from 1 to 0. How many starts?

- (x) 2, although the same graph with the edge reversed gives 1 :: Starting at 0 finds only 0, then 1 is a new start. The number depends on the numbering, so it measures nothing.
- ( ) 1, because they are joined by an edge :: They are joined, but the walk from 0 cannot follow the edge backwards.
- ( ) 0, because neither can reach the other both ways :: Every unseen vertex triggers a start, so there is at least one.

## say: The edge of validity
Components, as defined here, need **undirected** edges: if a reaches b, then b reaches a.

For a directed graph, ask which question you mean. If direction does not matter, store each edge both ways first. If "can reach each other" must respect direction, you need strongly connected components, a later lesson.

## lab: graph
Draw three separate pieces, choose BFS and step to the end. Which vertices never leave unseen? Move tool: tap one of them to start again from there. Count the starts you need. Then add one edge between two pieces and predict the count again.

## write: The largest group
People are numbered 0 to n − 1 and `pairs` lists who knows whom, both ways. Return the size of the largest group, or 0 when there are no people.

- hint: Build neighbour lists, then walk from every person who is still unseen.
- hint: Count the vertices you pop during one walk. That count is the size of the group.
- hint: Keep the maximum over all walks, starting at 0.

```python
def largest_group(n, pairs):
    pass
```

```tests
entry = "largest_group"
cases = [((6, [(0, 1), (1, 2), (3, 4)]), 3), ((0, []), 0, "nobody"), ((3, []), 1, "all alone"), ((4, [(0, 1), (1, 2), (2, 3), (3, 0)]), 4, "a cycle"), ((3, [(0, 1), (1, 0)]), 2, "repeated pair")]
def big(rng, n): return (n, [(v, v + 1) for v in range(n - 1)])
sizes = [3000, 10000, 30000]
```

```solution
def largest_group(n, pairs):
    graph = [[] for _ in range(n)]
    for a, b in pairs:
        graph[a].append(b)
        graph[b].append(a)
    seen = [False] * n
    best = 0
    for v in range(n):
        if seen[v]:
            continue
        seen[v] = True
        stack = [v]
        size = 0
        while stack:
            u = stack.pop()
            size += 1
            for w in graph[u]:
                if not seen[w]:
                    seen[w] = True
                    stack.append(w)
        best = max(best, size)
    return best
```

## recall: Why does a walk from every unseen vertex cost O(n + m) in total, not per walk?
All walks share one set of seen vertices. Each vertex is pushed once and its neighbour list read once in the entire run.

## recall: When is union find better than a walk for components?
When edges arrive one at a time and you need answers in between. It merges two groups in almost constant time instead of walking the graph again.

## recall: Why can union find not handle removed edges, and what trick helps?
It forgets which edges held a group together, so it cannot split. If all removals are known in advance, process them backwards as additions.

## recall: Why is "number of starts" meaningless in a directed graph?
Reaching is not mutual there. Whether a vertex is found by an earlier walk depends on which vertex you started from, so the count changes with the numbering.
