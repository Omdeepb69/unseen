---
id: lasting-majority
title: The lasting majority
level: 3
concepts: [invariants]
lookalikes: [sort-keys, sliding-window, binary-search]
tier: interview
minutes: 25
signature: def majority(votes: list[int]) -> int:
tell: "More than half" is so strong that it survives cancelling pairs, and the memory limit rules out counting.
transfer: false
related: [odd-glove]
---
# Statement
A machine reads a long strip of votes, each a whole number that stands for a candidate. One candidate is known to have **more than half** of all votes.

Return that candidate. The machine has room for only a few numbers, so it cannot keep a count for every candidate.

# Constraints
- 1 ≤ len(votes) ≤ 100,000
- −10⁹ ≤ votes[i] ≤ 10⁹
- A candidate with more than half of the votes always exists

# Hints
1. Remove one vote for the winner and one vote for somebody else. Does the winner still have more than half of what is left?
2. What if the two removed votes are for two different losers?
3. Read the strip once. Keep one candidate and a number that says how many of their votes have not been cancelled yet.
4. When that number is 0, everything read so far has cancelled out. The next vote starts afresh.

# Coach
## You remove two votes for **different** candidates. What happens to the majority?
- (x) It keeps more than half of the rest :: At most one of the two was for the winner. With w of n votes and w > n/2, we get w − 1 > (n − 2)/2.
- ( ) It can be lost if one of them was a winner's vote :: Check it with 3 of 5: after removing one winner and one loser, 2 of 3 remain.
- ( ) It only survives if both were losers :: That case is even better for the winner, but it is not the only safe one.

## What must stay true after each vote you read?
- ( ) The current candidate is the winner so far :: Not true. For 1, 1, 2, 2, 2 the candidate after four votes is unclear.
- (x) The votes read are cancelled pairs plus `count` votes for the candidate :: This holds from the first vote to the last and says nothing about who leads. At the end it is enough.
- ( ) `count` is the number of votes for the candidate :: It is only the number of those that are not cancelled.

## Why must `count` become 0 before the candidate changes?
- (x) Otherwise uncancelled votes would be thrown away :: Then the bookkeeping no longer matches the votes that were read.
- ( ) To save time :: Changing earlier would be no slower.
- ( ) Because the counter may not be negative :: That follows from the rule, but it is not the reason for it.

# Brute
time: O(n²)
space: O(1)
For each vote, count how often it occurs in the whole strip. It needs no extra memory, but reads the strip once per vote.

```python
def majority(votes):
    for v in votes:
        same = 0
        for w in votes:
            if w == v:
                same += 1
        if same * 2 > len(votes):
            return v
```

# Optimal
time: O(n)
space: O(1)
Cancel votes in pairs of different candidates. `candidate` is who the uncancelled votes are for and `count` how many there are. An equal vote raises the count, a different one cancels one of them. At zero the next vote becomes the candidate.

```python
def majority(votes):
    candidate, count = None, 0
    for v in votes:
        if count == 0:
            candidate = v
        count += 1 if v == candidate else -1
    return candidate
```

# Idiomatic
time: O(n)
space: O(n)
Without the memory limit, `Counter` says what is meant. In an interview, offer it first and then ask whether memory matters.

```python
from collections import Counter

def majority(votes):
    return Counter(votes).most_common(1)[0][0]
```

# Correctness
**Invariant.** The votes read so far can be split into pairs of different candidates, plus `count` votes that are all for `candidate`.

It holds at the start with no votes. An equal vote joins the uncancelled ones. A different vote forms a pair with one of them. If there are none, the new vote is the only uncancelled one. So the split always exists.

At the end, each pair contains at most one vote for the winner. If the winner were not the candidate, all their votes would sit in pairs, so they would have at most half of the votes. That contradicts "more than half".

# Wrong turns
- Returning the candidate without a guaranteed majority. For 1, 2, 3 the method returns 3, which means nothing. Without the guarantee, a second pass has to count.
- Comparing neighbours only. In 1, 2, 1, 3, 1 no two equal votes touch.
- Treating the candidate as the leader at every moment. Only the final value has a meaning.

# Interview
- What if a majority is not guaranteed? => Run the same loop, then count the candidate once more in a second pass. It is still O(n) time and O(1) space.
- Can you find everyone with more than a third? => Keep two candidates with two counters. Cancel triples of three different votes. Then verify both in a second pass.
- Can this run on several machines? => Yes. Each returns a candidate and a count. Cancel those against each other, then verify the final candidate.

# Edge cases
- A single vote.
- Every vote the same.
- The winner's votes all come at the end.
- Exactly one vote more than half.

# Bug
tag: wrong-order
The count is changed before anyone asks whether it is 0. The very first vote is then compared with no candidate at all and counts as a vote against. The question "is everything cancelled?" belongs before the vote is counted.

```python
def majority(votes):
    candidate, count = None, 0
    for v in votes:
        count += 1 if v == candidate else -1
        if count == 0:
            candidate = v
    return candidate
```

# Tests
```tests
entry = "majority"
examples = [
    (([3, 5, 3],), 3, "3 has two of three votes"),
    (([2, 2, 1, 1, 1, 2, 2],), 2, "2 has four of seven votes"),
]
edges = [(([7],), "single"), (([4, 4, 4, 4],), "all-equal"), (([1, 2, 3, 9, 9, 9, 9],), "winner last"), (([-1, -1, -2],), "negatives"), (([1, 2, 1, 3, 1],), "never adjacent")]
def gen(rng):
    n = rng.randint(1, 11)
    w = rng.randint(-3, 3)
    k = n // 2 + 1
    votes = [w] * k + [rng.randint(-3, 3) for _ in range(n - k)]
    rng.shuffle(votes)
    return (votes,)
def big(rng, n):
    k = n // 2 + 1
    return ([i + 1 for i in range(n - k)] + [0] * k,)
sizes = [2000, 6000, 18000]
```
