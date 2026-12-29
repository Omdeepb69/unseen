---
id: aho-corasick
claim: When a match breaks, fall back to the longest suffix that still begins some keyword.
minutes: 28
---
## say: A thousand words, one text
A mail filter has 1,000 banned words and a message of 100,000 letters. Searching the message once per word reads it 1,000 times.

A trie of all the words is better ([[tries]]): from each position, walk down while letters fit. But every start position begins from the root again. If the longest word has 50 letters, up to 50 letters are re-read per position.

You have seen this waste before. [[kmp]] removed it for one word. Can the same trick work for a whole trie?

## say: Honest expectations
This almost never comes up in interviews. If someone asks for many keywords in one text, a trie walked from every position is a good answer, and naming Aho-Corasick is a bonus.

It is used for real work: word filters, virus signatures, scanning logs for thousands of patterns. In contests it also appears as a state machine for counting strings that avoid certain words.

## predict: What is still useful?
The keywords are `he`, `she`, `hers`, `his`. The text so far ends in `she`. Which shorter ending of it is also the beginning of a keyword?

```python
words = ["he", "she", "hers", "his"]
starts = {w[:k] for w in words for k in range(len(w) + 1)}

read = "she"
for cut in range(1, len(read) + 1):
    if read[cut:] in starts:
        print(repr(read[cut:]))
        break
```

- ( ) 'e' :: `e` is an ending of `she`, but no keyword begins with `e`.
- (x) 'he' :: `he` begins `he` and `hers`. If the next letter is `r`, you are on your way to `hers` without re-reading.
- ( ) '' :: The empty string always qualifies, but the search takes the longest ending first.

## say: Failure links
Each trie node stands for the letters on the path to it, which is the beginning of some keyword. Give every node a **failure link**: to the node for its longest proper suffix that is also in the trie.

For KMP the trie is a single chain, and the failure link is the failure table. Nothing else changes:

- If the current node has a child for the letter, go there.
- Otherwise follow the failure link and try again.
- At the root with no child, stay at the root.

## say: Computing the links
Take a node `v` that hangs from parent `u` by the letter `c`. Its proper suffixes that end in `c` are suffixes of `u` with `c` added.

So look at the failure node of `u`. Does it have a child `c`? Then that child is the link of `v`. If not, go to the failure node of that node, and so on, until one has a child `c` or the root is reached.

This is KMP's build step. It needs the links of `u` and of nodes with shorter words. In which order must the trie be visited?

## quiz: The build order
Which order guarantees that every link you need is ready?

- ( ) Depth first, one keyword at a time :: The link of `sh` points into the branch of `h`. Depth first may not have reached that branch yet.
- (x) Breadth first, level by level :: A failure link always points to a shorter word, so to a higher level. Levels above are finished.
- ( ) Any order, links are independent :: Each link is found by following earlier links.

## watch: Building the automaton
`kids[u]` maps a letter to a child, `fail[u]` is the link. The nodes are numbered in the order of creation. Watch the link of `she` land on `he`.

```python
from collections import deque

def build(words):
    kids, fail = [{}], [0]
    for w in words:                    # plain trie
        u = 0
        for c in w:
            if c not in kids[u]:
                kids[u][c] = len(kids)
                kids.append({})
                fail.append(0)
            u = kids[u][c]
    queue = deque(kids[0].values())    # level 1 fails to root
    while queue:
        u = queue.popleft()
        for c, v in kids[u].items():
            f = fail[u]
            while f and c not in kids[f]:
                f = fail[f]
            fail[v] = kids[f].get(c, 0)
            queue.append(v)
    return kids, fail

print(build(["he", "she"]))
```

## say: Words inside words
The text letters `she` lead to the node `she`. But `he` ends at the same letter, and no trie walk stands on the node `he`.

All words that end here are suffixes of what the current node stands for. The chain of failure links lists those suffixes from long to short. So a node reports its own word **and** everything its failure node reports.

Following the chain at every letter can be slow. Prepare it during the build: when `fail[v]` is known, copy or add the results of that node to `v`. Breadth-first order makes sure they are complete.

## quiz: Is it linear?
One text letter can cause many failure steps. Why is the walk still O(n) for a text of n letters?

- (x) Each letter goes down at most one level, each failure goes up at least one :: You cannot go up more often than you went down. This is the counting argument from KMP.
- ( ) The trie is at most 26 levels deep :: Its depth is the length of the longest keyword. 26 limits the children of a node.
- ( ) Failure links always lead to the root :: Then the walk would forget useful letters, and `hers` would be missed in `shers`.

## key: The invariant
After each letter, the current node is the longest ending of the text read so far that begins some keyword.

Every keyword that ends at this letter is a suffix of that node, so the failure chain reaches it.

## fix: The hidden words
This should count all occurrences of all keywords, overlapping ones included. For the words `he` and `she` in `she` it returns 1 instead of 2.

- hint: Which node are you on after reading "she", and what is stored there?
- hint: `hits[v]` should be the number of keywords that end at v. Shorter ones end there too.
- hint: Add `hits[fail[v]]` to `hits[v]` once the link is known.

```python
from collections import deque

def count_hits(words, text):
    kids, fail, hits = [{}], [0], [0]
    for w in words:
        u = 0
        for c in w:
            if c not in kids[u]:
                kids[u][c] = len(kids)
                kids.append({})
                fail.append(0)
                hits.append(0)
            u = kids[u][c]
        hits[u] += 1
    queue = deque(kids[0].values())
    while queue:
        u = queue.popleft()
        for c, v in kids[u].items():
            f = fail[u]
            while f and c not in kids[f]:
                f = fail[f]
            fail[v] = kids[f].get(c, 0)
            queue.append(v)
    total = u = 0
    for c in text:
        while u and c not in kids[u]:
            u = fail[u]
        u = kids[u].get(c, 0)
        total += hits[u]
    return total
```

```tests
entry = "count_hits"
cases = [((["he", "she"], "she"), 2, "word inside a word"), ((["he", "she", "hers", "his"], "ushers"), 3), ((["a", "aa", "aaa"], "aaaa"), 9, "nested"), ((["x"], "abc"), 0, "none"), ((["ab"], ""), 0, "empty text")]
```

```solution
from collections import deque

def count_hits(words, text):
    kids, fail, hits = [{}], [0], [0]
    for w in words:
        u = 0
        for c in w:
            if c not in kids[u]:
                kids[u][c] = len(kids)
                kids.append({})
                fail.append(0)
                hits.append(0)
            u = kids[u][c]
        hits[u] += 1
    queue = deque(kids[0].values())
    while queue:
        u = queue.popleft()
        for c, v in kids[u].items():
            f = fail[u]
            while f and c not in kids[f]:
                f = fail[f]
            fail[v] = kids[f].get(c, 0)
            hits[v] += hits[fail[v]]
            queue.append(v)
    total = u = 0
    for c in text:
        while u and c not in kids[u]:
            u = fail[u]
        u = kids[u].get(c, 0)
        total += hits[u]
    return total
```

## write: Black out the words
Return `text` with every letter that belongs to an occurrence of a keyword replaced by `*`. Occurrences may overlap: with `["aba"]`, the text `xababax` becomes `x*****x`.

At each position, which of the words ending there do you need to know about?

- hint: Only the longest word ending at position i matters. It covers everything shorter ones cover.
- hint: Store that length per node. If the node is not a word itself, take the length from its failure node.
- hint: Then walk the text from right to left, carrying how many more letters are covered.

```python
def black_out(words, text):
    pass
```

```tests
entry = "black_out"
cases = [((["aba"], "xababax"), "x*****x", "overlapping"), ((["he", "she"], "ushers"), "u***rs"), ((["cat"], "dog"), "dog", "none"), ((["b", "abcd"], "abce"), "a*ce", "word inside a failed word"), ((["a"], ""), "", "empty")]
def big(rng, n): return (["a" * k + "b" for k in range(1, 151)] + ["a" * 150 + "c"], "a" * n)
sizes = [5000, 20000, 60000]
```

```solution
from collections import deque

def black_out(words, text):
    kids, fail, longest = [{}], [0], [0]
    for w in words:
        u = 0
        for c in w:
            if c not in kids[u]:
                kids[u][c] = len(kids)
                kids.append({})
                fail.append(0)
                longest.append(0)
            u = kids[u][c]
        longest[u] = len(w)
    queue = deque(kids[0].values())
    while queue:
        u = queue.popleft()
        for c, v in kids[u].items():
            f = fail[u]
            while f and c not in kids[f]:
                f = fail[f]
            fail[v] = kids[f].get(c, 0)
            longest[v] = longest[v] or longest[fail[v]]
            queue.append(v)
    ends, u = [], 0
    for c in text:
        while u and c not in kids[u]:
            u = fail[u]
        u = kids[u].get(c, 0)
        ends.append(longest[u])
    out, cover = list(text), 0
    for i in range(len(text) - 1, -1, -1):
        cover = max(cover - 1, ends[i])
        if cover > 0:
            out[i] = "*"
    return "".join(out)
```

## say: What to use in Python
- **Few words**: call `text.find` for each. It runs in C, and 20 passes over the text are faster than one pass in Python.
- **Whole words only**: split the text and look each word up in a set. That is the usual interview version.
- **One yes or no**: `re.search("|".join(map(re.escape, words)), text)` is short, but it tries the alternatives one by one, so it slows down with many words.
- **Thousands of words, all occurrences**: the automaton. Its running time depends on the text and the total length of the words, not on their number times the text.

If memory allows, store the final target for every node and letter, so that the search loop has no inner `while`.

## recall: What does a node's failure link point to?
To the node of the longest proper suffix of its letters that is also the beginning of some keyword. For a single keyword it is KMP's failure table.

## recall: Why are the failure links built breadth first?
A link points to a shorter word, so to a level closer to the root. Level by level, every link that is followed during the build is already final.

## recall: Why must a node also report the words of its failure node?
Several keywords can end at the same letter. The shorter ones are suffixes of the current node, and only the failure chain leads to them.

## recall: What is the cost of finding all occurrences, and why does the number of words not multiply the text?
O(total word length + text length + number of matches). One walk goes through the text and stands on the longest useful suffix, which stands for all words at once.
