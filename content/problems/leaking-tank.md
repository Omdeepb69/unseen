---
id: leaking-tank
title: The leaking tank
level: 1
concepts: [loops]
tier: core
minutes: 10
signature: program
tell: Something repeats, but nobody says how often. The loop has to run until a condition is met.
---
# Statement
A tank holds some litres of water. Every hour it loses a tenth of what is in it, rounded down, and one litre more.

The program reads the starting amount and prints how many hours pass until the tank is empty. The amount never drops below 0.

With 12 litres: after one hour 12 − 1 − 1 = 10 are left, then 8, 7, 6, 5, 4, 3, 2, 1, 0. That is 10 hours.

# Constraints
- The input is one whole number from 0 to 1,000,000,000

# Hints
1. Do you know in advance how many times to repeat? What does that say about `for` and `while`?
2. Which two numbers change from one hour to the next?
3. What has to be true for another hour to be counted?

# Coach
## Which loop fits?
- ( ) `for hour in range(amount)` :: The tank loses at least one litre an hour, so this may run far longer than needed. You would have to stop it early.
- (x) `while amount > 0` :: You do not know the number of hours, but you do know when to stop.
- ( ) `while True` with no other test :: Something must end it. That something is the condition above.

## Why is this loop certain to end?
- (x) The amount falls by at least 1 every time :: The extra litre guarantees it. A quantity that shrinks on every pass is what proves that a loop stops.
- ( ) Because a tenth is taken away :: With 9 litres, a tenth rounded down is 0. Without the extra litre the loop would never end.
- ( ) Because the hours grow :: A counter that grows ends nothing by itself.

## The input is 0. What should be printed?
- ( ) 1 :: An empty tank needs no time to become empty.
- (x) 0 :: The condition is false at once, the body never runs, and the counter keeps its starting value.
- ( ) Nothing :: The program must always print a number.

# Brute
time: O(log n)
space: O(1)
Record every level in a list and count the entries at the end. It works, but the list is never looked at again.

```python
amount = int(input())
levels = []
while amount > 0:
    amount = amount - amount // 10 - 1
    levels.append(amount)
print(len(levels))
```

# Optimal
time: O(log n)
space: O(1)
Keep two numbers: what is left, and the hours so far. Repeat while anything is left. Losing a tenth each time means that even a billion litres are gone after about 200 hours.

```python
amount = int(input())
hours = 0
while amount > 0:
    amount -= amount // 10 + 1
    hours += 1
print(hours)
```

# Correctness
Before each pass, `hours` is the number of hours that have gone by and `amount` is what is left then. One pass moves both forward by an hour. The loop stops at the first moment the amount is 0, so `hours` is the answer. It does stop, because the amount falls by at least 1 each time. It never becomes negative, because a tenth rounded down plus 1 is at most the amount whenever at least 1 litre is left.

# Wrong turns
- Dividing with `/`. That gives fractions of a litre, and the count no longer matches.
- Computing the loss once before the loop. The tenth refers to what is in the tank now.
- Raising the counter outside the loop. It then counts 1, whatever happens.

# Interview
- How would you test this without a computer? => Take 3 litres. It goes 2, 1, 0, so the answer is 3. Then 0, which must give 0.

# Edge cases
- 0 litres: the loop never runs.
- 1 litre: one hour.
- 9 litres: a tenth rounded down is 0.

# Bug
tag: wrong-init
The counter starts at 1, as if the first hour had already passed. For an empty tank it reports an hour that never happened, and every other answer is one too large.

```python
amount = int(input())
hours = 1
while amount > 0:
    amount -= amount // 10 + 1
    hours += 1
print(hours)
```

# Tests
```tests
kind = "program"
def hours(a):
    h = 0
    while a > 0:
        a -= a // 10 + 1
        h += 1
    return h
cases = [("12", "10"), ("3", "3"), ("0", "0", "zero"), ("1", "1", "single"), ("9", "9", "boundary"), ("10", "9", "boundary"), ("1000000000", str(hours(10**9)), "large")]
```
