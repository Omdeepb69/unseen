---
id: floor-by-floor
title: Passing the news down
level: 2
concepts: [tree-traversals, queues]
lookalikes: [backtracking, bst, heaps]
tier: core
minutes: 20
signature: def by_rank(root: TreeNode | None) -> list[list[int]]:
tell: The answer is grouped by distance from the root, so nodes must be handled in order of depth.
transfer: false
related: [view-from-the-east, cave-depth]
---
# Statement
In a theatre company, news travels by phone. The director calls at most two people. Each of them calls at most two others, and so on. Nobody is called twice, so the calls form a binary tree of staff numbers.

Everybody at the same distance from the director hears the news in the same round. Return one list per round, the director's round first. Within a round, keep the order from left to right.

If there is no director, return an empty list. The examples list the tree level by level, with `None` for a missing person.

# Constraints
- 0 ≤ number of people ≤ 100,000
- The tree may be a single chain
- 0 ≤ staff number ≤ 1,000,000,000

# Hints
1. When you have the complete list of people in round 3, how do you get round 4?
2. Which container hands people back in the order in which they were added?
3. While you work on one round, the next one is already being added to the same queue. How do you know where the first ends?
4. Read the queue's length before you start a round. Handle exactly that many people, and add their children behind them.

# Coach
## Which order of visiting fits the question?
- ( ) Down the left side first, then back up and to the right :: Depth-first order mixes the rounds. You can still sort people into rounds by depth, but the walk itself does not follow them.
- (x) All people of one distance before the next distance :: That is the order of the rounds, and a queue produces it.
- ( ) Sorted by staff number :: The numbers are labels. They carry no information about who calls whom.

## In a round there are 4 people, and their 6 children are added while you work. How many do you take out in this round?
- (x) 4, the length measured before the round began :: The 6 children wait behind them and form the next round.
- ( ) Until the queue is empty :: Then children would end up in the same list as their parents.
- ( ) 10, all that are in the queue by the end :: This mixes two rounds, and the added children bring their own children in too.

## The tree can be a chain of 100,000 people. What does that rule out?
- ( ) The queue, since it would hold 100,000 people :: In a chain, the queue holds one person at a time.
- ( ) Any solution in O(n) :: Each person is still handled once.
- (x) Plain recursion, one open call per person :: Python stops at about 1,000 nested calls.

# Brute
time: O(n · h)
space: O(h)
For round 0, 1, 2 and so on, start at the director again and walk down to that depth, collecting whoever is there. Stop when a round is empty. Each round repeats all the walking of the rounds before it. In a chain that adds up to n² / 2 steps.

```python
def by_rank(root):
    out = []
    while True:
        target, found = len(out), []
        stack = [(root, 0)] if root else []
        while stack:
            node, depth = stack.pop()
            if depth == target:
                found.append(node.val)
                continue
            if node.right:
                stack.append((node.right, depth + 1))
            if node.left:
                stack.append((node.left, depth + 1))
        if not found:
            return out
        out.append(found)
```

# Optimal
time: O(n)
space: O(width)
Keep a queue of people who still have to make their calls. One pass of the outer loop is one round: remember the length, take that many people out, and append their children. Nobody is visited twice.

```python
from collections import deque

def by_rank(root):
    out = []
    queue = deque([root] if root else [])
    while queue:
        level = []
        for _ in range(len(queue)):      # this round only
            node = queue.popleft()
            level.append(node.val)
            if node.left:
                queue.append(node.left)
            if node.right:
                queue.append(node.right)
        out.append(level)
    return out
```

# Idiomatic
time: O(n)
space: O(width)
A round can be an ordinary list, and the next round is built from it. No deque and no counting.

```python
def by_rank(root):
    out = []
    level = [root] if root else []
    while level:
        out.append([node.val for node in level])
        level = [child for node in level
                 for child in (node.left, node.right) if child]
    return out
```

# Correctness
**Invariant.** At the start of each outer pass, the queue holds exactly the people at one distance `d`, from left to right.

It is true at the start, for the director at distance 0. During a pass we remove precisely these people and append their children, who are all the people at distance d + 1. Parents are handled from left to right and the left child is added first, so the children stand from left to right too. The invariant holds for the next pass. When the queue is empty, no deeper person exists.

# Wrong turns
- Using `while queue` as the inner loop. It never stops between rounds, and everybody ends up in one list.
- Taking people out with `list.pop(0)`. Each call shifts all remaining entries. A round of 50,000 people then costs over a billion moves.
- Adding `None` for missing people and forgetting to skip it when it is taken out.

# Interview
- How would you return the rounds from the bottom up? => Build them as before and reverse the outer list at the end. That costs O(h).
- What if every second round should be read from right to left? => Keep the walk as it is and reverse every second level before storing it.
- Can a depth-first walk solve it? => Yes. Carry the depth, open a new list when the depth is reached for the first time, and append to `out[depth]`. Going left before right keeps the order.

# Edge cases
- No director: an empty list, not a list with an empty round.
- One person: one round.
- A chain: one person per round.
- A gap in the middle of a round.

# Bug
tag: stale-state
The inner loop asks the queue for its current length again and again. It grows while children are added, so rounds run into each other. The length has to be fixed before the round starts.

```python
from collections import deque

def by_rank(root):
    out = []
    queue = deque([root] if root else [])
    while queue:
        level = []
        i = 0
        while i < len(queue) + len(level):
            node = queue.popleft()
            level.append(node.val)
            if node.left:
                queue.append(node.left)
            if node.right:
                queue.append(node.right)
            i += 1
        out.append(level)
    return out
```

# Tests
```tests
entry = "by_rank"
takes = ["tree"]
examples = [
    (([8, 3, 5, None, 1, 9],), [[8], [3, 5], [1, 9]], "1 is called by 3, and 9 by 5"),
    (([4, 7],), [[4], [7]], "one call"),
    (([],), [], "no director"),
]
edges = [(([6],), "single"), (([1, None, 2, None, 3],), "chain"), (([1, 2, 3, 4, 5, 6, 7],), "full"), (([1, 2, 3, 4, None, None, 5],), "gap"), (([2, 2, 2],), "duplicates")]
def gen(rng):
    root = None
    for _ in range(rng.randint(0, 9)):
        new = TreeNode(rng.randint(0, 9))
        if root is None:
            root = new
            continue
        node = root
        while True:
            side = rng.choice(["left", "right"])
            if getattr(node, side) is None:
                setattr(node, side, new)
                break
            node = getattr(node, side)
    return (from_tree(root),)
def big(rng, n):
    return ([1] + [v for i in range(n) for v in (i, None)],)
sizes = [500, 2000, 8000]
```
