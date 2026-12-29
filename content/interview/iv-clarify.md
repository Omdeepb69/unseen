---
id: iv-clarify
claim: A question is worth asking if a different answer would change your code. All others cost you time.
minutes: 16
---
## say: A task with holes
"You get a list of event names. Return the duplicates."

It sounds complete. Now try the list `a, b, a, a, b`. Is the answer `a, b`? Or `a, a, b`, one entry for each repetition? Is it `b, a` in some other order? Are `Login` and `login` the same event?

Four people would write four programs, all convinced that they had understood. The holes are usually there on purpose: the interviewer wants to see whether you notice them before you build.

## predict: Two readings, two results
Both functions "return the duplicates". What does the program print?

```python
def first(events):
    return [e for i, e in enumerate(events) if e in events[:i]]

def second(events):
    return sorted({e for e in events if events.count(e) > 1})

events = ["a", "b", "a", "a", "b"]
print(first(events) == second(events), len(first(events)))
```

- (x) False 3 :: The first gives a, a, b: every repetition. The second gives a, b: every repeated name once. Both fit the wording.
- ( ) True 2 :: That would mean that both readings agree. They agree only if nothing occurs three times and the order happens to match.
- ( ) False 5 :: The first function leaves out each first occurrence, so two of the five entries are missing.

## say: Five places to look
Go through them in this order. It takes one to three minutes.

1. **Input**: which types, sorted or not, repeated, negative, empty?
2. **Size**: how many elements? This decides which running time is needed, see [[constraints]].
3. **Output**: a value, a position, a list? Which order? What in case of a tie, or if nothing is found?
4. **Rules**: "at most" or "less than"? Do the ends of a range count? May an element be used twice?
5. **Freedom**: may I change the input? Is extra memory allowed? Does everything arrive at once?

You do not ask all of it. You ask what the statement leaves open *and* what would change your code.

## quiz: The most valuable question
"Return the two people whose ages are closest." You can ask one question before you start. Which one changes the solution most?

- ( ) What are the people called? :: The names are carried along. No line of the algorithm depends on them.
- (x) How many people can there be? :: For 100 people, comparing all pairs is fine. For 1,000,000 it is hopeless, and you would sort first.
- ( ) Should the function be written in Python 3? :: This can be settled in passing. It does not influence the approach.
- ( ) May I use a nice output format for the result? :: The format matters at the very end, if at all.

## say: What it sounds like
**Interviewer:** Return the duplicates in a list of event names.

**You:** So I am looking for names that appear more than once. For `a, b, a, a, b`, would you expect a and b once each?

**Interviewer:** Yes, once each.

**You:** In which order?

**Interviewer:** In the order in which they become duplicates.

**You:** Then a comes first here, since its second appearance comes before b's. Are upper and lower case different?

**Interviewer:** Treat them as different.

**You:** How long can the list be, and can it be empty?

**Interviewer:** A few million. Yes, it can be empty.

**You:** With millions of entries I want one pass. I will return an empty list for empty input.

Notice the first question. It is an **example with a proposal**, which can be answered in one word.

## key: Offer, do not interrogate
Turn an open question into a proposal: "I would return an empty list if nothing is found. Is that all right?"

A proposal shows that you have thought about it, and it can be settled with a nod.

## write: Now it is exact
Implement the version from the dialogue: return every name that appears more than once, once each, in the order of its **second** appearance. The list can have millions of entries, so one pass must do.

- hint: At each name you must know: never seen, seen once, or already reported.
- hint: Two sets are enough, or one dictionary with counts. When does the count become 2?

```python
def duplicates(events):
    pass
```

```tests
entry = "duplicates"
cases = [((["a", "b", "a", "a", "b"],), ["a", "b"]), ((["a", "b", "b", "a"],), ["b", "a"], "order of the second appearance"), (([],), [], "empty"), ((["x", "y"],), [], "no duplicates"), ((["Log", "log"],), [], "case matters")]
def big(rng, n): return ([str(rng.randrange(n)) for _ in range(n)],)
sizes = [3000, 10000, 30000]
```

```solution
def duplicates(events):
    count, out = {}, []
    for e in events:
        count[e] = count.get(e, 0) + 1
        if count[e] == 2:
            out.append(e)
    return out
```

## quiz: "What do you think?"
You ask: "What should happen if the list is empty?" The interviewer replies: "What do you think makes sense?" What do you do?

- ( ) Ask again, because the decision is not yours to make :: It has been handed to you. Asking again looks as if you avoided decisions.
- (x) Choose, give the reason, and go on :: For example: "An empty list, so the caller needs no special case. I will write that down as an assumption."
- ( ) Leave the case out, since it does not seem important :: You have raised it yourself. Leaving it open is worse than either choice.

## say: Write it down, then confirm
Write the agreed points as short lines above your code: `# list may be empty -> []`, `# up to 3 million names`. They help you later while testing.

End the phase with an example of your own that contains a difficult spot, and say the expected result: "For `a, b, b, a` I expect b, then a. Correct?" If you have misunderstood something, it comes out now, at minute 3, and not at minute 35.

If you notice a gap only while coding, ask then: "I have reached a tie here. Does it matter which one I return?" That is normal and no loss of face.

## quiz: When is it enough?
You have settled the size, the output and ties. You still wonder whether the input could contain malformed entries. The statement says "a list of integers". What now?

- (x) Assume valid input, say it in one sentence, and start :: "I take the entries to be valid integers." If the interviewer wants more, they will tell you.
- ( ) Go through all forms of malformed input one by one :: This uses up minutes for cases that the statement practically rules out.
- ( ) Write type checks for every element to be on the safe side :: They clutter the code and distract from the task.

## recall: How do you decide whether a clarifying question is worth asking?
Imagine two different answers. If they lead to different code, ask. If the code stays the same, leave it.

## recall: Which five areas do you check for gaps in a statement?
Input, size, output including ties and "nothing found", exact rules such as inclusive limits, and freedom such as changing the input or using extra memory.

## recall: Why is a proposal better than an open question?
"I would return an empty list, all right?" can be settled with a nod. It shows your judgement and keeps the pace.

## recall: What should your own example contain, and when do you give it?
A difficult spot such as a tie or repetition, along with the result you expect. Give it before you start on the approach, so that misunderstandings surface early.
