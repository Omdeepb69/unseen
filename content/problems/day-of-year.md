---
id: day-of-year
title: The counting calendar
level: 1
concepts: [conditions, loops, lists]
lookalikes: [grids, recursion, sort-keys]
tier: core
minutes: 15
signature: def day_number(year: int, month: int, day: int) -> int:
tell: A rule with an exception to its exception, followed by adding up the complete months before the date.
transfer: false
related: [frost-bands]
---
# Statement
An old wall calendar has no months. It numbers the days of a year from 1 on. January 1 is day 1, February 1 is day 32.

Return the day number of the given date. The months have 31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30 and 31 days. In a **leap year** February has 29. A year is a leap year if it can be divided by 4, except when it can also be divided by 100. But years that can be divided by 400 are leap years after all.

# Constraints
- 1 ≤ year ≤ 9999
- `month` and `day` form a valid date

# Hints
1. Solve it for a normal year first. For March 5, which complete months lie before it?
2. Is 1900 a leap year? Is 2000? Is 2024? Work them out by hand before you write the condition.
3. The extra day matters only for some dates. For which months?

# Coach
## Which of these is a leap year?
- ( ) 1900, because 1900 can be divided by 4 :: It can also be divided by 100 and not by 400, so the exception applies.
- ( ) 2023 :: 2023 divided by 4 leaves 3.
- (x) 2000 :: It can be divided by 400, which wins over the rule about 100.

## Which condition is right?
- (x) `year % 400 == 0 or (year % 4 == 0 and year % 100 != 0)` :: Either the strongest rule holds, or the ordinary rule holds and its exception does not.
- ( ) `year % 4 == 0 and year % 100 != 0 and year % 400 == 0` :: A number divisible by 400 is always divisible by 100, so this is never true.
- ( ) `year % 4 == 0 or year % 100 != 0` :: This is true for almost every year, for example 2023.

## In a leap year, which dates get a number that is one higher than usual?
- ( ) All dates :: January 1 is day 1 in every year.
- ( ) All dates from February 1 on :: February 1 is day 32 in every year. The extra day is at the end of the month.
- (x) All dates from March 1 on :: The extra day is February 29. Dates up to February 29 come before or on it, and only later ones are shifted.

# Brute
time: O(days in the year)
space: O(1)
Start at January 1 and turn the pages one by one until the date is reached. When the month is full, go to the next. This needs up to 366 rounds and is easy to believe.

```python
def day_number(year, month, day):
    lengths = [31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31]
    if year % 4 == 0 and (year % 100 != 0 or year % 400 == 0):
        lengths[1] = 29
    m, d, number = 1, 1, 1
    while (m, d) != (month, day):
        number += 1
        d += 1
        if d > lengths[m - 1]:
            m += 1
            d = 1
    return number
```

# Optimal
time: O(1), at most 12 additions
space: O(1)
Add the lengths of all complete months before the date, then the day itself. If the year is a leap year and February is over, add one.

```python
def is_leap(year):
    if year % 400 == 0:
        return True
    if year % 100 == 0:
        return False
    return year % 4 == 0

def day_number(year, month, day):
    lengths = [31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31]
    number = day
    for m in range(month - 1):
        number += lengths[m]
    if month > 2 and is_leap(year):
        number += 1
    return number
```

# Idiomatic
time: O(1)
space: O(1)
In real programs, leave calendars to the standard library. `datetime` knows all these rules. An interviewer will still want to see the leap rule written out.

```python
from datetime import date

def day_number(year, month, day):
    return date(year, month, day).timetuple().tm_yday
```

# Correctness
The days before the date are the days of all earlier months plus day - 1 days of its own month. Counting the date itself gives the sum plus day. The loop runs over the list indexes 0 to month - 2, which are exactly the months before the given one. A 29th of February lies before the date only if the month is March or later, which is the only case in which 1 is added.

`is_leap` tests the strongest rule first. When a line is reached, the earlier rules do not apply, so each line may ignore them.

# Wrong turns
- Testing only `year % 4 == 0`: 1900 and 2100 are wrong.
- Adding the extra day for dates in January and February.
- Adding up `lengths[:month]`, which includes the current month in full.

# Interview
- How many days lie between two dates? => For dates in the same year, subtract the day numbers. Otherwise add the lengths of the full years in between.
- How do you go back from a day number to a date? => Subtract month lengths from January on until the rest fits into the month.
- Why store the month lengths in a list and not in twelve ifs? => The list is data that can be checked at a glance, and the loop stays the same.

# Edge cases
- January 1: day 1, no complete month before it.
- February 29 in a leap year: day 60.
- March 1: day 60 in a normal year, 61 in a leap year.
- December 31: 365 or 366.
- The years 1900 and 2000.

# Bug
tag: wrong-condition
The leap rule stops after "divided by 4". For most years that is enough, so it survives casual testing. For March 1, 1900 it returns 61 instead of 60.

```python
def day_number(year, month, day):
    lengths = [31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31]
    if year % 4 == 0:
        lengths[1] = 29
    return sum(lengths[:month - 1]) + day
```

# Tests
```tests
entry = "day_number"
examples = [
    ((2023, 3, 5), 64, "31 + 28 + 5"),
    ((2024, 3, 5), 65, "2024 is a leap year"),
    ((1900, 12, 31), 365, "divided by 100 but not by 400"),
]
edges = [((2000, 12, 31), "div-400"), ((2024, 2, 29), "leap-day"), ((2024, 1, 1), "first-day"), ((2100, 3, 1), "div-100"), ((2024, 2, 1), "before-leap-day")]
def gen(rng):
    year = rng.choice([1900, 2000, 2023, 2024, 2100, rng.randint(1, 9999)])
    return (year, rng.randint(1, 12), rng.randint(1, 28))
```
