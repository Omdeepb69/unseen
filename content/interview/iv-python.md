---
id: iv-python
claim: Know twenty lines of Python by heart, and know which short expressions hide a loop or a trap.
minutes: 22
---
## say: Short code buys time
Python suits interviews well. What takes 30 lines elsewhere is often done in 10. That gives you time for thinking and testing.

There are two conditions. You must write the basic forms **without looking them up**, because there may be no completion and no documentation. And you must know what the short forms **cost**, since the interviewer will ask.

## run: The basic kit
Read the output before you run it. Then close the app and write the lines on paper. Repeat it until nothing is missing.

```python
from collections import Counter, defaultdict, deque
import heapq
from bisect import bisect_left

words = ["pear", "fig", "plum", "fig"]
print(Counter(words).most_common(1))

by_length = defaultdict(list)
for w in words:
    by_length[len(w)].append(w)
print(dict(by_length))

# longest first, ties in alphabetical order
print(sorted(set(words), key=lambda w: (-len(w), w)))

queue = deque([1, 2])
queue.append(3)
print(queue.popleft())

heap = [5, 1, 4]
heapq.heapify(heap)
print(heapq.heappop(heap))

print(bisect_left([10, 20, 30], 20))
print(divmod(17, 5), 7 // 2, "".join(reversed("abc")))
for i, (a, b) in enumerate(zip([1, 2], [3, 4])):
    print(i, a + b)
```

## predict: A grid
You need a grid with 2 rows and 3 columns, and you set a single cell. What is printed?

```python
grid = [[0] * 3] * 2
grid[0][1] = 7
print(grid)
```

- ( ) [[0, 7, 0], [0, 0, 0]] :: That is the intention. But `* 2` does not copy the row. It repeats the reference to the same row.
- (x) [[0, 7, 0], [0, 7, 0]] :: Both rows are the same list. Write `[[0] * 3 for _ in range(2)]`, which creates a new row each time.
- ( ) IndexError :: Row 0 and column 1 exist. The program runs, and that is what makes this mistake hard to notice.

## quiz: The hidden loop
Which of these lines takes O(1) time, on average, no matter how large the container is?

- ( ) `x in nums` for a list `nums` :: It compares entry by entry, O(n).
- ( ) `nums[1:]` for a list `nums` :: The slice copies all references but one, O(n). This is a common trap in recursive functions.
- (x) `x in seen` for a set `seen` :: The hash leads straight to the place.
- ( ) `max(counts.values())` for a dictionary `counts` :: `max` has to look at every value, O(n).

## predict: What does sort return?
```python
nums = [3, 1, 2]
result = nums.sort()
print(result, nums)
```

- (x) None [1, 2, 3] :: `sort` changes the list itself and returns None. If you need a new list, use `sorted(nums)`.
- ( ) [1, 2, 3] [1, 2, 3] :: `sort` returns nothing useful, so nobody confuses it with a copy.
- ( ) [1, 2, 3] [3, 1, 2] :: That is what `sorted(nums)` does: a new list, and the old one is unchanged.

## fix: The list that skips
All readings below zero should be removed. For `[-1, -2, 3]` one negative value remains. What happens to the positions during the loop?

- hint: After removing position 0, which value stands at position 0? Which position does the loop look at next?
- hint: Never change a list while you walk through it. Build a new one.

```python
def without_negatives(readings):
    for x in readings:
        if x < 0:
            readings.remove(x)
    return readings
```

```tests
entry = "without_negatives"
cases = [(([-1, -2, 3],), [3], "two in a row"), (([1, 2],), [1, 2]), (([],), [], "empty"), (([-1, -1, -1],), [], "all negative"), (([0, -5, 0],), [0, 0], "zero stays")]
```

```solution
def without_negatives(readings):
    return [x for x in readings if x >= 0]
```

## say: Small traps with numbers
- `-7 // 2` gives **−4**, as Python rounds down. If the task says "round towards zero", write `int(-7 / 2)`, or `-(7 // 2)` for large numbers.
- `-7 % 3` gives **2**, never a negative result for a positive divisor. That is handy for positions in a circle.
- `0.1 + 0.2 == 0.3` is **False**. Compare fractions of money in whole cents.
- Integers have no upper limit. You need no protection against overflow. In other languages you would, and it is worth saying so.
- `float("inf")` is a safe start value for a minimum, and `-float("inf")` for a maximum.

## quiz: May I use that?
The task is to return the k smallest of a million numbers. You know `heapq.nsmallest`. What do you do?

- ( ) Use it without a word, since it belongs to the standard library :: Perhaps the interviewer wants to see how a heap works. Then you have to start again.
- ( ) Avoid it, since ready-made functions count as cheating :: Good Python code uses the library. Writing your own heap costs ten minutes.
- (x) Name it with its cost and ask whether that is all right :: "`heapq.nsmallest` does this in O(n log k). May I use it, or shall I write the selection out?" One sentence settles it.

## say: Recursion has a limit
Python allows about 1,000 nested calls. A list of 100,000 elements processed recursively crashes.

Before you write a recursive function, say how deep it can get: "The depth is log n, so about 17. No problem." Or: "In the worst case the depth is n. I will write it with a stack."

`sys.setrecursionlimit(10**6)` raises the limit, but it is a stopgap. It is common in contests. In a conversation, a version with your own stack is more convincing.

Two more habits that cost nothing: use `@cache` from `functools` for repeated calls with the same arguments, and pass positions instead of slices.

## key: Readable first
`left`, `best`, `count` instead of `l`, `b`, `c`. Return early for special cases. One idea per line.

Short code impresses only if the other person understands it at first reading.

## write: The kit in use
Return groups of words that consist of the same letters. The groups appear in the order of their first word, and the words of each group in the order of the input.

Example: `["tea", "sun", "eat"]` gives `[["tea", "eat"], ["sun"]]`. Aim for six lines or fewer.

- hint: What do "tea" and "eat" have in common that can be used as a dictionary key?
- hint: `"".join(sorted(word))` is the same for both.
- hint: A dictionary keeps the order of insertion.

```python
def same_letters(words):
    pass
```

```tests
entry = "same_letters"
cases = [((["tea", "sun", "eat"],), [["tea", "eat"], ["sun"]]), (([],), [], "empty"), ((["a"],), [["a"]], "single"), ((["ab", "ba", "ab"],), [["ab", "ba", "ab"]], "repeated word"), ((["abb", "aab"],), [["abb"], ["aab"]], "same letters, other counts")]
```

```solution
from collections import defaultdict

def same_letters(words):
    groups = defaultdict(list)
    for word in words:
        groups["".join(sorted(word))].append(word)
    return list(groups.values())
```

## recall: Why does `[[0] * 3] * 2` cause trouble, and what do you write instead?
Both rows are the same list object, so a change shows up in both. Write `[[0] * 3 for _ in range(2)]`.

## recall: Name three short Python expressions that hide a loop over all elements.
`x in some_list`, slices such as `nums[1:]`, and `sum`, `max` or `count`. `list.pop(0)` and `insert(0, x)` shift every entry as well.

## recall: What do `-7 // 2` and `-7 % 3` give in Python?
−4 and 2. Python rounds down, and the remainder has the sign of the divisor.

## recall: How do you use a library function in an interview without risk?
Name it together with its running time and ask whether it is allowed, or whether you should write that part yourself.
