---
id: euler-paths
claim: To use every edge once, you must leave each vertex as often as you enter it.
minutes: 20
---
## say: Every street, once
A road sweeper wants to drive through every street of a village exactly once. Where must it start, and is it possible at all?

With 30 streets, trying all orders is hopeless. But look at one crossing in the middle of the tour. Every time the sweeper arrives by one street, it must leave by **another**. Streets at a crossing are used up in pairs.

So what does it mean when a crossing has 3 streets?

## predict: Count the odd ones
Streets of a village as pairs of crossings. What does this print?

```python
from collections import Counter
streets = [("A", "B"), ("B", "C"), ("C", "A"), ("C", "D")]
degree = Counter()
for a, b in streets:
    degree[a] += 1
    degree[b] += 1
print(sorted(v for v in degree if degree[v] % 2 == 1))
```

- ( ) ['A', 'B'] :: A and B have two streets each: arrive by one, leave by the other.
- (x) ['C', 'D'] :: C has 3 streets and D has 1. Neither can be paired up completely.
- ( ) ['D'] :: The odd crossings always come in even numbers, because the degrees add up to twice the number of streets.

## say: What an odd crossing means
A crossing with 3 streets can be paired once and leaves one street over. That street is used either to **start** there or to **stop** there. A route has one start and one stop, so at most two crossings can be odd.

- **0 odd crossings**: the route can return to its start. This is an **Euler circuit**.
- **2 odd crossings**: it must start at one and end at the other. This is an **Euler path**.
- **More than 2**: impossible.

And all streets must hang together: every vertex that has an edge must be in one component, as in [[components]].

## key: Degrees and connection are enough
An undirected graph has an Euler path exactly when its edges are connected and **0 or 2** vertices have an odd degree.

In a directed graph, compare arrivals and departures: they are equal everywhere, except that the start may have one more edge going out, and the end one more coming in.

That this is not only necessary but **sufficient** is shown by the construction that follows.

## quiz: The famous question
A graph is connected and has 7 vertices with odd degree. What do you conclude?

- ( ) No Euler path exists, since 7 is more than 2 :: The conclusion follows, but look again: can there be 7 odd vertices at all?
- (x) Somebody miscounted :: The degrees sum to 2m, an even number. An odd number of odd degrees would give an odd sum.
- ( ) An Euler path exists if one edge is removed :: Removing one edge changes two degrees. And the count itself is impossible.

## say: Why walking on blindly gets stuck
Start in A with the streets A-B, B-C, C-A and also B-D, D-E, E-B. All degrees are even.

Walk A, B, C, A. Now you are stuck: A has no unused street, and the triangle through D is still untouched. Yet nothing is lost: a vertex on your loop, here B, still has unused edges. Walk a second loop from there and **insert** it into the first.

Because all remaining degrees are still even, a walk can only get stuck where it began. So every side trip returns to its vertex and can be inserted. Repeat until no edge is left. This is **Hierholzer's algorithm**.

## watch: Loops insert themselves
The stack is the current walk. A vertex with no unused edge left is written down. The walk gets stuck in A after three edges. Watch how the triangle through D still ends up in the middle.

```python
graph = {"A": ["B"], "B": ["D", "C"], "C": ["A"],
         "D": ["E"], "E": ["B"]}     # directed

stack = ["A"]
route = []
while stack:
    v = stack[-1]
    if graph[v]:
        stack.append(graph[v].pop())   # use an edge
    else:
        route.append(stack.pop())      # stuck: write down
route.reverse()
print(route)
```

## quiz: Why reversed?
Why is the route written down when a vertex is **stuck**, and reversed at the end?

- ( ) Because a stack always gives results backwards :: The order on the stack is the order of walking. What matters is the moment of writing down.
- (x) The first vertex to get stuck is the end of the route :: Nothing can follow it. Side trips found later on the way back are written after it, so after reversal they come before it, at the place where they belong.
- ( ) Because the edges are directed :: The same procedure, with the same reversal, is used for undirected graphs.

## say: Undirected edges are used twice
In an undirected graph, the edge a-b is stored at both ends. If you use it from a, it must disappear at b too.

Searching and removing it from b's list costs O(degree). Better: number the edges, store `(neighbour, number)`, and keep one list `used`. When an edge comes off a list, skip it if its number is already used.

Every edge comes off each list once, so the total cost is O(n + m).

## order: The core loop
Assemble the route for a directed graph that is known to have an Euler path from 0.

```python
graph = [[1, 2], [0], [3], []]
stack, route = [0], []
while stack:
    v = stack[-1]
    if graph[v]:
        stack.append(graph[v].pop())
    else:
        route.append(stack.pop())
print(route[::-1])
```

```distract
    v = stack.pop()
        route.append(v)
```

## quiz: Two similar questions
Two tasks for a tour guide: (1) use every **street** exactly once, (2) visit every **square** exactly once. How do they compare?

- ( ) Both are solved by the same algorithm :: Squares and streets play different roles. The pairing argument is about edges only.
- ( ) Both are hard, there is no fast method :: For (1), counting degrees and walking once is enough: O(n + m).
- (x) (1) is fast, for (2) no fast method is known :: (2) is the Hamiltonian path problem. The best known exact methods need exponential time, such as a DP over subsets.

## fix: Where to start
All tickets `(a, b)` must be used, each once, in one route. A route is known to exist. This version starts at the smallest city and loses tickets. Repair the choice of the start.

- hint: Try the tickets `("B", "A")` and `("A", "C")`.
- hint: If the route does not return to its start, the start has one more departure than arrivals.
- hint: Compute departures minus arrivals. Take a city where it is 1, and if there is none, any city with a departure.

```python
from collections import defaultdict

def use_all(tickets):
    graph = defaultdict(list)
    for a, b in tickets:
        graph[a].append(b)
    start = min(graph)
    stack, route = [start], []
    while stack:
        v = stack[-1]
        if graph[v]:
            stack.append(graph[v].pop())
        else:
            route.append(stack.pop())
    return route[::-1]
```

```tests
entry = "use_all"
cases = [(([("B", "A"), ("A", "C")],), ["B", "A", "C"]), (([("A", "B"), ("B", "A")],), ["A", "B", "A"], "a round trip"), (([("C", "A"), ("A", "B"), ("B", "A")],), ["C", "A", "B", "A"]), (([("X", "Y")],), ["X", "Y"], "one ticket")]
def check(args, got):
    from collections import Counter
    return Counter(zip(got, got[1:])) == Counter(args[0])
```

```solution
from collections import Counter, defaultdict

def use_all(tickets):
    graph = defaultdict(list)
    extra = Counter()
    for a, b in tickets:
        graph[a].append(b)
        extra[a] += 1
        extra[b] -= 1
    start = tickets[0][0]
    for v in extra:
        if extra[v] == 1:
            start = v
    stack, route = [start], []
    while stack:
        v = stack[-1]
        if graph[v]:
            stack.append(graph[v].pop())
        else:
            route.append(stack.pop())
    return route[::-1]
```

## say: Hidden Euler paths
The sign of this pattern: **every item is used exactly once, and neighbours must match**.

- Dominoes: numbers are vertices, each stone is an edge. Can all stones form one row?
- Pieces of text of length 3 that overlap in 2 letters: `abc` is an edge from `ab` to `bc`. This is how short readings are joined into a longer sequence.

The usual mistake is to make the items vertices. Then you search for a Hamiltonian path, which is hard. Make the **items edges**, and the task becomes a count of degrees.

## lab: graph
Draw the envelope: a square with both diagonals and a roof on top. Count the degrees and predict where a drawing without lifting the pen must start.

## write: One row of dominoes
Each stone is a pair `(a, b)` with numbers from 0 to 1,000 and may be turned around. Return `True` if all stones can be laid in one row so that touching halves are equal. No stones count as `True`.

- hint: The numbers are vertices and the stones are edges.
- hint: Turning a stone is allowed, so the graph is undirected. Count the odd degrees. A double like (3, 3) adds 2.
- hint: Also check that all numbers that occur lie in one component.

```python
def one_row(stones):
    pass
```

```tests
entry = "one_row"
cases = [(([(1, 2), (3, 2), (3, 1)],), True), (([(1, 2), (3, 4)],), False, "two separate groups"), (([(0, 1), (0, 2), (0, 3)],), False, "four odd numbers"), (([],), True, "no stones"), (([(5, 5), (5, 6)],), True, "a double"), (([(1, 1), (2, 2)],), False, "even degrees, but separate")]
def big(rng, n): return ([(i % 1000, (i + 1) % 1000) for i in range(n)],)
sizes = [3000, 10000, 30000]
```

```solution
from collections import defaultdict

def one_row(stones):
    if not stones:
        return True
    graph = defaultdict(list)
    for a, b in stones:
        graph[a].append(b)
        graph[b].append(a)
    if sum(len(graph[v]) % 2 for v in graph) > 2:
        return False
    start = stones[0][0]
    seen, stack = {start}, [start]
    while stack:
        for w in graph[stack.pop()]:
            if w not in seen:
                seen.add(w)
                stack.append(w)
    return len(seen) == len(graph)
```

## recall: Why can at most two vertices have an odd degree in an Euler path?
In the middle of a route, edges at a vertex are used in pairs: one in, one out. Only the start and the end may have one unpaired edge.

## recall: Why does Hierholzer write down a vertex only when it is stuck?
A stuck vertex has no unused edge, so it ends the remaining route. Loops found while backing up are inserted at the right place, and the list is reversed at the end.

## recall: Even degrees everywhere, yet no Euler circuit. How is that possible?
The edges lie in several components. Degrees do not check connection, so it must be checked separately.

## recall: "Use every item once, neighbours must match." How do you model it, and why?
Items as edges, the matching ends as vertices. That gives an Euler path in linear time. Items as vertices would give a Hamiltonian path, for which no fast method is known.
