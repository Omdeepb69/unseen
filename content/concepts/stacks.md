---
id: stacks
claim: When the thing you opened last must be finished first, a stack already knows what comes next.
minutes: 20
---
## say: Undo
You type, make a line bold, delete a word. Then you press undo.

What should come back? The deleted word, the **last** thing you did. Press it again, and the bold goes. Undo walks backwards through time.

What does a program need for that? It must add an action at one end, and take the newest one from the **same** end. Nothing else. It never has to look at the actions further down.

A container used like this is a **stack**. Think of plates: the last one you put on top is the first one you take.

## say: A list is enough
In Python a plain list does the job, with the end as the top:

- `stack.append(x)` puts x on top (called **push**)
- `stack.pop()` takes the top item
- `stack[-1]` looks at it without taking it (called **peek**)
- `if stack:` asks whether anything is there

All of them are O(1), because the spare places of a list are at its end. Using the front as the top would move every item each time.

## predict: Follow the plates
```python
stack = []
for x in [1, 2, 3]:
    stack.append(x)
stack.pop()
stack.append(4)
print(stack.pop(), stack.pop(), stack.pop())
```

- ( ) 1 2 4 :: That takes from the bottom. It would be a queue.
- (x) 4 2 1 :: 3 was taken away first. Then 4 went on top, and the rest comes out newest first.
- ( ) 4 3 2 :: The first `pop()` threw the 3 away, although nobody used the result.

## watch: Nested boxes
Positive numbers open a box, and the same negative number closes it. Boxes must be closed from the inside out. Watch how the top of the stack is always the box that has to be closed next.

```python
def properly_nested(moves):
    stack = []
    for m in moves:
        if m > 0:
            stack.append(m)
        elif not stack or stack.pop() != -m:
            return False
    return not stack

print(properly_nested([1, 2, -2, 3, -3, -1]))
```

## quiz: The last line
The function ends with `return not stack` instead of `return True`. For which input does that matter?

- ( ) [1, -2] :: The mismatch is found inside the loop.
- ( ) [-1] :: The stack is empty when a closing number arrives, and the loop returns False.
- (x) [1, 2, -2] :: No mismatch occurs, but box 1 is still open at the end. The non-empty stack shows it.

## key: Last opened, first closed
Use a stack when each new item may have to wait, and the one that waited the **shortest** is served first.

The stack holds exactly the things that are open and not yet finished, newest on top.

## say: You have used one all along
When function A calls B and B calls C, Python remembers where to continue: first in B, then in A. The last call started is the first to finish.

That is the **call stack**, and the reason why [[space]] counts the depth of a recursion.

It works both ways. Any recursion can be written as a loop with its own stack. That is useful when the depth would pass Python's limit of about 1,000, because a list can hold millions of entries.

## order: Recursion without recursion
Add up all numbers in a nested list. The stack holds the pieces that still wait. The program prints 15.

```python
def deep_sum(nested):
    total = 0
    stack = [nested]
    while stack:
        item = stack.pop()
        if isinstance(item, list):
            stack.extend(item)
        else:
            total += item
    return total
print(deep_sum([1, [2, [3, 4]], 5]))
```

```distract
            stack.append(item)
        item = stack[-1]
```

## lab: stack
Choose “Push and pop by hand”. Build the order 3, 2, 4, 1 by pushing the numbers 1 to 4 in turn and popping whenever you like. Then find the order in the list that is impossible, and say why.

## fill: Can this order happen?
Wagons arrive in the order 1, 2, 3, ..., n on a dead-end track, where only the last one can leave. Return whether they can leave in the order `leaving`.

- hint: For every wagon that arrives, check whether the top is the next one that has to leave. More than one may leave in a row.
- hint: If every wagon has left at the end, the order was possible.

```python
def can_leave(leaving):
    track = []
    done = 0
    for wagon in range(1, len(leaving) + 1):
        track.append(wagon)
        while track and track[-1] == leaving[___]:
            track.pop()
            done ___
    return not ___
```

```tests
entry = "can_leave"
cases = [(([3, 2, 4, 1],), True), (([3, 1, 2],), False, "2 is on top of 1"), (([1, 2, 3],), True, "each at once"), (([4, 3, 2, 1],), True, "all wait"), (([],), True, "empty"), (([2, 4, 1, 3],), False)]
```

```solution
def can_leave(leaving):
    track = []
    done = 0
    for wagon in range(1, len(leaving) + 1):
        track.append(wagon)
        while track and track[-1] == leaving[done]:
            track.pop()
            done += 1
    return not track
```

## quiz: A while inside a for
The wagon program has a `while` in a `for`. How much work is it for n wagons?

- (x) O(n), because each wagon arrives once and leaves at most once :: At most n pushes and n pops over the whole run. This is the amortized count again.
- ( ) O(n²), because the loops are nested :: That would need many pops in *every* round, but there are only n wagons to pop.
- ( ) O(n log n), because the stack shrinks :: Shrinking one at a time is not halving.

## optimise: Pairs that vanish
In a row of tiles, two equal neighbours vanish, and the row closes up. This may bring together new equal neighbours. Return what is left in the end.

[1, 2, 2, 1, 3] becomes [1, 1, 3] and then [3]. The version below starts from the left again after each pair.

- hint: Handle the tiles from left to right. When a new tile arrives, which earlier tile can it meet?
- hint: Only the last one that is still there. Keep the survivors on a stack.

```python
def survivors(tiles):
    row = list(tiles)
    i = 0
    while i + 1 < len(row):
        if row[i] == row[i + 1]:
            row = row[:i] + row[i + 2:]
            i = 0
        else:
            i += 1
    return row
```

```tests
entry = "survivors"
cases = [(([1, 2, 2, 1, 3],), [3]), (([],), [], "empty"), (([5, 5, 5],), [5], "odd number"), (([1, 2, 3],), [1, 2, 3], "nothing vanishes"), (([4, 4],), [], "all gone"), (([1, 2, 3, 3, 2, 1],), [], "chain reaction")]
def big(rng, n):
    half = [i % 7 for i in range(n // 2)]
    return (half + half[::-1],)
sizes = [2000, 10000, 40000]
```

```solution
def survivors(tiles):
    stack = []
    for t in tiles:
        if stack and stack[-1] == t:
            stack.pop()
        else:
            stack.append(t)
    return stack
```

## say: Why one look at the top is enough
The invariant: **after each tile, the stack is what remains of all tiles so far, and it has no equal neighbours.**

A new tile can only touch the last survivor. If they are equal, both vanish. What is below becomes the new end, and there is no equal pair in it, because there was none before.

So the "start again from the left" was wasted: everything to the left had been settled already.

## write: Undo and redo
`actions` contains numbers, which are written down, and the words `"undo"` and `"redo"`. Undo removes the last number. Redo brings back the most recently undone one. Writing a **new** number makes all redo steps impossible. If there is nothing to undo or redo, nothing happens.

Return the list of numbers at the end.

- hint: Where does an undone number go, so that redo finds the most recent one first?
- hint: Two stacks. Undo moves from the first to the second, redo moves back.
- hint: What has to happen to the second stack when a new number is written?

```python
def play(actions):
    pass
```

```tests
entry = "play"
cases = [(([1, 2, "undo", 3],), [1, 3]), (([1, 2, "undo", "redo"],), [1, 2]), (([1, 2, "undo", 3, "redo"],), [1, 3], "redo was cancelled"), ((["undo", "redo", 5],), [5], "nothing to undo"), (([1, 2, 3, "undo", "undo", "redo"],), [1, 2]), (([],), [], "empty")]
```

```solution
def play(actions):
    done, undone = [], []
    for a in actions:
        if a == "undo":
            if done:
                undone.append(done.pop())
        elif a == "redo":
            if undone:
                done.append(undone.pop())
        else:
            done.append(a)
            undone.clear()
    return done
```

## say: Signs, and limits
Words that point to a stack: *nested*, *matching*, *undo*, *most recent*, *innermost first*, *go back*. A chain reaction between neighbours is another sign.

A stack is wrong when the **oldest** waiting item goes first, as in a queue at a counter. It is also wrong when you need the smallest item, or one from the middle.

Popping from an empty list raises an IndexError. Test `if stack` first, and ask what an empty stack means in your problem. It is often the interesting case.

## recall: How do you recognise that a problem wants a stack?
Something opened last has to be finished first: nesting, matching, undo, or neighbours that react with the most recent survivor.

## recall: Why should the top of a stack be the end of a Python list and not the front?
append and pop at the end are O(1). At the front, every item would have to move: O(n).

## recall: Two things can go wrong when checking nesting. Which?
A closing item does not match the top, or the stack is empty when it arrives. And something may still be open at the end.

## recall: Why are stack algorithms with an inner while loop usually O(n)?
Each item is pushed once and popped at most once, so all inner rounds together are at most n.

## recall: Why would you replace recursion by your own stack?
Python allows about 1,000 nested calls by default. A list used as a stack is limited only by memory.
