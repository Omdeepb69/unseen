---
id: two-heaps
title: Two heaps
group: Order and choose
when: You need the middle of a changing collection, or two opposite extremes that feed each other.
concepts: [heap-patterns, heaps]
tier: interview
time: O(log n) per insert, O(1) per median
space: O(n)
---
# Signals
- "Median after each new value", "median of a stream"
- Any fixed percentile of growing data, such as the 90th
- A pool that opens up by one key while you choose by another, such as projects that become affordable and are then ranked by profit
- You add items all the time but only ever ask for the item at one fixed rank

# Reasoning
Full sorting keeps far more order than the question needs. For the median you need the border between the lower and the upper half. The border is the largest item of the lower half and the smallest item of the upper half: two extremes, which is what heaps are good at. Insert into one half, move one item across to keep the halves separated, then repair the sizes.

# Invariant
Every item in `low` is at most every item in `high`, and `len(low)` equals `len(high)` or is one larger.

# Python
```python
from heapq import heappush, heappop, heappushpop

class RunningMedian:
    def __init__(self):
        self.low = []                 # max-heap, negated
        self.high = []                # min-heap

    def add(self, x):
        # through low into high keeps the halves separated
        heappush(self.high, -heappushpop(self.low, -x))
        if len(self.high) > len(self.low):
            heappush(self.low, -heappop(self.high))

    def median(self):
        if len(self.low) > len(self.high):
            return -self.low[0]
        return (self.high[0] - self.low[0]) / 2
```

# Java
```java
static class RunningMedian {
    private final PriorityQueue<Integer> low =
        new PriorityQueue<>(Comparator.reverseOrder());
    private final PriorityQueue<Integer> high =
        new PriorityQueue<>();

    void add(int x) {
        low.add(x);
        high.add(low.poll());
        if (high.size() > low.size()) low.add(high.poll());
    }

    double median() {
        if (low.size() > high.size()) return low.peek();
        return ((double) low.peek() + high.peek()) / 2;
    }
}
```

# C++
```cpp
class RunningMedian {
    priority_queue<int> low;
    priority_queue<int, vector<int>, greater<int>> high;
public:
    void add(int x) {
        low.push(x);
        high.push(low.top());
        low.pop();
        if (high.size() > low.size()) {
            low.push(high.top());
            high.pop();
        }
    }
    double median() const {
        if (low.size() > high.size()) return low.top();
        return ((double)low.top() + high.top()) / 2;
    }
};
```

# Check
```python
m = RunningMedian()
seen = []
for x in [5, 2, 8, 9, 1, 1]:
    m.add(x)
    seen.append(m.median())
assert seen == [5, 3.5, 5, 6.5, 5, 3.5]
```

# Variations
- **Other percentiles**: change the size rule. For the 90th percentile, `low` holds nine items for each one in `high`.
- **Sliding window median**: when an item leaves, note it in a dictionary and adjust a counter of live items. Remove it for real when it reaches the top.
- **Unlock and choose**: sort items by the key that unlocks them, move unlocked ones into a max-heap by value, then take the best.
- **Two ends of a list**: one heap for candidates from the left end and one for the right end.

# Mistakes
- Pushing into a half by size alone. The new item may belong to the other half, and the halves are no longer separated.
- Forgetting a minus sign when moving an item between the heaps in Python.
- Using integer division for the average of the two middle items.
- Adding two ints in Java or C++ before converting to double, which can overflow.

# Edge cases
- One item: the median is that item
- An even number of items
- Many duplicates
- Asking for the median before anything was added: agree on what should happen

# Fails when
- Arbitrary items are deleted often. Use a balanced tree, a sorted list or a Fenwick tree over compressed values.
- The rank changes from question to question. Two heaps know one border only.
- All data is known in advance and you ask once. Sort it, or use quickselect.
