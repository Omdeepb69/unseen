---
id: backtracking
claim: Search every possibility with one shared notebook: write a choice, explore it, erase it, try the next.
minutes: 28
---
## say: Sixty-four guesses for five answers
You want every correct way to write 3 pairs of brackets, such as `(()())`. One idea: build all strings of 6 characters from `(` and `)`, and keep the correct ones.

That makes 2⁶ = 64 strings, and 5 of them are correct. For 10 pairs it is 1,048,576 strings for 16,796 answers.

Where exactly is the work wasted?

## predict: Doomed from the first character
How many of the 64 strings begin with `)` and are lost before the second character?

```python
from itertools import product

lost = 0
for s in product("()", repeat=3 * 2):
    if s[0] == ")":
        lost += 1
print(lost)
```

- (x) 32 :: Half of all strings. One look at the first character could have dismissed them all together.
- ( ) 1 :: It is one bad first character, but 2⁵ strings share it. Each is built and checked separately.
- ( ) 59 :: That is the number of all wrong strings, 64 - 5. Some of them fail later.

## say: Build, and turn back early
So do not check finished strings. Build them one character at a time and ask before each step: **can this beginning still become an answer?**

- You may write `(` while fewer than n of them have been used.
- You may write `)` only if it closes something.

When nothing more is possible, go back to the last place with another option. A solver of mazes does the same: walk, meet a wall, return to the last crossing.

## watch: Choose, explore, undo
There is only one list, `path`. Watch it grow and shrink. After each call returns, it looks exactly as it did before the call.

```python
def brackets(n):
    found, path = [], []

    def go(opened, closed):
        if closed == n:
            found.append("".join(path))
            return
        if opened < n:
            path.append("(")          # choose
            go(opened + 1, closed)    # explore
            path.pop()                # undo
        if closed < opened:
            path.append(")")
            go(opened, closed + 1)
            path.pop()

    go(0, 0)
    return found

print(brackets(2))
```

## key: The promise of every call
A call leaves the shared state **exactly as it found it**.

If that holds, the loop above it can try its next option without knowing what happened below. Every change before the recursive call needs its mirror image after it.

## predict: The empty answers
This should collect all subsets of `[1, 2]`. What does it print?

```python
found, path = [], []

def go(i):
    if i == 3:
        found.append(path)
        return
    path.append(i)
    go(i + 1)
    path.pop()
    go(i + 1)

go(1)
print(found)
```

- ( ) [[1, 2], [1], [2], []] :: That is the intention. But `path` is one list, and it keeps changing after it was stored.
- (x) [[], [], [], []] :: The same list was stored four times, and at the end it is empty. Store a copy: `path[:]`.
- ( ) [[1, 2]] :: The function reaches the end four times, once for each subset.

## order: The general shape
Every number from 1 to `top` may be used once, and the total must be exactly `goal`. Put the lines in order. The `start` value prevents 1 + 4 and 4 + 1 from both appearing.

```python
def sums(top, goal):
    found, path = [], []
    def go(start, left):
        if left == 0:
            found.append(path[:])
            return
        for x in range(start, min(top, left) + 1):
            path.append(x)
            go(x + 1, left - x)
            path.pop()
    go(1, goal)
    return found
print(sums(5, 6))
```

```distract
            found.append(path)
            go(start + 1, left - x)
```

## quiz: Where should the test go?
You place items one after another, and a rule can be broken by the newest item. When do you check it?

- ( ) At the end, when all items are placed :: Correct, but every continuation of a broken beginning is built first.
- ( ) After the recursive call returns :: By then the whole subtree has been searched.
- (x) Before the recursive call, on the newest item only :: A broken beginning is cut at once, and the older items were already checked.

## run: What pruning is worth
The first counter checks finished strings, the second cuts bad beginnings. Try other values of `n`, but stay below 11.

```python
def calls(n, prune):
    count = 0

    def go(opened, closed):
        nonlocal count
        count += 1
        if opened + closed == 2 * n:
            return
        if not prune or opened < n:
            go(opened + 1, closed)
        if not prune or closed < opened:
            go(opened, closed + 1)

    go(0, 0)
    return count

for n in (2, 4, 6, 8):
    print(n, calls(n, False), calls(n, True))
```

## say: The same answer twice
Take all subsets of `[1, 1, 2]`. The two ones look alike, so `[1, 2]` is found twice: once with the first 1 and once with the second.

Do not filter at the end. Decide which copy may speak first. Sort the list, so that equal values are neighbours. In one loop, that is for **one position** of the answer, use each value only once.

Going one level deeper with the second 1 is allowed. That is how `[1, 1]` arises.

## fix: Too few subsets
This should return every different subset of `nums` once. For `[1, 1, 2]` it never finds `[1, 1]`. The rule that skips copies is too strict.

- hint: The rule should skip a copy only if the same value was already tried in this same loop.
- hint: On the level that starts at index 1, is index 1 a repetition or the first option?
- hint: Compare `i` with `start`, not with 0.

```python
def subsets(nums):
    nums = sorted(nums)
    found, path = [], []

    def go(start):
        found.append(path[:])
        for i in range(start, len(nums)):
            if i > 0 and nums[i] == nums[i - 1]:
                continue
            path.append(nums[i])
            go(i + 1)
            path.pop()

    go(0)
    return found
```

```tests
entry = "subsets"
compare = "unordered"
cases = [(([1, 1, 2],), [[], [1], [1, 1], [1, 1, 2], [1, 2], [2]]), (([3, 3],), [[], [3], [3, 3]], "all equal"), (([],), [[]], "empty"), (([2, 1],), [[], [1], [1, 2], [2]], "no copies")]
```

```solution
def subsets(nums):
    nums = sorted(nums)
    found, path = [], []

    def go(start):
        found.append(path[:])
        for i in range(start, len(nums)):
            if i > start and nums[i] == nums[i - 1]:
                continue
            path.append(nums[i])
            go(i + 1)
            path.pop()

    go(0)
    return found
```

## write: Cut the string into addresses
A device code consists of exactly 4 numbers from 0 to 255 joined by dots, and no number has a leading zero (`0` itself is fine). Somebody removed the dots. Return all codes that could have been meant, in any order.

For `"25525511135"` the answer is `["255.255.11.135", "255.255.111.35"]`.

- hint: A choice is the length of the next number: 1, 2 or 3 digits.
- hint: The state is the position in the string and the parts chosen so far. You are done with 4 parts and no digits left.
- hint: Cut early: a part with a leading zero or above 255 can be dismissed before the recursive call.

```python
def codes(digits):
    found, parts = [], []

    def go(i):
        pass

    go(0)
    return found
```

```tests
entry = "codes"
compare = "unordered"
cases = [(("25525511135",), ["255.255.11.135", "255.255.111.35"]), (("0000",), ["0.0.0.0"], "zeros"), (("123",), [], "too short"), (("1111111111111",), [], "too long"), (("101023",), ["1.0.10.23", "1.0.102.3", "10.1.0.23", "10.10.2.3", "101.0.2.3"], "leading zeros")]
```

```solution
def codes(digits):
    found, parts = [], []

    def go(i):
        if len(parts) == 4:
            if i == len(digits):
                found.append(".".join(parts))
            return
        for size in (1, 2, 3):
            part = digits[i:i + size]
            if len(part) < size or int(part) > 255:
                break
            if size > 1 and part[0] == "0":
                break
            parts.append(part)
            go(i + size)
            parts.pop()

    go(0)
    return found
```

## say: What it costs, and when to leave it
With b options per step and depth d there are up to bᵈ paths. Pruning removes branches, but it rarely changes that growth. So backtracking fits when n is about 20 or less, or when the answer itself is a long list.

If you only need a **number** or a best value, and different paths lead to the same remaining problem, you solve the same thing again and again. Then remember results instead: [[memoization]].

## recall: What are the three steps in the loop of a backtracking function?
Choose: change the shared state. Explore: call yourself. Undo: reverse the change exactly, so that the next option starts from the same state.

## recall: Why must you store `path[:]` and not `path`?
There is only one list, and it keeps changing. Storing it stores a reference, so all results show its final state, usually empty.

## recall: How do you avoid duplicate results when the input has equal values?
Sort, and in one loop skip a value that equals the one before it: `i > start and nums[i] == nums[i - 1]`. Comparing with `start` still allows the copy on a deeper level.

## recall: Why check a constraint before the recursive call and not at the end?
A broken beginning cuts off its whole subtree at once. At the end you would have built every continuation of it.

## recall: When should you replace backtracking by memoization?
When you need a count or a best value rather than all solutions, and different choices lead to the same remaining problem.
