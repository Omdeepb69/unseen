---
id: conditions
claim: Python tests branches from the top and runs only the first one that is true.
minutes: 18
---
## say: One program, two visitors
A museum is free for visitors under 12. Everyone else pays 8 coins.

A program that runs every line from top to bottom treats a child and an adult the same. It needs a step of the form "do this **only if** something is true".

That needs two things: a question with a yes or no answer, and a way to skip lines.

## run: Questions have values too
A comparison gives a value of its own: `True` or `False`. The type of these two values is called **bool**.

- `<` less than, `<=` less than or equal
- `>` greater than, `>=` greater than or equal
- `==` equal, `!=` not equal

One `=` ties a name to a value. Two `==` ask a question. Change the age and run again.

```python
age = 12
print(age < 12)
print(age <= 12)
print(age == 12)
print(age != 12)
```

## run: Do this only if
A line that starts with `if` ends with a colon. The lines below it that are pushed in by four spaces belong to it. They run only when the question is `True`.

`else` gives the lines for the other case. Try 40, then 11.

```python
age = 7
if age < 12:
    print("Free entry")
    print("Ask for a sticker sheet")
else:
    print("8 coins")
print("Welcome")
```

## predict: Which lines belong to the if?
What does this print?

```python
age = 30
if age < 12:
    print("Free entry")
print("Follow the arrows")
```

- ( ) Free entry\nFollow the arrows :: 30 < 12 is False, so the pushed-in line is skipped.
- (x) Follow the arrows :: The last line is not pushed in, so it does not belong to the if. It always runs.
- ( ) Nothing at all :: Only the lines pushed in under the if are skipped.

## say: More than two cases
Now under 12 is free, 12 to 17 pays 4, and everyone else pays 8.

`elif` is short for "else if". Python tests the questions from the top. At the first `True` it runs that branch and **skips all the rest**, even if they would be true as well.

```python
if age < 12:
    price = 0
elif age < 18:
    price = 4
else:
    price = 8
```

The second question does not need to say "and at least 12". Python only reaches it when the first one was `False`.

## watch: Follow one visitor
Step through and see which lines are never visited. Then change the age to 9 and to 65.

```python
age = 15
if age < 12:
    price = 0
elif age < 18:
    price = 4
else:
    price = 8
print(price)
```

## predict: The order of the questions
What does this print?

```python
temp = 25
if temp > 0:
    print("above freezing")
elif temp > 20:
    print("warm")
else:
    print("freezing")
```

- ( ) warm :: 25 > 20 is true, but Python never gets to that question.
- ( ) above freezing\nwarm :: Only one branch of an if / elif / else group ever runs.
- (x) above freezing :: The first true question wins. The warm branch can never run, because every number above 20 is also above 0.

## quiz: Exactly on the line
"Orders of **at least** 50 coins ship for free." Which test is right?

- (x) `total >= 50` :: At least means that number or more. When you test a boundary, always try the exact value.
- ( ) `total > 50` :: This refuses an order of exactly 50. "At least 50" includes 50.
- ( ) `total <= 50` :: This points the other way. "At least" sounds like "less", which is why people pick it.

## say: Combining questions
- `and` is true when **both** sides are true.
- `or` is true when **at least one** side is true.
- `not` turns true into false and false into true.

```python
if age >= 65 or age < 12:
    price = 0
if day == "Monday" and age < 18:
    price = 2
```

For "between", Python lets you write the comparison as in mathematics: `12 <= age < 18`.

Python stops as soon as the answer is certain. In `people > 0 and coins / people > 3`, if `people` is 0 the left side is `False`, so the division by zero never happens.

## run: Values that count as False
`if` accepts any value, not only a comparison. `0`, `0.0` and the empty string `""` count as false. Other numbers and strings count as true, even `"0"` and `" "`.

People call this **truthiness**. `bool(x)` shows how Python sees a value.

```python
print(bool(0))
print(bool(-3))
print(bool(""))
print(bool("0"))

name = ""
if not name:
    print("No name was given")
```

## predict: A question that sounds right
Read it aloud and it sounds correct. What does it print?

```python
pet = "fish"
if pet == "cat" or "dog":
    print("furry")
else:
    print("not furry")
```

- (x) furry :: Python reads `(pet == "cat") or ("dog")`. The right side is a non-empty string, which counts as true, so the whole test is always true. Write `pet == "cat" or pet == "dog"`.
- ( ) not furry :: That is what the author wanted. But the right side is not compared with anything.
- ( ) SyntaxError :: Python can read this line. That is what makes the mistake hard to notice.

## order: Largest of three
Arrange the program so that `best` ends up as the largest of the three numbers. The line `a, b, c = 4, 9, 6` ties three names at once: `a` to 4, `b` to 9, `c` to 6.

```python
a, b, c = 4, 9, 6
best = a
if b > best:
    best = b
if c > best:
    best = c
print(best)
```

```distract
elif c > best:
```

## fix: Everybody pays 5
Parcel prices: up to 2 kg costs 5, up to 10 kg costs 9, anything heavier costs 20. The input is the weight as a whole number.

For 1 the program prints 9.

- hint: Follow a weight of 1 through the questions from the top.
- hint: Which question is true for more weights? It should not come first.

```python
weight = int(input())
if weight <= 10:
    print(9)
elif weight <= 2:
    print(5)
else:
    print(20)
```

```tests
kind = "program"
cases = [("1", "5"), ("2", "5", "exactly 2"), ("3", "9"), ("10", "9", "exactly 10"), ("11", "20")]
```

```solution
weight = int(input())
if weight <= 2:
    print(5)
elif weight <= 10:
    print(9)
else:
    print(20)
```

## write: Swimming pool gate
The input has two lines: an age (whole number), then `yes` or `no` for "is an adult with them?".

- Under 6: `go in` only with an adult, otherwise `not allowed`.
- 6 or older: always `go in`.

- hint: There is only one situation in which the answer is "not allowed". Describe it.
- hint: That situation needs two things to be true at once: use `and`.

```python
age = int(input())
adult = input()
```

```tests
kind = "program"
cases = [("4\nyes", "go in"), ("4\nno", "not allowed"), ("6\nno", "go in", "exactly 6"), ("5\nno", "not allowed", "one below 6"), ("40\nyes", "go in")]
```

```solution
age = int(input())
adult = input()
if age < 6 and adult == "no":
    print("not allowed")
else:
    print("go in")
```

## key: First true wins
In an if / elif / else group exactly one branch runs at most: the first whose question is true.

So each question may rely on all the earlier ones being **false**. When two questions overlap, the one that is true for fewer values must come first.

## recall: What is the difference between if / elif and two separate ifs?
In an if / elif group at most one branch runs, and Python skips the rest after the first true one. Two separate ifs are both tested, so both bodies can run.

## recall: Why is `if x == 1 or 2` always true?
`or` joins two full questions. The right side is the value 2 on its own, and a non-zero number counts as true. Write `x == 1 or x == 2`.

## recall: Which values count as False in a condition?
`False`, `0`, `0.0`, the empty string, and later `None` and empty containers. The string `"0"` counts as true, because it is not empty.

## recall: Why is `n != 0 and total / n > 3` safe when n is 0?
`and` stops at the first false side. When n is 0 the left side is false, so the division never runs. Written the other way round it would crash.

## recall: You have bands "up to 2" and "up to 10". Which test goes first and why?
`<= 2` goes first. Everything up to 2 is also up to 10, so the wider test would catch those values and the narrow branch could never run.
