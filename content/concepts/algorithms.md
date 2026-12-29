---
id: algorithms
claim: A computer does exactly what the steps say, never what you meant by them.
minutes: 12
---
## say: One card at a time
A thousand cards lie face down in a row. Each has a number on it. You may turn over one card, look at it, and turn it back. You want the largest number.

A person says "I would look for a big one". That works with six cards. With a thousand you lose track, and you cannot say how you know you are finished.

Before reading on, think about what you would do with each card.

## quiz: What do you need to remember?
You have turned over 400 of the 1,000 cards. What must you keep in your head so that you can still finish correctly?

- ( ) All 400 numbers, in case one matters later :: This works, but nearly all of it is wasted. A number that already lost to a bigger one can never win.
- (x) The largest number seen so far :: Every smaller number has already lost. One number is enough, however long the row is.
- ( ) The last number you saw :: The largest could have been the second card, and you would have forgotten it.

## say: The steps, written down
Here is the whole plan, exact enough to hand to a stranger.

1. Turn over the first card. Remember its number.
2. Turn over the next card.
3. If its number is larger than the one you remember, remember the new one instead.
4. If there are cards left, go back to step 2.
5. Say the number you remember.

A plan like this is called an **algorithm**. Each step can be followed without judgement, the plan comes to an end, and the answer is right for every row of cards.

## quiz: Follow the steps by hand
The cards are 4, 9, 2, 9, 7. You start by remembering 4. How many times do you replace the number you remember?

- ( ) 2 :: That replaces 9 with the second 9. Step 3 says "larger than", and 9 is not larger than 9.
- ( ) 4 :: That counts every card after the first. Most cards change nothing.
- (x) 1 :: Only the first 9 beats the number you remember. After that, nothing is larger.

## run: Hand a step to a computer
A computer follows steps written in a programming language. This app uses **Python**.

One step you can give it is `print`. It shows whatever is inside the round brackets. Text goes between quote marks, so that Python knows where the text starts and ends.

Run it. Then change the words between the quotes and run it again.

```python
print("Hello")
```

## predict: Two steps
A list of steps for a computer is a **program**. Python starts at the top line and works down, one line at a time. What does this show?

```python
print("second")
print("first")
```

- ( ) first\nsecond :: Python does not read the words for their meaning. It only follows the order of the lines.
- ( ) second :: Both lines are steps, and every line gets its turn.
- (x) second\nfirst :: Line 1 runs, then line 2. The words inside the quotes make no difference.

## say: With quotes and without
Without quotes, Python works out what you wrote and then shows the result.

```python
print(3 + 4)    # shows 7
```

Python uses `+` to add, `-` to subtract, `*` to multiply and `/` to divide.

The part after `#` is a **comment**. Python skips it. Comments are notes for people.

## predict: Same characters, different result
What does this show?

```python
print("3 + 4")
print(3 + 4)
```

- (x) 3 + 4\n7 :: Quotes mean "show these characters as they are". Without quotes, Python does the addition first.
- ( ) 7\n7 :: The first line has quotes, so Python does not look for a sum in it.
- ( ) 3 + 4\n3 + 4 :: The second line has no quotes, so Python calculates before it shows anything.

## order: Steps in the wrong order
All the steps for making tea are here. Put them in an order that gives a hot drink.

```python
print("Fill the kettle with water")
print("Boil the water in the kettle")
print("Pour the boiled water over the tea")
print("Take the tea out after 4 minutes")
```

## fix: A step Python cannot read
This program should show two lines, `Open the door` and then `Walk in`. Python refuses to run it. Press run, read the message, and repair one line.

- hint: Compare the two lines character by character.
- hint: Text needs a quote mark at both ends.

```python
print(Open the door)
print("Walk in")
```

```tests
kind = "program"
cases = [("", "Open the door\nWalk in")]
```

```solution
print("Open the door")
print("Walk in")
```

## say: Does it work for every input?
The cards are the **input** of the plan. The number you say at the end is its **output**.

Someone shortens step 1. Instead of turning over a card, they start by remembering 0. Then they go through all the cards as before.

With 4, 9, 2 they still answer 9. It looks fine. An algorithm must be right for every allowed input, so the useful question is: which cards would make this version wrong?

## quiz: Break the shortened version
It starts by remembering 0. Which row of cards gives a wrong answer?

- ( ) 0, 3, 1 :: 3 is larger than 0, so it replaces 0, and 3 is correct.
- ( ) 8, 8, 8 :: The first 8 beats 0. The others are not larger, and 8 is correct.
- (x) -5, -2, -9 :: No card is larger than 0, so it answers 0. There is no 0 in the row. The right answer is -2.

## write: Minutes in a week
Write a program that shows two lines.

The first line is the text `Minutes in a week`. The second line is that number. A week has 7 days, a day has 24 hours, an hour has 60 minutes. Let Python do the multiplication.

- hint: You need two print lines, one with quotes and one without.
- hint: You can multiply several numbers in a row, for example 2 * 3 * 4.

```python
# Write your two steps below this line
```

```tests
kind = "program"
cases = [("", "Minutes in a week\n10080")]
```

```solution
print("Minutes in a week")
print(7 * 24 * 60)
```

## key: Exact, finite, always right
An algorithm is a list of steps where each step needs no judgement, the list comes to an end, and the answer is right for **every** allowed input.

One working example proves little. One failing example proves the steps are wrong.

## recall: To find the largest of a thousand numbers seen one at a time, what do you need to remember, and why is that enough?
Only the largest so far. Any number that is not the largest so far has already lost to another one, so it can never be the final answer.

## recall: Why is it a mistake to start "largest so far" at 0?
If every number is negative, none beats 0, so the answer is 0 although 0 is not in the input. Start with the first number instead.

## recall: What is the difference between print("2 + 2") and print(2 + 2)?
With quotes it is text, shown as written: 2 + 2. Without quotes Python calculates first and shows 4.

## recall: A plan gives the right answer on five examples. Why is it not proven to be a correct algorithm?
It must be right for every allowed input. The examples may all miss the kind of input that breaks it, such as negative numbers or equal values.
