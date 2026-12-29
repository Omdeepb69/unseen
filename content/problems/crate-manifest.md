---
id: crate-manifest
title: Crates in crates
level: 2
concepts: [recursion, lists]
lookalikes: [grids, sort-keys, dp-recognise]
tier: interview
minutes: 20
signature: def manifest(crate: list) -> list[int]:
tell: A list whose items may be lists of the same kind, to an unknown depth, is a question that contains itself.
transfer: false
related: [spiral-mower]
---
# Statement
A shipping crate contains numbered parcels and possibly other crates, which again contain parcels and crates. A crate is given as a list: a whole number is a parcel, and an inner list is an inner crate.

A worker unpacks from left to right. When an inner crate comes up, it is unpacked completely before the work goes on. Return the parcel numbers in the order in which they are taken out.

# Constraints
- The total number of parcels and crates is at most 20,000
- Crates are nested at most 100 deep
- A crate may be empty
- Parcel numbers may repeat

# Hints
1. How would you do it if there were no inner crates at all? And if only one level were possible?
2. Suppose a colleague hands you the finished manifest of an inner crate. What do you do with it?
3. The colleague follows the same instructions as you. What is the smallest crate that nobody needs help with?
4. Give the function one shared result list, or put the returned lists together. Which of the two copies less?

# Coach
## Why is a fixed number of loops inside loops not enough?
- ( ) Because loops inside loops are too slow :: The number of steps is not the issue here.
- (x) Because the depth is not known when you write the code :: Every additional level would need another loop. The function calling itself creates as many levels as the data has.
- ( ) Because an inner loop cannot append to the outer list :: It can.

## `[[], [4]]` is given. What is the manifest?
- (x) [4] :: An empty crate contributes no parcels, not an empty entry.
- ( ) [[], 4] :: The result contains parcels only. A crate itself is never listed.
- ( ) [0, 4] :: Nothing says that an empty crate counts as parcel 0.

## An inner crate returns its manifest as a list. How do you add it to `out`?
- ( ) `out.append(inner)` :: This puts the list in as one item, and the result is nested again.
- ( ) `out = inner` :: Everything unpacked before the inner crate would be lost.
- (x) `out.extend(inner)` :: It adds the items one by one, in order.

# Brute
time: O(n²)
space: O(n)
Look for the first inner crate, replace it by its contents, and start looking again from the front. Repeat until no crate is left. The search passes over the same parcels again and again.

```python
def manifest(crate):
    items = list(crate)
    while True:
        for i in range(len(items)):
            if isinstance(items[i], list):
                items[i:i + 1] = items[i]
                break
        else:
            return items
```

# Optimal
time: O(n)
space: O(d) for depth d, besides the answer
One helper function unpacks a crate into a shared list. A parcel is appended. An inner crate is passed to the same helper, which finishes it before the loop goes on. Every parcel is appended exactly once.

```python
def manifest(crate):
    out = []

    def unpack(items):
        for x in items:
            if isinstance(x, list):
                unpack(x)
            else:
                out.append(x)

    unpack(crate)
    return out
```

# Idiomatic
time: O(n)
space: O(n)
Without recursion, a list of pending items replaces the waiting calls. Take the last item. If it is a crate, put its contents back in reverse order, so that its first item is taken next. This version has no depth limit.

```python
def manifest(crate):
    pending = crate[::-1]
    out = []
    while pending:
        x = pending.pop()
        if isinstance(x, list):
            pending.extend(reversed(x))
        else:
            out.append(x)
    return out
```

# Correctness
By induction on the depth. A crate without inner crates is handled by the `append` line alone, and its parcels come out from left to right. Now let a crate have depth d, and assume `unpack` is right for all smaller depths. The loop goes from left to right. For a parcel it adds one number, and for an inner crate it adds that crate's complete manifest before it moves on, which is the required order. Every inner crate has a smaller depth, so the calls end.

# Wrong turns
- Calling `unpack(x)` in a version that returns a list, and forgetting to use the result: the inner parcels vanish.
- `append` in place of `extend`: the result is still nested.
- Testing `x == []` or `len(x)` to recognise a crate. A number has no length and raises a TypeError.

# Interview
- What happens at a depth of 100,000? => Python stops recursion at about 1,000 nested calls. Use the version with a list of pending items.
- How would you deliver the parcels one at a time without building the list? => Write a generator and use `yield from` for inner crates. The worker can then stop early.
- What if each parcel should be listed with its depth? => Pass the depth as a second parameter and add 1 for each inner call.

# Edge cases
- An empty crate, or crates that contain only empty crates: an empty manifest.
- No inner crates: the result equals the input.
- A single parcel at the bottom of many crates.
- An inner crate at the very end.

# Bug
tag: lost-return
The inner call builds the right list and returns it, but nobody takes it. All parcels of inner crates are missing from the result.

```python
def manifest(crate):
    out = []
    for x in crate:
        if isinstance(x, list):
            manifest(x)
        else:
            out.append(x)
    return out
```

# Tests
```tests
entry = "manifest"
examples = [
    (([7, [3, [9], 1], 4],), [7, 3, 9, 1, 4], "each inner crate is finished first"),
    (([[], [4]],), [4], "an empty crate adds nothing"),
]
edges = [(([],), "empty"), (([1, 2, 3],), "flat"), (([ [ [ [8] ] ] ],), "deep"), (([[[]], []],), "only-empty"), (([5, [5, 5]],), "duplicates")]
def gen(rng):
    def crate(depth):
        out = []
        for _ in range(rng.randint(0, 4)):
            if depth and rng.random() < 0.4:
                out.append(crate(depth - 1))
            else:
                out.append(rng.randint(0, 9))
        return out
    return (crate(3),)
def big(rng, n):
    return ([[i] for i in range(n)],)
sizes = [2000, 5000, 10000]
```
