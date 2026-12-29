---
id: two-tour-guides
title: Two guides, one museum
level: 4
concepts: [tree-traversals, recursion]
lookalikes: [bst, sort-patterns, backtracking]
tier: interview
minutes: 35
signature: def rebuild(first: list[int], second: list[int]) -> TreeNode | None:
tell: Two orders of the same tree are given. One names the root, the other shows what lies left and right of it.
transfer: false
related: [honest-index, kth-ticket]
---
# Statement
A museum is a binary tree of rooms. From each room, at most one door leads to a left wing and at most one to a right wing. All room numbers are different. The floor plan is lost, but two guides remember their tours.

- The **first** guide shows a room, then its whole left wing, then its whole right wing. The wings are toured by the same rule.
- The **second** guide shows the whole left wing of a room, then the room, then its whole right wing.

You get both lists of room numbers. Rebuild the museum and return its entrance room as a tree node, or `None` if there are no rooms. The lists are guaranteed to belong to one museum.

The expected results are shown level by level, with `None` for a missing wing.

# Constraints
- 0 ≤ number of rooms ≤ 50,000
- No room is more than 500 doors away from the entrance
- All room numbers are different

# Hints
1. Which room can you place at once, using only one of the lists?
2. Find that room in the other list. What do you know about the rooms before it and after it?
3. The left wing has some number of rooms, say 4. Which 4 entries of the first list belong to it?
4. Each wing is the same task again. Searching for the entrance in the second list costs a scan each time. How do you make that a lookup?
5. If you build the left wing completely before the right one, the first list is consumed strictly from left to right.

# Coach
## Which room is the entrance?
- (x) The first one in the first list :: The first guide shows a room before its wings. So the entrance leads the list.
- ( ) The middle one in the second list :: Only if both wings have the same number of rooms. Nobody promises that.
- ( ) The smallest room number :: The numbers are names. They say nothing about position.

## The entrance stands at position 4 of the second list, counted from 0. What does that tell you?
- ( ) The museum is 4 levels deep :: Position counts rooms, not levels.
- ( ) The left wing starts with room number 4 :: The position is not a room number.
- (x) The left wing has exactly 4 rooms :: The second guide has shown the whole left wing before the entrance, and nothing else.

## Where is the time lost if you code this with list slices and `.index()`?
- ( ) In creating the tree nodes :: Each room gets one node, O(n) in total.
- (x) In searching and copying again for every room :: Each step scans and copies up to n entries. In a long chain of rooms this adds up to O(n²).
- ( ) In recursion, as each call starts two more :: The calls share the rooms among them. There are at most 2n + 1 calls.

# Brute
time: O(n² · h)
space: O(n)
Take the rooms in the first guide's order. Every room after the entrance has to hang below one already placed. Walk down from the entrance: if the new room stands before the current one in the second list, go left, otherwise go right. Each comparison searches the second list from the start.

```python
def rebuild(first, second):
    if not first:
        return None
    root = TreeNode(first[0])
    for room in first[1:]:
        node = root
        while True:
            if second.index(room) < second.index(node.val):
                if node.left is None:
                    node.left = TreeNode(room)
                    break
                node = node.left
            else:
                if node.right is None:
                    node.right = TreeNode(room)
                    break
                node = node.right
    return root
```

# Optimal
time: O(n)
space: O(n)
Store the position of every room in the second list in a dictionary. Then describe a wing by two positions in the second list instead of copying it. The rooms of the first list are taken one after another: the next one is always the entrance of the wing you are building, provided the left wing is built before the right one.

```python
def rebuild(first, second):
    place = {room: i for i, room in enumerate(second)}
    rooms = iter(first)

    def wing(lo, hi):               # second[lo:hi]
        if lo == hi:
            return None
        node = TreeNode(next(rooms))
        cut = place[node.val]
        node.left = wing(lo, cut)
        node.right = wing(cut + 1, hi)
        return node

    return wing(0, len(second))
```

# Idiomatic
time: O(n)
space: O(h)
Without recursion and without a dictionary. The stack holds the current way down. As long as the last room placed is not the next one of the second guide, there is still something to its left. When they match, that left side is finished, so climb until it no longer matches. The new room is then a right wing.

```python
def rebuild(first, second):
    if not first:
        return None
    root = TreeNode(first[0])
    stack, i = [root], 0
    for room in first[1:]:
        node, new = stack[-1], TreeNode(room)
        if node.val != second[i]:
            node.left = new
        else:
            while stack and stack[-1].val == second[i]:
                node = stack.pop()
                i += 1
            node.right = new
        stack.append(new)
    return root
```

# Correctness
By induction on the number of rooms in the wing. Claim: `wing(lo, hi)` builds the wing whose rooms are `second[lo:hi]`, and takes exactly those rooms from `rooms`.

An empty wing takes nothing. Otherwise the next room of the first guide is the entrance of this wing. In the second list, everything between `lo` and `cut` is its left wing and everything after `cut` is its right wing, because all numbers are different and the second guide tours in that order.

The first guide shows the complete left wing next. The first recursive call takes exactly those rooms by assumption, so the second call finds the iterator at the entrance of the right wing. Both wings are correct, and so is the whole.

# Wrong turns
- Building the right wing first. The next room in the first list belongs to the left wing.
- Searching for a room by value in a museum with repeated numbers. With `first = [1, 1]` and `second = [1, 1]`, two different trees fit.
- Sorting the numbers and building a search tree. The order of the numbers has nothing to do with the rooms.

# Interview
- Would the first list alone be enough? => No. `[1, 2]` fits a museum whose second room is in the left wing as well as one where it is in the right wing.
- What if you get the second guide's list and a tour that shows both wings before the room? => The entrance is now the *last* entry. Read that list from the back and build the right wing before the left one.
- How would you store a tree in one single list? => Write the first guide's tour, but include a marker for each missing wing. Then the shape is unique.

# Edge cases
- No rooms: `None`.
- One room.
- Only left wings: the two lists are the reverse of each other.
- Only right wings: the two lists are equal.

# Bug
tag: off-by-one
The right wing begins at the entrance itself instead of one behind it. The entrance is counted twice, and the function asks for more rooms than there are.

```python
def rebuild(first, second):
    place = {room: i for i, room in enumerate(second)}
    rooms = iter(first)

    def wing(lo, hi):
        if lo == hi:
            return None
        node = TreeNode(next(rooms))
        cut = place[node.val]
        node.left = wing(lo, cut)
        node.right = wing(cut, hi)
        return node

    return wing(0, len(second))
```

# Tests
```tests
entry = "rebuild"
returns = "tree"
examples = [
    (([4, 2, 1, 3, 6], [1, 2, 3, 4, 6]), [4, 2, 6, 1, 3], "4 is the entrance. 1, 2, 3 lie to its left."),
    (([7, 9], [7, 9]), [7, None, 9], "nothing comes before 7, so 9 is in its right wing"),
    (([7, 9], [9, 7]), [7, 9], "9 comes before 7, so it is in the left wing"),
]
edges = [(([], []), "empty"), (([5], [5]), "single"), (([1, 2, 3, 4], [4, 3, 2, 1]), "left-chain"), (([1, 2, 3, 4], [1, 2, 3, 4]), "right-chain"), (([0, -1, -2], [-1, 0, -2]), "negatives")]
def gen(rng):
    def pair(rooms):
        if not rooms:
            return [], []
        k = rng.randint(0, len(rooms) - 1)
        a, b = pair(rooms[1:k + 1])
        c, d = pair(rooms[k + 1:])
        return [rooms[0]] + a + c, b + [rooms[0]] + d
    n = rng.randint(0, 9)
    return pair(rng.sample(range(-5, 20), n))
def big(rng, n):
    names = list(range(n))
    rng.shuffle(names)
    first, stack = [], [(0, n)]
    while stack:
        lo, hi = stack.pop()
        if lo < hi:
            mid = (lo + hi) // 2
            first.append(names[mid])
            stack += [(mid + 1, hi), (lo, mid)]
    return (first, names)
sizes = [500, 2000, 8000]
```
