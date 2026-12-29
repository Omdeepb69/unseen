---
id: deadlocked-forms
title: Forms that need each other
level: 3
concepts: [cycles, dfs]
lookalikes: [union-find, bipartite, dp-1d]
tier: interview
minutes: 25
signature: def all_obtainable(requires: list[list[int]]) -> bool:
tell: "Can everything be finished" when things require each other: is there a directed cycle?
transfer: false
related: [kitchen-order, locked-rooms, ambulance-posts]
---
# Statement
An office issues forms numbered 0 to n − 1. To obtain form `i`, you must hand in all forms listed in `requires[i]`. A handed-in form is returned to you, so it can be used again. Everybody starts with no forms.

Return `True` if every form can be obtained, and `False` otherwise.

# Constraints
- 1 ≤ n ≤ 20,000
- At most 50,000 requirements in total
- A form never lists the same requirement twice

# Hints
1. Form 0 requires form 1, form 1 requires form 2. When does this chain become a problem?
2. Draw an arrow from each form to its requirements. Which shape in this picture makes a form impossible?
3. Follow the arrows depth-first. Meeting a form that was seen before is not always bad. When is it?
4. Keep three states: unseen, on the current path, settled. An arrow to a form on the current path closes a circle.

# Coach
## Two different forms both require form 7. Is that a problem?
- ( ) Yes, form 7 is needed twice :: Forms are returned, so one copy is enough.
- (x) No, as long as form 7 can be obtained :: Two arrows into one vertex are harmless. Only a circle blocks.
- ( ) Yes, a walk meets form 7 twice :: That is why "seen before" is the wrong test for a circle.

## You are on the path 0 → 3 → 5 and find an arrow from 5 to 3. What does it mean?
- (x) 3 and 5 can never be obtained :: 3 requires 5 and 5 requires 3, directly or through others.
- ( ) 3 was already checked, so 5 is fine :: 3 has not been settled. It is still waiting for the result of 5.
- ( ) 5 has to be obtained before 3 :: Yes, and also the other way round. That is the contradiction.

## A form was settled without finding a circle. You meet it again on another path. What do you do?
- ( ) Explore it again, since the path is different :: Everything below it leads to no circle, whatever way you came. Repeating this costs up to n times more.
- ( ) Report a circle :: Its own path ended long ago. This arrow does not lead back to anything open.
- (x) Skip it :: Its result is final. That is what makes the method linear.

# Brute
time: O(n × (n + r)) for r requirements
space: O(n + r)
A form is impossible if following its requirements leads back to it, or to a form in such a circle. If any circle exists, some form can reach itself. So walk from every form and check whether it comes back to its start.

```python
def all_obtainable(requires):
    for start in range(len(requires)):
        seen = set()
        stack = [start]
        while stack:
            for w in requires[stack.pop()]:
                if w == start:
                    return False
                if w not in seen:
                    seen.add(w)
                    stack.append(w)
    return True
```

# Optimal
time: O(n + r)
space: O(n)
Depth-first search with three states. The stack holds the forms on the current path, each with an iterator over the requirements still to be checked. An arrow to an open form closes a circle. A form whose iterator is used up is settled.

```python
def all_obtainable(requires):
    UNSEEN, OPEN, SETTLED = 0, 1, 2
    state = [UNSEEN] * len(requires)
    for start in range(len(requires)):
        if state[start] != UNSEEN:
            continue
        state[start] = OPEN
        stack = [(start, iter(requires[start]))]
        while stack:
            v, rest = stack[-1]
            for w in rest:
                if state[w] == OPEN:
                    return False            # a circle
                if state[w] == UNSEEN:
                    state[w] = OPEN
                    stack.append((w, iter(requires[w])))
                    break
            else:
                state[v] = SETTLED
                stack.pop()
    return True
```

# Idiomatic
time: O(n + r)
space: O(n + r)
Count instead of searching: obtain whatever requires nothing, and see what that makes possible. If every form is obtained, there is no circle. This is shorter than an iterative DFS and has no states to confuse.

```python
def all_obtainable(requires):
    used_by = [[] for _ in requires]
    missing = [len(r) for r in requires]
    for form, needed in enumerate(requires):
        for w in needed:
            used_by[w].append(form)
    ready = [v for v, count in enumerate(missing) if count == 0]
    for v in ready:                  # grows while we read it
        for form in used_by[v]:
            missing[form] -= 1
            if missing[form] == 0:
                ready.append(form)
    return len(ready) == len(requires)
```

# Correctness
**Circle found means impossible.** If v has an arrow to an open form w, the current path leads from w to v. So w requires v and v requires w, directly or through others. The first of them to be obtained would need the other one first.

**No circle found means possible.** If a circle existed, take its first form to be entered, w. All others on the circle are unseen then and can be reached from w, so they are entered before w is settled. The one with the arrow to w finds it open. So the search would have reported it.

Without a circle, each form can be obtained in the order in which the forms are settled: all its requirements are settled before it.

# Wrong turns
- Reporting a circle as soon as a seen form is met. `[[1, 2], [3], [3], []]` has none.
- Union find. It ignores direction and would report a circle for the same example.
- Starting the search only at form 0. A circle may lie where 0 does not lead.

# Interview
- Return the forms that can never be obtained. => Use the counting version. All forms that never become ready are blocked: those on a circle and those that require one of them.
- What if a requirement is "one of these forms is enough"? => Then a form becomes ready at its first available requirement. That is plain reachability from the forms without requirements.
- Why not recursion? => A chain of 20,000 forms needs 20,000 nested calls. Python's default limit is 1,000.

# Edge cases
- A form that requires itself: impossible.
- No requirements at all: possible.
- A long chain.
- Two paths that meet in one form.

# Bug
tag: stale-state
A form stays marked as part of the path after the walk has left it. The second path that reaches it raises a false alarm. The mark has to be removed, or changed to settled, when the walk goes back.

```python
def all_obtainable(requires):
    on_path = [False] * len(requires)

    def fine(v):
        if on_path[v]:
            return False
        on_path[v] = True
        return all(fine(w) for w in requires[v])

    return all(on_path[v] or fine(v) for v in range(len(requires)))
```

# Tests
```tests
entry = "all_obtainable"
examples = [
    (([[1, 2], [3], [3], []],), True, "obtain 3, then 1 and 2, then 0"),
    (([[1], [2], [1]],), False, "1 and 2 require each other"),
    (([[], [1]],), False, "form 1 requires itself"),
]
edges = [(([[],],), "single"), (([[0,],],), "own-need"), (([[], [], []],), "no-requirements"), (([[], [2], [3], [1]],), "away-from-0"), (([[1], [2], [3], [4], []],), "chain"), (([[1, 2, 3], [2, 3], [3], []],), "many-paths")]
def gen(rng):
    n = rng.randint(1, 6)
    p = rng.choice([0.1, 0.4])
    up = rng.random() < 0.6
    return ([sorted({w for w in range(n) if rng.random() < p and (w > v or not up)}) for v in range(n)],)
def big(rng, n):
    return ([[v + 1] for v in range(n - 1)] + [[]],)
sizes = [2000, 6000, 18000]
```
