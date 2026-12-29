---
id: amortized
claim: A rare expensive step is cheap if every cheap step before it has already paid for a share of it.
minutes: 20
---
## say: The odometer
A car's distance counter shows 0999. One more kilometre, and all four digits move: 1000.

Most kilometres move one digit. Some move two, a few move three. The worst single step moves all of them.

If the counter has d digits and the car drives n kilometres, how many digit moves are there in total? The cautious answer is n × d: every step could be the worst one. The cautious answer is far too high.

## run: Count the moves
`digits` holds the counter, lowest digit first. Compare the total with the cautious estimate.

```python
def drive(km, d):
    digits = [0] * d
    moves = 0
    for _ in range(km):
        i = 0
        while i < d and digits[i] == 9:   # 9 rolls over to 0
            digits[i] = 0
            moves += 1
            i += 1
        if i < d:
            digits[i] += 1
            moves += 1
    return moves

for km in [10, 100, 1000, 10_000]:
    print(km, "moves", drive(km, 6), "cautious", km * 6)
```

## say: Why the total stays small
Look at one digit at a time instead of one kilometre at a time.

- The lowest digit moves every kilometre: n times.
- The second moves every 10 kilometres: n/10 times.
- The third every 100: n/100 times.

n + n/10 + n/100 + ... is less than 1.12 × n, however many digits there are.

So a step costs up to d in the worst case, but n steps together cost less than 2n. Per step that is O(1), **averaged over the sequence**. This average is called the **amortized** cost.

## quiz: What kind of average is this?
How does "amortized O(1)" differ from "average case O(1)"?

- (x) It holds for every sequence of operations, with no luck involved :: The total over n operations is bounded, always. An individual step may still be slow.
- ( ) It is the same thing with a longer name :: An average case depends on how likely each input is. The odometer has nothing random in it.
- ( ) It means that every single step is O(1) :: The step from 0999 to 1000 is not. Only the total is guaranteed.

## say: A box that doubles
You pack items into a box with fixed places. When it is full, you get a new box and carry everything over.

If the new box has **one** more place, you carry everything on every arrival: 1 + 2 + 3 + ... That is the staircase from [[counting-steps]], O(n²).

If the new box is **twice** as large, you carry rarely. After carrying 8 items you have 8 free places before the next move.

## predict: Total carried when doubling
How many items are carried in total while packing 16?

```python
places, used, carried = 1, 0, 0
for item in range(16):
    if used == places:      # full: move everything
        carried += used
        places *= 2
    used += 1
print(carried)
```

- ( ) 120 :: That is the cost if the box grows by one place each time.
- ( ) 16 :: Close, but there is no move at 16 itself. The box of 16 is exactly full at the end.
- (x) 15 :: 1 + 2 + 4 + 8. Powers of two add up to one less than the next power, so carrying never reaches 2n.

## say: Pay in advance
There is a second way to see it, without sums. Charge every arriving item **3 coins**.

One coin pays for placing it. Two are saved.

When a box with 8 places is full, 4 items arrived since the last move. They have saved 8 coins, and that pays for carrying all 8 items. The savings are used up, and the new half of the bigger box starts saving again.

The account never goes below zero. So n items cost at most 3n coins, and one item costs O(1) amortized. This is the **accounting method**.

## fill: Keep the account
Return the lowest balance the account ever reaches while `n` items are packed, with `charge` coins paid by each item. If the result is never negative, the charge is high enough.

- hint: A move costs one coin per carried item, and placing the new item costs one more.
- hint: The box starts with 1 place and doubles.

```python
def lowest_balance(n, charge):
    places, used, coins, lowest = 1, 0, 0, 0
    for _ in range(n):
        coins += charge
        if used == places:
            coins -= ___
            places ___
        coins -= 1
        used += 1
        lowest = min(lowest, coins)
    return lowest
```

```tests
entry = "lowest_balance"
cases = [((100, 3), 0, "three is enough"), ((100, 2), -62, "two is not"), ((1, 1), 0, "one item"), ((0, 3), 0, "no items"), ((1000, 3), 0, "still enough")]
```

```solution
def lowest_balance(n, charge):
    places, used, coins, lowest = 1, 0, 0, 0
    for _ in range(n):
        coins += charge
        if used == places:
            coins -= used
            places *= 2
        coins -= 1
        used += 1
        lowest = min(lowest, coins)
    return lowest
```

## key: Count over the whole run
Do not multiply the worst step by the number of steps. Ask how often the expensive thing can happen **in total**, and what must happen before it can happen again.

## quiz: A loop inside a loop, again
`left` starts at 0 and never decreases. What does this cost for a list of n items?

```python
left = 0
for right in range(n):
    while left < right and bad(left, right):
        left += 1
```

- ( ) O(n²), a `while` inside a `for` is always quadratic :: That multiplies the worst round by the number of rounds, the mistake this lesson is about.
- ( ) O(n log n) :: Nothing here is halved or doubled.
- (x) O(n) checks in total :: `left` can move at most n times over the entire run. Each check either moves it or ends the inner loop, so there are at most 2n checks.

## watch: Paying for old entries
Each new number removes all smaller ones at the end of the list, then joins it. Watch the 9: it removes three items at once, but each of them was added exactly once.

```python
def pushes_and_pops(nums):
    kept, work = [], 0
    for x in nums:
        while kept and kept[-1] < x:
            kept.pop()
            work += 1
        kept.append(x)
        work += 1
    return work

print(pushes_and_pops([5, 3, 1, 9, 2]))
```

## order: Many cheap days, one big one
A log is cleared whenever it holds 4 entries. Build the program that counts all the work for 12 entries: 1 step for writing, and 1 for each entry that is cleared. It prints 24, which is 2 per entry.

```python
log = []
work = 0
for entry in range(12):
    log.append(entry)
    work += 1
    if len(log) == 4:
        work += len(log)
        log = []
print(work)
```

```distract
    if len(log) == 3:
        work += 12
```

## write: Fixed growth against doubling
A box starts with 1 place. When it is full, its size becomes `places * factor + extra`. Return how many items are carried in total while packing `n` items.

Then try `carried(1000, 1, 10)` and `carried(1000, 2, 0)` and compare.

- hint: Before placing an item, check whether the box is full. If so, every item in it is carried.
- hint: The new item is placed after the move and is not carried.

```python
def carried(n, factor, extra):
    pass
```

```tests
entry = "carried"
cases = [((16, 2, 0), 15, "doubling"), ((5, 1, 1), 10, "one more place"), ((1000, 1, 10), 49600, "ten more places"), ((1000, 2, 0), 1023, "doubling, longer"), ((0, 2, 0), 0, "nothing"), ((1, 2, 0), 0, "one item")]
```

```solution
def carried(n, factor, extra):
    places, used, total = 1, 0, 0
    for _ in range(n):
        if used == places:
            total += used
            places = places * factor + extra
        used += 1
    return total
```

## say: Where the average does not help
Adding 10 places at a time looks generous, but it is still O(n²). The gaps between moves stay the same while the moves get larger. The growth has to be a **factor**.

Amortized bounds also do not protect a single step. If you must answer within 10 milliseconds every time, one move of 5,000,000 items breaks the promise, even though the average is tiny.

And the bound can fall apart if you mix operations. A box that doubles when full and halves as soon as it is half empty can be pushed back and forth at the border: add, remove, add, remove, each one a full move. Shrinking only at a quarter full repairs that.

## recall: What does amortized O(1) promise, and what does it not promise?
Any sequence of n operations costs O(n) in total. It does not promise that each single operation is fast.

## recall: How does amortized cost differ from average-case cost?
Average case needs an assumption about how likely the inputs are. Amortized cost is a guarantee for every sequence, averaged over its operations.

## recall: Why does growing by a factor give O(1) per item but growing by a fixed amount does not?
With a factor, the free places after a move are proportional to the items moved, so later items pay for it. With a fixed amount, moves keep coming at the same pace while they get larger: O(n²).

## recall: Explain the accounting method in one or two sentences.
Charge each operation a fixed amount, slightly more than it costs, and save the rest. If the savings always cover the expensive steps, the charge is an upper bound for the amortized cost.

## recall: Why can a while loop inside a for loop still be O(n)?
If the inner loop consumes something that is only supplied once per outer round, such as an index that only moves forward, its total number of rounds is at most n.
