---
id: dp-strings
claim: Edit distance looks at the last letter of both texts. A palindrome looks at both ends of one text.
minutes: 28
---
## say: How far apart are two words?
A search box receives `flaw` and knows the word `lawn`. How many typing mistakes lie between them? Three edits are allowed, each costs 1:

- **delete** a letter
- **insert** a letter
- **replace** a letter by another

`flaw` → `law` → `lawn`: two edits. Comparing letter by letter from the left would claim four differences, because one missing letter shifts everything after it.

The fewest edits needed is called the **edit distance**.

## say: Which edit came last?
Write the two words above each other, with gaps where letters are inserted or deleted:

```python
# f l a w -
# - l a w n
```

Look at the **last column** of such an arrangement. It can only be one of three:

- a letter of `a` above a gap: it was deleted
- a gap above a letter of `b`: it was inserted
- a letter above a letter: kept for free if equal, replaced for 1 if not

Remove that column, and a prefix of each word remains. So the state is the pair from [[dp-subsequence]]: `t[i][j]` is the fewest edits that turn the first `i` letters of `a` into the first `j` letters of `b`.

## quiz: Which cell belongs to an insertion?
The last edit inserts the letter `b[j - 1]` at the end. What had to be solved before it?

- ( ) `t[i - 1][j]` :: That uses one letter less of `a`. It belongs to deleting the last letter of `a`.
- (x) `t[i][j - 1]` :: All i letters of `a` were already turned into the first j − 1 letters of `b`. The insertion supplies the last one.
- ( ) `t[i - 1][j - 1]` :: Here both words get shorter. That is a replacement, or a match.

## watch: Filling the table
The first row and column are the base cases. Then every cell compares three neighbours.

```python
def distance(a, b):
    n, m = len(a), len(b)
    t = [[i + j for j in range(m + 1)] for i in range(n + 1)]
    for i in range(1, n + 1):
        for j in range(1, m + 1):
            swap = t[i - 1][j - 1] + (a[i - 1] != b[j - 1])
            delete = t[i - 1][j] + 1
            insert = t[i][j - 1] + 1
            t[i][j] = min(swap, delete, insert)
    return t[n][m]

print(distance("flaw", "lawn"))
```

## predict: Adding a comparison
The line for `swap` adds the result of `!=` to a number. What does this print?

```python
a, b = "cat", "cut"
print([3 + (x != y) for x, y in zip(a, b)])
```

- ( ) TypeError :: In Python, `True` and `False` are integers with the values 1 and 0. Adding them is allowed.
- ( ) [4, 3, 4] :: That would add 1 for *equal* letters. The comparison is `!=`.
- (x) [3, 4, 3] :: Only the middle letters differ. The comparison gives True, which counts as 1.

## key: Three neighbours, three edits
From **above**: delete a letter of `a`.

From the **left**: insert a letter of `b`.

From the **diagonal**: keep or replace.

Take the smallest. If one word is empty, the distance is the length of the other.

## fix: A free start
This version claims that `"abc"` and `""` are 0 edits apart. Find the wrong base case.

- hint: How many edits does it take to turn 3 letters into nothing?
- hint: `t[i][0]` deletes i letters. `t[0][j]` inserts j letters. Neither is free.

```python
def distance(a, b):
    n, m = len(a), len(b)
    t = [[0] * (m + 1) for _ in range(n + 1)]
    for i in range(1, n + 1):
        for j in range(1, m + 1):
            swap = t[i - 1][j - 1] + (a[i - 1] != b[j - 1])
            t[i][j] = min(swap, t[i - 1][j] + 1, t[i][j - 1] + 1)
    return t[n][m]
```

```tests
entry = "distance"
cases = [(("abc", ""), 3, "one empty"), (("flaw", "lawn"), 2), (("", ""), 0, "both empty"), (("same", "same"), 0, "equal"), (("abc", "xabc"), 1, "insert in front"), (("horse", "ros"), 3)]
```

```solution
def distance(a, b):
    n, m = len(a), len(b)
    t = [[i + j for j in range(m + 1)] for i in range(n + 1)]
    for i in range(1, n + 1):
        for j in range(1, m + 1):
            swap = t[i - 1][j - 1] + (a[i - 1] != b[j - 1])
            t[i][j] = min(swap, t[i - 1][j] + 1, t[i][j - 1] + 1)
    return t[n][m]
```

## quiz: When letters are equal
If `a[i - 1] == b[j - 1]`, may you skip the comparison and take the diagonal directly?

- ( ) No, deleting could still be cheaper :: Neighbouring cells differ by at most 1. So "above + 1" can never be smaller than the diagonal.
- ( ) Only if the letters occur once :: Repeated letters do not matter for this argument.
- (x) Yes, a free match is never worse :: Both neighbours are at least diagonal − 1, and the edit costs 1. So neither can beat the diagonal.

## say: A text and its own mirror
Now one text. A **palindrome** reads the same in both directions, like `level`.

A prefix is a poor state here. Knowing that `leve` is not a palindrome does not help with `level`. A palindrome is decided at **both ends**, so the state needs both ends: `(i, j)`, the piece from position i to position j.

What decides it? The outer letters must be equal, and what lies between them must be a palindrome:

`ok(i, j) = s[i] == s[j] and ok(i + 1, j - 1)`

Base cases: pieces of length 0 and 1 are always palindromes. The smaller state now lies *inside*, not to the left.

## quiz: Fill order for pieces
`ok[i][j]` reads `ok[i + 1][j - 1]`. Which order works?

- (x) i from the end to the start, j from i to the end :: Row i + 1 is complete before row i begins. Ordering by length works as well.
- ( ) i from the start to the end, j from i to the end :: Row i + 1 would still be empty when row i reads it.
- ( ) Any order, because only one cell is read :: One unfinished cell is enough to ruin the result.

## fill: Longest palindrome block
Return the length of the longest block of consecutive letters that is a palindrome.

- hint: Row i reads row i + 1, so the rows are filled from the last to the first.
- hint: Pieces of length 1 and 2 have nothing between their outer letters. That is the case j − i < 2.

```python
def longest_mirror(s):
    n = len(s)
    ok = [[False] * n for _ in range(n)]
    best = 0
    for i in ___:
        for j in range(i, n):
            if s[i] == s[j] and (j - i < 2 or ___):
                ok[i][j] = True
                best = max(best, ___)
    return best
```

```tests
entry = "longest_mirror"
cases = [(("babad",), 3), (("abba",), 4, "even length"), (("abc",), 1, "none longer"), (("",), 0, "empty"), (("aaaaa",), 5, "all equal"), (("xracecarz",), 7)]
```

```solution
def longest_mirror(s):
    n = len(s)
    ok = [[False] * n for _ in range(n)]
    best = 0
    for i in reversed(range(n)):
        for j in range(i, n):
            if s[i] == s[j] and (j - i < 2 or ok[i + 1][j - 1]):
                ok[i][j] = True
                best = max(best, j - i + 1)
    return best
```

## run: The same without a table
A palindrome grows from its middle. There are n middles on letters and n − 1 between letters. From each, extend while the outer letters agree. The time is still O(n²) at worst, but the memory is O(1). Print the piece found for each middle.

```python
def longest_mirror(s):
    best = 0
    for middle in range(2 * len(s) - 1):
        left = middle // 2
        right = left + middle % 2
        while left >= 0 and right < len(s) and s[left] == s[right]:
            left -= 1
            right += 1
        best = max(best, right - left - 1)
    return best

print(longest_mirror("xabbay"))
```

## quiz: If letters may be skipped
Now you may delete letters and want the longest palindrome that **remains**. For `"abca"` it is 3, `aba` or `aca`. The outer letters of the piece (i, j) differ. What is the recurrence?

- ( ) 0, because the piece is no palindrome :: That is the rule for consecutive blocks. Here you may skip letters.
- ( ) best(i + 1, j − 1) :: That drops both ends at once. One of them may still match a letter inside.
- (x) max(best(i + 1, j), best(i, j − 1)) :: The outer letters cannot both be used as a pair, so at least one is dropped. Try both, as with two sequences.

## write: Name patterns
Return whether the pattern fits the **whole** text. In a pattern, `?` stands for exactly one letter, and `*` for any number of letters, including none. All other characters stand for themselves.

`"a*c?"` fits `"abbcd"`, but not `"abc"`.

- hint: Use prefixes of both. What does the *last* character of the pattern tell you?
- hint: An ordinary letter or `?` uses up one letter of the text: read the diagonal.
- hint: A `*` stands for nothing, or it covers the last letter of the text and stays available: `fits(i, j - 1)` or `fits(i - 1, j)`.

```python
def fits(text, pattern):
    pass
```

```tests
entry = "fits"
cases = [(("abbcd", "a*c?"), True), (("abc", "a*c?"), False), (("", ""), True, "both empty"), (("", "**"), True, "stars match nothing"), (("ab", "?"), False, "too short"), (("aab", "c*a*b"), False), (("adceb", "*a*b"), True), (("a", ""), False, "empty pattern")]
def big(rng, n): return ("a" * n, "a*" * (n // 10) + "b")
sizes = [40, 200, 1000]
```

```solution
def fits(text, pattern):
    n = len(text)
    row = [True] + [False] * n
    for p in pattern:
        above = row
        row = [above[0] and p == "*"] + [False] * n
        for i in range(1, n + 1):
            if p == "*":
                row[i] = above[i] or row[i - 1]
            else:
                row[i] = above[i - 1] and p in ("?", text[i - 1])
    return row[n]
```

## recall: What do the three neighbours mean in an edit distance table?
Above: delete the last letter of a. Left: insert the last letter of b. Diagonal: keep it if equal, replace it otherwise.

## recall: What are the base cases of edit distance, and what breaks if they are 0?
t[i][0] = i and t[0][j] = j. With zeros, deleting or inserting at the start is free and the distances come out too small.

## recall: Why does a prefix state fail for palindromes?
A palindrome is decided at both ends. Knowing about a prefix does not help when a letter is added at one end. The state is a piece (i, j).

## recall: In which order is a table over pieces (i, j) filled?
So that inner pieces come first: by length, or with i descending and j ascending.

## recall: Outer letters differ: what follows for a palindrome block, and for a palindrome subsequence?
A block is then no palindrome. A subsequence may drop either end, so take the better of (i + 1, j) and (i, j − 1).
