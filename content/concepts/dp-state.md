---
id: dp-state
claim: A state is what you must remember about the past so that the future can be decided, and nothing more.
minutes: 26
---
## say: Taking over halfway
A temp worker plans her month. Day `i` pays `pay[i]`. She may work or rest each day, but never work **three days in a row**. She wants the most money.

She has planned the first five days. Now you take over and plan the rest without seeing her calendar. You may ask her for a short note.

What must the note say? That question is the whole lesson. The note is called the **state**.

## quiz: The handover note
Which note lets you plan day 6 onwards correctly and tells you nothing you do not need?

- ( ) The full list of days she worked :: Correct but bloated. There are 24 legal lists for five days, and most of them lead to the same choices for you.
- ( ) Whether she worked yesterday :: Not enough. If she did, you still do not know whether working today makes it two in a row or three.
- (x) How many days in a row she has worked :: That is exactly what the rule asks about. Everything older has no influence on what you may do.
- ( ) How much money she has earned so far :: Money does not change which days you may work. It is a result to compare, not a condition on the future.

## say: How to test a note
A note is **sufficient** if any two pasts with the same note have the same possible futures.

To break a note, find two pasts that share it but need different futures. Take "worked yesterday: yes":

- rest, rest, work → tomorrow you may work
- rest, work, work → tomorrow you may not

Same note, different futures. The note is too small. One such pair is a proof, and looking for it takes a minute. Do this **before** writing any recurrence.

## run: Let the machine look for the pair
This compares the legal futures of every pair of pasts that share a note. Run it. Then edit `note` until no clash is found. Try `past[-2:]`, then count the trailing work days.

```python
from itertools import product

def legal(plan):                     # 1 = work, 0 = rest
    return "111" not in "".join(map(str, plan))

def futures(past):
    return {f for f in product((0, 1), repeat=3)
            if legal(past + f)}

def note(past):
    return past[-1:]                 # edit me

first = {}
for past in filter(legal, product((0, 1), repeat=4)):
    other = first.setdefault(note(past), past)
    if futures(other) != futures(past):
        print("clash for note", note(past))
        print(other, "and", past)
        break
else:
    print("no clash, notes used:", len(first))
```

## key: The two tests
**Too small:** two pasts share a state but need different futures. The answers will be wrong.

**Too big:** two pasts have different states but identical futures. The answers will be right and slow.

The right state is the smallest one that passes the first test.

## say: What about the money earned so far?
Two pasts arrive at day 6 with the same streak. One earned 300, the other 250. From here both can make exactly the same extra money.

So the 250 can never catch up. Throw it away and keep only the best past per state.

This is why the total does not belong in the state. It is the **value** stored *for* the state. Conditions go into the state, results go into the value.

Written as a sentence: `best(day, streak)` is the most money obtainable from `day` onwards, given that the last `streak` days were worked.

If you cannot write such a sentence, the state is not finished.

## watch: State in, value out
Each distinct pair (day, streak) is answered once. Compare the memo with the number of legal plans.

```python
pay = [5, 9, 6, 8]
memo = {}

def best(day, streak):
    if day == len(pay):
        return 0
    if (day, streak) not in memo:
        value = best(day + 1, 0)          # rest
        if streak < 2:                    # work is legal
            work = pay[day] + best(day + 1, streak + 1)
            value = max(value, work)
        memo[day, streak] = value
    return memo[day, streak]

print(best(0, 0), len(memo))
```

## predict: How many states?
A plan covers 100 days and the streak is 0, 1 or 2. There are more than 10²⁶ legal plans. How many answers does the memo need at most?

```python
days, streaks, choices = 100, 3, 2
print(days * streaks, days * streaks * choices)
```

- ( ) 300 300 :: The second number also multiplies by the choices tried in each state.
- (x) 300 600 :: States times choices per state is the running time. This product is the first thing to compute for any state you invent.
- ( ) 103 206 :: The parts multiply. Every day can be combined with every streak.

## fix: A state that is too small
This plan should allow two working days in a row but never three. The state only remembers *whether* yesterday was worked, so it forbids too much and returns too little. Repair the state.

- hint: For pay [5, 5, 1, 5] the answer is 15. Which plan does the code miss?
- hint: A yes or no cannot tell one day in a row from two. Let the parameter count.
- hint: Resting resets the count to 0. Working raises it by 1, and is allowed only below 2.

```python
from functools import cache

def most_pay(pay):
    @cache
    def best(day, worked):
        if day == len(pay):
            return 0
        value = best(day + 1, False)
        if not worked:
            value = max(value, pay[day] + best(day + 1, True))
        return value
    return best(0, False)
```

```tests
entry = "most_pay"
cases = [(([5, 5, 1, 5],), 15), (([5, 9, 6, 8],), 22), (([4, 4, 4],), 8, "all equal"), (([],), 0, "no days"), (([7],), 7, "one day"), (([1, 9, 9, 1, 9, 9],), 36)]
```

```solution
from functools import cache

def most_pay(pay):
    @cache
    def best(day, streak):
        if day == len(pay):
            return 0
        value = best(day + 1, 0)
        if streak < 2:
            value = max(value, pay[day] + best(day + 1, streak + 1))
        return value
    return best(0, 0)
```

## say: States that are too big
A state with too much in it still gives correct answers, so nothing warns you except the clock. Three usual causes:

- **A result inside the state**, such as the total so far. Return it instead.
- **A number that follows from the others.** In a walk that only moves right or down, the steps taken equal row + column.
- **History nobody asks about.** If no rule looks further back than two days, day three does not belong there.

For every part of a state, ask: if I delete this, can I find a clash? If not, delete it.

## quiz: Which part can go?
You walk through a grid from the top left, moving right or down, and collect coins. You also have one free pass for a blocked cell. Someone proposes the state (row, column, steps taken, pass used). What is right?

- ( ) Drop "pass used": it can be seen from the path :: The state replaces the path. Two pasts at the same cell, one with the pass and one without, have different futures.
- (x) Drop "steps taken": it always equals row + column :: It never separates two states, so it only makes the key longer. In code that computes it wrongly, it can even split equal states.
- ( ) Add "coins so far": the goal is about coins :: That is the value to maximise. As part of the state it multiplies the number of states and changes no decision.

## optimise: A state that is too big
This version is correct. It carries the total inside the state, so two pasts with different earnings never share an answer. Make it fast by removing what does not belong.

- hint: What does `best` return at the last day, and which argument is it?
- hint: Let the function return the money still to be earned from here, and add today's pay when you choose to work.

```python
from functools import cache

def most_pay(pay):
    @cache
    def best(day, streak, total):
        if day == len(pay):
            return total
        value = best(day + 1, 0, total)
        if streak < 2:
            work = best(day + 1, streak + 1, total + pay[day])
            value = max(value, work)
        return value
    return best(0, 0, 0)
```

```tests
entry = "most_pay"
cases = [(([5, 5, 1, 5],), 15), (([5, 9, 6, 8],), 22), (([],), 0, "no days"), (([4, 4, 4],), 8)]
def big(rng, n): return ([rng.randint(1, 10**6) for _ in range(n)],)
sizes = [20, 100, 300]
```

```solution
from functools import cache

def most_pay(pay):
    @cache
    def best(day, streak):
        if day == len(pay):
            return 0
        value = best(day + 1, 0)
        if streak < 2:
            value = max(value, pay[day] + best(day + 1, streak + 1))
        return value
    return best(0, 0)
```

## write: Three workouts, never the same twice
Each day offers three workouts with points `days[i] = [run, swim, climb]`. Do exactly one per day, but never the same one on two consecutive days. Return the highest total.

First write the sentence: `best(day, ...)` is the most points from `day` onwards, given that ...

- hint: Two pasts reach day 5. What single fact about them changes which workouts you may choose today?
- hint: The state is the day and yesterday's workout. On the first day, use a value that matches no workout.
- hint: Try each workout that differs from yesterday's: its points today plus the best from tomorrow, given today's workout.

```python
def most_points(days):
    pass
```

```tests
entry = "most_points"
cases = [(([[10, 40, 70], [20, 50, 80], [30, 60, 90]],), 210), (([[5, 1, 1], [9, 8, 1]],), 13, "greedy works here"), (([[5, 4, 1], [9, 1, 1]],), 13, "give up the best today"), (([],), 0, "no days"), (([[3, 7, 5]],), 7, "one day")]
def big(rng, n): return ([[rng.randint(1, 999) for _ in range(3)] for _ in range(n)],)
sizes = [18, 60, 300]
```

```solution
from functools import cache

def most_points(days):
    @cache
    def best(day, last):
        if day == len(days):
            return 0
        return max(days[day][w] + best(day + 1, w)
                   for w in range(3) if w != last)
    return best(0, -1)
```

## recall: What question do you ask to find the state?
What must I remember about the past so that the future can be decided? Then remove everything whose removal causes no clash.

## recall: How do you prove that a state is too small?
Show two pasts that have the same state but need different futures, for example one that may work tomorrow and one that may not.

## recall: Your DP gives correct answers but is far too slow. What do you check in the state first?
Whether it contains a result (a running total), a number that follows from the others, or history that no rule looks at.

## recall: Why is the total earned so far normally the value and not part of the state?
Two pasts with the same state can gain the same amount from here on, so the lower total can never catch up and can be dropped.

## recall: How do you estimate the running time from a state?
Number of different states times the number of choices tried in each one.
