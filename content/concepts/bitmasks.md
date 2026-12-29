---
id: bitmasks
claim: A set of up to a few dozen items fits into one integer, and set questions become single operations.
minutes: 24
---
## say: A set that costs one number
You keep track of which of 5 lights are on. A Python set such as `{0, 2, 3}` works, but it is a separate object with a hash table, more than 200 bytes, and it cannot be a dictionary key.

Write the same information as a row of bits, light 0 on the right:

```python
#   light  4 3 2 1 0
state =  0b0_1_1_0_1     # lights 0, 2 and 3 are on
```

This is the number 13. It compares, hashes and copies like any other number.

## predict: Reading and changing the set
Bit `i` has the value `1 << i`. What does this print?

```python
state = 0b01101
state |= 1 << 1          # switch light 1 on
state &= ~(1 << 3)       # switch light 3 off
print(state, bin(state))
```

- ( ) 15 0b1111 :: That is the state after the first change. The second one removes the 8.
- (x) 7 0b111 :: 13 + 2 = 15, and 15 - 8 = 7. Lights 0, 1 and 2 are on.
- ( ) 5 0b101 :: That is 13 - 8. The first change also added light 1.

## say: The vocabulary
With `a` and `b` as sets and `i` as an item:

- is i in a: `a >> i & 1`
- add i: `a | 1 << i`
- remove i: `a & ~(1 << i)`
- toggle i: `a ^ 1 << i`
- union, intersection, difference: `a | b`, `a & b`, `a & ~b`
- a is a subset of b: `a & b == a`
- size: `a.bit_count()`
- full set of n items: `(1 << n) - 1`

In Python, `&` binds more tightly than `==`, so `a & b == a` means what it says. In Java and C++ it does not.

## quiz: A quiet trap
You want to know whether item 3 is in the set `s`. Which test is wrong?

- ( ) `s >> 3 & 1` :: Correct. It moves bit 3 to the last place and cuts off the rest.
- ( ) `s & 1 << 3` :: Correct as a truth value: it gives 8 or 0.
- (x) `s & 3` :: 3 is binary 11, so this asks for items 0 and 1. The item number and its bit value are different things.

## run: Counting is enumerating
Count from 0 to 2ⁿ - 1 in binary, and you have passed through every subset once. No recursion, no undo.

```python
items = ["Ann", "Ben", "Cem"]
n = len(items)
for mask in range(1 << n):
    group = [items[i] for i in range(n) if mask >> i & 1]
    print(format(mask, "03b"), group)
```

## key: The number is the set
Every number from 0 to 2ⁿ - 1 is exactly one subset of n items, and every subset is exactly one number.

So a list of length 2ⁿ can hold one fact about **every** subset, and the subset itself is the index.

## order: The sum of every subset
Removing the lowest set bit gives a smaller subset, whose sum is already known. So each sum costs one addition instead of n. Put the lines in order.

```python
values = [3, 5, 9]
n = len(values)
total = [0] * (1 << n)
for mask in range(1, 1 << n):
    low = mask & -mask
    i = low.bit_length() - 1
    total[mask] = total[mask ^ low] + values[i]
print(total)
```

```distract
    total[mask] = total[mask - 1] + values[i]
for mask in range(1, n):
```

## predict: Only the members
`mask & -mask` isolates the lowest set bit, and `mask & mask - 1` removes it. What is printed for 22, which is `10110`?

```python
mask = 22
seen = []
while mask:
    low = mask & -mask
    seen.append(low.bit_length() - 1)
    mask &= mask - 1
print(seen)
```

- (x) [1, 2, 4] :: The positions of the ones, from the right. The loop runs once per member, not once per bit.
- ( ) [2, 4, 16] :: These are the bit values. `bit_length() - 1` turns them into positions.
- ( ) [4, 2, 1] :: The lowest bit comes first, so the order is rising.

## watch: All subsets of a subset
Sometimes you need the subsets of a given group only. Subtracting 1 borrows through the zeros, and `& group` throws away what does not belong.

```python
group = 0b1011           # items 0, 1 and 3
sub = group
count = 0
while sub:
    count += 1
    sub = (sub - 1) & group
print(count, "non-empty subsets")
```

## quiz: Every subset of every subset
You run the loop above for every one of the 2ⁿ groups. How many steps is that in total?

- ( ) 4ⁿ :: That would be all pairs of masks. Most pairs are not nested.
- (x) 3ⁿ :: Each item has three states: outside the group, in the group only, or in the subset too.
- ( ) n · 2ⁿ :: A group with k members has 2ᵏ subsets, not k.

## fix: Which seats are free?
`free_seats(mask, n)` should list the seats from 0 to n - 1 that are **not** set in `mask`. For mask 5 and n = 4 the answer is `[1, 3]`.

- hint: Write out what `mask & i` computes for mask 5 and i = 2.
- hint: Seat number i belongs to the bit value 1 << i.

```python
def free_seats(mask, n):
    free = []
    for i in range(n):
        if not mask & i:
            free.append(i)
    return free
```

```tests
entry = "free_seats"
cases = [((5, 4), [1, 3]), ((0, 3), [0, 1, 2], "all free"), ((7, 3), [], "all taken"), ((8, 4), [0, 1, 2], "last seat"), ((2, 1), [0], "bit outside")]
```

```solution
def free_seats(mask, n):
    free = []
    for i in range(n):
        if not mask >> i & 1:
            free.append(i)
    return free
```

## write: Two words without a common letter
Return the largest value of `len(a) * len(b)` for two words that share no letter, or 0 if there is no such pair. Words contain only lowercase letters.

Turn each word into one number first. Then a pair costs one operation instead of a comparison of letters.

- hint: The letter "c" becomes bit ord("c") - ord("a").
- hint: Two words share no letter exactly when `mask_a & mask_b` is 0.
- hint: Words with the same letters have the same mask. Only the longest of them matters.

```python
def best_pair(words):
    pass
```

```tests
entry = "best_pair"
cases = [((["abcw", "baz", "foo", "bar", "xtfn", "abcdef"],), 16), ((["a", "aa", "aaa"],), 0, "always shared"), ((["ab", "cd"],), 4), (([],), 0, "empty"), ((["abc"],), 0, "single")]
```

```solution
def best_pair(words):
    longest = {}
    for word in words:
        mask = 0
        for ch in word:
            mask |= 1 << ord(ch) - ord("a")
        longest[mask] = max(longest.get(mask, 0), len(word))
    best = 0
    for a, x in longest.items():
        for b, y in longest.items():
            if not a & b:
                best = max(best, x * y)
    return best
```

## say: How far does it go?
Python integers have no fixed size, so a mask with 1,000 bits is possible, and `&` on it is still fast. As a compact set that is useful.

What does not scale is **walking through all masks**. 2²⁰ is a million, 2²⁵ is 33 million and takes many seconds in Python. For 40 items, split them into halves of 20 and combine two lists of a million.

Recursion ([[subsets-permutations]]) is better when whole branches can be cut. A loop over masks visits everything.

## recall: How does a loop over range(1 << n) visit every subset exactly once?
The binary digits of each number say which items are in. All patterns of n bits occur exactly once between 0 and 2ⁿ - 1.

## recall: What is wrong with `mask & i` as a test for item i?
It uses the item number as a bit pattern. The bit for item i has the value `1 << i`, so the test is `mask >> i & 1`.

## recall: When is a mask better than a Python set?
When there are few items with fixed numbers and you need the set as a dictionary key or list index, or you do millions of unions and intersections.

## recall: When is recursion better than a loop over all masks?
When a partial choice can be rejected early. Recursion then skips the whole subtree, while the loop still visits all 2ⁿ masks.

## recall: Why does visiting all subsets of all subsets cost 3ⁿ?
Each item is in one of three states: not in the group, in the group but not in the subset, or in both.
