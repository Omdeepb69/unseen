---
id: frequency
claim: If you keep asking "have I seen this?", stop searching and start remembering.
minutes: 26
---
## say: Searching for what you already saw
A cloakroom has a list of tag numbers. Two tags should add up to 100. The direct method takes each tag and scans the rest for its partner.

```python
tags = [31, 78, 40, 22, 69]
# 31: scan for 69 ... 78: scan for 22 ...
```

Every scan reads the same list again, with a different question in mind. With 100,000 tags that is about 5,000,000,000 comparisons to answer 100,000 yes/no questions.

A set or a dictionary answers each of those questions in about one step ([[hash-tables]]). The skill is choosing **what to store as the key**.

## quiz: Choosing the question
You are standing at tag `x`, moving left to right. What single question tells you whether `x` completes a pair adding to 100?

- ( ) Is x smaller than 50? :: Two 60s cannot pair, but 31 and 69 can. Size alone decides nothing about a partner.
- (x) Have I already passed the number 100 − x? :: One exact value is needed, so one lookup is enough. That value is called the complement.
- ( ) Which of the earlier tags is closest to x? :: Closeness needs order, which a hash table does not keep. And it is not what was asked.

## watch: One pass, one lookup
Step through and watch `seen` fill up. Notice that the lookup comes **before** the store.

```python
def find_pair(tags, total):
    seen = {}                    # value -> index
    for i, x in enumerate(tags):
        need = total - x
        if need in seen:         # look back
            return [seen[need], i]
        seen[x] = i              # then remember
    return []

print(find_pair([31, 78, 40, 22, 69], 100))
```

## predict: Swap the two steps
This version stores first and looks afterwards. There is one tag, 50, and the total is 100.

```python
def has_pair(tags, total):
    seen = set()
    for x in tags:
        seen.add(x)
        if total - x in seen:
            return True
    return False

print(has_pair([50, 7], 100))
```

- ( ) False :: That is the right answer to the question, but not what this code does. It finds the 50 it stored one line earlier.
- (x) True :: The tag was paired with itself. Looking before storing makes "earlier" mean strictly earlier.
- ( ) KeyError :: `in` on a set never raises. Only `d[key]` on a missing key does.

## key: What the table holds
Before step i, the table describes exactly the items **before** i, and nothing else.

So every pair (earlier, later) is examined exactly once: when its later member arrives. Not twice, and never an item with itself.

## say: From "seen" to "how many"
A set answers yes or no. A **counter** answers how many. Python has one ready.

```python
from collections import Counter
c = Counter("banana")   # {'a': 3, 'n': 2, 'b': 1}
c["z"]                  # 0, no KeyError
c.most_common(1)        # [('a', 3)]
```

Two sequences are rearrangements of each other exactly when their counters are equal. That test is O(n). Sorting both would also work, at O(n log n).

If the keys are small integers or 26 letters, a plain list of counts does the same job with less overhead.

## order: Count the pairs, not only one
Now count **all** pairs with a given sum, duplicates included. For `[5, 5, 5]` and total 10 there are three pairs.

```python
from collections import defaultdict
def count_pairs(nums, total):
    seen = defaultdict(int)
    pairs = 0
    for x in nums:
        pairs += seen[total - x]
        seen[x] += 1
    return pairs
print(count_pairs([5, 5, 5], 10))
```

```distract
        pairs += 1
        seen[x] = 1
```

## say: Group by what stays the same
Another use: put things that are "the same in some sense" into one bucket. The key must be something that all members share and no outsider has.

- Words that are rearrangements of each other: the sorted letters, `"".join(sorted(word))`
- Points on the same diagonal of a grid: `row - col`
- Numbers with the same remainder: `x % k`

The key has to be **hashable**, so use a tuple or string, not a list.

## quiz: Pick the key
You want to group words with the same pattern of repeats: "egg" with "add", "paper" with "title". Which key works?

- ( ) The sorted letters :: "egg" gives "egg" and "add" gives "add". Different keys for words that belong together.
- ( ) The length and the number of distinct letters :: "aab" and "abb" both give (3, 2), but their patterns differ.
- (x) For each letter, the index where it first appeared :: "egg" and "add" both give (0, 1, 1), and "abb" too. "aab" gives (0, 0, 2).

## fix: The first letter that never repeats
Return the index of the first character that occurs exactly once, or −1. It passes on short words, then someone tries `"aabb"`.

- hint: What does the last line return when the loop finds nothing?
- hint: The loop is fine. "Not found" needs its own answer.

```python
from collections import Counter

def first_unique(s):
    count = Counter(s)
    answer = 0
    for i, ch in enumerate(s):
        if count[ch] == 1:
            answer = i
            break
    return answer
```

```tests
entry = "first_unique"
cases = [(("stats",), 2), (("aabb",), -1, "none"), (("",), -1, "empty"), (("z",), 0, "single"), (("level",), 2)]
```

```solution
from collections import Counter

def first_unique(s):
    count = Counter(s)
    for i, ch in enumerate(s):
        if count[ch] == 1:
            return i
    return -1
```

## lab: hash
Insert keys until two of them collide, and count the looks a lookup needs. Then use the button that sends four keys to one slot. This is what "O(1) on average" is averaging over.

## write: Group the rearrangements
Return the words grouped so that each group holds words that are rearrangements of each other. Groups and words may come in any order.

Decide on the key first. Then the code is four lines.

- hint: Two words belong together when they have the same letters the same number of times.
- hint: Use `defaultdict(list)` and append each word to the bucket of its key.
- hint: `tuple(sorted(word))` is hashable. `sorted(word)` on its own is a list and is not.

```python
from collections import defaultdict

def group_words(words):
    pass
```

```tests
entry = "group_words"
compare = "unordered-deep"
cases = [((["stop", "arm", "pots", "ram", "ink"],), [["stop", "pots"], ["arm", "ram"], ["ink"]]), (([],), [], "empty"), ((["", ""],), [["", ""]], "empty words"), ((["ab", "aab"],), [["ab"], ["aab"]], "same letters, different counts")]
def big(rng, n): return (["".join(rng.choice("abcde") for _ in range(5)) for _ in range(n)],)
sizes = [2000, 6000, 18000]
```

```solution
from collections import defaultdict

def group_words(words):
    groups = defaultdict(list)
    for w in words:
        groups[tuple(sorted(w))].append(w)
    return list(groups.values())
```

## quiz: Where remembering stops helping
Which question can a dictionary of values **not** answer quickly?

- ( ) How many times has 40 appeared? :: One lookup in a counter.
- ( ) Where was 40 last seen? :: Store the index as the value and overwrite it each time.
- (x) What is the smallest value above 40? :: Hashing scatters neighbours on purpose. This needs order: a sorted list or a search tree.

## say: Before you reach for it
Ask: does my inner loop search for an **exact** value, or count equal things? Then a table removes it, and O(n²) becomes O(n) time for O(n) memory.

If the inner loop looks for "nearest", "next larger" or "at most", equality is not the question. Sort, or keep something ordered.

If the condition is about a contiguous stretch, the table is often half of the answer. The other half is a window ([[sliding-window]]) or a running total ([[prefix-sums]]).

## recall: In the one-pass pair search, why look up the complement before storing the current item?
So the table holds only strictly earlier items. Storing first lets an item pair with itself, for example 50 with total 100.

## recall: How do you choose a dictionary key for grouping?
It must be equal for all members of a group, different for everything else, and hashable. For rearranged words: the sorted letters or the letter counts as a tuple.

## recall: Why does counting pairs add `seen[total - x]` instead of 1?
Every earlier copy of the complement forms its own pair with the current item, so duplicates each count.

## recall: When does a hash table fail where a sorted structure works?
When the question is about order: nearest, next larger, smallest above x, or everything in a range. Hashing keeps no order between keys.

## recall: What do you pay for turning an O(n²) search into O(n) with a dictionary?
O(n) extra memory, keys that must be hashable, and an average-case rather than guaranteed cost per lookup.
