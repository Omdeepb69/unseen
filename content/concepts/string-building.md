---
id: string-building
claim: A string cannot be changed, so every edit builds a new one. Collect the pieces first and join them once.
minutes: 16
---
## say: One letter at a time
You want to change the first letter of a word.

```python
word = "maple"
word[0] = "s"
```

Python refuses with a TypeError: strings are **immutable**. Once made, they never change. What looks like an edit, such as `word = "s" + word[1:]`, builds a new string and copies every character into it.

For one word that is nothing. Inside a loop over 100,000 pieces, it is the staircase again.

## run: Prepend against join
Both functions build the same text. Compare the growth when n doubles.

```python
import time

def by_prepending(n):
    text = ""
    for i in range(n):
        text = "ab" + text       # copies everything so far
    return text

def by_joining(n):
    parts = []
    for i in range(n):
        parts.append("ab")
    return "".join(parts)

for n in [10_000, 20_000, 40_000, 80_000]:
    row = [n]
    for build in (by_prepending, by_joining):
        start = time.perf_counter()
        build(n)
        row.append(round((time.perf_counter() - start) * 1000, 1))
    print(row)
```

## say: Where the time goes
In round i, the text already has i pieces, and all of them are copied to make the new one. Together: 1 + 2 + ... + n copies, O(n²).

`"".join(parts)` works differently. It looks at all pieces, adds up their lengths, reserves **one** block of that size, and copies each piece once: O(total length).

So the recipe has two steps. **Collect in a list, join at the end.** The list may grow at its end cheaply, as you saw in [[dynamic-arrays]].

## quiz: Is `+=` always slow?
In a test, `text += "ab"` in a simple loop turned out almost as fast as `join`. What explains it?

- ( ) Strings are mutable after all when you use `+=` :: They are not. Two names for one string would otherwise see each other's changes.
- (x) CPython extends the string in place if nothing else refers to it :: An optimisation of this one interpreter. It stops working when a second name, a list or an attribute holds the string.
- ( ) `+=` calls `join` internally :: It does not. It tries to enlarge the existing block.

## say: Do not build on luck
That optimisation depends on details you do not control. Add a line `previous = text` inside the loop and the same code becomes quadratic. Other Python implementations may not have it, and adding at the **front** never benefits.

`join` is linear by design. In an interview it also shows that you know what a string is.

## predict: What does join put where?
```python
print("-".join(["a", "b", "c"]))
```

- (x) a-b-c :: The separator goes **between** the pieces, so there is one fewer than there are pieces.
- ( ) a-b-c- :: No separator at the end. This is why join is nicer than a loop that adds "-" each time.
- ( ) -a-b-c :: The string before the dot is the glue, not a first element.

## predict: Numbers in a join
```python
print(",".join([1, 2, 3]))
```

- ( ) 1,2,3 :: That needs `",".join(map(str, [1, 2, 3]))`.
- ( ) 6 :: Join never adds numbers.
- (x) TypeError :: Join accepts strings only. Python does not guess how a number should be written.

## key: Collect, then join
Edits belong in a **list**. A list can grow, change and shrink at its end.

Turn it into a string once, when it is finished.

## fill: Shorten a run
Compress a text by writing each run of equal characters as the character and its count: `"aaabcc"` becomes `"a3b1c2"`.

- hint: `i` is the start of the run. Move `j` forward as long as the character stays the same.
- hint: The run has `j - i` characters. What does join need the number to be?

```python
def shorten(text):
    parts = []
    i = 0
    while i < len(text):
        j = i
        while j < len(text) and text[j] == ___:
            j += 1
        parts.append(text[i] + ___)
        i = ___
    return "".join(parts)
```

```tests
entry = "shorten"
cases = [(("aaabcc",), "a3b1c2"), (("",), "", "empty"), (("z",), "z1", "single"), (("aaaaaaaaaaaa",), "a12", "two digits"), (("abab",), "a1b1a1b1", "no runs")]
```

```solution
def shorten(text):
    parts = []
    i = 0
    while i < len(text):
        j = i
        while j < len(text) and text[j] == text[i]:
            j += 1
        parts.append(text[i] + str(j - i))
        i = j
    return "".join(parts)
```

## watch: Editing in a list
To change a string "in place", unpack it into a list, work there, and join. Here the letters are reversed while the punctuation stays where it is.

```python
def reverse_letters(text):
    chars = list(text)
    i, j = 0, len(chars) - 1
    while i < j:
        if not chars[i].isalpha():
            i += 1
        elif not chars[j].isalpha():
            j -= 1
        else:
            chars[i], chars[j] = chars[j], chars[i]
            i += 1
            j -= 1
    return "".join(chars)

print(reverse_letters("ab-cd!"))
```

## quiz: The cost of small steps
`text` has n characters. What does this loop cost?

```python
while text:
    handle(text[0])
    text = text[1:]
```

- (x) O(n²) :: `text[1:]` copies everything that is left, in every round: (n − 1) + (n − 2) + ... Use an index or a `for` loop.
- ( ) O(n), it visits each character once :: `handle` runs n times, but the slice copies the rest each time.
- ( ) O(n log n) :: The text loses one character per round. It is not halved.

## order: Words back to front
Build a program that reverses the order of the words. It prints "well works it".

```python
sentence = "it works well"
words = sentence.split()
result = []
for i in range(len(words) - 1, -1, -1):
    result.append(words[i])
print(" ".join(result))
```

```distract
for i in range(len(words), 0, -1):
print("".join(result))
```

## optimise: The typing log
`keys` is a list of typed characters, where `"<"` means backspace (it deletes the last character, or does nothing if there is none). Return the final text.

The version below copies the text at every key.

- hint: Which container can add and remove at the end in O(1)?
- hint: Check that there is something to delete before you delete.

```python
def typed(keys):
    text = ""
    history = []
    for k in keys:
        if k == "<":
            text = text[:-1]
        else:
            text = text + k
        history = [text]
    return text
```

```tests
entry = "typed"
cases = [((["a", "b", "<", "c"],), "ac"), ((["<", "x"],), "x", "nothing to delete"), (([],), "", "empty"), ((["a", "<", "<"],), "", "too many"), ((["h", "i"],), "hi")]
def big(rng, n): return (["abcdefgh"[i % 8] for i in range(n)] + ["<", "x"] * (n // 4),)
sizes = [40000, 160000, 480000]
```

```solution
def typed(keys):
    chars = []
    for k in keys:
        if k != "<":
            chars.append(k)
        elif chars:
            chars.pop()
    return "".join(chars)
```

## write: Shift the alphabet
Move every small letter `k` places forward in the alphabet, wrapping from z to a. Leave all other characters unchanged. `k` may be larger than 26 or negative.

- hint: `ord(ch) - ord("a")` gives 0 to 25. `chr(ord("a") + number)` goes back.
- hint: `% 26` handles wrapping, large k and negative k at once.
- hint: Collect the characters in a list or a generator and join them at the end.

```python
def shift(text, k):
    pass
```

```tests
entry = "shift"
cases = [(("abc", 2), "cde"), (("xyz", 3), "abc", "wraps"), (("hi, you", 1), "ij, zpv", "punctuation stays"), (("abc", -1), "zab", "backwards"), (("abc", 52), "abc", "two full turns"), (("", 5), "", "empty")]
```

```solution
def shift(text, k):
    parts = []
    for ch in text:
        if "a" <= ch <= "z":
            ch = chr((ord(ch) - ord("a") + k) % 26 + ord("a"))
        parts.append(ch)
    return "".join(parts)
```

## say: Choosing the right tool
- **A few fixed pieces**: an f-string, `f"{name}: {score}"`.
- **Many pieces in a loop**: a list and `join`.
- **Replacing single characters by a table**: `text.translate(table)`, one pass in C.
- **Comparing or using as a dictionary key**: strings are fine as they are. Being immutable is what makes them safe as keys.

If you only need the **length** or a count, do not build the text at all. Memory for output that nobody reads is still memory.

## recall: Why does building a string with `text = piece + text` in a loop cost O(n²)?
Strings cannot change, so every step makes a new string and copies all characters collected so far: 1 + 2 + ... + n.

## recall: Why is `"".join(parts)` linear?
It adds up the lengths first, reserves one block of the final size and copies each piece once.

## recall: `text += x` measured fast. Why should you still prefer join?
CPython can extend a string in place only while nothing else refers to it. That is an implementation detail, and a second reference makes the loop quadratic.

## recall: What does `while text: text = text[1:]` cost, and what should you write instead?
O(n²), because each slice copies the rest. Move an index or loop over the characters.

## recall: How do you make many edits to one string efficiently?
Convert it to a list of characters, edit there, and join once at the end.
