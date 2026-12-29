---
id: backtracking
title: Backtracking
group: Explore choices
when: You must list or find arrangements that obey rules, and a broken beginning can be recognised early.
concepts: [backtracking, subsets-permutations]
tier: interview
time: O(bᵈ) for b options and depth d, before pruning
space: O(d) besides the results
---
# Signals
- "All possible", "every way to", "find one arrangement such that"
- n is small: about 20 for subsets, about 10 for orders
- Puzzles with rules between items: queens, number grids, word paths
- A partial solution can already be wrong

# Reasoning
The candidates form a tree: each level makes one more decision. Building every leaf and testing it wastes the work below bad beginnings. Walk the tree depth first instead, test each decision when it is made, and turn back when it fails. One shared state is enough if each step undoes its change on the way back.

# Invariant
When a call returns, the shared state is exactly what it was when the call began.

# Python
```python
def subsets(items):
    """Each different subset once, even with equal items."""
    items = sorted(items)
    found, path = [], []

    def go(start):
        found.append(path[:])             # a copy
        for i in range(start, len(items)):
            if i > start and items[i] == items[i - 1]:
                continue                  # same choice again
            path.append(items[i])         # choose
            go(i + 1)                     # explore
            path.pop()                    # undo

    go(0)
    return found

def permutations(items):
    """Each different order once, even with equal items."""
    items = sorted(items)
    used = [False] * len(items)
    found, path = [], []

    def go():
        if len(path) == len(items):
            found.append(path[:])
            return
        for i, x in enumerate(items):
            if used[i]:
                continue
            if i and items[i - 1] == x and not used[i - 1]:
                continue                  # copies in fixed order
            used[i] = True
            path.append(x)
            go()
            path.pop()
            used[i] = False

    go()
    return found
```

# Java
```java
static List<List<Integer>> subsets(int[] items) {
    int[] sorted = items.clone();
    Arrays.sort(sorted);
    List<List<Integer>> found = new ArrayList<>();
    subsets(sorted, 0, new ArrayList<>(), found);
    return found;
}

private static void subsets(int[] items, int start,
        List<Integer> path, List<List<Integer>> found) {
    found.add(new ArrayList<>(path));
    for (int i = start; i < items.length; i++) {
        if (i > start && items[i] == items[i - 1]) continue;
        path.add(items[i]);
        subsets(items, i + 1, path, found);
        path.remove(path.size() - 1);
    }
}
```

# C++
```cpp
void subsets(const vector<int>& items, int start,
             vector<int>& path, vector<vector<int>>& found) {
    found.push_back(path);
    for (int i = start; i < (int)items.size(); i++) {
        if (i > start && items[i] == items[i - 1]) continue;
        path.push_back(items[i]);
        subsets(items, i + 1, path, found);
        path.pop_back();
    }
}

vector<vector<int>> subsets(vector<int> items) {
    sort(items.begin(), items.end());
    vector<vector<int>> found;
    vector<int> path;
    subsets(items, 0, path, found);
    return found;
}
```

# Check
```python
assert subsets([1, 1, 2]) == [[], [1], [1, 1], [1, 1, 2], [1, 2], [2]]
assert subsets([]) == [[]]
assert permutations([1, 1, 2]) == [[1, 1, 2], [1, 2, 1], [2, 1, 1]]
assert len(permutations([1, 2, 3, 4])) == 24
```

# Variations
- **Item may be used again**: call `go(i)` instead of `go(i + 1)`.
- **Fixed size k**: stop at `len(path) == k`, and end the loop when too few items are left.
- **One solution is enough**: return True as soon as a call succeeds, and stop the loop.
- **Count only**: return numbers and add them up. Then ask whether states repeat and a cache helps.
- **Grid paths**: mark the cell before the calls, restore it afterwards.
- **Hardest decision first**: choose the position with the fewest options. This often shrinks the tree more than any other trick.

# Mistakes
- Storing the shared list instead of a copy.
- Returning early between choose and undo, so that the change stays.
- Using `i > 0` instead of `i > start` when skipping copies.
- Copying the state at every step, such as `path + [x]` with long lists, without need.
- Filtering duplicates at the end with a set, after doing all the work twice.

# Edge cases
- Empty input: one empty subset, one empty order
- All items equal
- No solution exists
- A goal of 0, which is solved before the first choice

# Fails when
- n is larger than about 20 to 25 and nothing prunes. Look for DP, greedy or meet in the middle.
- Only a count or an optimum is needed and states repeat. Use memoization.
- The shortest sequence of moves is asked for. Use breadth-first search.
