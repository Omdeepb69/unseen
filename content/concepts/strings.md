---
id: strings
claim: A string is a row of characters you can read by position but never change in place.
minutes: 24
---
## say: Does it read the same backwards?
"level" reads the same from both ends. "lever" does not. You can see that for five letters. For a line with 10,000 characters you need steps.

One plan: compare the first character with the last, the second with the second to last, and so on until you meet in the middle.

For that you must be able to ask for a character **by position**. You already know how, from [[lists]].

## run: A string has positions
Indexes, negative indexes, slices, `len` and `in` all work as they do for lists. For strings, `in` can also look for a piece of several characters.

```python
word = "lantern"
print(word[0])
print(word[-1])
print(word[1:4])
print(len(word))
print("tern" in word)
```

## predict: Changing one letter
What does this print?

```python
word = "cat"
word[0] = "b"
print(word)
```

- ( ) bat :: This works for a list. A string refuses it.
- ( ) cat :: Python does not ignore the line. It stops there with an error.
- (x) TypeError :: A string cannot be changed after it is made. It is **immutable**.

## say: Make a new one
You cannot repair a string, but you can build another and tie the name to it:

```python
word = "cat"
word = "b" + word[1:]    # "bat"
```

This has a benefit. Two names can share a string and nobody can change it behind the other's back. The surprise you saw with shared lists cannot happen.

It also has a price. Every `+` creates a new string and copies the characters into it.

## predict: A call that seems to do nothing
What does this print?

```python
name = "ada"
name.upper()
print(name)
```

- (x) ada :: `upper` built a new string, "ADA", and nobody kept it. Write `name = name.upper()`.
- ( ) ADA :: That would mean the string itself had changed, and strings never do.
- ( ) None :: `name.upper()` returns a string, and `name` was not reassigned at all.

## run: Useful string methods
A function called with a dot after a value is a **method**. Each of these returns something new and leaves `s` alone.

`find` gives the index of the first match, or -1 if there is none.

```python
s = "  Room 42 "
print(s.strip())
print(s.lower())
print(s.replace("4", "7"))
print(s.count(" "))
print(s.find("4"), s.find("x"))
print("42".isdigit(), "Room".isalpha())
```

## run: Splitting and joining
`split()` cuts a line at its spaces and returns a list of words. `" ".join(words)` glues a list of strings together, with that separator between them.

`split(",")` cuts at every comma instead. This is also how you read several numbers from one line: split, then convert each part with `int`.

```python
line = "tea milk sugar"
words = line.split()
print(words)
print(words[1])
print(" + ".join(words))
print("4,8,15".split(","))
```

## predict: Two spaces
There are two spaces between a and b. What does this print?

```python
line = "a  b"
print(len(line.split()))
print(len(line.split(" ")))
```

- ( ) 2\n2 :: `split(" ")` cuts at every single space. Between the two spaces lies an empty string, and it is kept.
- (x) 2\n3 :: Without an argument, a run of spaces counts as one gap. With `" "` you get "a", "" and "b".
- ( ) 3\n3 :: `split()` never returns empty strings.

## run: Letters are numbers
The computer stores each character as a number. `ord` gives the number, `chr` goes back.

The letters a to z have consecutive numbers, and so have A to Z and 0 to 9. So `ord(ch) - ord("a")` is a letter's place in the alphabet, starting at 0.

Strings are compared by these numbers. All capitals come before all small letters.

```python
print(ord("a"), ord("b"), ord("A"))
print(chr(100))
print(ord("d") - ord("a"))
print("apple" < "banana")
print("Zebra" < "apple")
```

## watch: From both ends
`left` starts at the front, `right` at the back. They move towards each other while the characters match. Change the word to "lever" and step again.

```python
word = "level"
left = 0
right = len(word) - 1
same = True
while left < right:
    if word[left] != word[right]:
        same = False
        break
    left += 1
    right -= 1
print(same)
```

## run: Backwards in one step
A slice can have a third part, the step. `s[::2]` takes every second character. `s[::-1]` walks from the end to the front.

`word == word[::-1]` answers the same question as the loop above. It builds a full reversed copy, while the loop can stop at the first difference.

```python
word = "lantern"
print(word[::2])
print(word[::-1])
print("level" == "level"[::-1])
```

## order: Collect, then join
Take the first letter of each word and build an abbreviation in capitals. Collecting pieces in a list and joining once at the end avoids copying a growing string again and again.

```python
title = "random access memory"
letters = []
for word in title.split():
    letters.append(word[0].upper())
print("".join(letters))
```

```distract
    letters.append(word[0]).upper()
for word in title:
```

## fill: A secret shift
Replace each small letter by the one `k` places later. After z it starts again at a. Leave every other character alone. The input is the text on one line and `k` on the next.

For `xyz a` and 2 the output is `zab c`.

- hint: `place` should run from 0 for a to 25 for z.
- hint: After adding k, the remainder after dividing by 26 brings you back to 0 to 25.

```python
text = input()
k = int(input())
out = []
for ch in text:
    if "a" <= ch <= "z":
        place = ord(ch) - ___
        moved = (place + k) % ___
        out.append(chr(moved + ord("a")))
    else:
        out.append(ch)
print("".join(out))
```

```tests
kind = "program"
cases = [("xyz a\n2", "zab c"), ("hello\n0", "hello", "no shift"), ("abc\n26", "abc", "once around"), ("a1-b2\n1", "b1-c2", "other characters")]
```

```solution
text = input()
k = int(input())
out = []
for ch in text:
    if "a" <= ch <= "z":
        place = ord(ch) - ord("a")
        moved = (place + k) % 26
        out.append(chr(moved + ord("a")))
    else:
        out.append(ch)
print("".join(out))
```

## write: The longest word
The input is one line of words separated by spaces, at least one word. Print the longest word. If several share the greatest length, print the first of them.

- hint: Cut the line into a list of words first.
- hint: Keep the best word so far. Which comparison leaves the earlier word in place on a tie?

```python
line = input()
```

```tests
kind = "program"
cases = [("the small lantern shines", "lantern"), ("one", "one", "one word"), ("red blue pink", "blue", "a tie"), ("a  bb   c", "bb", "extra spaces")]
```

```solution
line = input()
best = ""
for word in line.split():
    if len(word) > len(best):
        best = word
print(best)
```

## key: Read by position, rebuild to change
A string never changes. Every method, slice and `+` gives you a **new** string, and it is lost unless you keep it.

To build a long one, collect the pieces in a list and join them once.

## recall: Why does s.replace("a", "b") on its own line change nothing?
Strings are immutable. The method returns a new string, and here nobody keeps it. Write `s = s.replace("a", "b")`.

## recall: What is the difference between split() and split(" ")?
`split()` treats any run of white space as one gap and never returns empty strings. `split(" ")` cuts at each single space, so double spaces give empty strings.

## recall: Why collect characters in a list and join, instead of s += ch in a long loop?
Every `+` may copy the whole string so far. For n characters that can add up to about n²/2 copied characters. Appending and joining once copies each one a small, fixed number of times.

## recall: How do you turn a small letter into its place in the alphabet, 0 to 25?
`ord(ch) - ord("a")`. It works because a to z have consecutive numbers. `chr(place + ord("a"))` goes back.

## recall: Checking a palindrome with two positions or with s == s[::-1]: what is the trade-off?
Both are correct. The slice is shorter to write but copies the whole string. Two positions need no copy and stop at the first mismatch.
