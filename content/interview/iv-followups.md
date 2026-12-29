---
id: iv-followups
claim: A follow-up changes one condition. Find the assumption it breaks, and repair only that part.
minutes: 18
---
## say: "And what if ..."
Your solution is done. Then you hear: "And what if the file does not fit into memory?"

That is not a sign of dissatisfaction. It is a new, small problem whose starting point you know well: your own solution. The interviewer wants to see whether you understand it well enough to change it.

Many people start from zero again at this point. It is quicker to ask: **which of my assumptions is no longer true?** Usually it is exactly one.

## say: Four steps
1. **Name the assumption.** "My dictionary keeps every user in memory."
2. **Say what survives.** "Counting per user stays correct. Only the place where the counts are kept is the problem."
3. **Repair the broken part.** "I split the users into groups that fit."
4. **State the new cost.** "I read the file twice. The memory falls to one group."

If you do not know the repair, steps 1 and 2 are still worth saying. They show that you understand your own solution, and they make the open part small.

## key: One condition, one repair
Do not ask: "How do I solve the new task?"

Ask: "Which line of my solution becomes **wrong**, or too **expensive**, because of this?"

## say: The usual six
Almost all follow-ups come from a short list:

- **Too large for memory**: split the data so that things that belong together end up in the same part.
- **An endless stream**: keep only a summary that can be updated with each value.
- **Many questions, same data**: prepare once, answer quickly.
- **Data that changes**: which of the prepared values become outdated?
- **More output**: not only the length but the piece itself, or all solutions, or the k best.
- **Several machines or threads**: which parts can be computed separately, and how are the results put together?

Take any problem you have solved and go through the six. That is a ten-minute exercise, and it covers a large part of what can come.

## say: Larger than memory
**Interviewer:** You count users with a dictionary. The file has 2,000,000,000 lines. Now what?

**You:** How much memory do I have, and how many different users are there?

**Interviewer:** 4 GB, and perhaps 500,000,000 users.

**You:** Then the dictionary does not fit. Counting is right, but I need it in portions. All lines of one user must land in the same portion, or the counts will be split up. So I compute the hash of the user modulo 100 and write each line to one of 100 temporary files. Then I count one file after another and remember the best user so far.

**Interviewer:** What does it cost?

**You:** Two passes over the data, and disk space for a copy. Memory: about a hundredth of the users at a time.

The first question was once again one whose answer decides the solution.

## run: Splitting so that it stays right
The lists stand for temporary files. Replace `hash(user) % 3` with `i % 3`, using `enumerate`, and see why the parts must not be formed at random.

```python
from collections import Counter

lines = ["ann", "bob", "ann", "cy", "bob", "ann", "dee", "cy"]

parts = [[] for _ in range(3)]
for user in lines:
    parts[hash(user) % 3].append(user)   # same user, same part

best = ("", 0)
for part in parts:                        # one part in memory
    for user, n in Counter(part).items():
        if n > best[1]:
            best = (user, n)
print(best)
```

## quiz: Many questions
Your function counts how many orders lie between two prices, by going through the list once, O(n). Now 100,000 such questions are asked about the same list. What do you change?

- ( ) Nothing, since O(n) is already the best for one question :: For one question, yes. For 100,000 questions the pass is repeated 100,000 times.
- (x) Sort once, then answer each question with two binary searches :: Preparation n log n, after that O(log n) per question. The assumption "one question" has been broken.
- ( ) Store the answer for every possible pair of prices :: With n different prices there are about n² / 2 pairs. The preparation would be more expensive than all questions.

## quiz: The stream
You compute the average of a list with `sum(a) / len(a)`. Now the values arrive endlessly, and the current average is wanted after each one. What do you keep?

- ( ) All values so far, as the average depends on all of them :: It depends on them only through two numbers. The memory would grow without limit.
- ( ) The last average, and the new value :: This is not enough. Without the count you do not know how much weight the old average has.
- (x) Sum and count :: Both can be updated with each value, and the average is their quotient. That is the summary you are looking for.

## say: When a summary does not exist
Not everything can be summarised briefly. For the exact **median** of a stream, any earlier value can become important again. Then say so, and offer choices:

- Keep everything, but in a structure that allows quick updates. For the median that is a pair of heaps, see [[heap-patterns]].
- Use a property of the values. Are they ages from 0 to 120? Then 121 counters are enough.
- Allow an approximate answer. Ask whether that is acceptable, and how large the error may be.

"An exact answer needs memory for all values, unless we know more about them" is a strong sentence. It names a limit, not a personal gap.

## quiz: You do not know the answer
You are asked how your solution would run on several machines. You have never done anything like that. What is best?

- ( ) Name a few well-known technologies for it :: A name without a reason leads to a question about details that you cannot answer.
- (x) Say so, then work out which parts are independent :: "I have not built this yet. The counts per part are independent, and at the end they can be added up." This is the core, and it follows from your own code.
- ( ) Say that this is not your field, and wait for the next question :: Honest, but you give away the chance to think about it.

## say: Questions without code
Some follow-ups are about working life:

- **"How would you test this?"** Name an ordinary case, two edge cases, and a comparison with a slow, simple version on random inputs.
- **"What would you do with more time?"** Name one thing you left out on purpose, and why it came second.
- **"What happens in production?"** Invalid input, very large input, and what the caller learns about an error.
- **"Which part is the weakest?"** Have an answer ready. Every solution has a weakest part, and people who know theirs seem reliable.

Two or three sentences are enough for each. Then ask whether you should go into more detail.

## recall: What do you ask yourself first when a follow-up comes?
Which assumption of my solution is no longer true, and which line becomes wrong or too expensive because of it?

## recall: Which six kinds of follow-ups are common?
Larger than memory, endless stream, many questions on the same data, changing data, more output, and several machines or threads.

## recall: How do you count things if the counts do not fit into memory?
Split by the hash of the key, so that equal keys land in the same part. Count the parts one after another and combine the results.

## recall: What do you keep when values arrive as a stream?
The smallest summary that can be updated with each value, such as sum and count for the average. If there is none, say so and offer an approximation or a suitable structure.
