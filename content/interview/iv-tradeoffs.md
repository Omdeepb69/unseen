---
id: iv-tradeoffs
claim: No solution is best as such. It is best for these sizes, these operations and these limits. Name them.
minutes: 18
---
## say: "It depends" is half an answer
**Interviewer:** Would you sort here or use a dictionary?

**Candidate A:** It depends.

**Candidate B:** It depends on whether you need the order. If only the counts matter, a dictionary: one pass, O(n) memory. If the result must come out in order anyway, I would sort: n log n, and the extra pass is short. You asked for the counts, so I take the dictionary.

Both are right. Only B can be assessed, because B names the condition, both consequences and a choice.

## key: The sentence that weighs
"If ..., then A, because ... If ..., then B. **Here** ..., so A."

Condition, reason, other case, decision. The last part is forgotten most often.

## say: Justify a running time
State the variable, count the parts, name the largest:

"Let n be the number of orders. Sorting takes n log n. After that, both pointers together move at most 2n times. So sorting dominates: O(n log n) time. The pointers need no memory, but `sorted` makes a copy, so O(n) memory."

Three things are often missing:

- **What is n?** With two inputs you need two letters. For 10 patterns in 1,000,000 lines, "O(n²)" means nothing.
- **Average or worst?** A dictionary lookup is O(1) *on average*.
- **The hidden loop.** `in` on a list, a slice and `sum` all count, see [[python-costs]].

## quiz: What does this cost?
`names` has n entries, `banned` is a list with m entries. What is the running time?

```python
def allowed(names, banned):
    out = []
    for name in names:
        if name not in banned:
            out.append(name)
    return out
```

- ( ) O(n), because there is a single loop :: There is a second loop, inside `not in`. On a list, it compares entry by entry.
- (x) O(n · m) :: Up to m comparisons for each name. With `banned = set(banned)` it becomes O(n + m) on average.
- ( ) O(n²), because of the search inside a loop :: The search runs over `banned`, which has its own size. If m is 5, that is a big difference.

## say: Four scales
Compare solutions on four scales, not only on time:

1. **Time**, for the given size. For n = 200 the simpler one usually wins.
2. **Memory**. 100,000,000 numbers in a Python list take about 800 MB for the references alone.
3. **Change**. Does the data stay as it is, or do new values arrive between the questions?
4. **Simplicity**. How many lines, how many special cases, how likely is a mistake in the next 15 minutes?

You do not have to be thorough on all four. Mention the one that decides the matter here, and the one you are paying with: "It costs O(n) extra memory, and in return I need only one pass."

## quiz: The condition changes the choice
You are looking for two numbers with a given sum. Your dictionary version takes O(n) time and O(n) memory. The interviewer adds: "The list is already sorted, and memory is very tight." What now?

- ( ) Stay with the dictionary, since O(n) cannot be beaten :: The time cannot, but the memory can. That was the point of the remark.
- ( ) Binary search for the partner of each number :: That works, with O(1) memory and O(n log n) time. There is something better, though.
- (x) One pointer at each end, moving inwards :: O(n) time and O(1) memory. The order makes it possible: if the sum is too small, only the left pointer can help.

## predict: How much does it do?
Before you call something linear, count. The queue is a plain list here. How many entries are shifted in total for 5 people?

```python
queue = [1, 2, 3, 4, 5]
shifted = 0
while queue:
    queue.pop(0)
    shifted += len(queue)    # the rest moves up
print(shifted)
```

- ( ) 5 :: That is the number of calls. Each one moves all people behind the first.
- (x) 10 :: 4 + 3 + 2 + 1 + 0. For n people it is about n² / 2. `deque.popleft()` shifts nothing.
- ( ) 0 :: `pop(0)` closes the gap at the front by moving every remaining entry.

## quiz: Smaller O, faster program?
For n = 50, solution A takes O(n) steps but builds two dictionaries. Solution B takes O(n²) steps and is one short loop over a list. Which statement is right?

- ( ) A is always faster, because O(n) grows more slowly than O(n²) :: Growth describes large n. At 50, constant costs decide.
- ( ) B is always better, because shorter code is faster code :: The number of lines says nothing about the time.
- (x) At this size either can win, and it hardly matters :: 2,500 cheap steps against 50 more expensive ones. Choose the clearer one, and say from which size on you would change.

## say: A short example
**Interviewer:** Why did you copy the list before sorting?

**You:** `sort` would change the caller's list. We have not agreed that I may do that.

**Interviewer:** And if memory is tight?

**You:** Then I would sort in place and write that in the function's description. The caller loses the original order. If they need it, the copy is the lower price.

**Interviewer:** Fine, leave it.

There is no right answer here. What counts is that you know what each option **costs whom**.

## quiz: The interviewer disagrees
You choose a sorted list. The interviewer says: "I would have used a dictionary." What is the strongest reply?

- (x) "That saves the log factor. I sort because the last step needs the order." :: It grants the advantage and names your reason. Without that last step you would switch, and you can say that too.
- ( ) "You are right, I will change it." :: Perhaps the dictionary is better, perhaps not. Nobody can tell from this whether you weighed anything.
- ( ) "My solution is correct as well, so there is no need to change anything here now." :: Being correct was never in question. The question was about the choice.

## recall: Which parts belong to a complete trade-off sentence?
The condition, the choice with its reason, the other case, and the decision for the situation at hand.

## recall: What do people most often forget when stating a running time?
What n stands for (and that a second input needs its own letter), whether it is an average or a worst case, and hidden loops in `in`, slices and `sum`.

## recall: On which four scales do you compare solutions?
Time at the given size, memory, behaviour when the data changes, and simplicity or risk of mistakes.

## recall: When may you choose the solution with the worse O?
When the inputs are small enough for it and it is simpler. Give the calculation, and the size from which you would switch.
