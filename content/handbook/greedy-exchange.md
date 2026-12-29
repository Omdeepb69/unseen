---
id: greedy-exchange
title: Greedy with an exchange argument
group: Order and choose
when: One local choice can be shown to belong to some best answer, so you never have to go back.
concepts: [greedy, sort-patterns]
tier: interview
time: O(n log n)
space: O(n) for the sorted copy
---
# Signals
- "As many as possible", "as few as possible", "smallest largest ..."
- Items that can be sorted by one key: end time, deadline, weight, ratio
- Choosing one item leaves a smaller problem of the same kind
- n is far too large for DP over subsets or amounts
- Swapping two neighbours in an order changes only those two

# Reasoning
Trying all choices is exponential. A greedy algorithm commits to one, so it needs a reason why nothing is lost. Take any best answer and swap the greedy choice into it. If the result is always valid and never worse, some best answer contains the choice, and you may fix it. The rest is the same problem on fewer items. For orderings, the swap is between two neighbours: if one order of the two is never worse, sort by it.

# Invariant
After each step, the choices made so far are part of at least one best answer.

# Python
```python
def max_events(events):
    """Most events (start, end) without overlap."""
    free = float("-inf")
    chosen = []
    for start, end in sorted(events, key=lambda e: e[1]):
        if start >= free:             # fits after the last one
            chosen.append((start, end))
            free = end
    return chosen

def largest_number(nums):
    """Order numbers so that their digits form the largest number."""
    from functools import cmp_to_key
    words = [str(x) for x in nums]
    words.sort(key=cmp_to_key(
        lambda a, b: (a + b < b + a) - (a + b > b + a)))
    return "".join(words).lstrip("0") or "0"
```

# Java
```java
static List<int[]> maxEvents(int[][] events) {
    int[][] sorted = events.clone();
    Arrays.sort(sorted, Comparator.comparingInt(e -> e[1]));
    List<int[]> chosen = new ArrayList<>();
    long free = Long.MIN_VALUE;
    for (int[] e : sorted) {
        if (e[0] >= free) {
            chosen.add(e);
            free = e[1];
        }
    }
    return chosen;
}

static String largestNumber(int[] nums) {
    String[] words = new String[nums.length];
    for (int i = 0; i < nums.length; i++)
        words[i] = String.valueOf(nums[i]);
    Arrays.sort(words, (a, b) -> (b + a).compareTo(a + b));
    if (words.length == 0 || words[0].equals("0")) return "0";
    return String.join("", words);
}
```

# C++
```cpp
vector<pair<int, int>> maxEvents(vector<pair<int, int>> events) {
    sort(events.begin(), events.end(),
         [](auto& a, auto& b) { return a.second < b.second; });
    vector<pair<int, int>> chosen;
    long long free = LLONG_MIN;
    for (auto& e : events) {
        if (e.first >= free) {
            chosen.push_back(e);
            free = e.second;
        }
    }
    return chosen;
}

string largestNumber(const vector<int>& nums) {
    vector<string> words;
    for (int x : nums) words.push_back(to_string(x));
    sort(words.begin(), words.end(),
         [](auto& a, auto& b) { return a + b > b + a; });
    if (words.empty() || words[0] == "0") return "0";
    string result;
    for (auto& w : words) result += w;
    return result;
}
```

# Check
```python
assert max_events([(1, 10), (2, 3), (4, 6), (3, 5), (6, 8)]) == [(2, 3), (3, 5), (6, 8)]
assert max_events([]) == []
assert largest_number([3, 30, 34, 5, 9]) == "9534330"
assert largest_number([0, 0]) == "0"
```

# Variations
- **Fewest removals so that nothing overlaps**: n minus the most events that fit.
- **Fewest points that hit all intervals**: the same loop. Place a point at each chosen end.
- **Smallest largest lateness**: sort by deadline.
- **Smallest total waiting time**: shortest job first.
- **Regret**: accept every item, and when a limit is broken, undo the worst accepted one with a heap. Useful for deadlines with values.
- **Reach**: scan from the left and keep the farthest point you can get to.

# Mistakes
- Sorting intervals by start for "most events". One long early interval ruins it.
- Believing three correct examples. Test against brute force on random small inputs.
- Using `>` where touching is allowed, or `>=` where it is not.
- Changing the statement on the way: most **events** and most **booked hours** need different algorithms.

# Edge cases
- Empty input
- Ties in the sort key: does their order matter?
- Items of length zero
- All items conflict, or none of them

# Fails when
- Items have different values and exclude each other. Weighted scheduling needs DP over sorted ends.
- Items cannot be divided and share one capacity. Use knapsack DP.
- Coins are arbitrary. Use DP over amounts.
- A choice now changes the price of later choices.
