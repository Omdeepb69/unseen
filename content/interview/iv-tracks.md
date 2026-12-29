---
id: iv-tracks
claim: The skill is the same everywhere. What changes is the pace, the depth, and who checks: a person or a machine.
minutes: 18
---
## say: Same subject, different exams
Two people prepare for three months. One then gets 90 minutes with four tasks and no human being. The other gets one task and an hour of conversation about it.

Both need the same foundations. But the first needs pace and accuracy, and the second needs reasons and conversation. Anyone who trains only one of these is surprised by the other.

Below are five styles that are often met. They are **rough descriptions**. Any organisation can mix or change them. So find out what applies to you, and adjust the last weeks of your preparation. The first weeks are the same for all of them.

## say: Large organisation, general role
**Typical:** several interviews of 45 to 60 minutes with different people, each with one or two tasks, often at medium level. The procedure is much the same for everybody. A group or committee may decide from written reports.

**What matters:** breadth. Any of the core patterns may come up. Because others read the reports, spoken reasons have a special weight, see [[iv-shape]].

**Preparation:** mix the topics instead of finishing one after another. Practise complete runs of 45 minutes, twice in a row with a short break, since several conversations in a day are tiring.

**Watch out for:** gaps in unloved topics. One conversation that goes badly can weigh more than another strong one on your favourite topic.

## say: Young product company
**Typical:** fewer rounds and closer to the daily work. A task could be: "Build a small ordering service, then add discounts." Often on your own computer, sometimes with the internet allowed. A take-home task is possible.

**What matters:** working code early, extended step by step. Clear names, small functions, and sensible questions about the user's needs. Asymptotic refinement comes up less often.

**Preparation:** build something small in 60 minutes and change a requirement every 15 minutes. Practise reading files, handling dictionaries, and writing two or three tests.

**Watch out for:** planning too much. After 15 minutes something should run. And for the opposite: code that has to be thrown away at the first change.

## say: Systems and infrastructure
**Typical:** questions about what lies below. "Build a cache with a size limit." "Merge log files that do not fit into memory." The conversation goes deep instead of wide.

**What matters:** the insides of structures: memory layout, the price of a copy, what happens when a hash table grows. Then limits: what if the disk is slow, or two threads write at the same time?

**Preparation:** be able to build a hash table, a queue in a ring, and a heap yourself. For each solution, say how many bytes it needs. Go through the follow-ups about memory and streams in [[iv-followups]].

**Watch out for:** answers that name only a library. "I would use a dictionary" is followed by "and how does it work?"

## say: Trading and quantitative work
**Typical:** short, dense tasks with a mathematical core: probability, expected values, combinatorics, mental arithmetic. In addition, coding tasks in which constant costs count as well. The clock is often strict.

**What matters:** clean reasoning under time pressure, and an honest estimate of how certain you are. "About 0.3, I will compute it exactly in a moment" is a good sentence.

**Preparation:** [[combinatorics]], conditional probability, sums, and estimates of size. Solve small games and betting questions aloud. For code: one careful look at the inner loop.

**Watch out for:** a wrong answer given with confidence. In this field, an unrecognised mistake usually counts as worse than an open doubt.

## say: Online test for students and graduates
**Typical:** 60 to 120 minutes, two to four tasks, and an automatic judge with hidden tests. Nobody hears your reasons. Often there are multiple-choice questions about running times and basic knowledge.

**What matters:** correct output for all hidden cases, and the right running time. Partial points for part of the tests are common.

**Preparation:** practise with a clock and without help. Always read the sizes first, since they tell you the running time required, see [[constraints]]. Test edge cases yourself before you submit.

**Watch out for:** getting stuck on the first task. Read **all** tasks in the first five minutes and begin with the easiest. Save slow, correct versions for partial points, then improve them.

## quiz: The online test
You have 90 minutes and three tasks. The first looks hard, the others you have only skimmed. What is a sensible start?

- ( ) Finish the first one, as the order reflects importance :: You rarely know that. If it takes 60 minutes, two easier ones may be left undone.
- (x) Read all three carefully, then begin with the safest :: Five minutes of reading decide how the other 85 are used. Early points take away pressure.
- ( ) Work on all three in turn, ten minutes each :: Every switch costs time to get back into the task. Switch only when you are stuck.

## quiz: A task with a changing goal
A small product company gives you 60 minutes: "Write a class for a shopping basket." After 20 minutes they add discounts. What would have helped you most?

- (x) A simple version that runs, with prices computed in a single place :: Then the discount is a change in one function. That is what this style tests.
- ( ) A basket that stores all items in a balanced tree :: A basket has a few dozen items. The structure solves a problem that nobody has.
- ( ) A complete plan for all imaginable extensions before the first line :: You cannot guess which change will come. A clear, small design adapts more easily.

## quiz: Little time
You have two weeks and do not know which style awaits you. What do you do first?

- ( ) Practise hard contest problems, because they cover everything else :: They hardly train conversation, clean building or breadth, and they are discouraging at short notice.
- ( ) Prepare a little for all five styles at once :: That gives you a little of everything and no routine in anything.
- (x) Ask about the format, then practise complete runs in it :: One message to the contact person often settles length, number of tasks, tools and language.

## say: What you may ask
Before an interview, these questions are normal and are usually answered:

- How long does each conversation take, and how many tasks does it usually contain?
- Do I write in an editor, on a shared page or on a board? Can I run the code?
- Which languages are allowed? Is the standard library?
- Is it about algorithms, about building something, or about both?
- Is there anything you would recommend for preparation?

You will not learn the tasks, and that is not what this is about. But "you cannot run the code" changes your last week: then you practise tracing by hand, as in [[iv-testing]].

## key: First the base, then the style
Three quarters of the preparation are the same for all: core patterns, clean code, explaining, checking.

Use the last quarter for the **conditions** of the day: the same length, the same tools, the same kind of judge.

## say: The last four weeks
- **Week 1**: mixed problems from all core topics, without knowing the topic. Note the gaps.
- **Week 2**: close the two largest gaps. Two practice conversations with a clock.
- **Week 3**: only the target style. Complete runs under its conditions, three or four of them.
- **Week 4**: do less. Repeat what you know, one easy run, and sleep. New topics now bring more unrest than benefit.

This is no promise. A plan improves your chances of showing what you can do. The outcome also depends on things that you do not see. So plan several applications, and evaluate each conversation by your own procedure and not only by the result.

## recall: How does an online test with an automatic judge differ from a conversation?
Nobody hears your reasons. Correct output on hidden cases and the running time count. Read all tasks first, begin with the safest, and secure partial points.

## recall: What does a systems style test beyond a general coding interview?
How structures work inside, what memory and copies cost, and what happens with slow disks, large data or simultaneous access.

## recall: What do you ask before an interview?
Length, number of tasks, tools, whether code can be run, allowed languages and library, and whether it is about algorithms or about building something.

## recall: How do you divide the preparation between basics and style?
About three quarters on the shared base. The last quarter on complete runs under the conditions of the target style, with a lighter final week.
