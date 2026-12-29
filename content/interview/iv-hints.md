---
id: iv-hints
claim: A hint shows where the interviewer sees the next step. Repeat it, draw a conclusion, and test it aloud.
minutes: 14
---
## say: The missed hint
**You:** ... then I check for each order whether its number is in the list of paid orders.

**Interviewer:** How long does this check take?

**You:** Not long. So, then I add the amount ...

The question was a hint. Checking takes O(n) in a list, and the interviewer was offering you the chance to see it. You answered and carried on.

Five minutes later they will ask again, more directly. The help gets larger, and your share gets smaller. Hints are not a problem. **Hints that are passed over** are.

## say: How hints are disguised
Few hints are called hints. Listen for these forms:

- **A question about cost**: "How long does this step take?" That step is the bottleneck.
- **A question about an input**: "What happens with an empty list?" It probably goes wrong there.
- **A condition repeated**: "As I said, the list is sorted." You have not used it.
- **"What if ..."**: "What if you knew the total in advance?" Think it through to the end.
- **"Are you sure?"**: check, without assuming that it is wrong.
- **A pause** after your statement: a request to look at it once more.

Sometimes a question is only a question. You need not decide that. Treat each one as if it were a hint, and you lose half a minute at most.

## quiz: "What if the list were sorted?"
You are looking for the two numbers that are closest to each other, and you compare all pairs. The interviewer asks: "What if the list were sorted?" What do you conclude?

- ( ) The list is sorted, and I have overlooked it :: "What if" describes a thought, not a fact. You can check by asking.
- (x) There the closest pair are neighbours, so sorting may pay off :: You think the assumption through and see what it makes possible. After that, you compare the costs: n log n instead of n².
- ( ) I should use binary search now, because it needs sorted lists :: That is an association with the word "sorted". It is not yet a conclusion about this task.

## say: Three steps
React to every hint in the same way:

1. **Repeat** it in your own words: "You are asking about the cost of this check."
2. **Conclude**: "It goes through the whole list, so O(n), and that for every order. In total O(n²)."
3. **Test and decide**: "With a set of paid numbers, each check takes O(1) on average. That fits, as I need no order. I will change it."

The second step is yours. That is why a hint does not cost you the solution: the interviewer has pointed at a place, and you have found out what is wrong there and how to repair it.

## quiz: The repeated condition
Task: count the days with rising temperatures. While you are writing, the interviewer says: "The temperatures arrive one at a time." Your code first stores all of them in a list. What does the remark probably mean?

- ( ) Nothing, it only repeats the statement :: Repeated conditions are rarely an accident. This one has not been used.
- ( ) That the list has to be sorted by time :: The values already arrive in order of time.
- (x) That the previous value is enough :: One variable is enough. The memory falls from O(n) to O(1), and that also works for an endless stream.

## key: Say thank you with a conclusion
"Right" and "thanks" show politeness. "Right, **so** I can drop the inner loop" shows understanding.

The word "so" is the difference.

## say: Asking for a hint
It is allowed to ask. What matters is what you bring along. Compare:

- "I have no idea. Can you help me?"
- "I can test one start in O(n). What I do not see is how to avoid testing all starts. Am I looking in the right place?"

The second question states what you **have**, what is **missing**, and it can be answered with yes or no.

When is the right moment? After you have gone through the steps from [[iv-stuck]], or after about eight minutes without progress. Nobody can tell you how much a hint costs in an evaluation. But a good question at minute 12, followed by a finished solution, is stronger than silence until minute 30.

## quiz: You think the hint is wrong
The interviewer suggests: "Couldn't you remember the last position here?" You believe that this fails if a value appears three times. What do you do?

- (x) Test it aloud on an example with three equal values :: "Let me try a, b, a, a. After the second a, I remember position 2 ..." Either the example confirms your doubt, or you see that the idea works after all.
- ( ) Do what is suggested, because they know the solution :: If you see a real problem and keep quiet about it, you will have to repair it later anyway.
- ( ) Say that it does not work, and carry on with your plan :: Without an example this is a claim. You may be wrong and lose the hint too.

## quiz: The hint is already in your solution
The interviewer says: "Think about duplicates." Your code already handles them. What is the best reply?

- ( ) "I have already done that." :: Correct, but it proves nothing, and it sounds like a rebuff.
- (x) "Line 4 handles them. Take 5, 5: the result is 1." :: You show the place and an example. If the hint was about something else, it will come out now.
- ( ) Rewrite the part, since something there must be missing :: You would be changing correct code on suspicion.

## say: Training without an interviewer
You can practise using hints on your own. The problems in this app have hints in several stages.

- Read only the first stage, then write down one sentence that begins with "so".
- Work for at least five minutes with that sentence before you open the next stage.
- If the conclusion was wrong, compare: what did the hint really point at?

With a practice partner, agree that they may only ask questions and never state anything. That is close to the real situation, and it is good practice for both of you.

## recall: In which forms do hints appear without being called hints?
Questions about the cost of a step, questions about an input, a repeated condition, "what if", "are you sure", and a noticeable pause.

## recall: Which three steps do you take after a hint?
Repeat it in your own words, draw a conclusion about your solution, then test and decide.

## recall: How do you ask for a hint well?
Say what you have, what is missing, and ask something that can be answered briefly, such as whether you are looking in the right place.

## recall: What do you do if a hint seems wrong to you?
Test it aloud on a small example. Neither obey silently nor reject it without evidence.
