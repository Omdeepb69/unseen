---
id: tries
claim: Words that begin alike can share their beginning. In a trie the path spells the key, so the node need not store it.
minutes: 24
---
## say: The question a set cannot answer
A phone keyboard knows 100,000 words. You have typed `car`. Which words can still follow?

A set answers "is `car` a word?" at once. But it scatters words by hash, so `car`, `cart` and `carton` lie in unrelated places. To find all words starting with `car`, you must test all 100,000. After the next letter, you do it again.

The words share their beginning. The storage should share it too.

## say: Share the beginnings
Build a tree in which every link is labelled with one letter. The root stands for the empty text. To store `cat`, follow `c`, then `a`, then `t`, and create what is missing.

Storing `car` afterwards reuses `c` and `a`, and adds only `r`. Every node stands for the text you spell on the way to it. The node itself does not have to store that text.

This tree is called a **trie**. In Python the shortest version is a dictionary inside a dictionary: each key is a letter, each value the next level.

## predict: How many nodes?
Each inner dictionary created is one node. How many are created for these three words?

```python
root, created = {}, 0
for word in ["car", "cart", "cat"]:
    node = root
    for ch in word:
        if ch not in node:
            node[ch] = {}
            created += 1
        node = node[ch]
print(created)
```

- ( ) 10 :: That is the number of letters. It ignores that `ca` and `car` are shared.
- (x) 5 :: c, a, r for the first word, then t below r, then another t below a.
- ( ) 4 :: There are four different letters, but `t` occurs at two places in the tree. A node is a place, not a letter.

## watch: Storing words
Watch `node` move down. The key `"$"` marks that a word ends here.

```python
def insert(root, word):
    node = root
    for ch in word:
        node = node.setdefault(ch, {})   # reuse or create
    node["$"] = True                     # a word ends here

root = {}
insert(root, "to")
insert(root, "ton")
print(root)
```

## quiz: Why mark the end?
You store only `ton`, without any end marker. Then someone asks whether `to` is a word. What does the trie say?

- ( ) No, because `to` was never inserted :: The trie cannot know that. It has nodes for `t` and `o`, created for `ton`.
- (x) Yes, wrongly, because the path t, o exists :: Every prefix of a stored word has a path. Only a mark tells real words from beginnings.
- ( ) It raises a KeyError at the letter o :: The letter is there. It was created on the way to `n`.

## key: Path and mark
**The path is the key.** Reaching a node means: some stored word begins with this text.

**The mark is the word.** A set mark means: a stored word ends exactly here.

Searching for a word needs both. Searching for a prefix needs only the path.

## order: Is it a stored word?
Put the lines in order.

```python
def contains(root, word):
    node = root
    for ch in word:
        if ch not in node:
            return False
        node = node[ch]
    return "$" in node
trie = {"t": {"o": {"$": True, "n": {"$": True}}}}
print(contains(trie, "to"), contains(trie, "t"))
```

```distract
        node = root[ch]
    return True
```

## quiz: Is a trie faster than a set?
You only ever ask whether a complete word of length L is stored, out of n words. How do they compare?

- ( ) The trie is faster: O(log n) against O(n) :: A set lookup is not O(n). It hashes the word, which takes O(L), and then needs O(1) steps on average.
- ( ) The set is O(1) and the trie O(n · L) :: The trie never looks at other words. It follows one path of L letters.
- (x) Both are O(L), but the set is quicker :: Hashing reads all L letters too, but in fast C code. The trie does L separate dictionary lookups. Use a trie for questions about prefixes.

## say: What a node costs
A trie in Python is hungry. An empty dictionary takes 64 bytes, and one with a single entry about 184. A million nodes made of small dictionaries need well over 100 MB.

Two alternatives:

- A list of 26 children per node. It has fast access, but costs 264 bytes per node even if one child exists.
- No trie at all: a **sorted list** of words. All words with one prefix stand next to each other, and `bisect_left` finds the first of them in about log₂ n comparisons. For a fixed word list this is compact and hard to beat.

The trie earns its memory when words are added over time, or when you walk letter by letter along many words **at once**, for example while searching a board of letters.

## run: The sorted list alternative
Find the words that begin with a prefix without building a trie. Try a prefix that nobody uses.

```python
from bisect import bisect_left

words = sorted(["car", "cart", "cat", "dog", "care"])

def with_prefix(prefix):
    i = bisect_left(words, prefix)
    out = []
    while i < len(words) and words[i].startswith(prefix):
        out.append(words[i])
        i += 1
    return out

print(with_prefix("car"))
print(with_prefix("x"))
```

## fix: A beginning is not a word
`count_known` should count how many of the queries are stored **words**. It counts some beginnings as well. Repair it.

- hint: The query "ca" is counted although only "cat" and "car" are stored. What did the loop prove about "ca"?
- hint: `for ... else` runs the `else` part if the loop was not left by `break`. That is the moment to look at the mark.

```python
def count_known(words, queries):
    root = {}
    for word in words:
        node = root
        for ch in word:
            node = node.setdefault(ch, {})
        node["$"] = True
    known = 0
    for q in queries:
        node = root
        for ch in q:
            if ch not in node:
                break
            node = node[ch]
        else:
            known += 1
    return known
```

```tests
entry = "count_known"
cases = [((["cat", "car"], ["ca", "cat", "cart"]), 1, "a beginning"), ((["a"], ["a", "a", "b"]), 2, "asked twice"), (([], ["a"]), 0, "no words"), ((["abc", "ab"], ["ab", "abc", "a"]), 2, "word inside a word")]
```

```solution
def count_known(words, queries):
    root = {}
    for word in words:
        node = root
        for ch in word:
            node = node.setdefault(ch, {})
        node["$"] = True
    known = 0
    for q in queries:
        node = root
        for ch in q:
            if ch not in node:
                break
            node = node[ch]
        else:
            known += "$" in node
    return known
```

## fill: How many begin like this?
For each prefix, return how many of the words begin with it. Walking the whole subtree each time would be slow. Instead, let every node count the words that pass through it.

- hint: Every word that begins with a prefix passes through that prefix's node, exactly once.
- hint: Raise the count at each node you enter while inserting.
- hint: If the path of a prefix breaks off, no word begins with it.

```python
class Node:
    def __init__(self):
        self.next = {}
        self.count = 0

def prefix_counts(words, prefixes):
    root = Node()
    for word in words:
        node = root
        for ch in word:
            if ch not in node.next:
                node.next[ch] = ___
            node = node.next[ch]
            node.count += ___
    out = []
    for p in prefixes:
        node = root
        for ch in p:
            node = node.next.get(ch)
            if node is None:
                break
        out.append(node.count if node else ___)
    return out
```

```tests
entry = "prefix_counts"
cases = [((["car", "cart", "cat", "dog"], ["ca", "car", "d", "x"]), [3, 2, 1, 0]), ((["a", "a"], ["a", "ab"]), [2, 0], "same word twice"), (([], ["q"]), [0], "no words")]
```

```solution
class Node:
    def __init__(self):
        self.next = {}
        self.count = 0

def prefix_counts(words, prefixes):
    root = Node()
    for word in words:
        node = root
        for ch in word:
            if ch not in node.next:
                node.next[ch] = Node()
            node = node.next[ch]
            node.count += 1
    out = []
    for p in prefixes:
        node = root
        for ch in p:
            node = node.next.get(ch)
            if node is None:
                break
        out.append(node.count if node else 0)
    return out
```

## write: Shorten by the shortest root
You get a list of roots and a list of words. Replace each word by the **shortest** root it begins with. Words without a root stay as they are. Return the new list.

With 30,000 roots, testing every root for every word is too slow.

- hint: Store the roots in a trie. Then walk along the word itself.
- hint: The first end mark you meet on the way is the shortest root.
- hint: If the path breaks off before any mark, keep the word.

```python
def shorten(roots, words):
    pass
```

```tests
entry = "shorten"
cases = [((["cat", "ca", "rat"], ["cattle", "rattled", "dog"]), ["ca", "rat", "dog"]), (([], ["one"]), ["one"], "no roots"), ((["abc"], ["ab", "abc", "abcd"]), ["ab", "abc", "abc"], "word shorter than the root"), ((["a", "a"], []), [], "no words")]
def big(rng, n):
    def word(k): return "".join(rng.choice("abcdefgh") for _ in range(k))
    return ([word(8) for _ in range(n)], [word(12) for _ in range(n)])
sizes = [1000, 3000, 9000]
```

```solution
def shorten(roots, words):
    trie = {}
    for r in roots:
        node = trie
        for ch in r:
            node = node.setdefault(ch, {})
        node["$"] = True
    out = []
    for w in words:
        node = trie
        result = w
        for i, ch in enumerate(w):
            if ch not in node:
                break
            node = node[ch]
            if "$" in node:
                result = w[:i + 1]
                break
        out.append(result)
    return out
```

## say: Where a trie does not help
A trie answers questions about **beginnings**. It is blind to the rest:

- "Which words **end** in `ing`?" Store the words reversed.
- "Which words **contain** `art`?" The shared part starts anywhere. That needs other tools, such as [[rolling-hash]] or [[aho-corasick]].
- "Which words differ by one letter?" A trie works, but the search must branch, so it can visit far more than L nodes.

Also check the alphabet. If the texts can contain `$`, the end marker needs to be something that is never a letter, for example a separate field in a node class.

## recall: What does it mean when a path exists in a trie, and what does it not mean?
Some stored word begins with that text. It does not mean that the text itself is a stored word. That needs an end mark on the last node.

## recall: When is a trie the wrong choice compared with a set?
When you only test complete words. Both read all L letters, but the set does it in fast C code and uses far less memory.

## recall: How do you count the words with a given prefix in O(length of the prefix)?
Keep a counter in every node and raise it for each word that passes during insertion. Then walk to the prefix's node and read the counter.

## recall: Name a structure that answers prefix questions without a trie, and say when it is enough.
A sorted list with bisect. Words sharing a prefix are neighbours. It is enough when the word list is fixed, or changes rarely.

## recall: Finding the shortest stored root of a word: why can you stop at the first end mark?
Walking down spells ever longer beginnings of the word. The first mark you meet therefore belongs to the shortest root.
