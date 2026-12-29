---
id: first-wrong-bracket
title: Where the brackets go wrong
level: 2
concepts: [stacks]
lookalikes: [two-pointers, frequency, dp-interval]
tier: core
minutes: 20
signature: def first_wrong_bracket(text: str) -> int:
tell: Things that open and close have to nest, and the one opened last must be closed first.
transfer: false
related: [knitting-pattern, crate-pile]
---
# Statement
A code editor underlines the place where the brackets of a text stop making sense. It knows three kinds: `()`, `[]` and `{}`. All other characters are ignored.

Reading from the left, each closing bracket must match the most recent opening bracket that is still open.

- If a closing bracket does not match, or nothing is open, return the position of the **first** such closing bracket.
- If all closing brackets are fine but some opening ones are never closed, return the position of the **first** opening bracket that is never closed.
- If everything is in order, return -1.

Positions start at 0.

# Constraints
- 0 ≤ len(text) ≤ 100,000
- The text may contain any characters

# Hints
1. Read `{[()` aloud. Which bracket must be closed next? Which one after that?
2. The bracket opened last is closed first. Which container hands back the newest entry?
3. The answer is a position, not a character. What do you have to store for each open bracket?
4. When the text ends, what is left in the container, and which entry of it was opened first?

# Coach
## Why is it not enough to count opening and closing brackets?
- ( ) Counting is too slow :: Counting takes one pass. Speed is not the problem.
- (x) Equal counts do not ensure the right order :: `([)]` has one of each, but the round bracket closes while the square one is still open.
- ( ) Counting cannot deal with an empty text :: All counts would be 0, which is right.

## What decides whether a closing bracket is right?
- ( ) The character directly before it :: In `(a[b])` the bracket `)` follows a `]`, and that is fine.
- ( ) The first opening bracket in the text :: That one is closed last, not next.
- (x) The most recently opened bracket that is not closed yet :: Everything opened after it has been closed already, so it is the top of a stack.

## The text ends and the stack is not empty. Which entry is the answer?
- (x) The bottom one :: The stack holds positions in rising order, and the statement asks for the first bracket that is never closed.
- ( ) The top one :: That is the *last* unclosed bracket. In `((` the answer would be 1 instead of 0.
- ( ) The answer is len(text) :: The statement asks for the position of a bracket.

# Brute
time: O(n²)
space: O(n)
Write down all brackets with their positions. Look for two neighbours that form a pair, remove them, and start again. If nothing can be removed, the first remaining closing bracket is wrong. If there is none, the first remaining opening bracket was never closed.

```python
def first_wrong_bracket(text):
    pairs = {"()", "[]", "{}"}
    left = [(ch, i) for i, ch in enumerate(text) if ch in "()[]{}"]
    i = 0
    while i + 1 < len(left):
        if left[i][0] + left[i + 1][0] in pairs:
            del left[i:i + 2]
            i = 0                     # start again
        else:
            i += 1
    for ch, i in left:
        if ch in ")]}":
            return i
    return left[0][1] if left else -1
```

# Optimal
time: O(n)
space: O(n)
Keep the positions of all open brackets on a stack. A closing bracket must match the character at the top position. If it does, that bracket is finished and leaves the stack. If the text ends first, the bottom of the stack is the earliest bracket that is still open.

```python
def first_wrong_bracket(text):
    opens = {")": "(", "]": "[", "}": "{"}
    stack = []                        # positions of open brackets
    for i, ch in enumerate(text):
        if ch in "([{":
            stack.append(i)
        elif ch in opens:
            if not stack or text[stack[-1]] != opens[ch]:
                return i
            stack.pop()
    return stack[0] if stack else -1
```

# Idiomatic
time: O(n)
space: O(n)
Store which closing bracket you **expect**, together with the position. Then the comparison is a plain equality and no look back into the text is needed.

```python
def first_wrong_bracket(text):
    closes = {"(": ")", "[": "]", "{": "}"}
    expected = []
    for i, ch in enumerate(text):
        if ch in closes:
            expected.append((closes[ch], i))
        elif ch in ")]}":
            if not expected or expected.pop()[0] != ch:
                return i
    return expected[0][1] if expected else -1
```

# Correctness
**Invariant.** After each character, the stack holds the positions of exactly those opening brackets that are not yet closed, in rising order.

An opening bracket is newer than all others, so it goes on top. A closing bracket must match the newest open one, by the rule of the statement. That is the top. If they match, both are finished. If not, or if nothing is open, this is the first wrong closing bracket, because all earlier ones matched. When the text ends without that, the unclosed brackets are the stack, and the bottom one comes first.

# Wrong turns
- Returning `not stack` or the length at the end. The question asks for a position.
- Forgetting the case of an empty stack. For `)` the look at the top raises an IndexError.
- Counting each kind separately. `([)]` passes that test and is wrong at position 2.

# Interview
- Can it be done with O(1) memory if there is only one kind of bracket? => Closing errors can: a counter of open brackets is enough. For the position of the first unclosed one, a second pass from the right works.
- How would you treat brackets inside quotation marks? => Keep a flag for "inside a string" and skip the characters until the closing mark.
- What if you have to suggest a repair? => The expected closing brackets are on the stack. Read from top to bottom, they complete the text.

# Edge cases
- Empty text, or a text without any bracket
- The text starts with a closing bracket
- Only opening brackets
- Several closed groups before the mistake: `()[](`

# Bug
tag: off-by-one
At the end the top of the stack is returned instead of the bottom. With a single unclosed bracket both are the same, so simple tests do not notice.

```python
def first_wrong_bracket(text):
    opens = {")": "(", "]": "[", "}": "{"}
    stack = []
    for i, ch in enumerate(text):
        if ch in "([{":
            stack.append(i)
        elif ch in opens:
            if not stack or text[stack[-1]] != opens[ch]:
                return i
            stack.pop()
    return stack[-1] if stack else -1
```

# Tests
```tests
entry = "first_wrong_bracket"
examples = [
    (("f(a[0])",), -1, "Everything is closed in the right order."),
    (("(a[b)]",), 4, "The ) arrives while [ is still open."),
    (("{(x)",), 0, "The { is never closed."),
]
edges = [(("",), "empty"), ((")(",), "nothing open"), (("abc",), "no brackets"), (("((()",), "several open"), (("([)]",), "crossed"), (("()[](",), "last one open")]
def gen(rng):
    return ("".join(rng.choice("()[]{}x") for _ in range(rng.randint(0, 9))),)
def big(rng, n):
    half = [rng.choice("([{") for _ in range(n // 2)]
    back = [{"(": ")", "[": "]", "{": "}"}[c] for c in reversed(half)]
    return ("".join(half + back),)
sizes = [2000, 10000, 40000]
```
