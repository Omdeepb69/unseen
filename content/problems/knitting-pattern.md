---
id: knitting-pattern
title: Reading a knitting pattern
level: 3
concepts: [stacks, string-building, recursion]
lookalikes: [sliding-window, dp-strings, two-pointers]
tier: interview
minutes: 28
signature: def knitting_pattern(pattern: str) -> str:
tell: A repeated part can contain repeated parts, so an unfinished outer piece has to wait for an inner one.
transfer: false
related: [first-wrong-bracket, stack-calculator]
---
# Statement
Knitting patterns are written in short form. Each stitch is a small letter. A number followed by square brackets means that the part in brackets is knitted that many times: `3[kp]` stands for `kpkpkp`.

Such parts can contain others: `2[k3[p]]` stands for `kpppkppp`.

Return the full row of stitches.

# Constraints
- 1 ≤ len(pattern) ≤ 50,000
- Numbers are between 1 and 300 and always stand directly before a `[`
- Brackets are correctly nested and never empty
- The full row has at most 200,000 stitches

# Hints
1. Read `2[k3[p]]` from left to right. When the 3 arrives, you have a started piece that is not finished. What do you do with it?
2. When a `]` arrives, which bracket does it close, and what must be known at that moment?
3. At each `[`, put two things aside: the row built so far at this level, and the number of repeats. Then start an empty row.
4. At `]`, repeat the current row and attach it to the one you put aside last.

# Coach
## Which information do you need when a `]` arrives?
- ( ) All numbers seen so far :: Only the one that belongs to this bracket, and that is the most recent unused one.
- (x) The number of repeats and what stood before the matching `[` :: The finished part is repeated and attached to its surroundings. Both were known when the bracket opened.
- ( ) The length of the whole pattern :: It plays no role.

## Why does a stack fit?
- ( ) The letters have to be reversed :: The order of the letters stays the same.
- ( ) The numbers have to be sorted :: They are used in the order of nesting, not of size.
- (x) The part opened last is finished first :: An outer part cannot be completed before the inner ones it contains.

## The pattern contains `12[k]`. What goes wrong in a careless solution?
- (x) Only the 2 is used as the number of repeats :: Digits arrive one at a time. Combine them: number = number × 10 + digit.
- ( ) 12 is larger than the number of letters :: Numbers up to 300 are allowed.
- ( ) The stack would need 12 entries :: It gets one entry per open bracket.

# Brute
time: O(L²), where L is the length of the full row
space: O(L)
Look for the first `]`. The nearest `[` before it belongs to it, and the part between them contains no brackets. Replace this part by its repetition and start again. Each time, the search passes over text that is finished already, and the entire text is copied.

```python
def knitting_pattern(pattern):
    while "]" in pattern:
        close = 0
        while pattern[close] != "]":
            close += 1
        start = close
        while pattern[start] != "[":
            start -= 1
        first = start
        while first > 0 and pattern[first - 1].isdigit():
            first -= 1
        part = pattern[start + 1:close] * int(pattern[first:start])
        pattern = pattern[:first] + part + pattern[close + 1:]
    return pattern
```

# Optimal
time: O(n + d · L), where d is the depth of nesting
space: O(n + L)
`row` collects the pieces of the current level. At `[`, the current level is put on the stack together with its number, and a new, empty level begins. At `]`, the level is joined and repeated, and becomes one piece of the level below. Pieces are collected in lists, so nothing is copied while a level is still growing.

```python
def knitting_pattern(pattern):
    stack = []                     # (outer row, repeats)
    row, number = [], 0
    for ch in pattern:
        if ch.isdigit():
            number = number * 10 + int(ch)
        elif ch == "[":
            stack.append((row, number))
            row, number = [], 0
        elif ch == "]":
            part = "".join(row)
            row, repeats = stack.pop()
            row.append(part * repeats)
        else:
            row.append(ch)
    return "".join(row)
```

# Idiomatic
time: O(n + d · L)
space: O(n + L)
Recursion lets Python's call stack do the waiting. One shared iterator moves through the pattern, so an inner call continues where the outer one stopped. Very deep nesting would reach the recursion limit.

```python
def knitting_pattern(pattern):
    chars = iter(pattern)

    def level():
        row, number = [], 0
        for ch in chars:
            if ch.isdigit():
                number = number * 10 + int(ch)
            elif ch == "[":
                row.append(level() * number)
                number = 0
            elif ch == "]":
                break
            else:
                row.append(ch)
        return "".join(row)

    return level()
```

# Correctness
**Invariant.** After each character, `row` is the full text of what has been read inside the innermost open bracket. Each stack entry holds the full text of an outer level up to its open bracket, and the repeats of that bracket.

Letters extend the current level. `[` opens a new level, which is empty. At `]` the innermost level is complete, so its text times its number is precisely what the bracket stands for, and it is attached to the level around it. At the end no bracket is open, so `row` is the text of the whole pattern.

# Wrong turns
- Repeating the outer row as well. In `k2[p]` the `k` is knitted once only.
- Forgetting to set `number` back to 0 after `[`. Then `2[3[k]]` reads the 3 as 23.
- Building each level with `row = row + ch`. It is correct, but it copies the level at each letter.

# Interview
- Only the number of stitches is wanted, and the row would be astronomically long. => Use the same stack with lengths instead of texts. No text is built.
- Return only stitch number i. => Compute the lengths first, then go from the outside to the inside and reduce i with the remainder of the length of the repeated part.
- What if the pattern is invalid? => A `]` with an empty stack, or a stack that is not empty at the end, shows the mistake.

# Edge cases
- No brackets at all
- Numbers with two or three digits
- Letters before, between and after bracketed parts
- One repeat: `1[k]`

# Bug
tag: stale-state
The number is not reset when a bracket opens. The next number inside continues it, so `2[3[k]]` repeats the inner part 23 times.

```python
def knitting_pattern(pattern):
    stack = []
    row, number = [], 0
    for ch in pattern:
        if ch.isdigit():
            number = number * 10 + int(ch)
        elif ch == "[":
            stack.append((row, number))
            row = []
        elif ch == "]":
            part = "".join(row)
            row, repeats = stack.pop()
            row.append(part * repeats)
            number = 0
        else:
            row.append(ch)
    return "".join(row)
```

# Tests
```tests
entry = "knitting_pattern"
examples = [
    (("3[kp]",), "kpkpkp", "The part kp, three times."),
    (("2[k3[p]]",), "kpppkppp", "The inner part first: kppp, then twice."),
    (("a2[b]c",), "abbc", "Letters outside the brackets are knitted once."),
]
edges = [(("kpk",), "no brackets"), (("12[k]",), "two digits"), (("1[k]",), "one repeat"), (("2[a]3[b]",), "side by side"), (("2[2[2[k]]]",), "deep"), (("2[3[k]p]q",), "text after inner")]
def gen(rng):
    def part(depth):
        out = ""
        for _ in range(rng.randint(1, 3)):
            if depth and rng.random() < 0.5:
                out += "%d[%s]" % (rng.choice([1, 2, 3, 11]), part(depth - 1))
            else:
                out += rng.choice("kpy")
        return out
    return (part(2),)
def big(rng, n):
    return ("".join("%d[%s]" % (rng.randint(2, 4), rng.choice("kp")) for _ in range(n)),)
sizes = [500, 3000, 12000]
```
