---
id: iv-aloud
claim: Say what you decide and why, before you type it. Reading your keystrokes aloud helps nobody.
minutes: 16
---
## say: Being watched costs something
In 2020 a randomised study compared two groups. Both solved the same kind of whiteboard problem. One group worked alone, the other thought aloud while an observer watched. Being watched lowered performance clearly.

So if your mind goes blank in front of someone although it worked at home, this is a known effect of the situation. It is not a proof that you cannot do it.

It also shows what to practise. Solving problems in silence at your desk trains a different condition from the one you will meet. Speaking while thinking is a skill of its own, and it gets easier with repetition.

## quiz: Which sentence helps?
You are about to write a loop. Which sentence gives the listener the most?

- ( ) "Now I write for i in range, len of nums, colon." :: They can read that on the screen. It takes up your attention and conveys no reason.
- ( ) "This is a really tricky one, let me see." :: This tells them how you feel, but not where you are.
- (x) "I go from the right, so that later prices are known." :: A decision and its reason. If the idea is wrong, the listener can step in now.

## say: Three kinds of sentences
You need only three kinds:

1. **Plan**: "First I count the letters, then I compare the two counts."
2. **Decision**: "I use a dictionary and not a list, because I look things up by name."
3. **Check**: "After this loop, `left` is the first position I have not handled."

The plan comes before a block of code, the decision when there was a choice, and the check after a block. In between, you may be quiet and write.

A rough measure: one sentence for each block of three to six lines. That is about eight to twelve sentences for a whole solution.

## say: A sample to imitate
The task: return the first letter that occurs only once.

**Plan:** "I need two passes. In the first I count every letter. In the second I look for the first one with count one."

*(writes the first loop)*

**Decision:** "I use Counter from the standard library. It is a dictionary of counts."

*(writes the second loop)*

**Decision:** "The second pass runs over the text, not over the counter, because the question is about the order in the text."

**Check:** "If nothing is unique, the loop ends and I return None, as agreed. Both passes are linear, so O(n) time. Memory depends on the alphabet."

Six sentences. Everything that matters has been said, and there was enough quiet for writing.

## fill: Write along with it
This is the code for the sample above. Say the two decisions aloud while you fill the blanks.

- hint: The first blank needs the counts of all letters.
- hint: Which order does the question ask about: the order in the text, or in the counter?

```python
from collections import Counter

def first_unique(text):
    count = ___
    for ch in ___:
        if count[ch] == 1:
            return ch
    return None
```

```tests
entry = "first_unique"
cases = [(("abcab",), "c"), (("aabb",), None, "none"), (("",), None, "empty"), (("zebra",), "z", "first of many")]
```

```solution
from collections import Counter

def first_unique(text):
    count = Counter(text)
    for ch in text:
        if count[ch] == 1:
            return ch
    return None
```

## say: You are allowed to be silent
Some thoughts do not work while speaking. Then announce the silence, with a subject and an end:

"Give me a minute to think quietly. I am comparing sorting with a dictionary."

Now the silence has a meaning, and nobody interrupts out of concern. When you come back, report the result, even if there is none yet: "Sorting costs n log n and loses the positions, which I need. So I will take the dictionary."

Silence without an announcement is hard to read. After two minutes nobody can tell deep thought from being lost.

## quiz: The thought turns out wrong
You have explained for two minutes why sorting is the way to go. Now you see that the original positions are needed, and sorting destroys them. What do you say?

- ( ) Nothing, and quietly begin with the new solution :: The listener still follows the old plan and wonders about your code.
- (x) "Sorting loses the positions. I drop it and use a dictionary." :: One sentence about the reason, one about the new direction. Discarding an idea for a good reason is a strength, and it can be written down.
- ( ) An apology and a detailed account of how you came to the wrong idea :: The mistake needs no history. The reason why it fails is enough.

## key: Thought before code
Speak **before** you write a block, not during it. First the intention, then quiet typing.

If the intention is wrong, correcting it costs one sentence. Afterwards it costs twenty lines.

## quiz: An interruption
In the middle of a line, the interviewer asks: "Why did you choose a list here?" What is best?

- ( ) Finish the function first and then come back to it :: The question may be a hint that saves you exactly these lines.
- ( ) Replace the list at once, because it was probably wrong :: You do not know that yet. Answer first, then decide.
- (x) Stop, state your reason, and see whether it holds :: "I need the order of arrival. I also search in it, though, and that costs O(n). A set in addition would solve that." Many questions of this kind lead to an improvement.

## say: Four steps of practice
Raise the difficulty of the *situation* while the problems stay easy:

1. **Alone, aloud**: solve a problem you know and speak plan, decision and check.
2. **Recorded**: do the same with your phone recording. Listen to three minutes of it. Are there reasons in it, or only keystrokes?
3. **With a listener**: explain it to a person who need not know programming. They only have to say when they lose the thread.
4. **With a listener and a clock**: an unknown problem, 45 minutes, and nobody helps unless you ask.

Two sessions a week are enough. Begin with problems below your level, so that speaking is the only new difficulty.

## recall: What did the 2020 study show, and what follows for practice?
Being watched while thinking aloud lowered performance on whiteboard problems compared with working alone. So practise in that condition, and do not judge your ability by a blank moment.

## recall: Which three kinds of sentences are enough while coding?
Plan: what comes next. Decision: which choice and why. Check: what is true now.

## recall: How do you take a silent pause without worrying the interviewer?
Announce it with a subject and an end, such as "one minute, I am comparing sorting with a dictionary". Then report the result.

## recall: Why speak before a block of code and not while typing it?
The listener can correct a wrong intention at the cost of one sentence. Keystrokes read aloud contain no reasons and use up attention.
