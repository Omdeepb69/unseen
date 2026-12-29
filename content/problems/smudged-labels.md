---
id: smudged-labels
title: Smudged labels
level: 4
concepts: [tries, backtracking]
lookalikes: [rolling-hash, frequency, dp-strings]
tier: interview
minutes: 35
signature: class LabelBook:\n    def __init__(self):\n        pass\n\n    def add(self, label: str) -> None:\n        pass\n\n    def find(self, pattern: str) -> bool:\n        pass
tell: Many stored words are searched letter by letter, and some letters of the question are unknown.
transfer: false
related: [common-opening]
---
# Statement
A warehouse registers the label of every crate that arrives. Some crates have been in the rain, and single letters on their labels can no longer be read. The staff type a dot for each unreadable letter and want to know whether such a label was ever registered.

Implement the class `LabelBook`:

- `LabelBook()` creates an empty book.
- `add(label)` registers a label of lowercase letters.
- `find(pattern)` returns `True` if some registered label has the same length as the pattern and agrees with it in every position that is not a dot. A dot stands for exactly one letter, whichever it is.

# Constraints
- 1 ≤ length of a label or pattern ≤ 25
- At most 20,000 calls of `add` and `find` together
- Labels contain only a to z, patterns also contain dots
- Most patterns contain at most 3 dots

# Hints
1. Without dots, a set would do. What exactly does a dot destroy about a set lookup?
2. After you have matched the first three letters, which labels are still possible? Can the storage show you that group directly?
3. In a trie, a readable letter leads to one child. Where does a dot lead?
4. Keep all nodes that are still possible. For a letter, move each to its child. For a dot, replace each by all of its children.

# Coach
## Why does a set of labels not answer `find("c.t")` directly?
- ( ) A set cannot store three-letter words with equal endings :: It stores them without any trouble. The search is the difficulty.
- (x) A hash needs the complete label, and one letter is unknown :: You would have to try all 26 letters per dot: 26 lookups for one dot, 17,576 for three.
- ( ) A set keeps no order, so the labels would have to be sorted first :: Sorting helps with a known beginning. It fails if the dot comes first.

## You are at a trie node and read a dot. How does the search go on?
- (x) Into every child that exists :: The dot stands for some letter, and only existing children can still lead to a label.
- ( ) Into a child named "." :: No label contains a dot, so that child does not exist.
- ( ) Into all 26 letters, whether present or not :: Missing children lead nowhere. Trying them only costs time.

## All letters of the pattern are used up. When is the answer `True`?
- ( ) As soon as at least one node is still possible :: That shows only that some label *begins* like this. With `carton` stored, `car` would be found.
- ( ) If the node has no children :: A label may continue in another one: `car` and `carton` can both be registered.
- (x) If a node still possible marks the end of a label :: Path and end mark are both needed.

# Brute
time: O(n · L) per find
space: O(n · L)
Keep all labels in a list. For each question, compare the pattern with every label of the same length, position by position. Labels that share the wrong first letters are rejected one at a time.

```python
class LabelBook:
    def __init__(self):
        self.labels = []

    def add(self, label):
        self.labels.append(label)

    def find(self, pattern):
        for label in self.labels:
            if len(label) == len(pattern):
                for want, have in zip(pattern, label):
                    if want != "." and want != have:
                        break
                else:
                    return True
        return False
```

# Optimal
time: O(L) for add, O(L · 26ᵈ) for find with d dots
space: O(total letters)
Store the labels in a trie. `find` walks down it: a letter leads to one child, a dot tries every child. The first complete match ends the search. Without dots it costs one step per letter. The factor 26 per dot is an upper limit. In practice only existing branches count, and never more than all nodes on that level.

```python
class LabelBook:
    def __init__(self):
        self.root = {}

    def add(self, label):
        node = self.root
        for ch in label:
            node = node.setdefault(ch, {})
        node["$"] = {}                     # a label ends here

    def find(self, pattern):
        def search(node, i):
            if i == len(pattern):
                return "$" in node
            ch = pattern[i]
            if ch != ".":
                return ch in node and search(node[ch], i + 1)
            return any(search(child, i + 1)
                       for key, child in node.items() if key != "$")

        return search(self.root, 0)
```

# Idiomatic
time: O(L) for add, O(L · 26ᵈ) for find with d dots
space: O(total letters)
Walk all possible nodes forward together, one letter at a time. No recursion: the list `nodes` is the whole state. It is easy to write, but it does not stop early if the first branch already contains a match.

```python
class LabelBook:
    def __init__(self):
        self.root = {}

    def add(self, label):
        node = self.root
        for ch in label:
            node = node.setdefault(ch, {})
        node["$"] = {}

    def find(self, pattern):
        nodes = [self.root]
        for ch in pattern:
            if ch == ".":
                nodes = [child for node in nodes
                         for key, child in node.items() if key != "$"]
            else:
                nodes = [node[ch] for node in nodes if ch in node]
        return any("$" in node for node in nodes)
```

# Correctness
Claim: `search(node, i)` is true exactly when some label passes through `node` and its remaining letters match `pattern[i:]`.

At the end of the pattern nothing may remain, so a label must end here. That is what the mark says.

Otherwise the next letter of the label must exist as a child. If the pattern shows a letter, only that child can match. If it shows a dot, any child can, and trying all of them covers every label. By induction the calls on the children answer for the rest of the pattern. At the root, every label passes through, so the answer is right for the whole book.

# Wrong turns
- Returning `True` when the pattern is used up, without looking at the mark. Then `find("ca")` succeeds although only `cat` was registered.
- Following the end mark as if it were a letter. After `add("ab")`, the pattern `ab.` would reach the mark's node.
- Storing every variant with dots when a label is added. A label with 25 letters has 2²⁵ variants, more than 33 million.

# Interview
- What is the worst pattern? => Only dots, for a length that is not registered. The search visits every node down to that depth. Storing the set of existing lengths rejects most of these at once.
- What if a star may stand for any number of letters? => From the state "at the star" you may either stay and consume a letter or move on. Keep pairs (node, position) in a set so that no pair is handled twice.
- How do you remove a label? => Delete its mark. To save memory, also remove nodes on the way back up that have no children and no mark.

# Edge cases
- `find` on an empty book.
- A pattern of dots only.
- The pattern is shorter or longer than every label.
- One label is the beginning of another.

# Bug
tag: boundary
At the end of the pattern, the search reports success for any node it has reached. It accepts mere beginnings of labels. `find` asks for complete labels, so the end mark has to be checked.

```python
class LabelBook:
    def __init__(self):
        self.root = {}

    def add(self, label):
        node = self.root
        for ch in label:
            node = node.setdefault(ch, {})
        node["$"] = {}

    def find(self, pattern):
        nodes = [self.root]
        for ch in pattern:
            if ch == ".":
                nodes = [child for node in nodes
                         for key, child in node.items() if key != "$"]
            else:
                nodes = [node[ch] for node in nodes if ch in node]
        return len(nodes) > 0
```

# Tests
```tests
entry = "LabelBook"
kind = "class"
examples = [
    ((["LabelBook", "add", "add", "find", "find", "find"], [[], ["cat"], ["dog"], ["c.t"], ["..g"], ["ca"]]), [None, None, None, True, True, False], "ca is only the beginning of cat"),
    ((["LabelBook", "find", "add", "find", "find"], [[], ["."], ["a"], ["."], [".."]]), [None, False, None, True, False], "a dot stands for exactly one letter"),
]
edges = [((["LabelBook", "find"], [[], ["abc"]]), "empty-book"), ((["LabelBook", "add", "find", "find"], [[], ["ab"], ["ab."], ["a"]]), "wrong-length"), ((["LabelBook", "add", "add", "find", "find"], [[], ["car"], ["carton"], ["car"], ["cart"]]), "prefix"), ((["LabelBook", "add", "add", "find"], [[], ["aa"], ["aa"], [".."]]), "duplicates")]
def gen(rng):
    ops, params = ["LabelBook"], [[]]
    for _ in range(rng.randint(1, 12)):
        k = rng.randint(1, 3)
        if rng.random() < 0.5:
            ops.append("add")
            params.append(["".join(rng.choice("ab") for _ in range(k))])
        else:
            ops.append("find")
            params.append(["".join(rng.choice("ab.") for _ in range(k))])
    return ops, params
def big(rng, n):
    def word(): return "".join(rng.choice("abcd") for _ in range(9))
    ops, params = ["LabelBook"], [[]]
    for i in range(n):
        w = word()
        if i < n // 2:
            ops.append("add")
        else:
            ops.append("find")
            p = rng.randrange(1, 9)
            w = w[:p] + "." + w[p + 1:]
        params.append([w])
    return ops, params
sizes = [800, 2400, 7200]
```
