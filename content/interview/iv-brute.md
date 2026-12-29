---
id: iv-brute
claim: The slow solution, said early, is a safety net, and it shows you which work is worth removing.
minutes: 18
---
## say: Two minutes that pay off
You read the task and see at once how to do it slowly. You also sense that something faster exists. Many people now say nothing about the slow way and search in silence for the fast one.

If they do not find it, they have shown nothing after ten minutes, not even that they understood the problem.

Say the slow way first. It takes a minute, proves that you have understood, and gives you something to return to. Above all it is **raw material**: the fast solution is usually the slow one without its repeated work.

## say: Four sentences
A brute force needs no code at first. Say:

1. **The idea**: "I could check every pair of prices."
2. **The cost**: "That is n² / 2 pairs, so O(n²)."
3. **The verdict**: "With 100,000 prices that is 5,000,000,000 checks, which is too slow."
4. **The waste**: "For every price, I search the whole rest for its partner. That search repeats."

The fourth sentence is the valuable one. It turns "I have to find something faster" into "I have to speed up this one search". For a search by value you know a tool: a dictionary or a set.

## quiz: Everybody can see it is slow
The slow way is clear to both of you. Should you mention it at all?

- ( ) No, it makes you look as if you knew nothing better :: That impression arises if you stop there. One sentence on the cost and one on the waste prevent it.
- (x) Yes, briefly, with its cost and its waste :: Thirty seconds are enough. It confirms that you mean the same problem, and it leads to the next step.
- ( ) Yes, and write it out in full before you think any further :: Writing it out costs ten minutes. Do that only if it is fast enough or if you need it as a fallback.

## say: From the waste to the idea
**You:** I look for two prices with difference `k`. The direct way compares all pairs, O(n²). With 100,000 prices that is too slow.

**Interviewer:** What could you do about it?

**You:** Let me see where the time goes. I fix a price x. Then I walk through the list and look for x + k. So the inner loop answers a single question: "Is x + k in the list?"

**Interviewer:** Go on.

**You:** A set answers that in O(1) on average. I build it once, then ask once per price. That makes O(n) time and O(n) memory.

There was no flash of inspiration in this. The inner loop was put into words as a question, and then somebody looked for a structure that answers it.

## optimise: Remove the repeated search
Count the **different** values x in `prices` for which x + k is also in `prices`. The value `k` is positive. The starter is correct but searches the list for each value.

- hint: Put the inner work into words as a question about one value.
- hint: Which container answers "is it in there?" without a search?

```python
def count_steps(prices, k):
    done = []
    for x in prices:
        if x not in done:
            for y in prices:
                if y == x + k:
                    done.append(x)
                    break
    return len(done)
```

```tests
entry = "count_steps"
cases = [(([1, 5, 3, 4, 2], 2), 3), (([1, 1, 3], 2), 1, "repeated value"), (([], 1), 0, "empty"), (([7], 3), 0, "single"), (([-3, 0, 3], 3), 2, "negatives")]
def big(rng, n): return ([rng.randrange(3 * n) for _ in range(n)], 1)
sizes = [1500, 5000, 16000]
```

```solution
def count_steps(prices, k):
    values = set(prices)
    return sum(x + k in values for x in values)
```

## key: Name the waste
Ask of every slow solution: **which question does it answer again and again?**

The answer to that names the structure or the order you need.

## quiz: Is it worth writing down?
The statement says: at most 500 cities. Your brute force compares all pairs, about 125,000 checks. What do you do?

- ( ) Look for an O(n) solution, since O(n²) always counts as bad :: At this size it runs in a few hundredths of a second. The effort buys nothing noticeable.
- (x) Point out that this is fast enough, and offer to write it :: "125,000 checks are fine. Shall I write that, or are you interested in a version for larger inputs?" Then the interviewer decides.
- ( ) Write it down without comment and hope that nobody asks :: The calculation is your argument. Without it, the choice looks like a lack of ideas.

## run: The second use: a check
The slow version is easy to get right. If you can run code, let it check the fast one on small random inputs. Change `x + k` to `x - k` in one of the two and see how quickly a difference shows up.

```python
import random

def slow(prices, k):
    return len({x for x in prices for y in prices if y == x + k})

def fast(prices, k):
    values = set(prices)
    return sum(x + k in values for x in values)

for _ in range(500):
    a = [random.randint(0, 9) for _ in range(random.randint(0, 6))]
    k = random.randint(1, 4)
    if slow(a, k) != fast(a, k):
        print("differs:", a, k)
        break
else:
    print("500 random cases agree")
```

## quiz: Where is the waste?
Task: for each day, give the total sales up to and including that day. The brute force computes `sum(sales[:i + 1])` for every day i. Which sentence describes the waste best?

- ( ) "The slice needs additional memory." :: True, but without the slice the time would still be quadratic.
- ( ) "The outer loop runs too often." :: There are n results, so n steps are the minimum.
- (x) "Each sum adds up all earlier days again." :: The sum up to yesterday is known already. Keeping it turns O(n²) into O(n).

## say: When the fast way does not come
If after a few minutes you see no improvement, do not let go of the net. Say:

"I do not see a faster way yet. I would write the O(n²) version now, so that we have something correct, and look for the waste while writing."

Often this helps in itself: writing the inner loop makes you look closely at what it does. And if nothing better comes, you leave with working code, a correct cost analysis and a clear description of the bottleneck.

What you should do if you have no idea at all, not even a slow one, is the subject of [[iv-stuck]].

## recall: Which four sentences belong to a brute force?
The idea, its cost, whether that is acceptable for the given size, and which work it repeats.

## recall: How does a brute force lead to the better solution?
Put the inner loop into words as a question. If the same question is asked again and again, find a structure or an order that answers it faster.

## recall: When do you write the brute force as code?
If it is fast enough for the given size, if you find nothing better within a few minutes, or if you need it to check the fast version.
