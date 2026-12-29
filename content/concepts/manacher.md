---
id: manacher
claim: Inside a palindrome the right half mirrors the left, so most answers on the right are known.
minutes: 24
---
## say: Expanding from every centre
A palindrome reads the same in both directions. To find the longest one in a string, [[dp-strings]] expands outwards from every centre while the letters agree.

On `aaaaaaaa` every centre expands to the edge. That is O(n²): for 100,000 letters, billions of comparisons.

But look at what you already know. If the string has a long palindrome, its right half is the left half in reverse. Why would the small palindromes on the right be a surprise?

## say: Will anyone ask for this?
No. In an interview, "longest palindromic substring" expects expanding from the centres in O(n²), and that is the version to write. You may mention that O(n) exists.

Manacher's algorithm belongs to contests, where n reaches 1,000,000. It is worth reading for its idea, which is the same as in linear-time pattern matching: **copy what is known, compare only beyond the edge**.

## say: One kind of centre
Palindromes have two kinds of centres: a letter (`aba`) or a gap (`abba`). To handle one kind only, put a mark between all letters and at both ends:

`abba` becomes `#a#b#b#a#`

Now every palindrome has a centre character. Let `r[i]` be how far you can go from i to both sides while the characters agree.

Conveniently, `r[i]` is exactly the **length** of the palindrome in the original string. From the middle `#` of `#a#b#b#a#` you can go 4 steps, and `abba` has 4 letters.

## predict: Radii by hand
What does the slow version print?

```python
def radii_slow(s):
    t = "#" + "#".join(s) + "#"
    out = []
    for i in range(len(t)):
        r = 0
        while (i - r > 0 and i + r + 1 < len(t)
               and t[i - r - 1] == t[i + r + 1]):
            r += 1
        out.append(r)
    return out

print(radii_slow("aba"))
```

- ( ) [0, 1, 0, 1, 0, 1, 0] :: The centre letter b also has equal letters on both sides, so it goes further.
- (x) [0, 1, 0, 3, 0, 1, 0] :: The centre b reaches 3, the whole string. The outer letters are palindromes of length 1.
- ( ) [1, 0, 3, 0, 1] :: The marks at both ends are centres too, so the list has 7 entries.

## say: The mirror
Suppose a palindrome with centre `c` reaches up to position `right`. Now you come to a centre `i` between them.

Its mirror image is at the same distance on the other side: `mirror = 2 * c - i`. You have already computed `r[mirror]`.

Everything within the big palindrome is reflected. So whatever happened around `mirror` also happens around `i`, **as long as it stays inside** the big palindrome.

## quiz: Copy or compare?
The big palindrome ends at `right`, and i is inside it. `r[mirror]` is 6, but `right - i` is 4. What is r[i]?

- ( ) 6, the mirror tells it all :: The last two steps leave the big palindrome. Reflection says nothing about letters outside it.
- (x) Exactly 4 :: The mirror's palindrome crosses the left edge. If i also went beyond `right`, the big palindrome could have been one longer.
- ( ) At least 4, maybe much more :: This is the right thought when `r[mirror]` equals `right - i`. Here the mirror settles it.

## watch: Copying radii
`c` is the centre of the palindrome that reaches furthest right. Watch how often the `while` loop has nothing to do.

```python
def radii(s):
    t = "#" + "#".join(s) + "#"
    n = len(t)
    r = [0] * n
    c = right = 0
    for i in range(n):
        if i < right:                          # copy
            r[i] = min(right - i, r[2 * c - i])
        a, b = i - r[i] - 1, i + r[i] + 1
        while a >= 0 and b < n and t[a] == t[b]:
            r[i] += 1                          # extend
            a -= 1
            b += 1
        if i + r[i] > right:                   # new furthest
            c, right = i, i + r[i]
    return r

print(radii("ababa"))
```

## quiz: Why is it O(n)?
What limits the total number of successful comparisons?

- (x) Each one pushes `right` one further :: A centre inside the big palindrome starts comparing at `right`. So each letter is confirmed once from the outside.
- ( ) Each centre compares at most twice :: One centre may make thousands of comparisons, for example the middle of `aaaa...a`.
- ( ) Copied radii are always final :: They are not when they end exactly at `right`. Then the loop continues.

## key: The invariant
`c` is the centre whose palindrome reaches furthest right, up to `right`.

A centre inside it may copy its mirror's radius, but at most up to `right`. Only letters beyond `right` need to be compared.

## fix: Trusting the mirror too much
This returns the length of the longest palindromic substring. For `"ababcb"` it answers 5, but the longest one has length 3. Find the copied value that is not proven.

- hint: Which part of the mirror's palindrome is guaranteed to exist on the right side?
- hint: Nothing beyond `right` is known. The copied radius may not reach past it.
- hint: Cut it off with `min(right - i, ...)`.

```python
def longest_palindrome(s):
    t = "#" + "#".join(s) + "#"
    n = len(t)
    r = [0] * n
    c = right = 0
    for i in range(n):
        if i < right:
            r[i] = r[2 * c - i]
        a, b = i - r[i] - 1, i + r[i] + 1
        while a >= 0 and b < n and t[a] == t[b]:
            r[i] += 1
            a -= 1
            b += 1
        if i + r[i] > right:
            c, right = i, i + r[i]
    return max(r)
```

```tests
entry = "longest_palindrome"
def slow(s):
    n = len(s)
    return max((j - i for i in range(n) for j in range(i, n + 1) if s[i:j] == s[i:j][::-1]), default=0)
words = ["ababcb", "babad", "abbbab", "aabaac", "aaaa", "", "x", "cabacabd", "aaabaaaab", "bbabbcab"]
cases = [((w,), slow(w)) for w in words]
```

```solution
def longest_palindrome(s):
    t = "#" + "#".join(s) + "#"
    n = len(t)
    r = [0] * n
    c = right = 0
    for i in range(n):
        if i < right:
            r[i] = min(right - i, r[2 * c - i])
        a, b = i - r[i] - 1, i + r[i] + 1
        while a >= 0 and b < n and t[a] == t[b]:
            r[i] += 1
            a -= 1
            b += 1
        if i + r[i] > right:
            c, right = i, i + r[i]
    return max(r)
```

## write: Count every palindrome
Return how many substrings of `s` are palindromes. Equal ones at different places count separately: `"aaa"` has 6.

If the longest palindrome around a letter has length 5, how many palindromes share this centre?

- hint: Around one centre the palindromes are nested: lengths 5, 3, 1, or lengths 4, 2.
- hint: A centre with radius r contributes (r + 1) // 2.
- hint: Compute all radii in O(n) and add them up.

```python
def count_palindromes(s):
    pass
```

```tests
entry = "count_palindromes"
cases = [(("aaa",), 6, "all same"), (("abc",), 3, "letters only"), (("abba",), 6), (("",), 0, "empty"), (("ababa",), 9)]
def big(rng, n): return ("a" * n,)
sizes = [3000, 10000, 40000]
```

```solution
def count_palindromes(s):
    t = "#" + "#".join(s) + "#"
    n = len(t)
    r = [0] * n
    c = right = 0
    for i in range(n):
        if i < right:
            r[i] = min(right - i, r[2 * c - i])
        a, b = i - r[i] - 1, i + r[i] + 1
        while a >= 0 and b < n and t[a] == t[b]:
            r[i] += 1
            a -= 1
            b += 1
        if i + r[i] > right:
            c, right = i, i + r[i]
    return sum((x + 1) // 2 for x in r)
```

## say: What to choose
- **n up to about 2,000**: expand from the centres. It is ten lines, uses no extra memory and is what an interviewer expects.
- **n up to 1,000,000**: Manacher. In Python that takes a second or two.
- **"Is s[l:r] a palindrome?" for many pairs**: compute the radii once. Then each question is one lookup at centre `l + r` in the marked string.

The method is about **contiguous** palindromes. For a palindromic subsequence, where letters may be skipped, there is no mirror to copy, and you need the table from [[dp-strings]].

## recall: Which value may be copied from the mirror position, and why is it limited?
min(right − i, r[mirror]). Reflection only holds inside the big palindrome. Letters beyond `right` have never been compared.

## recall: Why put a mark between all letters?
Odd and even palindromes then both have a centre character, so one loop handles both. The radius in the marked string equals the length in the original.

## recall: Why is Manacher linear although one centre can expand very far?
Every successful comparison moves `right` one further, and `right` never moves back. So there are at most as many successes as characters.

## recall: Which version of longest palindromic substring do you write in an interview?
Expanding from each of the 2n − 1 centres: O(n²) time, O(1) memory, easy to get right. Mention that an O(n) method exists.
