---
id: scc
claim: Finish times show which group nothing points into; turn the arrows around and that group cannot escape.
minutes: 24
---
## say: One-way streets
A city turns many streets into one-way streets. From some squares you can drive somewhere and never get back. The mayor asks: which squares can all reach **each other**?

In an undirected graph, a single walk answers this. Here it does not. A walk from square a finds everything a can reach. But can those squares reach a?

The direct method checks each pair in both directions, a walk per square: O(n × (n + m)). For 100,000 squares and 200,000 streets that is 30,000,000,000 steps.

## predict: Reaching is not mutual
Which squares are in the same group as 0, meaning both ways? What does this print?

```python
graph = {0: [1], 1: [2], 2: [0, 3], 3: [4], 4: [3]}

def reach(s):
    seen, stack = {s}, [s]
    while stack:
        for w in graph[stack.pop()]:
            if w not in seen:
                seen.add(w)
                stack.append(w)
    return seen

print(sorted(v for v in reach(0) if 0 in reach(v)))
```

- ( ) [0, 1, 2, 3, 4] :: 0 reaches all of them. But 3 and 4 have no way back.
- (x) [0, 1, 2] :: These three form a circle. From 2 a street leads on to 3, and nothing leads back.
- ( ) [0] :: 0 → 1 → 2 → 0 is a round trip, so 1 and 2 belong to the group.

## say: Groups form a DAG
A largest group of vertices that can all reach each other is a **strongly connected component**, or SCC. Every vertex belongs to exactly one.

Shrink each SCC to a single point. The result has no cycle: if group X reached group Y and Y reached X, all their vertices could reach each other, and they would have been one group.

So the shrunken graph is a DAG, and it has an order like in [[topological]]. Some group has no arrow leading in, and some group has no arrow leading out.

## quiz: Where to start a walk
You may start one walk and want it to find exactly one SCC and nothing more. In which group must you start?

- ( ) In a group no arrow leads into :: From there the walk runs on into the following groups and mixes them.
- ( ) Anywhere, the group is found first :: The walk may leave the group before it is complete. Nothing marks the boundary.
- (x) In a group no arrow leads out of :: The walk covers the whole group and cannot leave it. Then remove the group and repeat with the next one.

## key: The last to finish
Run DFS over the whole graph and note the order in which vertices are **settled**. The vertex settled **last** lies in an SCC that no arrow enters from another group.

More generally: if an arrow leads from group X to group Y, the last vertex settled in X is settled later than every vertex of Y.

## say: Why that holds, and the trick
Take an arrow from X to Y. If DFS enters X first, it reaches all of Y through the arrow and settles it before the entry vertex of X. If it enters Y first, it settles all of Y without reaching X, since there is no way back. Either way, X finishes last.

So we can find a group without **incoming** arrows. But we want one without **outgoing** arrows.

Turn every arrow around. The groups stay the same, because a round trip backwards is still a round trip. But "no arrow in" becomes "no arrow out". A walk from the last-settled vertex in the reversed graph is trapped in its group.

This is **Kosaraju's algorithm**: one DFS, reverse the arrows, and walk again in reverse settling order.

## watch: The second pass
The settling order of the first pass is given: 1, 0, 3, 2 for the edges 0 → 1, 1 → 0, 2 → 0, 2 → 3, 3 → 2. Watch each walk stay in its group.

```python
back = {0: [1, 2], 1: [0], 2: [3], 3: [2]}   # reversed
settled = [1, 0, 3, 2]
group = {}
count = 0
for s in reversed(settled):
    if s in group:
        continue
    group[s] = count
    stack = [s]
    while stack:
        v = stack.pop()
        for w in back[v]:
            if w not in group:
                group[w] = count
                stack.append(w)
    count += 1
print(count, group)
```

## quiz: Forgetting to reverse
You run the second pass in the same order, but on the original graph. What happens in the example?

- (x) The walk from 2 swallows 0 and 1 as well :: 2 → 0 exists in the original graph. The walk escapes from its group, and the count is 1 instead of 2.
- ( ) Nothing, the groups are the same in both graphs :: The groups are the same, but the arrows **between** groups are not, and those decide whether a walk is trapped.
- ( ) Each vertex becomes its own group :: The walk still follows all arrows, so it collects too much, not too little.

## fill: Both passes
Return the number of strongly connected components. The first pass uses the iterator stack from [[dfs]], so long chains are fine.

- hint: A vertex is settled when its iterator is used up.
- hint: For an edge `a → b`, the reversed graph stores `a` in the list of `b`.
- hint: The second pass goes through the settling order from the end.

```python
def count_groups(n, edges):
    graph = [[] for _ in range(n)]
    back = [[] for _ in range(n)]
    for a, b in edges:
        graph[a].append(b)
        back[___].append(___)

    seen, settled = [False] * n, []
    for s in range(n):
        if seen[s]:
            continue
        seen[s] = True
        stack = [(s, iter(graph[s]))]
        while stack:
            v, rest = stack[-1]
            for w in rest:
                if not seen[w]:
                    seen[w] = True
                    stack.append((w, iter(graph[w])))
                    break
            else:
                stack.pop()
                settled.append(___)

    grouped, count = [False] * n, 0
    for s in ___(settled):
        if grouped[s]:
            continue
        count += 1
        grouped[s] = True
        todo = [s]
        while todo:
            for w in back[todo.pop()]:
                if not grouped[w]:
                    grouped[w] = True
                    todo.append(w)
    return count
```

```tests
entry = "count_groups"
cases = [((5, [(0, 1), (1, 2), (2, 0), (2, 3), (3, 4), (4, 3)]), 2), ((3, [(0, 1), (1, 2)]), 3, "no cycle"), ((0, []), 0, "empty"), ((4, [(0, 1), (1, 0), (2, 3), (3, 2), (2, 0)]), 2), ((3, [(1, 0), (2, 1), (0, 2)]), 1, "one circle")]
```

```solution
def count_groups(n, edges):
    graph = [[] for _ in range(n)]
    back = [[] for _ in range(n)]
    for a, b in edges:
        graph[a].append(b)
        back[b].append(a)

    seen, settled = [False] * n, []
    for s in range(n):
        if seen[s]:
            continue
        seen[s] = True
        stack = [(s, iter(graph[s]))]
        while stack:
            v, rest = stack[-1]
            for w in rest:
                if not seen[w]:
                    seen[w] = True
                    stack.append((w, iter(graph[w])))
                    break
            else:
                stack.pop()
                settled.append(v)

    grouped, count = [False] * n, 0
    for s in reversed(settled):
        if grouped[s]:
            continue
        count += 1
        grouped[s] = True
        todo = [s]
        while todo:
            for w in back[todo.pop()]:
                if not grouped[w]:
                    grouped[w] = True
                    todo.append(w)
    return count
```

## say: The single-pass alternative
**Tarjan's algorithm** finds the groups in one DFS without reversing. It numbers the vertices as they are entered. For each vertex it keeps `low`: the smallest number of an entry it can get back to within the part that is still ungrouped.

If `low[v]` equals v's own number, nothing in v's subtree gets back above v. Then v and everything still ungrouped below it form one SCC.

Both cost O(n + m). Tarjan reads the graph once and is a little faster. Kosaraju is easier to remember, because each half has a one-line reason. In an interview, choose the one you can explain.

## quiz: What becomes simple after shrinking?
You are asked for the smallest number of squares from which police cars, driving along the arrows, can reach every square. What do you compute?

- ( ) The number of SCCs :: A car can drive from one group into the next. Not every group needs its own.
- (x) The number of SCCs that no arrow enters :: Each of these needs a car, since nobody can drive in. From them, all others are reachable, because walking backwards in a DAG always ends at such a group.
- ( ) The number of vertices with in-degree 0 :: A circle that nobody enters has no such vertex, but it still needs a car.

## order: Groups without an entrance
`group` gives the SCC of each vertex. Print how many groups no arrow enters from another group.

```python
edges = [(0, 1), (1, 0), (1, 2), (2, 3), (3, 2), (4, 2)]
group = [0, 0, 1, 1, 2]
entered = set()
for a, b in edges:
    if group[a] != group[b]:
        entered.add(group[b])
print(len(set(group) - entered))
```

```distract
        entered.add(group[a])
    if a != b:
```

## lab: graph
Turn on arrows and draw two directed circles joined by one arrow. Start DFS in the first circle and see how far it gets. Then start in the second. Turn the joining arrow around and predict both answers again. Which start reaches only its own group?

## write: Can everyone get everywhere?
Return `True` if every square can reach every other one, and `False` otherwise. Two walks are enough.

- hint: You do not need all groups. Is there only one?
- hint: Everything is mutually reachable exactly when 0 reaches all and all reach 0.
- hint: "All reach 0" is the same as "0 reaches all in the reversed graph".

```python
def one_group(n, edges):
    pass
```

```tests
entry = "one_group"
cases = [((3, [(0, 1), (1, 2), (2, 0)]), True), ((3, [(0, 1), (1, 2)]), False, "no way back"), ((1, []), True, "one square"), ((3, [(1, 0), (2, 0), (1, 2), (2, 1)]), False, "0 is a trap"), ((4, [(0, 1), (1, 0), (2, 3), (3, 2)]), False, "two pieces")]
def big(rng, n): return (n, [(v, (v + 1) % n) for v in range(n)] + [(rng.randrange(n), rng.randrange(n)) for _ in range(n)])
sizes = [3000, 10000, 30000]
```

```solution
def one_group(n, edges):
    def reaches_all(pairs):
        graph = [[] for _ in range(n)]
        for a, b in pairs:
            graph[a].append(b)
        seen = {0}
        stack = [0]
        while stack:
            for w in graph[stack.pop()]:
                if w not in seen:
                    seen.add(w)
                    stack.append(w)
        return len(seen) == n

    return reaches_all(edges) and reaches_all((b, a) for a, b in edges)
```

## recall: Why is the graph of shrunken SCCs always a DAG?
If two groups could reach each other, all their vertices could reach each other, so they would be a single group.

## recall: In Kosaraju's algorithm, why does the second pass run on the reversed graph?
The last-settled vertex lies in a group that nothing enters. Reversed, nothing leaves it, so a walk from there finds that group and no more.

## recall: Why does reversing all arrows keep the SCCs unchanged?
A round trip between two vertices, walked backwards, is still a round trip.

## recall: How do you test whether a whole directed graph is strongly connected with two walks?
Pick any vertex. It must reach all others in the graph and also in the reversed graph.
