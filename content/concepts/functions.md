---
id: functions
claim: A function turns a problem you have solved once into a single word you can use anywhere.
minutes: 22
---
## say: The copied lines
A ticket machine works out a price from an age. The website needs the same rule, and so does the refund desk. If you copy the five lines three times, a change in the rule means three edits. Miss one and the refund desk pays back the wrong amount.

What you want is to write the rule once, give it a name, and say: "the fare for age 15, please".

## run: Define it, then call it
`def` creates a function and gives it a name. The pushed-in lines are its **body**. They do not run yet.

`fare(15)` **calls** the function: `age` is tied to 15, the body runs, and `return` hands a value back to the place of the call.

Add a line that prints the total for ages 8, 15 and 40.

```python
def fare(age):
    if age < 12:
        return 0
    elif age < 18:
        return 4
    return 8

print(fare(15))
print(fare(15) + fare(40))
```

## say: The words for the parts
- `age` in the `def` line is a **parameter**: a name that waits for a value.
- `15` in the call is an **argument**: the value you pass in.
- The value after `return` is the **result**. The call `fare(15)` is worth 4, and you can use it anywhere you could write 4.

`return` also **ends** the function at once. That is why the last line of `fare` needs no `else`: Python only gets there when neither earlier `return` ran.

You have used functions already. `print`, `input`, `int`, `abs` and `len` come with Python. `len("lamp")` returns 4, the number of characters.

## watch: A function that calls a function
Step through and watch the stack of calls. Each call gets its own box with its own names. When it returns, the box disappears and the caller continues where it had stopped.

```python
def larger(a, b):
    if a > b:
        return a
    return b

def largest(a, b, c):
    first = larger(a, b)
    return larger(first, c)

print(largest(4, 9, 6))
```

## predict: Showing is not returning
What does this print?

```python
def double(n):
    print(n * 2)

result = double(4)
print(result)
```

- (x) 8\nNone :: A function that never reaches a `return` with a value returns `None`, Python's value for "nothing here".
- ( ) 8\n8 :: `print` shows a value to a person. It does not hand it back to the program.
- ( ) 8 :: The last line does print something: whatever the call returned.

## predict: Names inside stay inside
What does this print?

```python
def add_tax(price):
    price = price + 5

price = 10
add_tax(price)
print(price)
```

- ( ) 15 :: The `price` inside the function is a different name. It moved to 15 and vanished when the call ended.
- (x) 10 :: Names created in a function are **local** to that call. To get the 15 out, return it and write `price = add_tax(price)`.
- ( ) None :: The call returns None, but nothing ties `price` to that result.

## quiz: Return in the wrong place
This should say whether a word contains the letter "a". What does `has_a("cat")` return?

```python
def has_a(word):
    for letter in word:
        if letter == "a":
            return True
        else:
            return False
```

- ( ) True, because "cat" contains an "a" :: The loop never gets that far. Follow the first round.
- ( ) None, because no return runs :: One of the two returns always runs in the first round.
- (x) False, because the first letter already decides :: "c" is not "a", so the `else` returns at once. You may say yes at the first hit, but you can only say no **after** the whole loop.

## run: Default values
A parameter can have a value to use when the caller gives none. You can also name an argument in the call, which makes it readable.

```python
def fare(age, member=False):
    price = 8
    if age < 12:
        price = 0
    if member:
        price = price // 2
    return price

print(fare(40))
print(fare(40, True))
print(fare(40, member=True))
```

## run: Let the computer check
`assert` states something that must be true. If it is, nothing happens. If not, the program stops with an `AssertionError` on that line.

A few asserts below a function are a test you can repeat after every change. Break `is_even` on purpose and run again.

```python
def is_even(n):
    return n % 2 == 0

assert is_even(4) == True
assert is_even(7) == False
assert is_even(0) == True
print("all checks passed")
```

## say: How exercises work from here
From now on most exercises ask for a function. The app calls it many times with different arguments and compares what it **returns**.

So do not call `input()`, and do not print the answer. Return it. You may still use `print` while you work, to see what happens inside.

## order: Is there a multiple of 7?
Build a function that returns `True` if any number from `low` to `high`, both included, is a multiple of 7.

```python
def has_multiple(low, high):
    for n in range(low, high + 1):
        if n % 7 == 0:
            return True
    return False
print(has_multiple(15, 21))
print(has_multiple(15, 20))
```

```distract
        return False
    for n in range(low, high):
```

## fix: The sum that stops early
`sum_to(n)` should return 1 + 2 + ... + n. For 4 it should give 10, and it gives 1.

- hint: How many rounds of the loop run before the function ends?
- hint: Indentation decides which block a line belongs to.

```python
def sum_to(n):
    total = 0
    for i in range(1, n + 1):
        total += i
        return total
```

```tests
entry = "sum_to"
cases = [((4,), 10), ((1,), 1, "one number"), ((0,), 0, "nothing to add"), ((100,), 5050)]
```

```solution
def sum_to(n):
    total = 0
    for i in range(1, n + 1):
        total += i
    return total
```

## write: Smallest divisor
A **divisor** of n divides it with nothing left over. Return the smallest divisor of `n` that is larger than 1. `n` is at least 2.

For 15 the answer is 3. For 7 it is 7, because nothing smaller divides it.

- hint: Try 2, then 3, then 4. How do you test whether d divides n?
- hint: You can return in the middle of a loop as soon as you find the first one.
- hint: Which range is sure to contain an answer? n always divides itself.

```python
def smallest_divisor(n):
    pass
```

```tests
entry = "smallest_divisor"
cases = [((15,), 3), ((7,), 7, "only itself"), ((2,), 2, "smallest input"), ((49,), 7), ((100,), 2), ((91,), 7)]
```

```solution
def smallest_divisor(n):
    for d in range(2, n + 1):
        if n % d == 0:
            return d
```

## key: In through parameters, out through return
A function receives values through its parameters and gives one back with `return`. Everything it names on the way is private and gone afterwards.

That is what lets you use it without reading it again, and test it alone.

## recall: What is the difference between print(x) and return x in a function?
`print` shows the value on the screen and the program cannot use it further. `return` hands it to the caller, who can store it, add to it or pass it on. It also ends the function.

## recall: A function gives None instead of the answer. What are the two usual causes?
There is no `return`, or it prints instead of returning. Or one path through the function ends without reaching a `return`.

## recall: In a search loop, why may you return True inside the loop but return False only after it?
One hit is enough to prove yes. No is only proven when every item has been checked, which is the case after the loop.

## recall: A function assigns to its parameter. Why does the caller's variable stay the same?
The parameter is a separate, local name. Assigning ties that local name to a new value. The caller's name still points at the old one.
