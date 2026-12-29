---
id: combinatorics
claim: Count without listing: multiply the choices, then divide by how often you counted the same thing.
minutes: 24
---
## say: How many lunches?
A kiosk offers 4 breads, 3 fillings and 2 drinks. How many different lunches?

You could write them all down. Or notice: for **each** of the 4 breads there are 3 fillings, and for each of those 12 there are 2 drinks. 4 × 3 × 2 = 24.

That is the first rule. **Choices made one after the other multiply**, as long as the number of options at each stage does not depend on what was picked before.

If you take *either* a sandwich *or* one of 5 salads, the options do not combine. Then you **add**.

## predict: Codes with a rule
A code has 3 digits, and no digit may repeat. How many codes are there?

```python
count = 0
for a in range(10):
    for b in range(10):
        for c in range(10):
            if a != b and b != c and a != c:
                count += 1
print(count)
```

- ( ) 1000 :: That is 10 × 10 × 10, with repeats allowed.
- (x) 720 :: 10 × 9 × 8. The second digit has 9 options left and the third has 8, whichever digits came before.
- ( ) 120 :: That counts sets of three digits. For a code, 1-2-3 and 3-2-1 are different.

## say: Orders
Line up n people. The first place has n options, the next n − 1, then n − 2, down to 1.

**n! = n × (n − 1) × ... × 2 × 1**, read "n factorial". By agreement 0! = 1: there is one way to arrange nothing.

Factorials explode. 10! is 3,628,800, and 13! passes 6 billion. That is why "try every order" ends at about 10 items.

If only k of the n places are filled, stop after k factors: n × (n − 1) × ... × (n − k + 1).

## quiz: Six people, three chairs
In how many ways can 3 of 6 people sit on 3 numbered chairs?

- ( ) 18 :: 6 × 3 pairs people with chairs once. Three chairs are filled, one after another.
- ( ) 216 :: 6 × 6 × 6 lets the same person sit on all the chairs.
- (x) 120 :: 6 × 5 × 4. Each chair has one candidate fewer than the one before.

## say: Teams have no order
Now choose a **team** of 3 out of 6. Ann, Bo, Cy is the same team as Cy, Ann, Bo.

The count 6 × 5 × 4 = 120 lists every team several times. How often? Once for each order of its members: 3! = 6 times.

Every team is overcounted **exactly 6 times**, so divide: 120 / 6 = 20.

This number is written C(n, k), read "n choose k":

**C(n, k) = n × (n − 1) × ... × (n − k + 1) / k!**

Dividing works only because every team is counted equally often. If some were counted 6 times and others 3, no single division would repair it.

## run: See the overcount
There are 24 ordered picks of 3 out of 4 people. This prints only those that form the team A, B, D. Change the team, and then try a team of 2 with picks of 2. Predict the count first.

```python
from itertools import permutations

people = ["A", "B", "C", "D"]
team = ["A", "B", "D"]
count = 0
for order in permutations(people, 3):
    if sorted(order) == team:
        print(order)
        count += 1
print("the same team,", count, "times")
```

## key: Choose the right count
Does order matter? Multiply the choices.

Does it not? Multiply, then divide by the orders of what you chose.

Is it a yes or no for each of n items? 2ⁿ.

## say: Yes or no for each item
How many different selections can you pack from n items, of any size, including nothing? For each item there are 2 options, in or out: 2 × 2 × ... = **2ⁿ**.

Count the same selections by size: C(n, 0) + C(n, 1) + ... + C(n, n). Two ways of counting one thing must agree, so this sum is 2ⁿ. Proving a formula by counting twice is a common trick.

Another gift of this view: C(n, k) = C(n, n − k). Choosing who comes along is the same as choosing who stays at home.

## fill: The recursive view
Look at one particular person, the last one. A team of k either **contains** her, and then k − 1 others are chosen from the remaining n − 1. Or it does **not**, and then all k come from those n − 1. These cases do not overlap, so add them.

- hint: In the first case one place is already taken.
- hint: There is one way to choose nobody, and no way to choose more people than there are.

```python
def choose(n, k):
    if k == 0:
        return ___
    if k > n:
        return ___
    return choose(n - 1, ___) + choose(n - 1, ___)
```

```tests
entry = "choose"
cases = [((6, 3), 20), ((5, 0), 1, "nobody"), ((3, 5), 0, "too many"), ((4, 4), 1, "everybody"), ((10, 2), 45), ((0, 0), 1, "nothing from nothing")]
```

```solution
def choose(n, k):
    if k == 0:
        return 1
    if k > n:
        return 0
    return choose(n - 1, k - 1) + choose(n - 1, k)
```

## quiz: What does that recursion cost?
The function above is correct. Why should you not call `choose(60, 30)` with it?

- ( ) Python integers overflow at that size :: Python's whole numbers grow as needed. Overflow is a worry in other languages.
- (x) It ends in about as many calls as the answer itself, 10¹⁷ :: Every result is built by adding ones from the base cases, so the number of leaves is at least C(60, 30).
- ( ) The recursion gets too deep :: The depth is at most 60. The number of calls is the problem, not the depth.

## optimise: Pascal's triangle
Write the values in rows, where row n holds C(n, 0) to C(n, n). Each inner value is the sum of the two above it. Return row `n` as a list, without computing anything twice.

- hint: Build the next row from the current one. It starts and ends with 1.
- hint: The inner values are `row[i] + row[i + 1]` for neighbours in the current row.

```python
def pascal_row(n):
    def choose(n, k):
        if k == 0 or k == n:
            return 1
        return choose(n - 1, k - 1) + choose(n - 1, k)
    return [choose(n, k) for k in range(n + 1)]
```

```tests
entry = "pascal_row"
cases = [((0,), [1], "top"), ((1,), [1, 1]), ((4,), [1, 4, 6, 4, 1]), ((6,), [1, 6, 15, 20, 15, 6, 1])]
def big(rng, n): return (n,)
sizes = [12, 20, 30]
```

```solution
def pascal_row(n):
    row = [1]
    for _ in range(n):
        inner = [row[i] + row[i + 1] for i in range(len(row) - 1)]
        row = [1] + inner + [1]
    return row
```

## say: Counting the opposite
How many 4-digit codes contain **at least one** 7? Counting directly is messy: one 7, two 7s, in which places.

Count the codes with **no** 7 instead: 9 × 9 × 9 × 9 = 6,561. All codes together are 10,000. The rest, 3,439, contain a 7.

"At least one" is almost always easier through its opposite.

When two conditions overlap, adding counts the overlap twice. From 1 to 100 there are 50 multiples of 2 and 33 of 3, but 16 are both. So 50 + 33 − 16 = 67 numbers are divisible by 2 or 3. This is **inclusion-exclusion**.

## order: Paths on a grid
A robot moves only right or down on a grid, `right` steps and `down` steps in total. A path is decided by *which* of the steps go down, so the number is C(right + down, down). Build the function. It prints 10.

```python
def paths(right, down):
    steps = right + down
    ways = 1
    for i in range(1, down + 1):
        ways = ways * (steps - down + i) // i
    return ways
print(paths(3, 2))
```

```distract
        ways = ways // i * (steps - down + i)
    for i in range(down):
```

## write: Shuffled letters
How many different arrangements does a list of letters have? `["a", "a", "b"]` has 3: aab, aba, baa.

Return the number for any list of letters. An empty list has 1 arrangement.

- hint: If all letters were different, there would be n! arrangements.
- hint: Swapping two equal letters changes nothing. A letter that occurs c times makes you count each arrangement c! times too often.
- hint: `math.factorial` and `letters.count(x)` are enough. Take care to handle each different letter once.

```python
import math

def arrangements(letters):
    pass
```

```tests
entry = "arrangements"
cases = [((["a", "a", "b"],), 3), ((["a", "b", "c"],), 6, "all different"), ((["z", "z"],), 1, "all equal"), (([],), 1, "empty"), ((list("mississippi"),), 34650), ((["a", "b", "a", "b"],), 6)]
```

```solution
import math

def arrangements(letters):
    ways = math.factorial(len(letters))
    seen = []
    for x in letters:
        if x not in seen:
            seen.append(x)
            ways //= math.factorial(letters.count(x))
    return ways
```

## say: What Python offers
`math.comb(n, k)`, `math.perm(n, k)` and `math.factorial(n)` count. `itertools.combinations`, `permutations` and `product` **list**. Reach for the second group only when you need the items themselves, and check the size with the first group beforehand.

Use `//`, never `/`, in these formulas. A decimal number holds about 16 digits, and C(60, 30) has 18.

A problem that says "return the answer modulo 1,000,000,007" expects a count too large to print. That is a sign to count, not to list.

## recall: When do you multiply numbers of options and when do you add them?
Multiply when a result needs one choice and then another. Add when it is one kind or the other, and the kinds do not overlap.

## recall: Why does C(n, k) divide by k!?
Counting ordered picks lists each group once for every order of its k members. Every group is overcounted exactly k! times.

## recall: What must be true before you may repair an overcount by dividing?
Every object must have been counted the same number of times.

## recall: Why is C(n, k) = C(n − 1, k − 1) + C(n − 1, k)?
Look at one fixed item. Either it is chosen, leaving k − 1 to pick, or it is not, leaving k to pick, both from n − 1 items.

## recall: How do you count things with "at least one" of something?
Count everything and subtract those with none.
