---
id: dp-subsequence
claim: With two sequences, the state is how much of each is left. Look only at the last item of both.
minutes: 24
---
## say: What do two versions share?
Two people edited the same shopping list. You want the longest list of entries that appear in **both**, in the same order. Entries in between may be skipped.

For the letters `"stone"` and `"longest"` the longest shared sequence is `one`: s-t-**o**-**n**-**e** and l-**o**-**n**-g-**e**-s-t.

This is the **longest common subsequence**. The first text alone has 2ⁿ subsequences, so testing them all is hopeless.

What was the last decision? Look at the **last characters** of both texts.

## quiz: Equal last characters
Both texts end in the same letter, for example `...e` and `...e`. What may we do without losing a best solution?

- (x) Match the two, then solve the rest of both texts :: Suppose a best solution does not match them to each other. At most one of them is used, so you can switch that match to this pair and lose nothing.
- ( ) Match them only if the letter does not occur earlier :: Earlier occurrences do not matter. The last pair leaves the longest possible rest for everything before it.
- ( ) Try matching and not matching, and take the better one :: Correct, but unnecessary. The exchange argument shows that matching is never worse.

## say: Different last characters
`"ston"` ends in n and `"long"` ends in g. They cannot both be the last shared letter. So **at least one of them is unused**.

We do not know which one, so try both:

- drop the last letter of the first text
- drop the last letter of the second text

What remains is always a **prefix of each text**. A prefix is described by its length. So the state is two numbers, `(i, j)`: the first `i` letters of `a` and the first `j` letters of `b`.

If either is empty, nothing is shared: 0.

## watch: The table
Row `i` uses the first `i` letters of `a`. A match reads the diagonal, a mismatch reads above and left.

```python
def shared(a, b):
    t = [[0] * (len(b) + 1) for _ in range(len(a) + 1)]
    for i in range(1, len(a) + 1):
        for j in range(1, len(b) + 1):
            if a[i - 1] == b[j - 1]:
                t[i][j] = t[i - 1][j - 1] + 1
            else:
                t[i][j] = max(t[i - 1][j], t[i][j - 1])
    return t[-1][-1]

print(shared("tone", "note"))
```

## key: Prefix pairs
`t[i][j]` answers the question for the first i items of one sequence and the first j of the other.

**Last items match:** use both, go diagonally.

**They do not:** at least one is unused, so take the better of dropping either.

(n + 1) × (m + 1) states, constant work each.

## predict: Why i − 1?
The table has an extra row and column for empty prefixes. What is printed?

```python
a = "tone"
i = 1
print(a[i - 1], len(a[:i]))
```

- ( ) o 1 :: Index 1 is the second letter. The *last* letter of the prefix of length 1 is at index 0.
- (x) t 1 :: The prefix of length i ends at index i − 1. Cell numbers count letters, string indexes count positions.
- ( ) t 0 :: The slice up to 1 contains one letter.

## fix: Off by one letter
This version crashes. Fix it without changing the size of the table.

- hint: What is the largest value of `i`? Which index does it try to read?
- hint: `t[i][j]` is about the first i letters. The last of them has index i − 1.

```python
def shared(a, b):
    t = [[0] * (len(b) + 1) for _ in range(len(a) + 1)]
    for i in range(1, len(a) + 1):
        for j in range(1, len(b) + 1):
            if a[i] == b[j]:
                t[i][j] = t[i - 1][j - 1] + 1
            else:
                t[i][j] = max(t[i - 1][j], t[i][j - 1])
    return t[-1][-1]
```

```tests
entry = "shared"
cases = [(("stone", "longest"), 3), (("abc", "abc"), 3, "equal texts"), (("abc", "xyz"), 0, "nothing shared"), (("", "abc"), 0, "empty"), (("aaaa", "aa"), 2, "repeats")]
```

```solution
def shared(a, b):
    t = [[0] * (len(b) + 1) for _ in range(len(a) + 1)]
    for i in range(1, len(a) + 1):
        for j in range(1, len(b) + 1):
            if a[i - 1] == b[j - 1]:
                t[i][j] = t[i - 1][j - 1] + 1
            else:
                t[i][j] = max(t[i - 1][j], t[i][j - 1])
    return t[-1][-1]
```

## quiz: Could a greedy scan do it?
Walk through `a` and match each letter with its first free occurrence in `b` after the previous match. Where does that fail?

- ( ) Nowhere: the earliest match always leaves the most room :: That holds when *every* letter of a must be matched. Here you may also decide to skip a letter.
- ( ) Only when letters repeat :: `a = "xab"` and `b = "abx"` has no repeats, and it fails there.
- (x) On `"xab"` and `"abx"`, where x should be skipped :: Matching x uses up all of b, although skipping it gives 2. Whether to use a letter is a real decision, and it depends on what comes later.

## fill: Merge both, as short as possible
Find the length of the shortest text that contains both `a` and `b` as subsequences. For `"cab"` and `"abc"` it is 4: `cabc`. Now `t[i][j]` is that length for two prefixes.

- hint: If one prefix is empty, the answer is the other prefix itself.
- hint: Equal last letters are written once and serve both texts.
- hint: Otherwise the merged text ends in one of the two letters. Write it, and remove it from its text.

```python
def merged(a, b):
    n, m = len(a), len(b)
    t = [[0] * (m + 1) for _ in range(n + 1)]
    for i in range(n + 1):
        for j in range(m + 1):
            if i == 0 or j == 0:
                t[i][j] = ___
            elif a[i - 1] == b[j - 1]:
                t[i][j] = ___
            else:
                t[i][j] = ___
    return t[n][m]
```

```tests
entry = "merged"
cases = [(("cab", "abc"), 4), (("abc", "abc"), 3, "equal"), (("ab", "cd"), 4, "nothing shared"), (("", "xyz"), 3, "one empty"), (("", ""), 0, "both empty"), (("abac", "cab"), 5)]
```

```solution
def merged(a, b):
    n, m = len(a), len(b)
    t = [[0] * (m + 1) for _ in range(n + 1)]
    for i in range(n + 1):
        for j in range(m + 1):
            if i == 0 or j == 0:
                t[i][j] = i + j
            elif a[i - 1] == b[j - 1]:
                t[i][j] = t[i - 1][j - 1] + 1
            else:
                t[i][j] = 1 + min(t[i - 1][j], t[i][j - 1])
    return t[n][m]
```

## say: One shape, many questions
Once you see "two sequences, order matters, items may be skipped", the state is almost always the pair of prefixes. The questions differ in the three cases:

- **Longest shared:** match gives +1 on the diagonal, otherwise the best of two.
- **Shortest merge:** match writes one letter, otherwise write one and take the smaller rest.
- **Consecutive** letters only: a mismatch resets to 0, and the answer is the largest cell.
- **Number of ways:** add the cases, and make sure they do not overlap.

The two sequences need not be text. Two playlists, two rows of ports, or a list and its sorted copy work in the same way.

## order: The memo version
The same recurrence, top-down. With `i` and `j` counting letters.

```python
from functools import cache
def shared(a, b):
    @cache
    def best(i, j):
        if i == 0 or j == 0:
            return 0
        if a[i - 1] == b[j - 1]:
            return 1 + best(i - 1, j - 1)
        return max(best(i - 1, j), best(i, j - 1))
    return best(len(a), len(b))
print(shared("stone", "longest"))
```

```distract
            return 1 + best(i - 1, j)
        if i == 1 or j == 1:
```

## quiz: How long may the texts be?
Two texts of 100,000 characters each. What does the prefix-pair table cost?

- ( ) 200,000 steps, one per character :: That would be the cost if each position were visited once. The table has a cell for every *pair* of positions.
- (x) 10,000,000,000 steps, too many :: One row would solve the memory problem, but not the time. For such sizes you need extra structure, for example very few differences or no repeated items.
- ( ) About 1,700,000 steps, because of the binary search :: There is no binary search here. That works for the longest climb, and for this problem only if items do not repeat.

## write: How many ways to spell it?
In how many ways can you cross out letters of `s` so that `t` remains? Different positions count as different ways. For `s = "seee"` and `t = "see"` there are 3.

This is a count, so check that your cases cover everything **exactly once**.

- hint: Look at the last letter of s. It is either crossed out or used for the last letter of t. These cases never overlap.
- hint: Crossing it out leaves ways(i − 1, j). Using it is allowed only if the letters are equal, and leaves ways(i − 1, j − 1). Add them.
- hint: An empty t can be made in exactly 1 way, by crossing out everything. A non-empty t from an empty s: 0 ways.

```python
def ways_to_spell(s, t):
    pass
```

```tests
entry = "ways_to_spell"
cases = [(("seee", "see"), 3), (("abc", "abc"), 1, "equal"), (("abc", ""), 1, "empty target"), (("", "a"), 0, "empty source"), (("babgbag", "bag"), 5), (("ab", "abc"), 0, "target too long"), (("aaaa", "aa"), 6)]
def big(rng, n): return ("".join(rng.choice("abc") for _ in range(n)), "".join(rng.choice("abc") for _ in range(n // 4)))
sizes = [24, 200, 1000]
```

```solution
def ways_to_spell(s, t):
    ways = [1] + [0] * len(t)
    for letter in s:
        for j in range(len(t), 0, -1):
            if letter == t[j - 1]:
                ways[j] += ways[j - 1]
    return ways[-1]
```

## recall: What is the usual state for a problem on two sequences, and why?
The pair (i, j) of prefix lengths. Removing last items always leaves a prefix of each, and nothing else about the past matters.

## recall: Last characters are equal in the longest common subsequence. Why is matching them always safe?
At most one of them could be matched elsewhere. Switching that match to this pair keeps the length and leaves at least as much room.

## recall: Last characters differ. Which cases are left?
At least one of them is unused. Take the better of dropping the last item of the first or of the second sequence.

## recall: Where does the off-by-one in two-sequence tables come from?
Cell i means "the first i items", whose last item has index i − 1. The table has one row more than the sequence has items.

## recall: How does "shared block of consecutive characters" differ from "shared subsequence" in the table?
On a mismatch the block length resets to 0, and the answer is the largest cell instead of the last one.
