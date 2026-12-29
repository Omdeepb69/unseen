---
id: heap-top-k
title: Heap and top k
group: Order and choose
when: You repeatedly need the smallest or largest item while items keep arriving, or only the k best of many.
concepts: [heaps, heap-patterns]
tier: core
time: O(n log k)
space: O(k)
---
# Signals
- "k largest", "k closest", "k most frequent", "k-th best so far"
- "Always take the cheapest, then new ones appear"
- Several sorted sources must be merged
- A running median
- Data arrives as a stream and does not fit in memory

# Reasoning
Sorting puts all n items in order, although only k of them are wanted. Keep the k best seen so far. A new item matters only if it beats the *worst* of those k. So the item needed quickly is the worst of the best: for the k largest, that is the smallest one kept. A min-heap has it on top, and replacing it costs O(log k).

# Invariant
After each item, the heap contains the k best items seen so far, with the weakest of them on top.

# Python
```python
import heapq

def k_largest(items, k):
    heap = []                               # weakest on top
    for x in items:
        if len(heap) < k:
            heapq.heappush(heap, x)
        elif heap and x > heap[0]:
            heapq.heapreplace(heap, x)      # weakest goes, x stays
    return sorted(heap, reverse=True)

def merge_sorted(lists):
    # (value, which list, position): the numbers settle ties
    heap = [(a[0], i, 0) for i, a in enumerate(lists) if a]
    heapq.heapify(heap)
    out = []
    while heap:
        value, i, j = heap[0]
        out.append(value)
        if j + 1 < len(lists[i]):
            heapq.heapreplace(heap, (lists[i][j + 1], i, j + 1))
        else:
            heapq.heappop(heap)
    return out
```

# Java
```java
static List<Integer> kLargest(int[] items, int k) {
    PriorityQueue<Integer> heap = new PriorityQueue<>();
    for (int x : items) {
        heap.add(x);
        if (heap.size() > k) heap.poll();
    }
    List<Integer> out = new ArrayList<>(heap);
    out.sort(Comparator.reverseOrder());
    return out;
}

static List<Integer> mergeSorted(List<List<Integer>> lists) {
    PriorityQueue<int[]> heap =
        new PriorityQueue<>((a, b) -> Integer.compare(a[0], b[0]));
    for (int i = 0; i < lists.size(); i++)
        if (!lists.get(i).isEmpty())
            heap.add(new int[]{lists.get(i).get(0), i, 0});
    List<Integer> out = new ArrayList<>();
    while (!heap.isEmpty()) {
        int[] top = heap.poll();
        out.add(top[0]);
        List<Integer> source = lists.get(top[1]);
        int next = top[2] + 1;
        if (next < source.size())
            heap.add(new int[]{source.get(next), top[1], next});
    }
    return out;
}
```

# C++
```cpp
vector<int> kLargest(const vector<int>& items, size_t k) {
    priority_queue<int, vector<int>, greater<int>> heap;
    for (int x : items) {
        heap.push(x);
        if (heap.size() > k) heap.pop();
    }
    vector<int> out;
    while (!heap.empty()) {
        out.push_back(heap.top());
        heap.pop();
    }
    reverse(out.begin(), out.end());
    return out;
}

vector<int> mergeSorted(const vector<vector<int>>& lists) {
    using Item = tuple<int, int, int>;
    priority_queue<Item, vector<Item>, greater<Item>> heap;
    for (int i = 0; i < (int)lists.size(); i++)
        if (!lists[i].empty()) heap.push({lists[i][0], i, 0});
    vector<int> out;
    while (!heap.empty()) {
        auto [value, i, j] = heap.top();
        heap.pop();
        out.push_back(value);
        if (j + 1 < (int)lists[i].size())
            heap.push({lists[i][j + 1], i, j + 1});
    }
    return out;
}
```

# Check
```python
assert k_largest([5, 1, 9, 3, 9], 2) == [9, 9]
assert k_largest([5, 1], 4) == [5, 1]
assert k_largest([5, 1], 0) == [] and k_largest([], 3) == []
assert merge_sorted([[1, 4], [], [2, 3, 9]]) == [1, 2, 3, 4, 9]
assert merge_sorted([]) == []
assert k_largest([-3, -1, -2], 1) == [-1]
```

# Variations
- **k smallest**: keep the *largest* of them on top. Negate the numbers, or use `heapify_max` and its relatives in Python 3.14.
- **Ready-made**: `heapq.nlargest(k, items, key=...)` and `heapq.merge(*lists)`.
- **Median**: a max-heap for the lower half and a min-heap for the upper half, sizes at most 1 apart.
- **Lazy deletion**: leave dead entries inside, and discard them when they reach the top.
- **k-th only, all data present**: quickselect takes O(n) on average.

# Mistakes
- Keeping the best item on top instead of the weakest. The one to be replaced is then hard to find.
- Storing (priority, object) without a counter in between. On a tie, Python compares the objects and may raise a TypeError.
- Reading a heap list as if it were sorted.
- Calling `heapreplace` on an empty heap when k is 0.

# Edge cases
- k = 0, or k larger than the number of items
- Equal values at the boundary
- Empty lists among the sources
- Negated numbers must be negated back

# Fails when
- k is close to n, or all items are needed in order. Sort.
- You must remove or look up any item, not only the top. Use lazy deletion or a balanced structure.
- The minimum of a moving window is asked for. A monotonic deque does it in O(n).
