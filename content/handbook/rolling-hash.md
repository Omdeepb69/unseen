---
id: rolling-hash
title: Rolling hash
group: Strings
when: Many blocks of a sequence must be compared, and reading them again letter by letter is the bottleneck.
concepts: [rolling-hash, modular, search-answer]
tier: interview
time: O(n) to build, O(1) per block
space: O(n)
---
# Signals
- "Does a block of length k appear twice", "how many different blocks of length k"
- "Longest block that appears twice" or "longest common block": binary search on the length
- Many questions of the form "is s[a:b] equal to s[c:d]?"
- Neighbouring blocks share all but one element

# Reasoning
Read a block as a number in base B, modulo a prime M. Moving the block by one place removes the leading digit and appends a new one, in three operations. With prefix hashes, any block's value is one subtraction: the part before it is shifted into place and removed. Equal blocks always have equal values. Different blocks agree only by accident, and a large M with a random B makes this accident negligible.

# Invariant
H[i] is the value of the first i letters. The value of s[l:r] is H[r] − H[l] · Bʳ⁻ˡ modulo M, wherever the block stands.

# Python
```python
from random import randrange

class RollingHash:
    MOD = (1 << 61) - 1                    # prime
    BASE = randrange(1 << 20, 1 << 60)     # not predictable

    def __init__(self, s):
        self.h, self.p = [0], [1]
        for c in s:
            code = ord(c) + 1
            self.h.append((self.h[-1] * self.BASE + code) % self.MOD)
            self.p.append(self.p[-1] * self.BASE % self.MOD)

    def get(self, l, r):
        """Value of s[l:r]."""
        return (self.h[r] - self.h[l] * self.p[r - l]) % self.MOD

def longest_repeat(s):
    """Length of the longest block that occurs twice."""
    rh, lo, hi = RollingHash(s), 0, max(0, len(s) - 1)
    while lo < hi:
        size = (lo + hi + 1) // 2
        seen = set()
        for i in range(len(s) - size + 1):
            value = rh.get(i, i + size)
            if value in seen:
                lo = size                  # possible, try longer
                break
            seen.add(value)
        else:
            hi = size - 1
    return lo
```

# Java
```java
static class RollingHash {
    static final long MOD = (1L << 61) - 1;
    static final long BASE = (1L << 20)
        + (long) (new Random().nextDouble() * (1L << 59));
    final long[] h, p;

    static long mul(long a, long b) {
        long hi = Math.multiplyHigh(a, b), lo = a * b;
        long sum = (lo & MOD) + ((lo >>> 61) | (hi << 3));
        sum = (sum & MOD) + (sum >>> 61);
        return sum >= MOD ? sum - MOD : sum;
    }

    RollingHash(String s) {
        int n = s.length();
        h = new long[n + 1];
        p = new long[n + 1];
        p[0] = 1;
        for (int i = 0; i < n; i++) {
            h[i + 1] = (mul(h[i], BASE) + s.charAt(i) + 1) % MOD;
            p[i + 1] = mul(p[i], BASE);
        }
    }

    long get(int l, int r) {
        long v = h[r] - mul(h[l], p[r - l]);
        return v < 0 ? v + MOD : v;
    }
}

static int longestRepeat(String s) {
    RollingHash rh = new RollingHash(s);
    int lo = 0, hi = Math.max(0, s.length() - 1);
    while (lo < hi) {
        int size = (lo + hi + 1) / 2;
        Set<Long> seen = new HashSet<>();
        boolean twice = false;
        for (int i = 0; i + size <= s.length() && !twice; i++)
            twice = !seen.add(rh.get(i, i + size));
        if (twice) lo = size; else hi = size - 1;
    }
    return lo;
}
```

# C++
```cpp
struct RollingHash {
    typedef unsigned long long ull;
    static constexpr ull MOD = (1ULL << 61) - 1;
    static ull base() {
        static const ull b = mt19937_64(chrono::steady_clock::now()
            .time_since_epoch().count())() % (MOD - 1000) + 500;
        return b;
    }
    static ull mul(ull a, ull b) {
        __uint128_t t = (__uint128_t)a * b;
        ull v = (ull)(t & MOD) + (ull)(t >> 61);
        return v >= MOD ? v - MOD : v;
    }
    vector<ull> h, p;
    RollingHash(const string& s) : h(s.size() + 1), p(s.size() + 1, 1) {
        for (size_t i = 0; i < s.size(); i++) {
            h[i + 1] = (mul(h[i], base()) + (unsigned char)s[i] + 1) % MOD;
            p[i + 1] = mul(p[i], base());
        }
    }
    ull get(int l, int r) const {
        ull v = h[r] + MOD - mul(h[l], p[r - l]);
        return v >= MOD ? v - MOD : v;
    }
};

int longestRepeat(const string& s) {
    RollingHash rh(s);
    int n = s.size(), lo = 0, hi = max(0, n - 1);
    while (lo < hi) {
        int size = (lo + hi + 1) / 2;
        unordered_set<unsigned long long> seen;
        bool twice = false;
        for (int i = 0; i + size <= n && !twice; i++)
            twice = !seen.insert(rh.get(i, i + size)).second;
        if (twice) lo = size; else hi = size - 1;
    }
    return lo;
}
```

# Check
```python
rh = RollingHash("abcxabc")
assert rh.get(0, 3) == rh.get(4, 7)
assert rh.get(0, 3) != rh.get(1, 4)
assert rh.get(2, 2) == 0
assert longest_repeat("banana") == 3
assert longest_repeat("abcd") == 0
assert longest_repeat("aaaa") == 3
assert longest_repeat("") == 0
```

# Variations
- **One fixed width**: keep a single value and update it: `h = ((h - old * top) * B + new) % M` with top = Bᵏ⁻¹.
- **Verify**: keep the start position per value, and compare the slices when values agree. Then the result is certain.
- **Palindrome test**: compare the value of a block with that of its mirror image in the reversed string.
- **Longest common beginning of two suffixes**: binary search on the length, O(log n) per question.
- **Grids**: hash the rows first, then the columns of the row values.

# Mistakes
- Subtracting the oldest letter with weight Bᵏ instead of Bᵏ⁻¹.
- A modulus near 10⁹ for 100,000 blocks. About five billion pairs make false matches likely.
- A fixed, published base. Someone can construct colliding input.
- Giving a letter the value 0. Then "a" and "aa" have the same hash.
- In Java and C++: multiplying two 61-bit numbers in 64 bits.

# Edge cases
- Empty block: value 0
- Block length equal to the whole string
- k greater than the length
- Overlapping occurrences: allowed or not?

# Fails when
- You need the order of two strings, not only equality. Find the first difference by binary search, or build a suffix array.
- Blocks are short, up to some hundred letters. A set of slices is simpler and faster in Python.
- Positions inside change often. Then store the values in a segment tree.
- Equality up to rearrangement is asked for. Compare letter counts instead.
