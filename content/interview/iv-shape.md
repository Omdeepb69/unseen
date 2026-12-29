---
id: iv-shape
claim: After the interview, somebody writes a report about you. Give them evidence they can write down.
minutes: 14
---
## say: Two candidates, one solution
Both write the same correct function in 30 minutes.

The first is silent throughout. At the end they say: "I think that works."

The second says at minute 4: "A dictionary replaces the inner loop, so this is one pass." At minute 25 they find an empty list crashing their code, and repair it.

The interviewer now has to justify a recommendation in writing. For the first candidate there is one line: "The code was correct." For the second there is half a page. The difference is not talent. It is what could be observed.

## say: What is usually observed
Companies word it differently, but most evaluation forms cover five things:

1. **Understanding**: did you settle what is asked before building?
2. **Reasoning**: did you get from a slow idea to a better one, with reasons?
3. **Code**: is it correct, readable, and written without long detours?
4. **Checking**: did you find your own mistakes?
5. **Working together**: could the other person follow you, and did you use what they said?

Only the third point is about code. The [[method]] you have practised produces evidence for all five, as long as it happens out loud.

## quiz: Silent and correct
You solved the task alone and in silence. The code is right. What is the risk?

- ( ) None, since a correct solution is what counts in the end :: It counts a lot. But the form also asks how you got there, and there the interviewer has to guess.
- (x) Nobody can tell whether you derived it or remembered it :: A recalled solution predicts little about the next, unfamiliar problem. Your reasons are the evidence.
- ( ) The interviewer will assume that you have cheated :: That is not the normal reaction. The normal one is an empty field on the form.

## say: The usual course
A coding interview often lasts 45 to 60 minutes:

- a few minutes of introductions
- a problem, deliberately stated with gaps
- your questions, an example, a first idea
- a better idea and an agreement on it
- code
- a check by hand or by running it
- changed conditions, or a second problem
- time for your own questions

The gaps in the statement are intended. So is the change of conditions at the end. Neither is a sign that something is going badly.

## say: A good first two minutes
**Interviewer:** You get a list of log lines. Find the user who appears most often.

**You:** Let me say it back. Each line belongs to one user, I count lines per user, and return the user with the highest count. Is that right?

**Interviewer:** Yes.

**You:** What should I return if two users are tied, and can the list be empty?

**Interviewer:** Any of the tied users. It can be empty, then return nothing.

**You:** Good. As an example: ann, bob, ann gives ann. A dictionary of counts does it in one pass. Shall I write that?

Thirty seconds of talk have already filled two of the five fields: understanding and working together.

## quiz: Unfinished or simple?
Ten minutes are left. Your fast solution is half done and has an unclear bug. You also know a slower version that you could write in five minutes. Which is usually the better use of the time?

- ( ) Keep hunting the bug, because only the fast version is worth something :: If it is not found, you have neither working code nor time to test.
- ( ) Explain the fast version in words and leave the code as it is :: Better than silence, but the fields "code" and "checking" stay empty.
- (x) Say it openly, write the slower one, then describe the faster idea :: You get correct code and show the better idea. You also show that you can judge a situation.

## key: Evidence, not performance
You are not there to look clever. You are there to make your reasoning visible.

Every sentence that begins with "because" is evidence.

## quiz: "Are you sure?"
You state that your solution takes O(n) time. The interviewer asks: "Are you sure?" What is the best reaction?

- (x) Go through the count again, aloud :: The question can be a hint or a routine check. Both have the same good answer: show the reasoning, and correct it if needed.
- ( ) Change the answer to O(n log n), since the question means it was wrong :: It may have been right. Changing your mind without a reason is weaker evidence than a mistake.
- ( ) Say yes and go on, so as not to seem uncertain :: If there was a mistake, you have passed over the hint.

## say: What it cannot measure
One conversation about one problem is a rough measurement. The choice of problem, the mood of the day and the person opposite all have an influence. Good people are turned down, and the same person can receive different results a week apart.

Two things follow. Do not take one result as a verdict on your ability. And work on what you can control: a steady procedure that gives an acceptable result even on a bad day.

After each practice session, give yourself 0 to 2 points in each of the five fields. The lowest one decides what you practise next. It is often checking, because it comes last and gets cut.

## recall: Which five things does a coding interview usually look at?
Understanding the task, reasoning from slow to better, writing correct and readable code, checking your own work, and working together.

## recall: Why is a silent correct solution weaker than an explained one?
The interviewer has to justify a recommendation. Without your reasons, nobody can tell whether you derived the solution or recognised it, and three or four fields of the form stay empty.

## recall: What do you do when time is short and the fast version does not work yet?
Say so, write the slower correct version, test it, and describe the faster idea in words. Working code plus a clear idea beats half of a clever program.
