---
id: loops
claim: A loop is a step you write once, plus one thing that changes on every round.
minutes: 22
---
## say: The same line, a thousand times
Print the numbers 1 to 5 and you can type five lines. Print 1 to 1,000 and you would type a thousand lines that differ in one number.

You already know how to say this to a person: "for each number from 1 to 1,000, print it". The step stays the same. One thing changes. Python lets you write it that way.

## run: For each number
`range(5)` hands out the numbers 0, 1, 2, 3, 4. The loop ties `i` to the first one, runs the pushed-in lines, ties `i` to the next one, and so on.

There are **five** numbers, and they start at **0**. Change the 5 and run again.

```python
for i in range(5):
    print("round", i)
print("done")
```

## predict: Where does it stop?
`range` can also take a start. What does this print?

```python
for i in range(2, 5):
    print(i)
```

- ( ) 2\n3\n4\n5 :: The second number is where range stops, and it is not handed out.
- ( ) 2\n5 :: These are the start and the end, not a list of the numbers to use.
- (x) 2\n3\n4 :: It starts at 2 and stops before 5. That gives 5 - 2 = 3 numbers.

## watch: Keep a running total
Add up 1 to 4. `total` starts at 0 before the loop. Every round adds one number. `total += i` is short for `total = total + i`.

Step through. After each round, check: `total` is the sum of the numbers handed out so far.

```python
total = 0
for i in range(1, 5):
    total += i
print(total)
```

## quiz: Move one line
Someone writes `total = 0` inside the loop, as its first line. What gets printed for 1 to 4?

```python
for i in range(1, 5):
    total = 0
    total += i
print(total)
```

- ( ) 10 :: That needs the earlier rounds to be remembered, and here they are wiped.
- (x) 4 :: Every round resets the total, so only the last number survives. What must be remembered between rounds starts before the loop.
- ( ) 0 :: The reset happens at the start of a round, and then `i` is still added.

## run: Each letter of a text
A loop can go through a string too. It ties the name to one character at a time.

`count` starts at 0 and goes up only when the test is true. This shape, a loop with an `if` inside, answers "how many ...?".

```python
word = "banana"
count = 0
for letter in word:
    if letter == "a":
        count += 1
print(count)
```

## say: When you do not know how many rounds
Fold a strip of paper 40 cm long in half until it is shorter than 1 cm. How many folds? You cannot tell the loop in advance.

`while` repeats as long as a question is true. It asks the question **before** every round.

```python
length = 40
folds = 0
while length >= 1:
    length = length / 2
    folds += 1
```

Use `for` when you know what to go through. Use `while` when you only know when to stop.

## watch: Taking a number apart
`n % 10` is the last digit of n, and `n // 10` is n without that digit. Repeat until nothing is left.

Watch `n` shrink and `digits` grow.

```python
n = 5072
digits = 0
while n > 0:
    print(n % 10)
    n = n // 10
    digits += 1
print("digits:", digits)
```

## quiz: Does it ever end?
What happens when this runs?

```python
n = 10
while n != 0:
    n = n - 3
```

- ( ) It ends after 4 rounds, because 10 / 3 is a little over 3 :: After 4 rounds n is -2. The question is whether it is exactly 0, and it is not.
- (x) It never ends: n goes 10, 7, 4, 1, -2 and skips 0 :: The question stays true for ever. `while n > 0` would stop. This app halts programs that run too long, so you can try it.
- ( ) Python refuses to start it :: Python cannot see in advance that a loop will not end.

## say: Leaving early, skipping ahead
`break` leaves the loop at once. Use it when you have what you came for.

`continue` drops the rest of this round and goes on to the next one.

```python
for n in range(50, 100):
    if n % 7 == 0:
        print(n)    # first multiple of 7
        break
```

Without `break` this would print every multiple of 7 from 50 to 99.

## predict: Skip and stop
What does this print?

```python
for n in range(1, 8):
    if n % 2 == 0:
        continue
    if n > 4:
        break
    print(n)
```

- ( ) 1\n3\n5 :: At 5 the second test is true, and `break` happens before the print.
- ( ) 1\n3\n5\n7 :: That would be every odd number, but the loop ends as soon as an odd number above 4 arrives.
- (x) 1\n3 :: 2 and 4 are skipped by `continue`. At 5 the loop ends.

## order: Count the multiples
Count how many numbers from 1 to 20, with 20 included, are multiples of 3. Pick the right `range`.

```python
count = 0
for n in range(1, 21):
    if n % 3 == 0:
        count += 1
print(count)
```

```distract
for n in range(1, 20):
    count = 0
```

## fill: Add up a receipt
The first input line says how many prices follow. Then comes one price per line. Print the sum.

- hint: How many rounds do you need? One of your names already holds that number.
- hint: Inside the loop, `price` must be added to what you have so far.

```python
n = int(input())
total = 0
for i in range(___):
    price = int(input())
    total = ___
print(total)
```

```tests
kind = "program"
cases = [("3\n5\n10\n2", "17"), ("1\n8", "8", "one price"), ("0", "0", "no prices"), ("2\n5\n-5", "0", "a refund")]
```

```solution
n = int(input())
total = 0
for i in range(n):
    price = int(input())
    total = total + price
print(total)
```

## write: The largest card
This is the card plan from [[algorithms]], now for Python. The first line is how many numbers follow, at least 1. Then comes one number per line. Print the largest.

Numbers can be negative, so think about what `best` should be before the loop.

- hint: Read the first number before the loop and let it be the best so far.
- hint: One number is already read. How many rounds remain?
- hint: In each round, read a number, and if it is larger than best, tie best to it.

```python
n = int(input())
best = int(input())
```

```tests
kind = "program"
cases = [("4\n4\n9\n2\n7", "9"), ("3\n-5\n-2\n-9", "-2", "all negative"), ("1\n6", "6", "one number"), ("3\n8\n8\n8", "8", "all equal"), ("3\n1\n2\n3", "3", "largest is last")]
```

```solution
n = int(input())
best = int(input())
for i in range(n - 1):
    x = int(input())
    if x > best:
        best = x
print(best)
```

## key: Before, during, after
Every loop answers three questions. What must be true **before** the first round? What does one round do to keep it true? What does that give you **after** the last round?

For a sum: 0 before anything is added, add one item per round, the full total at the end.

## recall: Which numbers does range(3, 8) hand out, and how many are there?
3, 4, 5, 6, 7. It stops before the end, so the count is end minus start: 8 - 3 = 5.

## recall: When do you use while instead of for?
When you know the condition for stopping but not the number of rounds or the things to go through. `for` suits a known range or a sequence.

## recall: Why does a running total go wrong if total = 0 is inside the loop?
It is reset on every round, so only the last item is counted. Anything that must survive between rounds is set up before the loop.

## recall: What must every while loop do so that it ends?
Each round must change something in the condition so that it is certain to become false. Prefer `n > 0` to `n != 0`, because a step can jump over 0.

## recall: What is the difference between break and continue?
`break` ends the whole loop. `continue` ends only this round and moves on to the next one.
