---
id: string-matching
title: String matching (KMP and Z)
group: Strings
when: One text and one pattern in linear time, or a question about how a string repeats or overlaps itself.
concepts: [kmp, z-function, aho-corasick]
tier: cs
time: O(n + m)
space: O(m) for KMP, O(n + m) for Z
---
# Signals
- "Find all occurrences", with long pattern and long text, overlaps included
- "Smallest repeating block", "is it a repetition", "shortest text you must add"
- A prefix that is also a suffix, or a string compared with a shifted copy of itself
- The text is a stream, or a list of numbers for which no built-in search exists

# Reasoning
Direct search forgets what it read. After k matching letters, the last k letters of the text are known: they are the first k letters of the pattern. A later start can only work if an ending of that part equals a beginning of the pattern. The table `fail` stores the longest such piece for each prefix, and is computed by matching the pattern against itself. The Z function asks the mirrored question: how long is the match with the beginning that starts here?

# Invariant
KMP: after each letter, k is the length of the longest prefix of the pattern that ends at this letter. Z: s[left:right] equals the beginning of s, and no known match reaches further right.

# Python
```python
def failure(p):
    """fail[i]: longest proper prefix of p that ends at i."""
    fail, k = [0] * len(p), 0
    for i in range(1, len(p)):
        while k and p[i] != p[k]:
            k = fail[k - 1]              # next shorter border
        if p[i] == p[k]:
            k += 1
        fail[i] = k
    return fail

def find_all(text, p):
    """All starts of the non-empty pattern p, overlaps too."""
    fail, k, found = failure(p), 0, []
    for i, c in enumerate(text):
        while k and c != p[k]:
            k = fail[k - 1]
        if c == p[k]:
            k += 1
        if k == len(p):
            found.append(i - k + 1)
            k = fail[k - 1]              # allow overlap
    return found

def z_function(s):
    """z[i]: length of the common beginning of s and s[i:]."""
    n = len(s)
    z, left, right = [0] * n, 0, 0
    for i in range(1, n):
        if i < right:
            z[i] = min(right - i, z[i - left])
        while i + z[i] < n and s[z[i]] == s[i + z[i]]:
            z[i] += 1
        if i + z[i] > right:
            left, right = i, i + z[i]
    return z
```

# Java
```java
static int[] failure(String p) {
    int[] fail = new int[p.length()];
    for (int i = 1, k = 0; i < p.length(); i++) {
        while (k > 0 && p.charAt(i) != p.charAt(k)) k = fail[k - 1];
        if (p.charAt(i) == p.charAt(k)) k++;
        fail[i] = k;
    }
    return fail;
}

static List<Integer> findAll(String text, String p) {
    int[] fail = failure(p);
    List<Integer> found = new ArrayList<>();
    for (int i = 0, k = 0; i < text.length(); i++) {
        while (k > 0 && text.charAt(i) != p.charAt(k)) k = fail[k - 1];
        if (text.charAt(i) == p.charAt(k)) k++;
        if (k == p.length()) {
            found.add(i - k + 1);
            k = fail[k - 1];
        }
    }
    return found;
}

static int[] zFunction(String s) {
    int n = s.length();
    int[] z = new int[n];
    for (int i = 1, left = 0, right = 0; i < n; i++) {
        if (i < right) z[i] = Math.min(right - i, z[i - left]);
        while (i + z[i] < n && s.charAt(z[i]) == s.charAt(i + z[i])) z[i]++;
        if (i + z[i] > right) { left = i; right = i + z[i]; }
    }
    return z;
}
```

# C++
```cpp
vector<int> failure(const string& p) {
    vector<int> fail(p.size());
    for (int i = 1, k = 0; i < (int)p.size(); i++) {
        while (k && p[i] != p[k]) k = fail[k - 1];
        if (p[i] == p[k]) k++;
        fail[i] = k;
    }
    return fail;
}

vector<int> findAll(const string& text, const string& p) {
    vector<int> fail = failure(p), found;
    for (int i = 0, k = 0; i < (int)text.size(); i++) {
        while (k && text[i] != p[k]) k = fail[k - 1];
        if (text[i] == p[k]) k++;
        if (k == (int)p.size()) {
            found.push_back(i - k + 1);
            k = fail[k - 1];
        }
    }
    return found;
}

vector<int> zFunction(const string& s) {
    int n = s.size();
    vector<int> z(n);
    for (int i = 1, left = 0, right = 0; i < n; i++) {
        if (i < right) z[i] = min(right - i, z[i - left]);
        while (i + z[i] < n && s[z[i]] == s[i + z[i]]) z[i]++;
        if (i + z[i] > right) { left = i; right = i + z[i]; }
    }
    return z;
}
```

# Check
```python
assert failure("aabaaac") == [0, 1, 0, 1, 2, 2, 0]
assert find_all("ababcabab", "abab") == [0, 5]
assert find_all("aaaa", "aa") == [0, 1, 2]
assert find_all("", "a") == []
assert z_function("aabaab") == [0, 1, 0, 3, 1, 0]
s = "abcabcab"
assert len(s) - failure(s)[-1] == 3
z = z_function("ab#abcab")
assert [i for i, k in enumerate(z) if k == 2] == [3, 6]
```

# Variations
- **Smallest period**: `n - fail[-1]`. The string consists of whole copies only if this divides n.
- **All borders**: follow k = fail[-1], fail[k − 1], ... down to 0.
- **Search with Z**: build pattern + separator + text. A match is a position whose value equals the pattern's length.
- **Shortest palindrome by adding in front**: failure table of s + "#" + reversed s.
- **Many patterns at once**: failure links on a trie, which is Aho-Corasick.

# Mistakes
- Falling back once with `if` instead of repeatedly with `while`.
- Setting k to 0 after a match and losing overlapping occurrences.
- Building the table from i = 0, so that every prefix matches itself.
- Leaving out the separator, or choosing one that occurs in the text.
- Copying z[i − left] without cutting it off at `right`.

# Edge cases
- Empty pattern: decide what it means before the loop reads p[0]
- Pattern longer than the text
- All letters equal
- The whole text is the pattern

# Fails when
- One plain search in Python: `text.find(p)` runs in C and is faster.
- Wildcards, spelling mistakes or gaps are allowed. Think of DP or regular expressions.
- Arbitrary substrings are compared with each other, not only with the beginning. Use a rolling hash or a suffix array.
