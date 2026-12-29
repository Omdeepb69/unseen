---
id: words-to-steps
claim: If you cannot solve a small case by hand and say what you tracked, you are not ready to type.
minutes: 26
---
## say: A page of words
"A cable car carries at most `limit` kilograms. Visitors stand in a queue and board in order. If the next visitor does not fit, the car leaves and that visitor starts the next one. How many rides are needed?"

You know loops, conditions and lists. Still, the blank editor gives you nothing to hold on to. What is missing is not Python. It is the work between the words and the code.

This lesson gives that work an order: **pin it down, do it by hand, name what you tracked, then translate**.

## say: Pin it down
Before any plan, answer four questions in your own words.

- What comes **in**? A list of weights in queue order, and a limit.
- What goes **out**? One number: the count of rides.
- Which **rules** are easy to miss? The order is fixed. "At most" allows exactly the limit.
- What are the **odd inputs**? Nobody in the queue. One visitor. A weight equal to the limit.

If a statement leaves one of these open, ask, or write down the choice you make.

## quiz: A question with two readings
"Return the second largest number." For `[9, 9, 4]`, what should you do before writing code?

- (x) Find out whether equal numbers count separately :: Both answers can be right. The statement or its examples must decide, and the two readings lead to different code.
- ( ) Return 9, because after sorting it is the second item :: That is one reading. The other is "the second largest different value", which is 4.
- ( ) Return 4, because 9 is already used up :: That is the other reading. Picking one silently is how you solve the wrong problem.

## say: Do it by hand
Take a case small enough for paper, but not so small that nothing happens. Limit 10, weights 4, 5, 3, 7, 2.

- 4 boards. The car holds 4.
- 5 boards. The car holds 9.
- 3 would make 12. The car leaves. A new car holds 3.
- 7 boards. The car holds 10, which is allowed.
- 2 would make 12. The car leaves. A new car holds 2.

Three rides. Now look at your own notes. They contain the program.

## quiz: What did you keep track of?
While doing it by hand you looked at one visitor at a time. What did you need to remember between visitors?

- ( ) The weights of everybody so far :: You never looked back at an earlier visitor.
- ( ) Only the number of rides :: Then you could not tell whether the next visitor still fits.
- (x) The load of the current car and the number of rides :: These two values are enough to handle any next visitor. What must survive from one round to the next is called the **state**.

## run: Comments first, code second
Write the steps as comments. Then put one or two lines of code under each. If a comment is hard to translate, it hides more than one step.

`load` and `rides` are the two values from your notes.

```python
def rides_needed(weights, limit):
    # nobody has boarded yet
    load = 0
    rides = 0
    for w in weights:
        # does not fit, or no car is open: new car
        if rides == 0 or load + w > limit:
            rides += 1
            load = 0
        # board
        load += w
    return rides

print(rides_needed([4, 5, 3, 7, 2], 10))
print(rides_needed([], 10))
```

## predict: A different starting point
Someone leaves out the special test and starts with one open car. What does this print for an empty queue and for one visitor?

```python
def rides_needed(weights, limit):
    load = 0
    rides = 1
    for w in weights:
        if load + w > limit:
            rides += 1
            load = 0
        load += w
    return rides

print(rides_needed([], 10))
print(rides_needed([4], 10))
```

- ( ) 0\n1 :: `rides` starts at 1, and with an empty queue nothing ever lowers it.
- ( ) 1\n2 :: The visitor of 4 fits into the car that is already open, so `rides` stays at 1.
- (x) 1\n1 :: It counts a car that nobody needs. The odd input from the list of four questions finds this in seconds.

## say: Phrases that point to tools
Many statements use the same few phrases. Each one suggests what to remember.

- "how many ..." → a counter that starts at 0
- "largest", "earliest", "best" → the best so far, starting with a real item
- "already", "again", "different" → a set of what you have seen
- "how often", "for each kind" → a dictionary from kind to count
- "every pair" → a loop in a loop, `j` starting after `i`
- "in a row", "consecutive" → the current run, reset when it breaks
- "until" → `while`

They are starting points. The example you did by hand decides whether they fit.

## quiz: Choose what to remember
"Given the visitors of a week in order, return the first name that comes a **second** time." What do you keep?

- (x) A set of the names seen so far :: The phrase is "comes a second time". For each name you ask: have I seen it already? The first yes is the answer.
- ( ) The previous name :: That finds the same name twice in a row. The two visits can be days apart.
- ( ) A count for every name, then the name with the highest count :: The highest count says nothing about which second visit came first.

## watch: "In a row"
The longest run of equal values. Two numbers are remembered: the length of the run that ends here, and the best one so far. Watch `run` fall back to 1.

```python
flips = ["H", "H", "T", "T", "T", "H"]
run = 0
best = 0
for i in range(len(flips)):
    if i > 0 and flips[i] == flips[i - 1]:
        run += 1
    else:
        run = 1
    best = max(best, run)
print(best)
```

## order: Rainy days in a row
Return the greatest number of consecutive days with rain. A dry day breaks the run.

```python
def wettest_run(rain):
    run = 0
    best = 0
    for mm in rain:
        if mm > 0:
            run += 1
            best = max(best, run)
        else:
            run = 0
    return best
print(wettest_run([0, 3, 1, 0, 2, 5, 4]))
```

```distract
            best = 0
    return run
```

## fix: The forgotten end
`runs("aaabb")` should return the lengths of all runs of equal letters: `[3, 2]`. It returns `[3]`. Do the example by hand and find the moment when a run is written down.

- hint: A run is recorded when a different letter arrives. Which letter arrives after the last run?
- hint: Something is still in your hand when the loop ends.
- hint: What should happen for an empty text?

```python
def runs(text):
    out = []
    length = 0
    for i in range(len(text)):
        if i > 0 and text[i] != text[i - 1]:
            out.append(length)
            length = 0
        length += 1
    return out
```

```tests
entry = "runs"
cases = [(("aaabb",), [3, 2]), (("a",), [1], "one letter"), (("",), [], "empty"), (("abab",), [1, 1, 1, 1], "always changing"), (("zzzz",), [4], "one run")]
```

```solution
def runs(text):
    out = []
    length = 0
    for i in range(len(text)):
        if i > 0 and text[i] != text[i - 1]:
            out.append(length)
            length = 0
        length += 1
    if length > 0:
        out.append(length)
    return out
```

## write: The reading room
A library logs its door. Each entry is a string: `"in Ann"` when Ann walks in, `"out Ann"` when she leaves. The scanner is unreliable: somebody already inside may be logged as `in` again, and somebody who is not inside may be logged as `out`. Such entries change nothing.

Return the **greatest number of people** who were inside at the same time.

Work through `["in Ann", "in Bo", "in Ann", "out Bo", "in Cem"]` on paper first. The answer is 2.

- hint: What do you need to know when "in Ann" arrives? Which container answers that at once?
- hint: The state is the set of people inside, plus the best size so far.
- hint: `split()` cuts an entry into the action and the name. `discard` removes from a set and does nothing if the item is missing.

```python
def busiest(log):
    # what do I remember between entries?
    pass
```

```tests
entry = "busiest"
cases = [((["in Ann", "in Bo", "in Ann", "out Bo", "in Cem"],), 2), (([],), 0, "empty log"), ((["out Ann"],), 0, "left without entering"), ((["in Ann", "in Ann", "in Ann"],), 1, "scanned three times"), ((["in A", "in B", "in C", "out A", "out B"],), 3, "greatest is not at the end")]
```

```solution
def busiest(log):
    inside = set()
    best = 0
    for entry in log:
        action, name = entry.split()
        if action == "in":
            inside.add(name)
        else:
            inside.discard(name)
        best = max(best, len(inside))
    return best
```

## key: The notes are the program
Solve a small case on paper and watch yourself. What you wrote down between two items is the **state**. What you did with each item is the **loop body**. What you checked at the end goes **after the loop**.

## recall: Which four questions do you answer before planning a solution?
What comes in, what goes out, which rules are easy to miss, and which odd inputs are allowed (empty, one item, equal values, exactly on the limit).

## recall: How do you find out which variables a loop needs?
Solve a small case by hand and note what you had to remember from one item to the next. Exactly that is the state.

## recall: A loop records a group when the next group starts. What is the typical bug?
The last group is never recorded, because nothing follows it. Record it after the loop, and check that an empty input still works.

## recall: "The longest run in a row": which two values do you keep, and when do you reset one?
The length of the run that ends at the current item, and the best length so far. The current run goes back when the condition breaks. The best never does.

## recall: Why should the hand-made example not be too small?
With one or two items most rules never come into play. Choose a case in which something is rejected, reset or tied, so that the hard step really happens.
