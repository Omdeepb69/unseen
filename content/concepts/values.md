---
id: values
claim: A name points at one value at a time, and = moves the name without changing the value.
minutes: 20
---
## say: The number you typed three times
A shop program shows a price, the price of two, and the price with 5 off.

```python
print(19)
print(19 * 2)
print(19 - 5)
```

Tomorrow the price becomes 23. You must find and change three places. If you miss one, the program is quietly wrong.

It would be better to write the number once and refer to it.

## run: Give the value a name
`price = 19` ties the name `price` to the value 19. After that, `price` stands for 19. Names have no quotes.

Run it, then change the price in the one place where it is written.

```python
price = 19
print(price)
print(price * 2)
print(price - 5)
```

## say: What = does
In school, `=` states that two things are equal. In Python it is an instruction with two steps:

1. Work out the value on the **right**.
2. Tie the name on the **left** to that value.

That is why this line makes sense:

```python
price = price + 4
```

Python takes the current price, adds 4, and ties the name to the result. The old value is forgotten. A name tied to a value like this is called a **variable**.

## watch: A name moves
Step through line by line and watch which value each name holds. Look closely at `old` after the last line.

```python
price = 19
old = price
price = price + 4
print(old)
print(price)
```

## predict: Are two names linked?
What does this print?

```python
a = 5
b = a
a = 9
print(b)
```

- (x) 5 :: Line 2 ties `b` to 5. Line 3 moves only the name `a`.
- ( ) 9 :: This treats `b = a` as a permanent link. It copies nothing and links nothing: it ties `b` to the value `a` had at that moment.
- ( ) a :: Without quotes, `a` is a name. Python looks up its value.

## say: Kinds of value
Every value has a **type**. The type decides what you can do with it.

- `int`: whole numbers, such as `7` or `-2`
- `float`: numbers with a decimal point, such as `2.5`
- `str`: text, called a **string**, such as `"seven"`

`"7"` and `7` look alike and are different. The first is a character on a page. The second is a quantity.

`+` between numbers adds. `+` between strings joins them end to end.

## predict: Joining or adding
What does this print?

```python
print("7" + "7")
```

- ( ) 14 :: The quotes make these strings, so there is no quantity to add.
- (x) 77 :: Between strings, + joins the characters.
- ( ) TypeError :: That happens when you mix the types, as in `"7" + 7`. Two strings are fine.

## run: Three ways to divide
You have 17 biscuits and 5 plates. There are three different questions, and Python has a symbol for each.

- `/` exact division, always a float
- `//` how many whole times it fits
- `%` what is left over, called the **remainder**

Try 20 biscuits, then 4 biscuits.

```python
biscuits = 17
plates = 5
print(biscuits / plates)
print(biscuits // plates)
print(biscuits % plates)
```

## predict: When it divides evenly
What does this print?

```python
print(10 / 2)
```

- ( ) 5 :: The amount is right, but `/` gives a float even when nothing is left over. This matters later, because Python refuses a float as a position.
- ( ) 0 :: That is `10 % 2`, the remainder.
- (x) 5.0 :: `/` always produces a float. Use `//` when you want the whole number 5.

## run: Decimals are slightly off
Python stores a float in a fixed number of binary digits, and 0.1 does not fit exactly. It is the same problem as writing one third as 0.333.

`==` asks whether two values are equal. `abs` removes a minus sign, so the last line asks: is the distance tiny?

```python
total = 0.1 + 0.2
print(total)
print(total == 0.3)
print(abs(total - 0.3) < 0.000001)
```

## run: Asking for a value
So far every value sits inside the program. `input()` reads one line that somebody types. It always gives a **string**, even if they type digits.

`int(...)` turns a string of digits into a whole number. In this app, typed lines go into the Input box.

```python
text = input()
age = int(text)
print(age + 1)
```

```stdin
34
```

## run: Values inside a sentence
Put an `f` before the opening quote, and Python replaces every `{name}` with its value. This is called an **f-string**.

`print` can also take several values with commas between them. It puts a space between each.

```python
item = "lamp"
price = 19
print(f"One {item} costs {price} coins")
print(f"Two cost {price * 2}")
print(item, price)
```

## order: Swap two values
`left` holds 3 and `right` holds 8. Exchange them. One of the lines below is a trap: ask what would be forgotten.

```python
left = 3
right = 8
keep = left
left = right
right = keep
print(left, right)
```

```distract
right = left
```

## fix: The sum that joins
The program reads two whole numbers, one per line, and should print their sum. For 2 and 5 it prints 25.

- hint: What type does `input()` give you?
- hint: Convert each line to a number before adding.

```python
first = input()
second = input()
print(first + second)
```

```tests
kind = "program"
cases = [("2\n5", "7"), ("10\n-4", "6", "a negative number"), ("0\n0", "0")]
```

```solution
first = int(input())
second = int(input())
print(first + second)
```

## write: Minutes to hours
The input is one whole number: the length of a film in minutes. Print it as hours and minutes in exactly this form:

`2 h 15 min`

For 135 the answer is the line above. For 60 it is `1 h 0 min`.

- hint: One hour is 60 minutes. How many whole times does 60 fit, and what is left?
- hint: `//` gives the hours, `%` gives the minutes. An f-string puts them into the sentence.

```python
total = int(input())
```

```tests
kind = "program"
cases = [("135", "2 h 15 min"), ("60", "1 h 0 min", "nothing left over"), ("45", "0 h 45 min", "less than an hour"), ("0", "0 h 0 min", "zero")]
```

```solution
total = int(input())
hours = total // 60
minutes = total % 60
print(f"{hours} h {minutes} min")
```

## key: Right side first
`name = expression` works out the right side completely, then ties the name to the result.

Other names that held the old value keep it. If nobody holds the old value, it is gone.

## recall: After b = a, you write a = 9. What happens to b, and why?
Nothing. `b = a` tied `b` to the value `a` had at that moment. A later `=` moves only the name on its left side.

## recall: Why does swapping two variables with a = b then b = a fail?
After `a = b` the old value of `a` is forgotten, so both names hold the same value. Save the old value under a third name first.

## recall: What is the difference between 17 / 5, 17 // 5 and 17 % 5?
`/` gives 3.4 (exact division, always a float). `//` gives 3 (whole times it fits). `%` gives 2 (what is left over).

## recall: A program adds two typed numbers and 2 and 5 give 25. What went wrong?
`input()` returns strings, and `+` joins strings. Convert each one with `int()` before adding.

## recall: Why should you not test floats with ==?
Most decimals cannot be stored exactly, so 0.1 + 0.2 is not equal to 0.3. Test whether the distance is tiny, or work in whole units such as cents.
