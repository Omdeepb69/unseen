---
id: ambulance-posts
title: Posts for the ambulances
level: 4
concepts: [scc, topological, dfs]
lookalikes: [components, greedy, max-flow]
tier: cs
minutes: 40
signature: def fewest_posts(n: int, streets: list[list[int]]) -> int:
tell: Reachability along one-way edges, and squares that can reach each other count as one: strongly connected groups.
transfer: false
related: [deadlocked-forms, locked-rooms]
---
# Statement
All streets of a city are one-way. `[a, b]` allows driving from square `a` to square `b`. Ambulances are stationed at some of the n squares, numbered 0 to n − 1. From its post, an ambulance can drive to every square that it reaches along the streets. It need not be able to return.

Return the smallest number of posts from which every square can be reached.

# Constraints
- 1 ≤ n ≤ 20,000
- 0 ≤ len(streets) ≤ 50,000
- Streets from a square to itself and repeated streets are possible

# Hints
1. When does a square need its own post for certain? What if no street leads into it?
2. Three squares form a circle, and no street leads into the circle from outside. How many posts do they need, and does it matter where?
3. Squares that can reach each other behave like a single square. What is left if you shrink all such groups?
4. A graph without circles is left. Each group without an incoming street needs one post. All other groups can be reached from these.

# Coach
## Is it enough to count the squares without an incoming street?
- ( ) Yes, all others can be reached from somewhere :: From somewhere, but perhaps only from each other.
- (x) No, a circle without an entrance needs a post too :: Each square of the circle has an incoming street, yet nobody can drive in from outside.
- ( ) No, squares without an outgoing street count as well :: They are ends of routes. If someone can drive there, they need nothing.

## Why does each group without an entrance need exactly one post?
- (x) From one of its squares all of them are reached :: So one is enough. And nobody can come from outside, so one is needed.
- ( ) Because a group is always a circle :: It can be any tangle in which everyone reaches everyone.
- ( ) It needs one per square, to be safe :: Within the group, each square can be reached from each other one.

## Why do the groups without an entrance reach everything else?
- ( ) Because the city is connected :: It need not be. There may be separate districts.
- ( ) Because every group has only one entrance :: It can have any number.
- (x) Going backwards from any group ends at one :: The shrunken graph has no circle, so a walk against the arrows must stop, and it stops where no street leads in.

# Brute
time: O(n × (n + m)) for m streets
space: O(n²)
For every square, compute everything it can reach. A square lies in a group without an entrance if everyone who reaches it can also be reached from it. Count one square for each such group: the one with the smallest number.

```python
def fewest_posts(n, streets):
    graph = [[] for _ in range(n)]
    for a, b in streets:
        graph[a].append(b)
    reach = []
    for s in range(n):
        seen = {s}
        stack = [s]
        while stack:
            for w in graph[stack.pop()]:
                if w not in seen:
                    seen.add(w)
                    stack.append(w)
        reach.append(seen)
    posts = 0
    for v in range(n):
        sources = [u for u in range(n) if v in reach[u]]
        if min(sources) == v and all(u in reach[v] for u in sources):
            posts += 1
    return posts
```

# Optimal
time: O(n + m)
space: O(n + m)
Kosaraju's algorithm numbers the strongly connected groups: note the settling order of a DFS, then walk through the reversed streets in the opposite order. Afterwards, look at each street once. If it leads into another group, that group has an entrance.

```python
def fewest_posts(n, streets):
    graph = [[] for _ in range(n)]
    back = [[] for _ in range(n)]
    for a, b in streets:
        graph[a].append(b)
        back[b].append(a)

    seen, settled = [False] * n, []
    for s in range(n):                   # 1. settling order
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

    group, count = [-1] * n, 0
    for s in reversed(settled):          # 2. groups
        if group[s] != -1:
            continue
        group[s] = count
        todo = [s]
        while todo:
            for w in back[todo.pop()]:
                if group[w] == -1:
                    group[w] = count
                    todo.append(w)
        count += 1

    entered = {group[b] for a, b in streets if group[a] != group[b]}
    return count - len(entered)          # 3. no entrance
```

# Idiomatic
time: O(n + m)
space: O(n + m)
The groups themselves are not needed. The square that settles last lies in a group without an entrance. Put a post there and mark all it reaches, on the **original** streets. The latest-settled square that is still unmarked lies in such a group again, for the same reason. So the number of starts is the answer.

```python
def fewest_posts(n, streets):
    graph = [[] for _ in range(n)]
    for a, b in streets:
        graph[a].append(b)

    def starts(order, settled):
        seen, chosen = set(), []
        for s in order:
            if s in seen:
                continue
            chosen.append(s)
            seen.add(s)
            stack = [(s, iter(graph[s]))]
            while stack:
                v, rest = stack[-1]
                w = next((w for w in rest if w not in seen), None)
                if w is None:
                    settled.append(stack.pop()[0])
                else:
                    seen.add(w)
                    stack.append((w, iter(graph[w])))
        return chosen

    settled = []
    starts(range(n), settled)
    return len(starts(settled[::-1], []))
```

# Correctness
**At least as many are needed.** Take a group that no street enters from outside. Any post that reaches it must lie inside it. Different groups share no square, so each of them needs its own post.

**As many are enough.** Put one post into each group without an entrance. Take any square and its group. If the group has an entrance, go to the group from which the street comes, and repeat. The shrunken graph has no circle, so this ends at a group without an entrance. Its post reaches all squares of its own group, and by following these streets forwards, also the square we began with.

# Wrong turns
- Ignoring direction and counting connected components. With the streets 0 → 2 and 1 → 2 there is one component, but two posts are needed.
- Counting squares without an incoming street.
- Starting a walk from each unseen square in the order 0, 1, 2 and counting the starts. With the street 1 → 0, that gives 2 instead of 1.

# Interview
- Where can the posts stand? => At any square of each group without an entrance. The number of solutions is the product of the sizes of these groups.
- What if every ambulance must be able to return? => Then each group needs its own post, so the answer is the number of strongly connected groups.
- How many streets must be added so that one post is enough? => With c groups without an entrance, c − 1 streets: from the first of these groups to each of the others.

# Edge cases
- No streets: n posts.
- One large circle: 1.
- Streets from a square to itself do not count as an entrance.
- Separate districts.

# Bug
tag: missed-case
It counts the squares without an incoming street. A circle that nobody can enter has no such square, so it gets no ambulance.

```python
def fewest_posts(n, streets):
    entered = {b for a, b in streets if a != b}
    return n - len(entered)
```

# Tests
```tests
entry = "fewest_posts"
examples = [
    ((5, [[0, 1], [1, 2], [2, 0], [2, 3], [4, 3]]), 2, "one in the circle 0, 1, 2 and one at 4"),
    ((3, [[0, 1], [1, 2]]), 1, "a post at 0 reaches everything"),
    ((4, [[0, 1], [1, 0], [2, 3], [3, 2]]), 2, "two separate circles"),
]
edges = [((1, []), "single"), ((3, []), "no-streets"), ((3, [[0, 2], [1, 2]]), "two-into-one"), ((2, [[1, 0]]), "backwards"), ((3, [[0, 0], [0, 1], [0, 1], [1, 2]]), "self-loop-and-duplicate"), ((4, [[0, 1], [1, 2], [2, 3], [3, 0]]), "one-circle"), ((4, [[1, 0], [1, 2], [2, 1], [3, 0]]), "circle-at-the-start")]
def gen(rng):
    n = rng.randint(1, 7)
    return (n, [[rng.randrange(n), rng.randrange(n)] for _ in range(rng.randint(0, 9))])
def big(rng, n):
    return (n, [[v, v + 1] for v in range(n - 1)] + [[rng.randrange(n), rng.randrange(n)] for _ in range(n // 20)])
sizes = [300, 1200, 4500]
```
