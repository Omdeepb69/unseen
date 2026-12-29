---
id: iterators
claim: A generator hands over one value at a time and remembers where it stopped.
minutes: 26
---
## say: Work for values nobody wanted
You look for the first square number above 5,000. One way is to build a list of a million squares and search it.

```python
squares = [n * n for n in range(1000000)]
for s in squares:
    if s > 5000:
        print(s)
        break
```

The answer is 5,041, the square of 71. You used 72 values and built 1,000,000. How large the list has to be was a guess anyway.

What you want is a source that makes the next value when you ask for it, and does nothing otherwise.

## run: What a for loop does behind the scenes
`iter(items)` gives an **iterator**: an object that knows which value comes next. `next(it)` asks for it and moves on.

When nothing is left, `next` raises `StopIteration`. A `for` loop does exactly this: it calls `iter` once, then `next` again and again, and ends quietly at `StopIteration`. A second argument to `next` is returned instead of the error.

```python
it = iter(["a", "b"])
print(next(it))
print(next(it))
print(next(it, "nothing left"))
```

## predict: Two walks over the same zip
`zip` returns an iterator, not a list. What does this print?

```python
pairs = zip([1, 2], [3, 4])
print(len(list(pairs)))
print(len(list(pairs)))
```

- (x) 2\n0 :: The first `list` took everything. For the second one nothing is left, and no error warns you. Store `list(zip(...))` if you need it twice.
- ( ) 2\n2 :: That would be true for a list. An iterator only moves forward and has no way back.
- ( ) 2\nStopIteration :: `list` catches the end quietly, like a `for` loop does.

## watch: A function that pauses
A function with `yield` in its body is a **generator**. Calling it runs nothing yet. Each request runs it up to the next `yield`, hands over that value and **pauses** with all its names intact.

Step through and watch the control jump back and forth.

```python
def countdown(n):
    while n > 0:
        yield n
        n -= 1

for x in countdown(3):
    print("got", x)
print("done")
```

## predict: When does the body run?
What does this print?

```python
def numbers():
    print("start")
    yield 1
    print("middle")
    yield 2

g = numbers()
print("ready")
print(next(g))
```

- ( ) start\nready\n1 :: Calling `numbers()` only creates the generator. The first line of the body waits for the first `next`.
- ( ) ready\nstart\n1\nmiddle :: "middle" would need a second `next`.
- (x) ready\nstart\n1 :: The body starts at the first `next` and pauses at the first `yield`. "middle" is never reached.

## run: A source without an end
Because values are only made on request, a generator may run for ever. The loop that uses it decides when to stop. The generator does not need to know how many values are wanted.

`islice` from `itertools` takes the first few values of any iterator.

```python
from itertools import islice

def squares():
    n = 0
    while True:
        yield n * n
        n += 1

print(next(s for s in squares() if s > 5000))
print(list(islice(squares(), 6)))
```

## say: Brackets decide
You have seen both forms in [[pythonic]]:

```python
[n * n for n in nums]    # a list, all values now
(n * n for n in nums)    # a generator, one at a time
```

Inside a call the round brackets of the call are enough: `sum(n * n for n in nums)`.

A list of a million numbers takes tens of megabytes. The generator takes a few hundred bytes, whatever the length. In exchange you cannot index it, ask for its `len`, or walk it twice.

## quiz: When is a list the better choice?
Which of these tasks needs a list and not a generator?

- ( ) Adding up the lengths of a million lines :: `sum` needs each value once, in order. A generator is enough.
- ( ) Finding the first line that contains a word :: A generator stops working as soon as the answer is found.
- (x) Finding the average, then counting the values above it :: You walk through the values twice. After the first walk a generator is empty.

## run: Functions that carry something with them
A function can be created inside another and returned. The inner one keeps access to the names around it, even after the outer call has ended. Function and remembered names together are called a **closure**.

Each call of `multiplier` creates a separate one.

```python
def multiplier(k):
    def times(x):
        return x * k
    return times

double = multiplier(2)
triple = multiplier(3)
print(double(10), triple(10))
```

## predict: Which value is remembered?
`lambda: i` is a function without a name. It takes nothing and returns `i`. What does this print?

```python
jobs = []
for i in range(3):
    jobs.append(lambda: i)
print([job() for job in jobs])
```

- ( ) [0, 1, 2] :: This expects every function to store the value of `i` at that moment. It stores access to the name.
- (x) [2, 2, 2] :: All three look up `i` when they are **called**. By then the loop has ended and `i` is 2. `lambda i=i: i` fixes the value when the function is made.
- ( ) [3, 3, 3] :: `range(3)` ends at 2, and `i` keeps that last value.

## run: Changing a remembered name
Reading a name from the outer function works on its own. Assigning is different: Python would make a new local name. `nonlocal count` says: use the one outside.

You will meet this in recursive helpers that update a shared best value.

```python
def make_counter():
    count = 0
    def tick():
        nonlocal count
        count += 1
        return count
    return tick

a = make_counter()
b = make_counter()
print(a(), a(), a())
print(b())
```

## order: Best so far
For each value, hand over the largest value up to that point.

```python
def best_so_far(items):
    best = None
    for x in items:
        if best is None or x > best:
            best = x
        yield best
print(list(best_so_far([3, 1, 5, 2])))
print(list(best_so_far([])))
```

```distract
        return best
    yield best
```

## fix: The counter that crashes
`total_words(lines)` should count the words of all lines with a helper function. Python stops with an `UnboundLocalError`.

- hint: `total += ...` assigns to `total`. What does Python conclude about that name inside `add`?
- hint: One line at the top of `add` tells Python which `total` you mean.

```python
def total_words(lines):
    total = 0
    def add(words):
        total += len(words)
    for words in lines:
        add(words)
    return total
```

```tests
entry = "total_words"
cases = [(([["a", "b"], ["c"]],), 3), (([],), 0, "no lines"), (([[], ["x"]],), 1, "an empty line")]
```

```solution
def total_words(lines):
    total = 0
    def add(words):
        nonlocal total
        total += len(words)
    for words in lines:
        add(words)
    return total
```

## write: Packing in groups
Write a generator that hands over the items of a list in groups of `size`. The last group may be shorter. `size` is at least 1.

For `[1, 2, 3, 4, 5]` and 2 it yields `[1, 2]`, then `[3, 4]`, then `[5]`. The app turns your generator into a list to check it.

- hint: At which indexes does a group start? `range` can take a step as its third argument.
- hint: A slice that reaches past the end is cut short without an error.

```python
def groups(items, size):
    pass
```

```tests
entry = "groups"
cases = [(([1, 2, 3, 4, 5], 2), [[1, 2], [3, 4], [5]]), (([], 3), [], "nothing to pack"), (([1, 2, 3], 3), [[1, 2, 3]], "exactly one group"), (([1, 2], 10), [[1, 2]], "size larger than the list"), (([7, 8], 1), [[7], [8]], "groups of one")]
```

```solution
def groups(items, size):
    for start in range(0, len(items), size):
        yield items[start:start + size]
```

## key: Values on request
A generator does the least work possible: it runs only as far as the next value you ask for, and it keeps its place in between.

The price: it goes forward **once**. If you need the values again, store them in a list.

## recall: Why can a generator run for ever without freezing the program?
It pauses at every `yield` and continues only when the next value is requested. The code that uses it decides when to stop asking.

## recall: Your second loop over a zip, map or generator finds nothing. Why?
They are iterators and move forward only. The first loop used them up. Store the values in a list, or create the iterator again.

## recall: What does nonlocal do, and when do you need it?
It says that an assignment in an inner function refers to the name in the surrounding function. You need it for assigning, such as `count += 1`. For reading, or for changing a list in place, you do not.

## recall: Functions made in a loop all use the last value of the loop variable. Why, and what is the repair?
A closure keeps access to the name, not to its value at that time, and looks it up when called. Fix the value with a default argument: `lambda i=i: i`.

## recall: When do you prefer a list to a generator?
When you need the values more than once, by index, in sorted order, or need to know how many there are.
