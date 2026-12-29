---
id: trie
title: Trie
group: Strings
when: Many words are searched by their beginning, or several words must be followed letter by letter at the same time.
concepts: [tries, strings]
tier: interview
time: O(L) per insert or lookup of a word of length L
space: O(total letters)
---
# Signals
- "Starts with", "autocomplete", "prefix"
- "Shortest root of a word", "split the text into known words"
- Wildcards inside a pattern
- Many words searched in one grid of letters
- Largest XOR of two numbers: the bits are the letters

# Reasoning
A hash set needs the whole word before it can say anything. If you test every beginning of every word, shared beginnings are read again and again. A trie stores each shared beginning once. Walking one letter further narrows down the group of possible words, and when a branch is missing, all words behind it are excluded at once.

# Invariant
After reading the first i letters, the current node represents exactly the stored words that begin with these letters. If there is no node, there is no such word.

# Python
```python
class Trie:
    def __init__(self):
        self.next = {}            # letter -> Trie
        self.end = False          # a word stops here
        self.count = 0            # words passing through

    def insert(self, word):
        node = self
        for ch in word:
            node = node.next.setdefault(ch, Trie())
            node.count += 1
        node.end = True

    def _walk(self, text):
        node = self
        for ch in text:
            node = node.next.get(ch)
            if node is None:
                return None
        return node

    def contains(self, word):
        node = self._walk(word)
        return node is not None and node.end

    def with_prefix(self, prefix):       # how many words
        node = self._walk(prefix)
        return node.count if node else 0

    def shortest_root(self, word):       # or None
        node = self
        for i, ch in enumerate(word):
            node = node.next.get(ch)
            if node is None:
                return None
            if node.end:
                return word[:i + 1]
        return None
```

# Java
```java
static class Trie {
    final Trie[] next = new Trie[26];
    boolean end;
    int count;

    void insert(String word) {
        Trie node = this;
        for (char ch : word.toCharArray()) {
            int c = ch - 'a';
            if (node.next[c] == null) node.next[c] = new Trie();
            node = node.next[c];
            node.count++;
        }
        node.end = true;
    }

    private Trie walk(String text) {
        Trie node = this;
        for (int i = 0; i < text.length() && node != null; i++)
            node = node.next[text.charAt(i) - 'a'];
        return node;
    }

    boolean contains(String word) {
        Trie node = walk(word);
        return node != null && node.end;
    }

    int withPrefix(String prefix) {
        Trie node = walk(prefix);
        return node == null ? 0 : node.count;
    }

    String shortestRoot(String word) {
        Trie node = this;
        for (int i = 0; i < word.length(); i++) {
            node = node.next[word.charAt(i) - 'a'];
            if (node == null) return null;
            if (node.end) return word.substring(0, i + 1);
        }
        return null;
    }
}
```

# C++
```cpp
struct Trie {
    array<unique_ptr<Trie>, 26> next;
    bool end = false;
    int count = 0;

    void insert(const string& word) {
        Trie* node = this;
        for (char ch : word) {
            auto& slot = node->next[ch - 'a'];
            if (!slot) slot = make_unique<Trie>();
            node = slot.get();
            node->count++;
        }
        node->end = true;
    }

    const Trie* walk(const string& text) const {
        const Trie* node = this;
        for (char ch : text) {
            node = node->next[ch - 'a'].get();
            if (!node) return nullptr;
        }
        return node;
    }

    bool contains(const string& word) const {
        const Trie* node = walk(word);
        return node && node->end;
    }

    int withPrefix(const string& prefix) const {
        const Trie* node = walk(prefix);
        return node ? node->count : 0;
    }

    optional<string> shortestRoot(const string& word) const {
        const Trie* node = this;
        for (size_t i = 0; i < word.size(); i++) {
            node = node->next[word[i] - 'a'].get();
            if (!node) return nullopt;
            if (node->end) return word.substr(0, i + 1);
        }
        return nullopt;
    }
};
```

# Check
```python
t = Trie()
for w in ["car", "cart", "cat", "do"]:
    t.insert(w)
assert t.contains("car") and not t.contains("ca")
assert not t.contains("carts") and not t.contains("")
assert t.with_prefix("ca") == 3 and t.with_prefix("x") == 0
assert t.shortest_root("carton") == "car"
assert t.shortest_root("cow") is None
```

# Variations
- **Short version**: nested dictionaries with `node = node.setdefault(ch, {})` and a marker key.
- **Wildcard**: keep a list of all nodes that are still possible, or branch recursively.
- **Grid search**: walk grid and trie together, and remove words that have been found.
- **Suffixes**: insert reversed words.
- **Bits**: 30 levels with children 0 and 1. For the largest XOR, take the opposite bit whenever it exists.

# Mistakes
- Forgetting the end mark, so every beginning passes as a word.
- Counting the same word twice in `count` when it is inserted again, if the words should be distinct.
- Creating nodes while *searching*, for example with a `defaultdict`.
- Using `"$"` as a marker when texts can contain it.

# Edge cases
- The empty word: decide whether it may be stored
- One word is the beginning of another
- Letters outside a to z when children are kept in an array of 26

# Fails when
- Only complete words are looked up. A set is quicker and much smaller.
- The word list is fixed. A sorted list with bisect answers prefix questions with less memory.
- The shared part may begin anywhere in the word. Use hashing or a suffix structure.
