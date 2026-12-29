---
id: dp-two-sequences
title: DP on two sequences
group: Optimal substructure
when: Two sequences are compared, merged or transformed, the order is fixed, and items may be skipped or changed.
concepts: [dp-subsequence, dp-strings, dp-space]
tier: interview
time: O(n · m)
space: O(min(n, m))
---
# Signals
- "Longest common ...", "fewest edits", "is one contained in the other", "shortest merge"
- Links between two rows that must not cross
- Two strings of up to a few thousand characters
- A pattern with wildcards is matched against a text

# Reasoning
Look at the last item of both sequences. Either they are matched with each other, or at least one of them is not used in the match. In each case a beginning of both sequences remains. So the state is a pair of prefix lengths, and there are only (n + 1)(m + 1) of them.

# Invariant
`t[i][j]` is the exact answer for the first i items of a and the first j items of b, and all cells above and to the left are final.

# Python
```python
def common_subsequence(a, b):
    """Length of the longest common subsequence, one row at a time."""
    if len(b) > len(a):
        a, b = b, a                      # shorter one in the row
    above = [0] * (len(b) + 1)
    for x in a:
        row = [0]
        for j, y in enumerate(b):
            row.append(above[j] + 1 if x == y
                       else max(above[j + 1], row[j]))
        above = row
    return above[-1]


def edit_distance(a, b):
    """Fewest insertions, deletions and replacements."""
    above = list(range(len(b) + 1))      # insert everything
    for i, x in enumerate(a, 1):
        row = [i]                        # delete everything
        for j, y in enumerate(b, 1):
            row.append(min(above[j] + 1,              # delete x
                           row[j - 1] + 1,            # insert y
                           above[j - 1] + (x != y)))  # keep, replace
        above = row
    return above[-1]
```

# Java
```java
static int commonSubsequence(String a, String b) {
    int[] above = new int[b.length() + 1];
    for (int i = 1; i <= a.length(); i++) {
        int[] row = new int[b.length() + 1];
        for (int j = 1; j <= b.length(); j++)
            row[j] = a.charAt(i - 1) == b.charAt(j - 1)
                    ? above[j - 1] + 1
                    : Math.max(above[j], row[j - 1]);
        above = row;
    }
    return above[b.length()];
}

static int editDistance(String a, String b) {
    int[] above = new int[b.length() + 1];
    for (int j = 0; j <= b.length(); j++) above[j] = j;
    for (int i = 1; i <= a.length(); i++) {
        int[] row = new int[b.length() + 1];
        row[0] = i;
        for (int j = 1; j <= b.length(); j++) {
            boolean same = a.charAt(i - 1) == b.charAt(j - 1);
            int swap = above[j - 1] + (same ? 0 : 1);
            row[j] = Math.min(swap, 1 + Math.min(above[j], row[j - 1]));
        }
        above = row;
    }
    return above[b.length()];
}
```

# C++
```cpp
int commonSubsequence(const string& a, const string& b) {
    vector<int> above(b.size() + 1, 0);
    for (char x : a) {
        vector<int> row(b.size() + 1, 0);
        for (size_t j = 1; j <= b.size(); j++)
            row[j] = x == b[j - 1] ? above[j - 1] + 1
                                   : max(above[j], row[j - 1]);
        above = move(row);
    }
    return above.back();
}

int editDistance(const string& a, const string& b) {
    vector<int> above(b.size() + 1);
    iota(above.begin(), above.end(), 0);
    for (size_t i = 1; i <= a.size(); i++) {
        vector<int> row(b.size() + 1);
        row[0] = i;
        for (size_t j = 1; j <= b.size(); j++)
            row[j] = min({above[j] + 1, row[j - 1] + 1,
                          above[j - 1] + (a[i - 1] != b[j - 1])});
        above = move(row);
    }
    return above.back();
}
```

# Check
```python
assert common_subsequence("stone", "longest") == 3
assert common_subsequence("", "abc") == 0
assert common_subsequence("xab", "abx") == 2
assert edit_distance("flaw", "lawn") == 2
assert edit_distance("abc", "") == 3
assert edit_distance("", "") == 0
assert edit_distance("bridge", "ridge") == 1
```

# Variations
- **Shared block of consecutive items**: a mismatch gives 0, and the answer is the largest cell.
- **Number of ways to spell t inside s**: add `t[i-1][j]`, plus `t[i-1][j-1]` if the letters match.
- **Shortest merge**: n + m minus the longest common subsequence.
- **Longest palindrome by removing items**: common subsequence of the sequence and its reverse.
- **Wildcards**: a star reads the cell above (matches nothing) or to the left (covers one more letter).
- **At most k edits**: only cells with |i − j| ≤ k matter, O(k · n).

# Mistakes
- Using `a[i]` for cell i. The last item of the prefix of length i is `a[i - 1]`.
- Zeros in the first row and column of edit distance.
- Overwriting a single row without saving the old corner value.
- Matching greedily with the first free occurrence. `"xab"` and `"abx"` break it.

# Edge cases
- One or both sequences empty
- Identical sequences
- Nothing in common
- One item repeated many times

# Fails when
- Both sequences have 100,000 items. The table has 10¹⁰ cells. Look for special structure, such as no repeats (longest increasing subsequence) or few edits.
- Order does not matter. Then counting with a dictionary is enough.
- Every item of the shorter sequence must appear. Two pointers decide that in linear time.
