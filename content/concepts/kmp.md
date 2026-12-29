---
id: kmp
claim: When a match breaks, the letters you already matched tell you how far you may jump.
minutes: 28
---
## say: Forgetting what you read
Find `aaaab` in a text of a million letters `a`. The direct way lines the pattern up at position 0, matches four letters, fails on the fifth, moves one step and starts over.

At the next position it reads the same letters again. With a pattern of length m and a text of length n, that is up to n · m comparisons.

But after matching `aaaa` you **know** what those four text letters are. They are the start of the pattern. Reading them again cannot teach you anything.

## say: Where this is used
In an interview, `pattern in text` or `text.find(pattern)` is normally what you should write. Now and then someone asks you to implement substring search yourself. The direct version is accepted first, and KMP is the strong follow-up.

Its real value is the table behind it. It answers questions about borders, periods and repeated blocks, it works on a stream you can read only once, and it is the base of multi-keyword search.

## say: What can be reused
You matched `ababa` and the next letter fails. Which earlier start could still work?

```python
"ababa"     # matched so far
  "aba"     # pattern shifted by 2: these agree
```

A shifted copy of the pattern must agree with the letters already read. So the **end** of the matched part must equal the **start** of the pattern. A piece that is both a proper prefix and a suffix of a string is called a **border**. The longest border of `ababa` is `aba`.

After a failure you do not restart. You continue as if you had matched only the longest border.

## predict: Longest border
This finds the longest border the slow way, by trying every length. What does it print?

```python
def border(s):
    for k in range(len(s) - 1, 0, -1):
        if s[:k] == s[-k:]:
            return k
    return 0

print(border("abacaba"), border("aaaa"), border("abcd"))
```

- ( ) 1 2 0 :: `a` is a border of the first, but `aba` is longer. In `aaaa` a border may overlap itself.
- ( ) 7 4 4 :: The whole string is not a proper prefix. Allowing it would mean a shift of zero, which gets you nowhere.
- (x) 3 3 0 :: `aba`, then `aaa` which overlaps itself, then nothing.

## say: Matching with a table
Suppose `fail[i]` holds the longest border of `pattern[:i + 1]`. Let `k` be the number of pattern letters matched so far. For each text letter:

- While k > 0 and the letter is not `pattern[k]`, fall back: `k = fail[k - 1]`.
- If the letter is `pattern[k]`, then k grows by one.
- If k is the full length, a match ends here. Fall back again to look for overlapping matches.

The text position never moves backwards.

## watch: Never stepping back
The table is given. Watch `i` move only to the right while `k` jumps back when a letter does not fit.

```python
def find_all(text, pattern, fail):
    found = []
    k = 0                         # letters matched
    for i, ch in enumerate(text):
        while k and ch != pattern[k]:
            k = fail[k - 1]       # next shorter border
        if ch == pattern[k]:
            k += 1
        if k == len(pattern):
            found.append(i - k + 1)
            k = fail[k - 1]
    return found

print(find_all("ababcababab", "abab", [0, 0, 1, 2]))
```

## quiz: The loop inside
The `while` can run many times for one letter. Why is the whole search still O(n)?

- (x) Each fallback lowers k, and k rises at most n times :: k gains at most 1 per text letter and never drops below 0. So there cannot be more drops than rises.
- ( ) The while loop runs at most twice per letter :: For the pattern `aaaaab` one wrong letter can cause five fallbacks.
- ( ) Because the pattern is always short :: The bound holds for a pattern of any length.

## say: Building the table with the same idea
Computing every border by brute force would waste what we saved. So how do we get `fail[i]` from the earlier entries?

A border of `pattern[:i + 1]` that has length k + 1 ends in `pattern[i]`. Remove that last letter. What remains is a border of length k of the previous prefix, and the letter after it, `pattern[k]`, equals `pattern[i]`.

So go through the borders of the previous prefix from longest to shortest, and take the first one that can be extended. The next shorter border of a border is again in the table: `fail[k - 1]`.

This is the same loop as before. **The pattern is matched against itself**, one position late.

## order: Build the failure table
Put the lines in order.

```python
def failure(p):
    fail = [0] * len(p)
    k = 0
    for i in range(1, len(p)):
        while k and p[i] != p[k]:
            k = fail[k - 1]
        if p[i] == p[k]:
            k += 1
        fail[i] = k
    return fail
print(failure("abacabad"))
```

```distract
    for i in range(len(p)):
            k = fail[k] - 1
```

## quiz: Why start at 1?
What happens if the build loop starts at i = 0?

- ( ) Nothing, fail[0] is overwritten later :: No later step writes to fail[0].
- ( ) An IndexError, because k − 1 is −1 :: The while loop is skipped when k is 0, so that index is never used.
- (x) Each prefix is matched with itself, so every border is too long :: At i = 0 the letter equals itself and k becomes 1. From then on the string is compared with itself unshifted.

## key: The invariant
After reading a letter, k is the length of the longest prefix of the pattern that ends at this letter.

Every other possible match is a shorter border of that prefix, and `fail` lists them in order. So no start position is ever lost.

## fix: One step is not enough
This table builder fails on `"aabaaac"`. Find the missing repetition.

- hint: Compute fail for "aabaaa" by hand. Before the last letter k is 2, and p[2] is "b".
- hint: The border "aa" cannot be extended by "a". What about its border "a"?
- hint: Falling back once is not always enough to find a border that fits, or to be sure that none does.

```python
def failure(p):
    fail = [0] * len(p)
    k = 0
    for i in range(1, len(p)):
        if k and p[i] != p[k]:
            k = fail[k - 1]
        if p[i] == p[k]:
            k += 1
        fail[i] = k
    return fail
```

```tests
entry = "failure"
cases = [(("aabaaac",), [0, 1, 0, 1, 2, 2, 0], "two fallbacks"), (("ababaca",), [0, 0, 1, 2, 3, 0, 1]), (("aaaa",), [0, 1, 2, 3], "all same"), (("x",), [0], "single"), (("aaab",), [0, 1, 2, 0], "falls to zero")]
```

```solution
def failure(p):
    fail = [0] * len(p)
    k = 0
    for i in range(1, len(p)):
        while k and p[i] != p[k]:
            k = fail[k - 1]
        if p[i] == p[k]:
            k += 1
        fail[i] = k
    return fail
```

## write: Finish the word
You may add letters only **in front** of `s`. Return the shortest palindrome you can make. For `"aacecaaa"` it is `"aaacecaaa"`.

Decide first: which part of `s` can stay untouched? It is the longest piece at the start that is already a palindrome. Can you phrase that as a border?

- hint: A prefix of s is a palindrome when it equals the end of s reversed.
- hint: Build `s + "#" + reversed s`. The "#" stops a border from being longer than s.
- hint: The last table entry k is the length of the palindromic prefix. Put the reverse of s[k:] in front.

```python
def shortest_palindrome(s):
    pass
```

```tests
entry = "shortest_palindrome"
cases = [(("aacecaaa",), "aaacecaaa"), (("abcd",), "dcbabcd"), (("",), "", "empty"), (("aba",), "aba", "already"), (("aab",), "baab")]
def big(rng, n): return ("a" * n + "b" + "a" * (n - 1),)
sizes = [10000, 30000, 90000]
```

```solution
def shortest_palindrome(s):
    joined = s + "#" + s[::-1]
    fail = [0] * len(joined)
    k = 0
    for i in range(1, len(joined)):
        while k and joined[i] != joined[k]:
            k = fail[k - 1]
        if joined[i] == joined[k]:
            k += 1
        fail[i] = k
    return s[fail[-1]:][::-1] + s
```

## say: KMP and Python
`text.find(pattern)` and `in` run in C and switch to a linear-time method for long inputs. For finding one word in one text, your own KMP is slower than the built-in.

Write it yourself when you need the table: the smallest repeating block of s has length `len(s) - fail[-1]`, provided that divides `len(s)`. Write it too when the text arrives letter by letter and cannot be stored.

KMP does not help with wildcards, spelling mistakes or matching letters in any order.

## recall: What does fail[i] mean, and why is that the right place to continue?
The length of the longest proper prefix of the pattern that is also a suffix of pattern[:i + 1]. A later start can only succeed if the letters already matched agree with the pattern's beginning, which is what a border is.

## recall: Why is KMP linear although one letter can trigger many fallbacks?
k grows by at most 1 per letter and each fallback makes it smaller. Since k never goes below 0, the total number of fallbacks is at most the number of letters.

## recall: How is the failure table computed without checking every border?
By matching the pattern against itself, one position late. A border ending at i extends a border ending at i − 1, and shorter candidates are found by following fail.

## recall: How do you find the smallest repeating block of a string of length n?
Let k be the longest border of the whole string. If n is divisible by n − k, the block length is n − k. Otherwise the string is not a repetition of a shorter block.

## recall: Why does falling back use while and not if?
The next shorter border may not fit the new letter either. You must continue until a border can be extended or k is 0.
