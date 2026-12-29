---
id: lists
claim: A list is a row of numbered places, the numbers start at 0, and two names can share one row.
minutes: 25
---
## say: What a running total forgets
Five daily temperatures come in. A loop can add them up with one name, `total`. Now the question changes: how many days were warmer than the average?

You only know the average after the last day. By then the earlier values are gone. You need to keep all of them, and five separate names will not help when there are 365 days.

## run: Many values, one name
Square brackets make a **list**. Each value has a position, called its **index**. The first index is 0, so a list of five ends at index 4.

`len` gives the number of values.

```python
temps = [18, 21, 25, 19, 22]
print(temps[0])
print(temps[2])
print(len(temps))
temps[0] = 17
print(temps)
```

## predict: The last one
What does this print?

```python
temps = [18, 21, 25]
print(temps[3])
```

- ( ) 25 :: Counting from 1, it would be the third. Counting from 0, 25 sits at index 2.
- (x) IndexError :: The indexes are 0, 1, 2. For a list of length n the last index is n - 1.
- ( ) None :: Python does not invent a value for a missing position. It stops with an error.

## run: Counting from the end
A negative index counts from the back: `-1` is the last value, `-2` the one before it. It saves you from writing `temps[len(temps) - 1]`.

An **empty** list `[]` has no last value either. Add a line with `[][-1]` and see.

```python
temps = [18, 21, 25, 19, 22]
print(temps[-1])
print(temps[-2])
```

## run: Growing and shrinking
- `append(x)` puts x at the end.
- `pop()` removes the last value and gives it to you.
- `insert(i, x)` puts x at index i, and everything after it moves up.
- `x in items` asks whether x occurs. Python checks one value after another.

```python
queue = ["Ann", "Bo"]
queue.append("Cem")
queue.insert(1, "Dia")
print(queue)
print(queue.pop())
print(queue)
print("Bo" in queue)
```

## say: Two ways to walk a list
If you only need the values, take the values:

```python
for t in temps:
    total += t
```

If you need the position too, go through the indexes:

```python
for i in range(len(temps)):
    print(i, temps[i])
```

`range(len(temps))` hands out 0 up to `len(temps) - 1`, which are exactly the legal indexes.

## watch: Where is the coldest day?
The question is where, so the program remembers an index and not a temperature. Watch `best` stay behind while `i` moves on.

```python
temps = [18, 21, 12, 19, 14]
best = 0
for i in range(len(temps)):
    if temps[i] < temps[best]:
        best = i
print("day", best)
print("temperature", temps[best])
```

## run: Cutting out a piece
`items[a:b]` is a **slice**: a new list with the values from index a up to, but not including, index b. It has b - a values.

Leave out a side and Python goes to that end. A slice that reaches past the end is cut short without an error.

```python
days = ["Mo", "Tu", "We", "Th", "Fr"]
print(days[1:3])
print(days[:2])
print(days[2:])
print(days[-2:])
print(days[3:100])
```

## predict: Two names, one list
With numbers, `b = a` followed by a change to `b` left `a` alone. What does this print?

```python
a = [1, 2, 3]
b = a
b.append(4)
print(a)
```

- (x) [1, 2, 3, 4] :: There is one list with two names. `append` changes that list, so the change shows under both names.
- ( ) [1, 2, 3] :: `b = a` makes no copy. It ties a second name to the same list.
- ( ) [4] :: `append` adds to the end. It does not replace what is there.

## say: Changing or replacing
Two actions look alike and differ:

- `b = [9]` ties the **name** `b` to another list. `a` does not notice.
- `b.append(9)` or `b[0] = 9` changes the **list** itself. Every name tied to it sees that.

A list can change in place, so it is called **mutable**. Numbers and strings cannot.

When you want an independent list, ask for a copy: `b = a[:]` or `b = list(a)`.

## run: Built-in tools for lists
These save you a loop. `sorted(x)` returns a new list and leaves x alone. `x.sort()` changes x itself and returns `None`, so never write `x = x.sort()`.

```python
nums = [5, 2, 9, 2]
print(sum(nums), min(nums), max(nums))
print(sorted(nums))
print(nums)
nums.sort()
print(nums)
print(nums.count(2))
```

## order: Running totals
From the amounts paid each day, build the list of totals so far: 5, then 5 + 2, then 5 + 2 + 9.

```python
paid = [5, 2, 9]
so_far = []
total = 0
for x in paid:
    total += x
    so_far.append(total)
print(so_far)
```

```distract
    so_far = total
    so_far.append(x)
```

## fix: Looking at the neighbour
The program should count how often a value is larger than the one before it. It crashes with an `IndexError`.

The first part reads the numbers: how many, then one per line. It is correct.

- hint: For the last value of `i`, which position does `nums[i + 1]` ask for?
- hint: A list of n values has only n - 1 neighbouring pairs.

```python
nums = []
for k in range(int(input())):
    nums.append(int(input()))

rises = 0
for i in range(len(nums)):
    if nums[i + 1] > nums[i]:
        rises += 1
print(rises)
```

```tests
kind = "program"
cases = [("4\n1\n5\n3\n4", "2"), ("1\n7", "0", "no neighbours"), ("3\n2\n2\n2", "0", "all equal"), ("4\n1\n2\n3\n4", "3")]
```

```solution
nums = []
for k in range(int(input())):
    nums.append(int(input()))

rises = 0
for i in range(len(nums) - 1):
    if nums[i + 1] > nums[i]:
        rises += 1
print(rises)
```

## write: Warmer than average
Now answer the question from the start. The numbers are read for you, at least one. Print how many are **strictly greater** than the average.

- hint: The average is the sum divided by how many there are. Work it out once, before the loop.
- hint: Then count with a loop and an if.

```python
temps = []
for k in range(int(input())):
    temps.append(int(input()))
```

```tests
kind = "program"
cases = [("5\n18\n21\n25\n19\n22", "2"), ("1\n10", "0", "one day"), ("3\n4\n4\n4", "0", "all equal"), ("4\n-5\n-1\n-3\n0", "2", "below zero"), ("2\n1\n2", "1", "average is not whole")]
```

```solution
temps = []
for k in range(int(input())):
    temps.append(int(input()))

average = sum(temps) / len(temps)
warmer = 0
for t in temps:
    if t > average:
        warmer += 1
print(warmer)
```

## key: Positions and sharing
A list of n values has the indexes 0 to n - 1. Every loop over neighbours or pieces has to respect that last index.

`=` never copies a list. It adds a name. Copy with `items[:]` when two names must live separate lives.

## recall: Which indexes are legal for a list of length n, counting from the front?
0 to n - 1. Index n is one past the end and raises IndexError.

## recall: After b = a on a list, when does a change through b show up in a?
When you change the list itself, for example with `append` or `b[0] = 9`. It does not show when you tie `b` to a different list with `b = ...`.

## recall: How many values does items[a:b] have, and is it a copy?
b - a values, if both ends lie inside the list. It is a new list, so changing it leaves the original alone. Making it costs time for every value copied.

## recall: Why is x = x.sort() a mistake?
`sort` changes the list in place and returns None, so `x` ends up as None. Write `x.sort()`, or `x = sorted(x)`.

## recall: Why must a loop comparing nums[i] with nums[i + 1] stop at len(nums) - 1?
The last index has no right neighbour. `range(len(nums) - 1)` ends one earlier, so `i + 1` is always legal.
