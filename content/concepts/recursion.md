---
id: recursion
claim: Answer the smallest case yourself, do one step, and trust the same function with the rest.
minutes: 28
---
## say: Boxes inside boxes
A parcel holds some items and maybe smaller parcels, which can hold parcels again. How many items are there in total?

```python
["cup", ["pen", ["ring", "key"]], "hat"]
```

One loop handles the outer parcel. A loop inside it handles the next level. But you do not know how many levels there are, so you cannot write enough loops.

Look at what is inside, though. An inner parcel asks **the same question** as the outer one, only smaller.

## say: Let the function answer its own question
Start with something simpler: add up a list without a loop.

The sum of `[5, 2, 9]` is 5 plus the sum of `[2, 9]`. If somebody gave you the sum of the shorter list, one addition would finish the job. And that somebody can be the same function.

```python
def total(nums):
    if not nums:
        return 0
    return nums[0] + total(nums[1:])
```

At some point the list is empty. Its sum is 0, with no further question. Without that line the questions would never stop.

A function that calls itself is **recursive**. The case it answers directly is the **base case**.

## watch: The calls pile up
Each call waits for the one it made. Watch the stack grow until `i` reaches the end. Then the answers come back one by one, and each waiting call finishes its addition.

This version passes a position instead of a shorter list, so nothing is copied.

```python
def total(nums, i):
    if i == len(nums):
        return 0
    rest = total(nums, i + 1)
    return nums[i] + rest

print(total([5, 2, 9], 0))
```

## predict: Before or after the call
What does this print?

```python
def show(n):
    if n == 0:
        return
    show(n - 1)
    print(n)

show(3)
```

- ( ) 3\n2\n1 :: That would be right if the print stood before the call. Here every call first waits for the smaller one.
- (x) 1\n2\n3 :: `show(3)` waits for `show(2)`, which waits for `show(1)`. The first print to run belongs to the deepest call.
- ( ) 1 :: Every waiting call continues after the inner one returns, and then prints its own n.

## say: Three questions instead of a trace
You do not need to follow all the calls in your head. Check three things.

1. **Is the smallest case right?** An empty list has the sum 0.
2. **Does every call get closer to it?** `i` grows by one, so it must reach the end.
3. **If the smaller answer is right, is mine right?** The first number plus the correct sum of the rest is the correct sum.

If all three hold, it works for every length. The smallest case is right, so the next is right, so the one after that is right, and so on.

## quiz: What goes wrong?
This should count down to 0. What happens for `count(5)`?

```python
def count(n):
    if n == 0:
        return 0
    return 1 + count(n - 2)
```

- ( ) It returns 3, because 5 needs three steps :: The steps go 5, 3, 1, -1. The value 0 is jumped over, so the base case never matches.
- ( ) It returns 5 :: That would need steps of 1.
- (x) It goes past 0 and never reaches the base case :: The base case exists, but for odd n no call hits it. Question 2 catches this. `if n <= 0` would stop it.

## run: Where the pile ends
Every waiting call needs memory for its names. Python allows about 1,000 calls inside each other and then raises a `RecursionError`.

Run it. Then repair `down` with a base case.

```python
def down(n):
    return down(n - 1)

down(5)
```

```raises
RecursionError
```

## lab: recursion
Pick a function and step through its calls. Before each step, say whether a new call will start or a waiting one will finish. Then raise n by one and see how many more calls appear.

## run: Back to the parcels
`isinstance(x, list)` asks whether x is a list. For each thing in the parcel: an inner parcel is a smaller question, so hand it over. Anything else counts as one.

There is no visible base case. A parcel without inner parcels makes no further call, and that is the smallest case.

```python
def count_items(parcel):
    count = 0
    for thing in parcel:
        if isinstance(thing, list):
            count += count_items(thing)
        else:
            count += 1
    return count

print(count_items(["cup", ["pen", ["ring", "key"]], "hat"]))
print(count_items([[], [[]]]))
```

## predict: The lost answer
What does this print?

```python
def find_end(n):
    if n < 10:
        return n
    find_end(n // 10)

print(find_end(5072))
```

- ( ) 5 :: The deepest call does return 5. But the call that made it does not pass the value on.
- ( ) 5072 :: Only numbers below 10 are returned directly.
- (x) None :: The last line calls the function and drops the result. It needs `return find_end(n // 10)`.

## say: When a call asks twice
Some functions call themselves more than once. This one gives the numbers 0, 1, 1, 2, 3, 5, 8, where each is the sum of the two before it.

```python
def fib(n):
    if n < 2:
        return n
    return fib(n - 1) + fib(n - 2)
```

It is correct, and it wastes work. `fib(5)` asks for `fib(3)` itself, and so does `fib(4)`. The same question is answered again from nothing. For n = 30 that makes more than 2,600,000 calls. [[memoization]] removes this waste.

## quiz: Loop or recursion?
You need the sum of a list with 100,000 numbers. Which is the better choice in Python?

- ( ) Recursion, because it avoids the loop variable :: 100,000 waiting calls are far beyond the limit of about 1,000.
- (x) A loop, because each step only leads to one next step :: One call after another in a straight line is a loop in disguise. Recursion pays off when the data **branches** or nests, like parcels, folders and trees.
- ( ) Recursion with `nums[1:]`, because every list is shorter :: The depth is the same, and every slice copies the rest of the list as well.

## order: Power by halving
x to the power n can be found with few multiplications: get x to the power n // 2 once and multiply it with itself. If n is odd, one more x is needed.

```python
def power(x, n):
    if n == 0:
        return 1
    half = power(x, n // 2)
    if n % 2 == 0:
        return half * half
    return half * half * x
print(power(2, 10))
print(power(3, 5))
```

```distract
    half = power(x, n) // 2
        return 0
```

## fix: Digits added up
`digit_sum(5072)` should be 5 + 0 + 7 + 2 = 14. It returns 9.

- hint: Check the three questions. Which of them fails?
- hint: Look at the number left when only one digit remains. What is its digit sum?

```python
def digit_sum(n):
    if n < 10:
        return 0
    return n % 10 + digit_sum(n // 10)
```

```tests
entry = "digit_sum"
cases = [((5072,), 14), ((7,), 7, "one digit"), ((0,), 0, "zero"), ((1000,), 1), ((9999,), 36)]
```

```solution
def digit_sum(n):
    if n < 10:
        return n
    return n % 10 + digit_sum(n // 10)
```

## write: How deep does it go?
Return how deeply a list is nested. A list without inner lists has depth 1, even if it is empty. A list with inner lists has a depth of 1 more than its deepest inner list.

`["a", ["b", ["c"]], ["d"]]` has depth 3.

- hint: Suppose you already knew the depth of each inner list. What would you do with those numbers?
- hint: Keep the greatest inner depth, starting at 0. What do you return at the end?

```python
def depth(items):
    pass
```

```tests
entry = "depth"
cases = [((["a", ["b", ["c"]], ["d"]],), 3), (([],), 1, "empty"), ((["a", "b"],), 1, "flat"), (([[], [[]]],), 3, "only empty lists"), (([["a"], ["b"], ["c"]],), 2, "wide, not deep")]
```

```solution
def depth(items):
    deepest = 0
    for x in items:
        if isinstance(x, list):
            deepest = max(deepest, depth(x))
    return deepest + 1
```

## key: Trust the smaller answer
Assume the call on the smaller input returns the right answer. Your job is only the step from there to your own answer, plus the smallest case.

It holds as long as every call gets strictly closer to a base case.

## recall: Which three checks show that a recursive function is right?
The base case is right. Every call moves strictly closer to a base case. If the smaller calls return right answers, this call combines them into the right answer.

## recall: What does print after the recursive call do to the order of the output, compared with print before it?
Before the call, output appears on the way in: largest first. After the call, it appears on the way back: the deepest call prints first.

## recall: A recursive function returns None, although the base case returns a value. What is missing?
The recursive line calls the function without `return`, so the answer of the inner call is dropped on the way back.

## recall: When is recursion the wrong tool in Python?
When the depth grows with the input length, for example one call per list item. The limit is about 1,000 nested calls. Use a loop.

## recall: What does nums[1:] cost in total in a recursive sum over n items?
Each call copies the rest of the list: n - 1, n - 2, and so on, about n²/2 copies in total. Pass an index instead.
