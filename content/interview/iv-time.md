---
id: iv-time
claim: Plan 45 minutes from the end. If testing is to get its share, you must start writing by minute 17.
minutes: 16
---
## say: Where the time goes
Many sessions end like this: the code is finished in minute 44, nobody has tested it, and there is a mistake in the third line.

The time was not wasted at the end. It was lost at the beginning, in twelve minutes of silent searching, without anybody noticing. A task of 45 minutes feels long until minute 25.

So you need a plan with fixed marks, made beforehand. During the interview you only compare: where am I, and where should I be?

## say: The plan
- **0 to 5: understand.** Say the task back, ask questions, agree on an example.
- **5 to 15: find an approach.** Brute force with its cost by minute 8. Then the waste and a better idea.
- **15 to 17: agree.** Three sentences about the plan, the running time, then: "Shall I write that?"
- **17 to 32: write.** The main path first, special cases afterwards.
- **32 to 40: test.** Trace one normal and two difficult cases by hand. Repair what you find.
- **40 to 45: talk.** Final running time, possible improvements, your own questions.

If introductions take five minutes, everything moves back by five, and you cut the approach phase and not the test.

## key: Work backwards
Testing takes 8 minutes, writing 15. Together with the final talk, that makes 28.

45 − 28 = **17**. Whatever approach you have at minute 17 is the one you write.

## say: Five checkpoints
At each mark, ask yourself one question:

- **Minute 5**: Could I state the expected result for my own example?
- **Minute 10**: Have I stated a slow solution and its cost?
- **Minute 17**: Am I writing the first line?
- **Minute 32**: Is the main path finished from start to end?
- **Minute 40**: Have I traced at least one difficult case?

If the answer is no, change something **now**. Do not hope to catch up. Put a clock where you can see it without searching, and say at the beginning that you will look at it from time to time.

## quiz: Minute 17, only the brute force
You have an O(n²) solution for n up to 5,000. You feel that something faster exists, but you have no concrete idea. What now?

- ( ) Go on searching, since a fast solution is worth more :: Perhaps you find it at minute 25. Then there are seven minutes for writing and none for testing.
- (x) Write it, and name the improvement :: 5,000 squared is 25,000,000 steps, a few seconds in Python. Say so openly. Working code opens the door to a conversation about improvements.
- ( ) Write a half-understood fast version and hope for a hint :: Code without a clear idea tends to need repairs until the end.

## run: Your own plan
Not every session has 45 minutes. This program scales the plan. Try 30 and 60. Notice that the fixed parts, understanding and testing, are hardly cut.

```python
def plan(total, intro=0):
    test, talk, understand = 8, 5, 5
    if total < 40:
        test, talk, understand = 6, 3, 4
    rest = total - intro - test - talk - understand
    write = round(rest * 0.55)
    parts = [("introductions", intro), ("understand", understand),
             ("approach", rest - write), ("write", write),
             ("test", test), ("talk", talk)]
    start = 0
    for name, minutes in parts:
        if minutes:
            print(f"{start:2} to {start + minutes:2}  {name}")
            start += minutes

plan(45)
```

## quiz: Minute 30, half the code
The main path is not finished yet. You have spent the last six minutes on a special case. What do you do first?

- ( ) Finish the special case, since you are in the middle of it :: The special case is of no use without the main path. Nothing runs so far.
- ( ) Type faster and skip the explanations :: Speed produces mistakes, and you lose your listener as well.
- (x) Leave a note and finish the main path :: `# TODO: equal values`, plus the sentence "I will come back to that". Then you have something that can be tested.

## say: Announce the cut
You will have to give something up at some point. Say it instead of letting it happen:

"I have about ten minutes left. I would like to finish the main path and test it, and only describe the case with repeated values. Is that all right with you?"

This sentence shows that you see the clock, set priorities and ask others for their view. The interviewer can also contradict you: "The repeated values are the part I am interested in." Then you know where the remaining minutes belong.

What you cut, in this order:

1. Elegance: shorter names, helper functions, compact expressions
2. Rare special cases, named but not written
3. The faster approach, described but not written

You **never** cut the trace of one example.

## quiz: Finished at minute 25
Code and test are done, and everything is right. There are 20 minutes left. What is the best use?

- ( ) Wait until the interviewer says something :: You leave the initiative to them, although you have something to contribute.
- (x) State running time and limits, and offer a next step :: "It takes O(n) time and memory. If the data did not fit into memory, I would have to change something. Shall we look at that?" Now you decide where the conversation goes.
- ( ) Keep polishing names and layout until the time is up :: Two minutes of tidying are fine. Twenty show nothing new.

## say: Two tasks in 45 minutes
Some interviews contain two smaller tasks. Ask at the start: "Is there one task today, or are there several?"

With two of them, each gets about 20 minutes: 3 to understand, 5 for the approach, 8 to write, 4 to test. If you are still on the first at minute 22, say: "I would write down the state of things here and go to the second one, if that suits you."

Practise with a clock from the start. At first it is enough to note the time at which each phase ended. Most people find that their approach phase takes twice as long as they thought. Only then is it worth practising to be quicker at it.

## recall: Why should you start writing by minute 17 of 45?
Counted from the end: 5 minutes of talk, 8 of testing and 15 of writing make 28. That leaves 17 for understanding and the approach.

## recall: What are the five checkpoints in a 45-minute plan?
5: example with expected result. 10: slow solution with cost. 17: first line of code. 32: main path complete. 40: a difficult case traced.

## recall: In which order do you cut when time runs out, and what do you never cut?
First elegance, then rare special cases, then the faster approach, each named in words. Never the trace of one example.
