---
id: stack-calculator
title: The calculator without brackets
level: 2
concepts: [stacks]
lookalikes: [recursion, two-pointers, dp-interval]
tier: interview
minutes: 18
signature: def stack_calculator(tokens: list[str]) -> int:
tell: Each operator uses the most recent results that have not been used yet.
transfer: false
related: [first-wrong-bracket, knitting-pattern]
---
# Statement
An old calculator has no key for brackets. You type the numbers first and the operator after them. To compute (3 + 4) × 2 you type `3 4 + 2 *`.

An operator always takes the two most recent values that have not been used, combines them, and leaves the result in their place. The value typed **earlier** is the left one: `9 4 -` is 5.

Given the keys as a list of strings, return the final value. The operators are `+`, `-`, `*` and `/`. Division rounds **down** to a whole number, as Python's `//` does, and nobody divides by zero.

# Constraints
- 1 ≤ len(tokens) ≤ 100,000
- Each token is an operator or a whole number, possibly negative, such as `-12`
- The input is valid: in the end exactly one value remains

# Hints
1. Take `2 3 4 * +` and do it on paper. Which numbers does the `*` use, and what does the `+` find afterwards?
2. The two most recent unused values are needed, and the result becomes the most recent one. Which container behaves like that?
3. Taking two values gives you the later one first. For which operators does that matter?

# Coach
## Why is the minus sign a trap when reading the tokens?
- ( ) Subtraction needs three values :: It needs two, like the others.
- (x) `-` is an operator, but `-12` is a number :: Testing whether a token *starts* with "-" mixes them up. Compare the whole token with the operators.
- ( ) Negative numbers are not allowed :: The constraints allow them explicitly.

## You take two values from the stack, first `b`, then `a`. What is the result for "-"?
- ( ) b - a :: The value taken first was typed last, so it stands on the right.
- ( ) Either one, the size is the same :: 9 − 4 and 4 − 9 differ in sign, and the next operator uses that result.
- (x) a - b :: `a` was deeper in the stack, so it was typed earlier, and the earlier value is the left one.

## What does the stack contain after some of the tokens?
- (x) All values not used yet, in the order of typing :: Numbers wait there, and results take the place of the values they came from.
- ( ) All operators that are still waiting :: No operator ever waits. Both of its values are there when it comes.
- ( ) Only the last result :: In `2 3 4 * +` the 2 waits while 3 × 4 is computed.

# Brute
time: O(n²)
space: O(n)
Find the first operator. The two entries before it must be numbers. Replace all three by the result and search again from the beginning. The search passes over the same leading numbers each time.

```python
def stack_calculator(tokens):
    row = [t if t in ("+", "-", "*", "/") else int(t) for t in tokens]
    while len(row) > 1:
        i = 0
        while isinstance(row[i], int):
            i += 1
        a, b, op = row[i - 2], row[i - 1], row[i]
        if op == "+":
            value = a + b
        elif op == "-":
            value = a - b
        elif op == "*":
            value = a * b
        else:
            value = a // b
        row[i - 2:i + 1] = [value]
    return row[0]
```

# Optimal
time: O(n)
space: O(n)
Go through the tokens once. A number goes on the stack. An operator takes two values, the right one first, and puts the result back. Nothing is searched, because the needed values are always the two on top.

```python
def stack_calculator(tokens):
    stack = []
    for t in tokens:
        if t not in ("+", "-", "*", "/"):
            stack.append(int(t))
            continue
        b = stack.pop()               # typed later: right side
        a = stack.pop()
        if t == "+":
            stack.append(a + b)
        elif t == "-":
            stack.append(a - b)
        elif t == "*":
            stack.append(a * b)
        else:
            stack.append(a // b)
    return stack[0]
```

# Idiomatic
time: O(n)
space: O(n)
The `operator` module offers the operators as functions. A dictionary replaces the chain of `if`s, and a new operator needs one more line.

```python
import operator

OPS = {"+": operator.add, "-": operator.sub,
       "*": operator.mul, "/": operator.floordiv}

def stack_calculator(tokens):
    stack = []
    for t in tokens:
        if t in OPS:
            b, a = stack.pop(), stack.pop()
            stack.append(OPS[t](a, b))
        else:
            stack.append(int(t))
    return stack[0]
```

# Correctness
**Invariant.** After each token, the stack holds the values that have not been used, oldest at the bottom.

A number is unused and newest, so it goes on top. An operator needs the two most recent unused values. These are the top two, and the one below was typed earlier, so it is the left side. The result is a new unused value, more recent than everything else left. The input is valid, so at the end one value remains, and it is the result.

# Wrong turns
- Computing `b - a` and `b // a`. The tests with only `+` and `*` still pass.
- Using `int(a / b)`. It cuts towards zero, so −7 / 2 gives −3, while rounding down gives −4. And `/` makes a decimal number, which loses digits for large values.
- Testing with `t.isdigit()`. It returns False for `-12`.

# Interview
- How would you turn normal notation such as `(3 + 4) * 2` into this form? => With a second stack for operators. An operator waits until one with lower priority or a closing bracket arrives.
- What would you do with invalid input? => Too few values shows as an empty stack when popping. Too many shows as more than one value at the end. Report both.
- Why do compilers like this form? => It needs no brackets and no priorities. Every step uses the top of a stack, which is easy for a simple machine.

# Edge cases
- A single number and no operator
- Negative numbers as input
- Division with a negative result, which rounds down
- Many numbers first, then many operators: the stack becomes deep

# Bug
tag: wrong-order
The values are used in the order in which they leave the stack. For `+` and `*` that makes no difference. For `-` and `/` the sides are swapped.

```python
def stack_calculator(tokens):
    stack = []
    for t in tokens:
        if t not in ("+", "-", "*", "/"):
            stack.append(int(t))
            continue
        a = stack.pop()
        b = stack.pop()
        if t == "+":
            stack.append(a + b)
        elif t == "-":
            stack.append(a - b)
        elif t == "*":
            stack.append(a * b)
        else:
            stack.append(a // b if b else 0)
    return stack[0]
```

# Tests
```tests
entry = "stack_calculator"
examples = [
    ((["3", "4", "+", "2", "*"],), 14, "(3 + 4) x 2"),
    ((["20", "2", "3", "+", "/"],), 4, "20 / (2 + 3)"),
    ((["5", "8", "-"],), -3, "The earlier value stands on the left."),
]
edges = [((["42"],), "single"), ((["-7", "2", "/"],), "rounds down"), ((["-3", "-4", "*"],), "negatives"), ((["1", "2", "3", "4", "-", "-", "-"],), "deep"), ((["0", "5", "/"],), "zero")]
def gen(rng):
    out, depth = [], 0
    for _ in range(rng.randint(1, 12)):
        if depth >= 2 and rng.random() < 0.5:
            out.append(rng.choice("+-*"))
            depth -= 1
        elif depth >= 1 and rng.random() < 0.2:
            out += [str(rng.randint(1, 5)), "/"]
        else:
            out.append(str(rng.randint(-9, 9)))
            depth += 1
    return (out + ["+"] * (depth - 1),)
def big(rng, n):
    k = n // 2
    return ([str(rng.randint(-99, 99)) for _ in range(k + 1)] + [rng.choice("+-") for _ in range(k)],)
sizes = [4000, 16000, 40000]
```
