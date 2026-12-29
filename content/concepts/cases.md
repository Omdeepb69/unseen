---
id: cases
claim: The same code on the same number of items can be instant or slow. Best, worst and average describe the input, not the code.
minutes: 18
---
## say: How long does a search take?
You look for a name in an unsorted list of 1,000 names, from the front.

"How many comparisons?" has no single answer. If the name comes first, 1. If it comes last, 1,000. If it is missing, also 1,000.

The code and the size stay the same. The *arrangement* decides. So a cost needs one more word: cost for **which** input of size n?

## watch: A search that stops early
Step through both calls and compare how far `i` gets.

```python
def find(items, target):
    for i in range(len(items)):
        if items[i] == target:
            return i
    return -1

print(find([8, 3, 5, 9, 1], 8))
print(find([8, 3, 5, 9, 1], 7))
```

## say: Three questions about one program
Fix the size n and look at all possible inputs of that size.

- **Worst case**: the input that costs the most. For the search: n comparisons.
- **Best case**: the one that costs the least. For the search: 1.
- **Average case**: the mean over all inputs, *if you know how likely each one is*.

The worst case is the usual answer because it is a guarantee. Nobody can hand you an input that breaks it.

## quiz: What is the best case?
Someone says: "The best case of the search is n = 1, because then there is one comparison." What is wrong?

- ( ) Nothing, small inputs are the best case :: Then every program would have the same best case and the word would say nothing.
- (x) The size is fixed first, then you pick the easiest input of that size :: Best and worst compare inputs of the **same** size n. For the search that is a target in first position, for any n.
- ( ) The best case is an empty list :: Also a change of size. An empty list is an edge case worth testing, not the best case.

## predict: The average when every place is equally likely
Each of the 5 positions is searched for once. What is the average number of comparisons?

```python
n = 5
total = 0
for position in range(n):
    total += position + 1
print(total / n)
```

- ( ) 2.5 :: Half of n is close, but a target in position 0 already costs one comparison, not zero.
- (x) 3.0 :: (1 + 2 + 3 + 4 + 5) / 5 = (n + 1) / 2. That is about half of the worst case, so it is still O(n).
- ( ) 5.0 :: That is the worst case only.

## say: An average is an assumption
The result (n + 1) / 2 needs "every position is equally likely". Change that and the average changes.

If 90% of searches ask for the first name, the average is close to 1. If most searches are for names that are not in the list, it is close to n.

So whenever you hear "average O(...)", ask: average over **what**? If nobody can answer, trust the worst case.

## write: The real average
`asked[i]` tells how many searches were made for the item at position `i`. Finding position `i` costs `i + 1` comparisons. Return the **total** number of comparisons over all searches.

- hint: One search for position i costs i + 1. How much do asked[i] of them cost?
- hint: Loop with `enumerate(asked)` or over `range(len(asked))` and add up products.

```python
def total_checks(asked):
    pass
```

```tests
entry = "total_checks"
cases = [(([1, 1, 1, 1, 1],), 15, "every place once"), (([90, 5, 5],), 115, "popular item first"), (([5, 5, 90],), 285, "popular item last"), (([],), 0, "empty"), (([0, 0, 3],), 9)]
```

```solution
def total_checks(asked):
    total = 0
    for i, times in enumerate(asked):
        total += times * (i + 1)
    return total
```

## quiz: What did that exercise show?
The two lists `[90, 5, 5]` and `[5, 5, 90]` hold the same searches but cost 115 and 285. What follows?

- ( ) The worst case of the search improved :: The worst case for one search is still the last position: 3 comparisons in both lists.
- ( ) The search became O(1) :: One search may still need n comparisons. No bound in n changed.
- (x) Putting popular items first lowers the average without touching the worst case :: Average and worst are separate properties. Real caches use exactly this.

## key: Two separate choices
**Best, worst, average** picks the input.

**O, Ω, Θ** says how you bound the resulting cost.

They combine freely. "The worst case is Ω(n)" and "the best case is O(1)" are both sensible sentences. Big O does not mean worst case.

## fix: The impatient search
This should return the first position of `target`, or −1. It gives −1 for almost everything.

- hint: Trace a search for 5 in [3, 5]. What happens after the first comparison fails?
- hint: When are you allowed to say "it is not here"? Only after the last item.

```python
def find(items, target):
    for i in range(len(items)):
        if items[i] == target:
            return i
        else:
            return -1
```

```tests
entry = "find"
cases = [(([3, 5], 5), 1, "second place"), (([3, 5], 3), 0, "best case"), (([3, 5, 9], 7), -1, "missing"), (([], 1), -1, "empty"), (([4, 4], 4), 0, "first of two")]
```

```solution
def find(items, target):
    for i in range(len(items)):
        if items[i] == target:
            return i
    return -1
```

## write: Be the opponent
`has_repeat` looks for a repeated number and stops at the first pair it finds.

Write `worst_input(n)`: return a list of `n` numbers that forces it to make the **maximum** number of comparisons, n(n − 1)/2. Any such list is accepted.

- hint: What makes the function stop early? Avoid that for as long as possible.
- hint: If no two numbers are equal, it never stops early.

```python
def has_repeat(items):
    for i in range(len(items)):
        for j in range(i):
            if items[i] == items[j]:
                return True
    return False

def worst_input(n):
    pass
```

```tests
entry = "worst_input"
cases = [((5,), None, "five numbers"), ((1,), None, "one number"), ((0,), None, "none"), ((40,), None, "forty")]
def check(args, got):
    n, checks = args[0], 0
    if not isinstance(got, list) or len(got) != n:
        return False
    for i in range(n):
        for j in range(i):
            checks += 1
            if got[i] == got[j]:
                return checks == n * (n - 1) // 2
    return checks == n * (n - 1) // 2
```

```solution
def worst_input(n):
    return list(range(n))
```

## say: Who chooses the input?
In an interview or a contest, assume somebody unfriendly chooses the input. The worst case will be tested.

Some algorithms turn this around: they make a **random choice** themselves, for example by shuffling first. Then no fixed input is bad every time, and "expected O(...)" holds for every input. The randomness belongs to the algorithm, not to a hope about the data.

Python's dictionary is the everyday example of "average O(1), worst O(n)". You will see why in a later lesson.

## recall: What stays fixed when you compare the best and the worst case?
The input size n and the program. Only the arrangement or content of the input changes.

## recall: Why is "Big O means the worst case" wrong?
Big O is an upper bound on a growth rate. It can bound the best, the average or the worst case. Which input you analyse is a separate choice.

## recall: When is an average-case claim worth nothing?
When nobody states how likely each input is, or when the real inputs do not follow that assumption, for instance if an opponent chooses them.

## recall: What is the average cost of a front-to-back search when every position is equally likely, and what is its growth?
(n + 1) / 2 comparisons, so Θ(n). Half of the worst case is still linear.
