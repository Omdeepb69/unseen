---
id: iv-stuck
claim: Being stuck needs a procedure, not inspiration. Shrink, do it by hand, name the waste, relax a rule.
minutes: 20
---
## say: The first thirty seconds
You have read the task twice. Nothing comes. Your pulse goes up and you start the same thought over and over again.

Interrupt that with a sentence you have prepared:

"I do not see the approach yet. Let me work through a small example by hand."

It does three things. The silence gets a meaning. The interviewer knows where you are. And you have something to do for which no idea is needed.

Everybody gets stuck at times. Interviewers choose problems at which that happens. What you do next is part of what they want to see.

## say: The procedure, first half
Go through the steps in order. Spend one to three minutes on each. Stop as soon as one of them gets you moving.

1. **Say where it is stuck.** One sentence: "I can check one candidate, but I do not know which candidates to skip."
2. **Read the statement for an unused fact.** Sorted? Only lowercase letters? No negatives? Every condition is there for a reason. Which one have you not used?
3. **Solve a small example by hand.** Five elements, on paper. Then ask: what did my eyes do? You have often used a rule without noticing.
4. **State the brute force and name the waste.** Which question is answered again and again? See [[iv-brute]].

## say: The procedure, second half
5. **Solve an easier version.** What if the list were sorted? If there were only one row, only two different values, or k = 1? Then ask what is missing for the full version.
6. **Go from operation to structure.** Need to look something up: dictionary. The most recent first: stack. In order: sort. The smallest again and again: heap.
7. **Read the size backwards.** For n = 100,000 you need about O(n log n), so sorting or one pass with a structure. For n = 20, trying all subsets is allowed.
8. **Ask for a direction, with two options.** "I waver between sorting and a dictionary. Which one should I look at more closely?"

If you arrive at step 8, do not wait any longer. About eight minutes without progress is a sensible limit.

## quiz: The unused fact
Task: in a list of n different numbers from 0 to n, exactly one number is missing. Find it without extra memory. You have been thinking about sorting for five minutes. Which fact have you not used?

- ( ) That the list is unsorted :: Sorting does take that into account. It is the reason why you want to sort at all.
- (x) That the full set is known :: Then you also know their sum: n(n + 1) / 2. Subtract the real sum, and the missing number remains.
- ( ) That only one number is asked for :: This helps, but only together with knowledge of what the full set looks like.

## say: The procedure at work
**Task:** An unsorted list of numbers. How long is the longest run of consecutive values, such as 4, 5, 6? n is up to 100,000.

**You:** Sorting would do it in n log n. You asked whether it works in O(n), and there I am stuck. I will take an example: 8, 5, 1, 6, 4.

*(works by hand)*

**You:** I found 4, 5, 6. What did I do? I took 5, looked for 6, then for 7. Then back to 4. So I ask again and again whether a value is there.

**Interviewer:** And that costs?

**You:** In the list O(n), in a set O(1). But if I count upwards from every number, I count 4, 5, 6 and then 5, 6 again. That is the waste. I should only count from the start of a run. A number starts a run if x − 1 is missing.

Steps 3, 4 and 6 of the procedure. No step was a flash of genius.

## write: Finish it
Return the length of the longest run of consecutive values. Repeated values count once. Build a set, and start counting only where a run begins.

- hint: x starts a run exactly when x − 1 is not in the set.
- hint: From a start, go up while the next value is present. All runs together visit each value once.

```python
def longest_run(nums):
    pass
```

```tests
entry = "longest_run"
cases = [(([8, 5, 1, 6, 4],), 3), (([],), 0, "empty"), (([7, 7],), 1, "repeated"), (([3, 1, 2, 2],), 3), (([-1, 0, 1, 5],), 3, "negatives")]
def big(rng, n):
    a = list(range(n))
    rng.shuffle(a)
    return (a,)
sizes = [2000, 6000, 18000]
```

```solution
def longest_run(nums):
    values = set(nums)
    best = 0
    for x in values:
        if x - 1 in values:
            continue              # not the start of a run
        end = x
        while end + 1 in values:
            end += 1
        best = max(best, end - x + 1)
    return best
```

## quiz: Idea or detail?
Your approach is clear and half of the code is written. Now you cannot get the calculation of an index right. What do you do?

- ( ) Go back to step 1 and look for another approach :: The approach is fine. You would throw away good work because of a detail.
- ( ) Stop and work on the index until it is right :: That can take ten minutes, and the rest of the code stays unwritten.
- (x) Give the gap a name and finish the rest first :: Call `partner_index(i)` and say: "I will fill that in shortly." The frame stands, and the open part has become small.

## key: Move, but in order
Being stuck means trying the same thing again.

Change the **example**, the **rule** or the **question**. Something you have not done before is always better than repeating what did not work.

## quiz: Eight minutes without progress
You have tried an example, and the brute force is stated. You see that a search is repeated, but not how to avoid it. What is the best question?

- ( ) "I am stuck at the moment. Could you please give me a hint for the next step?" :: It works, but leaves everything to the other person. They do not know what you already have.
- ( ) "Is there a standard algorithm for this task?" :: This asks for a name. Even if you get it, your own thinking stays invisible.
- (x) "The partner search repeats. Better structure or better order?" :: It shows how far you are and allows a one-word answer. The rest of the solution stays yours.

## say: Practise getting stuck
At home, people avoid being stuck. They look at the solution after five minutes, and the procedure is never needed.

Do it differently:

- Put a card with the eight steps next to your keyboard.
- If you are stuck, tick off each step you have really done.
- Look at the solution only after step 7.
- Then write down **which step would have got you there**. Not the trick, but the step.

After twenty problems you will see a pattern. Some people hardly ever use step 2, others always forget step 5. That is your personal gap, and it can be closed.

## recall: What is the first thing you do when you have no idea?
Say it in one sentence and start on a small example by hand. It gives the silence a meaning and needs no idea.

## recall: Name the eight steps for when you are stuck, in order.
Say where it is stuck. Look for an unused fact. Small example by hand. Brute force and its waste. Easier version. From operation to structure. Read the size backwards. Ask for a direction with two options.

## recall: How do you use an easier version of the task?
Sort the input in your mind, reduce it to one row, or set k = 1. Solve that, then ask only what is missing for the full version.

## recall: What do you do when only a detail in the code is stuck?
Name the gap, for example as a helper function, finish the rest, and settle the detail afterwards with a small example.
