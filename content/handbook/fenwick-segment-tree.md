---
id: fenwick-segment-tree
title: Fenwick and segment tree
group: Range queries
when: Values change while questions about ranges keep coming, and scanning each range is too slow.
concepts: [fenwick, segment-trees]
tier: contest
time: O(log n) per update and query, O(n) to build
space: O(n)
---
# Signals
- "Sum / minimum / maximum from l to r" mixed with "set position i"
- n and the number of operations are both around 100,000
- "How many earlier elements are smaller than this one?"
- Prefix sums would be perfect, if only nothing changed

# Reasoning
A plain list has cheap updates and expensive questions. Prefix sums have it the other way round. Storing blocks of length 1, 2, 4, 8, ... balances the two: each position lies in about log n blocks, and each range consists of about 2 log n blocks. If the operation can be undone, like a sum, the short Fenwick tree is enough. For a minimum or a merge of your own, use a segment tree.

# Invariant
Fenwick: cell i holds the sum of the last lowbit(i) values up to position i, counted from 1. Segment tree: every inner cell i equals the combination of cells 2i and 2i + 1.

# Python
```python
class Fenwick:                        # positions 0 .. n - 1 outside
    def __init__(self, n):
        self.tree = [0] * (n + 1)

    def add(self, i, amount):
        i += 1
        while i < len(self.tree):
            self.tree[i] += amount
            i += i & -i

    def prefix(self, count):          # sum of the first count values
        total = 0
        while count > 0:
            total += self.tree[count]
            count -= count & -count
        return total

    def total(self, lo, hi):          # hi is not included
        return self.prefix(hi) - self.prefix(lo)

class SegmentTree:                    # merge must be associative
    def __init__(self, values, merge=min, empty=float("inf")):
        self.n, self.merge, self.empty = len(values), merge, empty
        self.tree = [empty] * self.n + list(values)
        for i in range(self.n - 1, 0, -1):
            self.tree[i] = merge(self.tree[2*i], self.tree[2*i + 1])

    def set(self, i, value):
        i += self.n
        self.tree[i] = value
        while i > 1:
            i //= 2
            self.tree[i] = self.merge(self.tree[2*i],
                                      self.tree[2*i + 1])

    def query(self, lo, hi):          # hi is not included
        left = right = self.empty     # apart, to keep the order
        lo, hi = lo + self.n, hi + self.n
        while lo < hi:
            if lo & 1:
                left = self.merge(left, self.tree[lo])
                lo += 1
            if hi & 1:
                hi -= 1
                right = self.merge(self.tree[hi], right)
            lo, hi = lo // 2, hi // 2
        return self.merge(left, right)
```

# Java
```java
static class Fenwick {
    final long[] tree;
    Fenwick(int n) { tree = new long[n + 1]; }

    void add(int i, long amount) {
        for (i++; i < tree.length; i += i & -i) tree[i] += amount;
    }

    long prefix(int count) {
        long total = 0;
        for (; count > 0; count -= count & -count) total += tree[count];
        return total;
    }

    long total(int lo, int hi) { return prefix(hi) - prefix(lo); }
}

static class SegmentTree {
    final int n;
    final int[] tree;

    SegmentTree(int[] values) {
        n = values.length;
        tree = new int[2 * n];
        System.arraycopy(values, 0, tree, n, n);
        for (int i = n - 1; i > 0; i--)
            tree[i] = Math.min(tree[2 * i], tree[2 * i + 1]);
    }

    void set(int i, int value) {
        i += n;
        tree[i] = value;
        for (i /= 2; i > 0; i /= 2)
            tree[i] = Math.min(tree[2 * i], tree[2 * i + 1]);
    }

    int query(int lo, int hi) {
        int best = Integer.MAX_VALUE;
        for (lo += n, hi += n; lo < hi; lo /= 2, hi /= 2) {
            if ((lo & 1) == 1) best = Math.min(best, tree[lo++]);
            if ((hi & 1) == 1) best = Math.min(best, tree[--hi]);
        }
        return best;
    }
}
```

# C++
```cpp
struct Fenwick {
    vector<long long> tree;
    explicit Fenwick(int n) : tree(n + 1) {}

    void add(int i, long long amount) {
        for (i++; i < (int)tree.size(); i += i & -i) tree[i] += amount;
    }

    long long prefix(int count) const {
        long long total = 0;
        for (; count > 0; count -= count & -count) total += tree[count];
        return total;
    }

    long long total(int lo, int hi) const {
        return prefix(hi) - prefix(lo);
    }
};

struct SegmentTree {
    int n;
    vector<int> tree;

    explicit SegmentTree(const vector<int>& values)
        : n(values.size()), tree(2 * values.size()) {
        copy(values.begin(), values.end(), tree.begin() + n);
        for (int i = n - 1; i > 0; i--)
            tree[i] = min(tree[2 * i], tree[2 * i + 1]);
    }

    void set(int i, int value) {
        tree[i += n] = value;
        for (i /= 2; i > 0; i /= 2)
            tree[i] = min(tree[2 * i], tree[2 * i + 1]);
    }

    int query(int lo, int hi) const {
        int best = INT_MAX;
        for (lo += n, hi += n; lo < hi; lo /= 2, hi /= 2) {
            if (lo & 1) best = min(best, tree[lo++]);
            if (hi & 1) best = min(best, tree[--hi]);
        }
        return best;
    }
};
```

# Check
```python
f = Fenwick(5)
for i, v in enumerate([3, 1, 4, 1, 5]):
    f.add(i, v)
assert f.total(1, 4) == 6 and f.prefix(5) == 14 and f.prefix(0) == 0
f.add(0, -3)
assert f.total(0, 2) == 1

s = SegmentTree([5, 2, 7, 3, 9])
assert s.query(0, 5) == 2 and s.query(2, 4) == 3
s.set(1, 8)
assert s.query(0, 3) == 5 and s.query(2, 2) == float("inf")
w = SegmentTree(list("abcde"), lambda a, b: a + b, "")
assert w.query(1, 5) == "bcde" and w.query(0, 5) == "abcde"
```

# Variations
- **Index by value**: a Fenwick tree of counts answers "how many so far are at most x". Compress large values first.
- **First position whose prefix sum reaches s**: walk down over powers of two, O(log n).
- **Range additions, single values**: a Fenwick tree over differences.
- **Range additions and range questions**: lazy propagation in a segment tree.
- **Average, longest run, best partial sum**: store a tuple that can be merged.

# Mistakes
- Calling the internal Fenwick loop with position 0. It never ends.
- Adding the new value instead of the difference to the old one.
- Starting a maximum at 0 although values can be negative.
- Mixing "hi included" and "hi not included" between functions.
- Using a single accumulator when the order of merging matters.

# Edge cases
- An empty range
- One element
- A length that is not a power of two: fine for update and range query. For walking down from the root, pad to a power of two
- Sums beyond 32 bits in Java and C++

# Fails when
- Nothing changes: prefix sums for sums, a sparse table for minimums. Both answer in O(1).
- Only a few questions are asked. Scanning is quicker than building.
- The operation cannot be merged from two halves, such as the median. Think of other structures or work offline.
