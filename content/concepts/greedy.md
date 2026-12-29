---
id: greedy
claim: A greedy choice is safe only if any best answer can be rewritten to contain it without getting worse.
minutes: 28
---
## say: One room, too many requests
A hall can host one event at a time. Requests come as (start, end) hours, and you want to accept **as many events as possible**.

Trying every subset of 40 requests means 2⁴⁰ cases, about a million million. You would rather pick events one at a time with a simple rule and never look back. That is a **greedy** algorithm.

Three rules sound sensible: take the shortest event first, the one that starts first, or the one that ends first. Two of them are wrong.

## predict: Shortest first
Each accepted event blocks everything that overlaps it. How many events does this rule accept?

```python
events = [(1, 5), (4, 6), (5, 9)]
events.sort(key=lambda e: e[1] - e[0])
accepted = []
for start, end in events:
    if all(end <= s or start >= e for s, e in accepted):
        accepted.append((start, end))
print(len(accepted))
```

- ( ) 2 :: Two is possible: (1, 5) and (5, 9). But this rule takes (4, 6) first, and that blocks both.
- ( ) 3 :: (4, 6) overlaps the other two, so all three can never be accepted.
- (x) 1 :: The short event sits across the border of the two long ones. Short is not the same as harmless.

## quiz: Earliest start
Now take the event that starts first, skip what overlaps, and repeat. Which requests break this rule?

- ( ) (1, 2), (2, 3), (3, 4) :: All three fit one after another, and the rule accepts them.
- ( ) (1, 3), (2, 4), (3, 5) :: It takes (1, 3) and then (3, 5). Two is the best possible here.
- (x) (1, 10), (2, 3), (4, 5) :: It takes the long event at once and gets 1. Skipping it gives 2.

## say: What is left: earliest end
Take the event that ends first. Intuition: it leaves the most time for everything else.

Intuition was wrong twice already, so ask for an argument. Let `g` be the event that ends first of all. Take **any** best plan, and let `f` be the first event in it.

`g` ends no later than `f`. So remove `f` and put `g` in its place. Nothing after `f` is disturbed, and the plan has the same size.

So there is a best plan that starts with `g`. Choosing `g` cannot hurt. After it, the same question remains for the events that start later, and the argument repeats.

## key: The exchange argument
Take any best answer. Show that you can swap your greedy choice into it, and that the result is still valid and no worse.

Then the greedy choice belongs to **some** best answer. Repeat for the remaining problem. If you cannot find the swap, do not trust the rule.

## watch: Earliest end first
`free` is the time when the hall becomes empty again. One number is enough to describe everything that was accepted so far.

```python
def most_events(events):
    events = sorted(events, key=lambda e: e[1])
    free = count = 0
    for start, end in events:
        if start >= free:        # hall is empty
            count += 1
            free = end
    return count

print(most_events([(1, 10), (2, 3), (4, 6), (3, 5), (6, 8)]))
```

## say: Where greedy fails: coins
Pay an amount with as few coins as possible. The greedy rule: always take the largest coin that fits.

With coins 1, 5, 10, 25 the rule is right. Five coins of 1 can always be exchanged for one 5, two 5s for one 10, and two 10s with a 5 for one 25. A best answer never holds back a large coin.

Now let the coins be 1, 3, 4.

## predict: The largest coin first
Pay 6 with coins 4, 3 and 1. What does the greedy rule need?

```python
def greedy_coins(coins, amount):
    used = 0
    for c in sorted(coins, reverse=True):
        used += amount // c
        amount %= c
    return used

print(greedy_coins([1, 3, 4], 6))
```

- ( ) 2 :: That is the best answer, 3 + 3. The rule never sees it, because it has already taken the 4.
- (x) 3 :: 4 + 1 + 1. The first choice was locally large and globally wrong.
- ( ) 6 :: That uses ones only. The rule starts with the largest coin.

## quiz: The heavy backpack
A backpack holds 10 kg. Items cannot be cut: A weighs 6 kg and is worth 30, B and C weigh 5 kg each and are worth 24 each. You take the item with the best value per kilogram first. What happens?

- (x) You take A, nothing else fits, and you get 30 instead of 48 :: A has ratio 5, B and C have 4.8. The 4 kg left over are wasted, which the ratio does not know.
- ( ) You get 48, because the ratio measures quality :: The ratio picks A first. After that neither B nor C fits.
- ( ) You get 54, A plus one other :: 6 + 5 = 11 kg is over the limit.

## say: Why the swap breaks
Try the exchange argument on the backpack. Take the best plan B + C and swap A in for B. The weight becomes 11 kg: **the plan is no longer valid**. The swap fails, and so does the rule.

If items could be cut, you could swap one kilogram of A for one kilogram of B. That always fits and never loses value. So for gold dust the ratio rule is right, and for gold bars it is not.

When greedy fails because a choice now changes what is possible later, you need to compare several futures. That is what [[dp-recognise]] is about.

## run: Let the computer look for a counterexample
Before you try to prove a rule, try to break it. Compare it with a slow method that is certainly right, on small random inputs. Change the coins and run it again.

```python
import random

def greedy_coins(coins, amount):
    used = 0
    for c in sorted(coins, reverse=True):
        used += amount // c
        amount %= c
    return used

def best_coins(coins, amount):      # tries every first coin
    if amount == 0:
        return 0
    return 1 + min(best_coins(coins, amount - c)
                   for c in coins if c <= amount)

random.seed(4)
for _ in range(500):
    coins = [1] + random.sample(range(2, 9), 2)
    amount = random.randint(1, 14)
    g, b = greedy_coins(coins, amount), best_coins(coins, amount)
    if g != b:
        print("coins", sorted(coins), "amount", amount)
        print("greedy", g, "best", b)
        break
else:
    print("no counterexample found")
```

## order: Two to a boat
Each boat carries at most two people and at most `limit` kilograms. How few boats are enough? The heaviest person must go anyway, so pair them with the lightest person if that fits.

```python
def boats(weights, limit):
    weights = sorted(weights)
    light, heavy = 0, len(weights) - 1
    count = 0
    while light <= heavy:
        if weights[light] + weights[heavy] <= limit:
            light += 1
        heavy -= 1
        count += 1
    return count
print(boats([60, 90, 50, 70, 40], 120))
```

```distract
    while light < heavy:
            heavy += 1
```

## fix: As few inspections as possible
Each machine must be inspected once during its interval (start, end), both ends included. One visit covers all machines whose interval contains that moment. Return the fewest visits. The code gives 1 for `[(1, 10), (2, 3), (5, 6)]`, but 2 are needed.

- hint: Someone must visit the machine whose interval ends first. What is the latest moment for that visit?
- hint: Visiting at the earliest end covers every machine that is already running. Which sort order gives you that end?
- hint: Look at the key of the sort.

```python
def visits(intervals):
    count = 0
    last = float("-inf")           # moment of the last visit
    for start, end in sorted(intervals):
        if start > last:
            count += 1
            last = end
    return count
```

```tests
entry = "visits"
cases = [(([(1, 10), (2, 3), (5, 6)],), 2), (([(1, 4), (2, 5), (3, 6)],), 1, "one common moment"), (([],), 0, "empty"), (([(1, 2), (2, 3)],), 1, "touching"), (([(5, 6), (1, 2), (3, 4)],), 3, "separate")]
```

```solution
def visits(intervals):
    count = 0
    last = float("-inf")           # moment of the last visit
    for start, end in sorted(intervals, key=lambda i: i[1]):
        if start > last:
            count += 1
            last = end
    return count
```

## write: Late as little as possible
You have jobs as (minutes, deadline) and do them one after another from time 0. A job that ends at time t with deadline d is max(0, t - d) late. Choose the order so that the **largest** lateness is as small as possible, and return that lateness.

Possible rules: shortest job first, least spare time first, earliest deadline first. Which one survives an exchange of two neighbouring jobs?

- hint: Swap two neighbours. Only their own end times change; everything before and after stays the same.
- hint: If the job with the later deadline comes first, swapping them never makes the larger of the two latenesses worse.
- hint: Sort by deadline, add up the time, and keep the largest lateness.

```python
def worst_delay(jobs):
    pass
```

```tests
entry = "worst_delay"
cases = [(([(3, 6), (2, 8), (1, 9), (4, 9), (3, 14), (2, 15)],), 1), (([(1, 2), (10, 10)],), 1, "short job does not matter"), (([(5, 3)],), 2, "single"), (([(1, 5), (1, 5)],), 0, "nobody late"), (([],), 0, "empty")]
def big(rng, n): return ([(rng.randint(1, 50), rng.randint(1, 25 * n)) for _ in range(n)],)
sizes = [2000, 6000, 18000]
```

```solution
def worst_delay(jobs):
    time = worst = 0
    for minutes, deadline in sorted(jobs, key=lambda j: j[1]):
        time += minutes
        worst = max(worst, time - deadline)
    return worst
```

## say: How to work with a greedy idea
1. Name the choice and the order in which you look at the items. Most of the time that is a sort key.
2. Try to break it with 3 items: one long, one across a border, one tie.
3. If it survives, write the exchange in two sentences.
4. If the swap makes the plan invalid, stop and look for DP or search.

In an interview, step 3 is what separates a guess from a solution.

## recall: What do you have to show in an exchange argument?
That any best answer can be changed to contain the greedy choice, that it stays valid, and that it does not get worse. Then the choice is part of some best answer.

## recall: Why is "earliest end first" right for fitting in the most events?
The event that ends first can replace the first event of any best plan. It ends no later, so everything after it still fits, and the number of events is the same.

## recall: Give a coin system in which taking the largest coin fails, and say why.
Coins 1, 3, 4 and amount 6: greedy takes 4 + 1 + 1, the best is 3 + 3. Small coins cannot always be exchanged for a larger one, so taking the 4 is not safe.

## recall: Why does value per kilogram fail for items that cannot be cut?
Swapping in the item with the best ratio can break the weight limit or leave unusable space. With items that can be cut, equal weights can be swapped, so the rule works.

## recall: You have a greedy rule and no proof. What is the quickest way to test it?
Run it against a brute-force solution on many small random inputs and print the first difference. Small counterexamples are common when the rule is wrong.
