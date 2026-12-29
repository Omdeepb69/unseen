---
id: neutral-trios
title: Neutral trios
level: 3
concepts: [sort-patterns, two-pointers]
lookalikes: [subsets-permutations, prefix-sums, sliding-window]
tier: interview
minutes: 30
signature: def neutral_trios(charges: list[int]) -> list[list[int]]:
tell: Three free choices with a fixed sum, order does not matter, and equal answers count once.
transfer: false
related: [counterweights, projector-screen]
---
# Statement
A lab has a tray of particles, each with a whole-number charge. Three particles form a **neutral trio** if their charges add up to 0.

Return all different neutral trios as lists of three charges. Two trios are the same if they contain the same three charges, no matter which particles supplied them or in which order. The trios, and the charges inside a trio, may come in any order.

# Constraints
- 0 ≤ len(charges) ≤ 3,000
- −1,000,000 ≤ charges[i] ≤ 1,000,000

# Hints
1. If the first charge is fixed, what question remains about the other two?
2. Does the answer depend on the particles' positions? If not, what are you allowed to do with the list?
3. In a sorted list, a pair with a known sum can be found with one pointer at each end, in one pass.
4. In a sorted list equal charges stand together. When you fix a charge that equals the previous fixed one, what new trios could it give?
5. After finding a trio, move both pointers, and skip over charges equal to the ones you have used.

# Coach
## With 3,000 particles, which running time fits in about a second or two?
- ( ) O(n³) :: There are about 4,500,000,000 trios. That takes minutes to hours.
- (x) O(n²) :: About 4,500,000 pairs, a second or so in Python.
- ( ) Only O(n) :: That would be nice but is not required, and the output alone can hold on the order of n² trios.

## Why is sorting allowed here?
- ( ) Because the charges are small :: Their size does not matter. What matters is whether the answer refers to the original order.
- ( ) Because sorting a list first is always allowed :: Not if the question is about positions or consecutive items.
- (x) Because the answer holds only values :: Rearranging the tray does not change which trios exist.

## After sorting, the fixed charge equals the one fixed before it. What do you do?
- (x) Skip it :: Every trio that it could start was already found with its twin, which had even more partners to choose from.
- ( ) Use it, and remove duplicates at the end :: It gives the right answer, but on a tray full of zeros it does all the work n times and stores many copies.
- ( ) Stop, nothing new can follow :: Larger charges after it can still start new trios.

# Brute
time: O(n³)
space: O(1) besides the output
Try all triples of positions. Sort each hit and keep it in a set, so that equal trios are stored once.

```python
def neutral_trios(charges):
    n = len(charges)
    found = set()
    for i in range(n):
        for j in range(i + 1, n):
            for k in range(j + 1, n):
                trio = charges[i], charges[j], charges[k]
                if sum(trio) == 0:
                    found.add(tuple(sorted(trio)))
    return [list(t) for t in found]
```

# Optimal
time: O(n²)
space: O(n) for the sorted copy
Sort. Fix the smallest charge a of the trio, and close in with two pointers on the rest to find pairs with sum −a. Skip a fixed charge that equals the previous one. After a hit, move `left` past all equal charges. Stop as soon as a is positive, because then all three would be.

```python
def neutral_trios(charges):
    q = sorted(charges)
    n, out = len(q), []
    for i, a in enumerate(q):
        if a > 0:
            break
        if i > 0 and a == q[i - 1]:
            continue                 # same trios as before
        left, right = i + 1, n - 1
        while left < right:
            total = a + q[left] + q[right]
            if total < 0:
                left += 1
            elif total > 0:
                right -= 1
            else:
                out.append([a, q[left], q[right]])
                left += 1
                while left < right and q[left] == q[left - 1]:
                    left += 1
                right -= 1
    return out
```

# Idiomatic
time: O(n²)
space: O(n)
Work with distinct values and a counter. Choose a ≤ b, compute c, and demand b ≤ c so that each trio is produced in one order only. The counter decides whether enough copies exist.

```python
from collections import Counter

def neutral_trios(charges):
    count = Counter(charges)
    values = sorted(count)
    out = []
    for i, a in enumerate(values):
        if a > 0:
            break
        for b in values[i:]:
            c = -a - b
            if c < b:
                break
            if c in count:
                need = Counter((a, b, c))
                if all(count[v] >= m for v, m in need.items()):
                    out.append([a, b, c])
    return out
```

# Correctness
**Every trio is found.** Write a trio as a ≤ b ≤ c and take the first position of a in sorted order as i. That position is not skipped, and b and c can be taken from later positions. In the two-pointer phase, a pointer moves away from an element only when its best remaining partner fails, or after the pair was recorded. So the pair (b, c) cannot be passed without being found.

**No trio is found twice.** Different values of i that are not skipped have different values of a. For a fixed a, `left` moves past every copy of b after a hit, so b is new each time, and c follows from a and b.

# Wrong turns
- Skipping when `q[i] == q[i + 1]`. That skips the **first** copy and loses trios such as [−1, −1, 2]. Compare with the previous one.
- Starting `left` at 0 instead of `i + 1`. The same particle is used twice: [1, −2] would give [−2, 1, 1].
- Using a set of tuples to remove duplicates. Correct, but the tray `[0] * 3000` shows how much work is repeated.

# Interview
- What if the sum must be a given target, not 0? => Replace 0 by the target. The early stop `a > 0` becomes `3 * a > target`.
- How would you do four particles? => Fix two and run two pointers: O(n³). Or store all pair sums in a dictionary, at O(n²) memory.
- Can it be faster than O(n²)? => Not by a meaningful power of n, as far as anyone knows. Three-number sum is a standard example of a problem believed to need about n² steps.

# Edge cases
- Fewer than three particles: `[]`.
- Many zeros: exactly one trio [0, 0, 0].
- Only positive or only negative charges: `[]`.
- A trio with two equal charges, such as [−2, 1, 1].

# Bug
tag: overcounting
The code skips repeated values for the fixed charge but not for the pair. When a pair value occurs more than once, the same trio is reported again.

```python
def neutral_trios(charges):
    q = sorted(charges)
    n, out = len(q), []
    for i, a in enumerate(q):
        if i > 0 and a == q[i - 1]:
            continue
        left, right = i + 1, n - 1
        while left < right:
            total = a + q[left] + q[right]
            if total < 0:
                left += 1
            elif total > 0:
                right -= 1
            else:
                out.append([a, q[left], q[right]])
                left += 1
                right -= 1
    return out
```

# Tests
```tests
entry = "neutral_trios"
compare = "unordered-deep"
examples = [
    (([-3, 1, 2, 0, 3, -1],), [[-3, 1, 2], [-3, 0, 3], [-1, 0, 1]], "three different trios"),
    (([1, -2, 1, 1],), [[-2, 1, 1]], "the three ones do not make three answers"),
    (([1, 2, 3],), [], "nothing negative to cancel with"),
]
edges = [(([],), "empty"), (([0, 0],), "too few"), (([0, 0, 0, 0],), "zeros"), (([-2, -2, 1, 1, 4, 4],), "duplicates"), (([-1, -5, -2],), "all negative")]
def gen(rng):
    n = rng.randint(0, 9)
    return ([rng.randint(-5, 5) for _ in range(n)],)
def big(rng, n):
    return ([rng.randint(-10**6, 10**6) for _ in range(n)],)
sizes = [150, 400, 900]
```
