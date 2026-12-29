---
id: iv-traps
claim: A familiar problem with one word changed is a new problem. Find that word before you trust your memory.
minutes: 18
---
## say: The danger of knowing
You have practised 200 problems. The statement begins, and after ten words you recognise it. Relief. You type the solution you know.

At minute 30 it turns out that the values can be negative this time. Your method does not work with that.

Beginners do not have this problem, because they have to read to the end. This lesson is about mistakes that need **preparation** in order to happen.

## say: One word, another method
Small words decide which method is correct:

- **substring** (contiguous) or **subsequence** (gaps allowed)
- **positive** numbers or **any** numbers
- **longest**, **number of**, or **all** solutions
- **at most** k, **exactly** k, **at least** k
- **sorted** or not, **distinct** or not
- **positions** or **values** as the result
- may an element be used **once** or **as often as you like**

When you recognise a problem, go through these words and say what applies here. Only then say: "This resembles a problem that I know. The difference is ..."

## quiz: Spot the difference
You know this one: "Longest contiguous stretch with sum at most k, all numbers positive." The solution moves two positions, `left` and `right`, forward only. Now the statement reads: "... sum at most k. The numbers are daily gains and losses." What follows?

- ( ) Nothing, a sum stays a sum :: The method relies on the sum growing with each additional element. With losses it can shrink.
- (x) The old method can miss the best stretch :: `left` gives up a start for good as soon as the sum is too large. A later loss could have made that start legal again.
- ( ) The task has no solution with losses :: It has one, for example by comparing all stretches. Only the shortcut has been lost.

## say: You know the problem
**Interviewer:** You get a list of numbers and a target ...

You have solved exactly this problem last week. What do you say?

**You:** To be honest, I have solved a very similar problem recently. I can explain and write the solution, or we can take another one, as you prefer.

Sometimes they will change the problem. Sometimes they will say: "Go ahead, and explain why it works."

If you hide it, you have to act out how you find the idea. Few people do that convincingly, and a question about the *why* exposes it. Honesty costs you a problem at most. Playacting costs trust.

## fix: Used twice
Return the positions of two **different** elements whose sum is `target`, the smaller position first. If there is no such pair, return `None`. The function finds a pair for `[3, 1]` and 6, although there is none.

- hint: Follow `[3, 1]` with target 6. Which position does the dictionary give for the partner of 3?
- hint: At the moment you ask, only elements *before* the current one may be in the dictionary.

```python
def pair(nums, target):
    place = {}
    for i, x in enumerate(nums):
        place[x] = i
        if target - x in place:
            return (place[target - x], i)
    return None
```

```tests
entry = "pair"
cases = [(([3, 1], 6), None, "an element with itself"), (([3, 3], 6), (0, 1), "equal values, two places"), (([2, 7, 5], 12), (1, 2)), (([], 0), None, "empty"), (([0, 4], 0), None, "zero")]
```

```solution
def pair(nums, target):
    place = {}
    for i, x in enumerate(nums):
        if target - x in place:
            return (place[target - x], i)
        place[x] = i
    return None
```

## say: Traps in behaviour
- **Coding too early.** Two minutes of planning feel like lost time. Rewriting costs ten.
- **Jumping between ideas.** After each jump the old idea looks better again. Write down two ideas, compare their costs, and decide once.
- **Special cases first.** Eight lines of checks before the first useful line. Write the main path, then look at which cases it already covers.
- **Defending instead of checking.** "That should work" is not an argument. An example is.
- **Too clever too early.** The advanced structure you learned yesterday is tempting. Ask whether a dictionary would do.

## predict: The first day has no day before
The task: "Count the days that were warmer than the day before." What does this version print?

```python
def warmer_days(temps):
    count = 0
    for i in range(len(temps)):
        if temps[i] > temps[i - 1]:
            count += 1
    return count

print(warmer_days([8, 5, 7, 6]))
```

- ( ) 1 :: That is the correct answer to the task: only the 7 is warmer than its predecessor. The code counts one more.
- (x) 2 :: For i = 0 it compares with `temps[-1]`, the last day: 8 > 6. Python raises no error. With `[5, 5, 7, 9]` the result happens to be right, so the usual quick test does not show it.
- ( ) IndexError :: In many languages, position −1 is an error. In Python it is the last element, and the mistake stays silent.

## key: Read, then recognise
Recognising is a **hypothesis**, not an answer.

Test it with one sentence: "The known method needs ... Is that the case here?"

## quiz: The silent interviewer
You explain your approach. The interviewer looks at their screen, types, and says nothing. What do you make of it?

- ( ) The approach must be wrong, so I change it :: You are reading a judgement into silence. Without a reason you would give up something that may be right.
- (x) Probably nothing, so I go on and ask at the next step :: They may be taking notes. "I would write this now. Does that suit you?" The question brings you information instead of guesses.
- ( ) They are not interested, so explanations are pointless :: Those very explanations are what is being typed.

## quiz: Perfect on paper
You have solved 300 problems in this app. In a practice interview you still fail at a medium one. What is the most likely gap?

- ( ) Too few problems, so another 200 are needed :: If 300 were not enough, more of the same will hardly help.
- ( ) Too little talent for algorithms :: You solved 300 problems. The ability is there, but not yet under these conditions.
- (x) Practice under interview conditions :: So far you had no clock, no listener, and you knew the topic in advance. In the interview nobody tells you the chapter. Mix the topics, speak aloud, and set a clock.

## say: The minute before you code
Before the first line, answer four questions. That takes one minute:

1. Which word in the statement would break my method if it were different?
2. What is my result for my own example?
3. What does the method need, and is it given here?
4. Which input will I use to test it afterwards?

If you hesitate at the third question, take a small example that breaks the condition: a negative number, a repeated value, an unsorted list. Two minutes on paper are cheaper than discovering it in minute 30.

## recall: Why is recognising a problem dangerous?
You stop reading and use the known solution, although one condition differs. Treat it as a hypothesis and check what the method needs.

## recall: Which words in a statement most often decide the method?
Contiguous or with gaps, positive or any numbers, at most or exactly k, sorted or distinct, positions or values, longest or number of, and whether an element may be reused.

## recall: What do you say if you already know the problem?
Say so openly, and offer to explain and write the solution or to take another one. Pretending to discover it costs trust.

## recall: You solve problems at home but fail in interviews. What do you change?
The conditions, not the amount: mixed topics, a clock, speaking aloud, and a person listening.
