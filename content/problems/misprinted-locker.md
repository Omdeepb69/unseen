---
id: misprinted-locker
title: The misprinted ticket roll
level: 4
concepts: [fast-slow]
lookalikes: [sorting, frequency, bits]
tier: interview
minutes: 35
signature: def repeated_number(tickets: list[int]) -> int:
tell: Every value is also a valid position, so the list can be read as arrows, and a repeated value is two arrows into one place.
transfer: true
related: [pulse-loop, ring-road]
---
# Statement
A swimming pool has n lockers with the numbers 1 to n. The ticket roll for the day has n + 1 tickets, each with a locker number from 1 to n. There is one more ticket than lockers, so something is wrong: **one number was printed more than once**, possibly many times. All other numbers appear at most once.

Return the repeated number.

The roll is sealed, so you must not change `tickets`. The ticket machine can store only a handful of numbers, so use O(1) extra memory. Aim for better than O(n²) time.

# Constraints
- 1 ≤ n ≤ 100,000, len(tickets) = n + 1
- 1 ≤ tickets[i] ≤ n
- Exactly one number occurs more than once

# Hints
1. Which easy solutions are ruled out by "do not change the roll", and which by "a handful of numbers"?
2. The positions run from 0 to n and the values from 1 to n. What can you do with a value besides comparing it?
3. Draw an arrow from every position i to position `tickets[i]`. Can an arrow lead out of the list? Can one lead to position 0?
4. Start at position 0 and follow the arrows. You can never leave, so you end up in a loop. What does the entrance of the loop have that no other place on the way has?
5. Two arrows lead into the entrance: one from outside and one from inside the loop. Two positions with the same value. You know how to find the entrance of a loop with two pointers.

# Coach
## Which approach respects both limits?
- ( ) Sort the roll and look for equal neighbours :: Sorting changes the roll. Sorting a copy needs O(n) memory.
- ( ) Put the numbers into a set until one repeats :: Fast and short, but the set can hold n numbers.
- (x) Read only, and remember a few positions :: That rules out nearly everything you would try first, and points towards pointers.

## Why does following arrows from position 0 end in a loop that 0 is not part of?
- (x) Values are positions, but never 0 :: So the walk never leaves the list and no arrow comes back to 0. There is a way in, and then the loop.
- ( ) Because the list is sorted :: It is not, and it does not matter.
- ( ) Because at least one number is missing :: More than one can be missing, if the repeated number occurs several times.

## Two different positions on the walk point to the entrance. What does that say about their tickets?
- ( ) They stand next to each other :: Arrows can come from anywhere in the list.
- (x) They carry the same number :: An arrow's target is the ticket's number. Same target, same number. That is the repeated one.
- ( ) Their numbers add up to n :: There is no such relation.

# Brute
time: O(n²)
space: O(1)
Compare each ticket with all later ones. It keeps to both limits, but not to the time you want.

```python
def repeated_number(tickets):
    n = len(tickets)
    for i in range(n):
        for j in range(i + 1, n):
            if tickets[i] == tickets[j]:
                return tickets[i]
```

# Optimal
time: O(n)
space: O(1)
Read the list as a linked list: from position i the next node is `tickets[i]`. The walk from 0 runs into a loop whose entrance is the repeated number. Find the entrance as in any linked list: a slow and a fast pointer until they meet, then one from the start and one from the meeting point, at equal speed.

```python
def repeated_number(tickets):
    slow = tickets[0]
    fast = tickets[tickets[0]]
    while slow != fast:
        slow = tickets[slow]
        fast = tickets[tickets[fast]]

    slow = 0
    while slow != fast:
        slow = tickets[slow]
        fast = tickets[fast]
    return slow
```

# Idiomatic
time: O(n log n)
space: O(1)
A different way to the same limits: search on the answer. Count the tickets with a number of at most x. Below the repeated number the count is at most x, from it on the count is more than x. That is one switch, so binary search over the numbers finds it.

```python
def repeated_number(tickets):
    lo, hi = 1, len(tickets) - 1
    while lo < hi:
        mid = (lo + hi) // 2
        if sum(t <= mid for t in tickets) > mid:
            hi = mid
        else:
            lo = mid + 1
    return lo
```

# Correctness
Define next(i) = `tickets[i]` for positions 0 to n. All values lie between 1 and n, so the walk from 0 never leaves the list, and position 0 is never entered again. With finitely many positions the walk must reach a loop, and since 0 is not on it, there is a way into the loop.

The entrance e of the loop is reached from two different positions: the last one before the loop and the last one inside it. Both hold the value e. So e occurs at least twice, and by the statement it is the only number that does.

The two-pointer search finds this entrance. After the first phase the slow pointer has made s steps, and s is a multiple of the loop's length. So a pointer at the meeting point and one at the start reach the entrance after the same number of steps.

# Wrong turns
- Adding up the numbers and subtracting 1 + ... + n. That assumes the number occurs exactly twice and nothing is missing. For [2, 2, 2] it gives 6 − 3 = 3.
- Marking visited positions by making values negative. It is a well-known trick, but it changes the roll.
- Starting both pointers at position 1. The proof needs a start outside the loop, and only position 0 is guaranteed to be.

# Interview
- Why must the walk start at position 0? => No ticket has the number 0, so nothing leads there. The start lies outside the loop, and the entrance therefore has two arrows.
- Which of the two O(1) solutions would you choose? => The pointers are O(n) but need the arrow idea. The counting search is O(n log n) and easier to explain. Offer the second and mention the first.
- What if several numbers were repeated? => The pointers find one of them, whichever loop the walk from 0 reaches. To list all, you need marks or extra memory.

# Edge cases
- n = 1: the roll is [1, 1].
- The number occurs more than twice, so others are missing.
- All tickets carry the same number.
- The repeated tickets are the first and the last.

# Bug
tag: overcounting
The sum trick works only if the number occurs exactly twice. If it occurs more often, other numbers are missing, and the difference is not the repeated number.

```python
def repeated_number(tickets):
    n = len(tickets) - 1
    return sum(tickets) - n * (n + 1) // 2
```

# Tests
```tests
entry = "repeated_number"
examples = [
    (([3, 1, 4, 2, 3],), 3, "lockers 1 to 4, and 3 was printed twice"),
    (([2, 2, 2],), 2, "printed three times, so 1 is missing"),
]
edges = [(([1, 1],), "single"), (([4, 4, 4, 4, 4],), "all-equal"), (([1, 2, 3, 1],), "first-and-last"), (([2, 5, 1, 3, 4, 5],), "boundary")]
def _roll(rng, n):
    d, k = rng.randint(1, n), rng.randint(2, n + 1)
    rest = [x for x in range(1, n + 1) if x != d]
    roll = [d] * k + rng.sample(rest, n + 1 - k)
    rng.shuffle(roll)
    return roll
def gen(rng):
    return (_roll(rng, rng.randint(1, 8)),)
def big(rng, n):
    roll = list(range(1, n + 1))
    rng.shuffle(roll)
    return ([1 + (x % n) for x in roll] + [1 + (roll[-1] % n)],)
sizes = [4000, 12000, 36000]
```
