---
id: even-fence
title: An even fence
level: 3
concepts: [number-theory]
lookalikes: [greedy, search-answer, intervals]
tier: interview
minutes: 25
signature: def even_fence(posts: list[int]) -> int:
tell: One spacing has to fit exactly into every distance, and it should be as large as possible.
transfer: true
related: []
---
# Statement
Some posts of a fence are already in the ground. `posts` holds their positions in centimetres along a straight line, all different and in no particular order.

You want the same distance between every two neighbouring posts. The existing posts cannot be moved, and the fence keeps its two ends. You may only add new posts between them, at whole centimetres.

Return the smallest number of posts you have to add.

# Constraints
- 1 ≤ len(posts) ≤ 100,000
- 0 ≤ posts[i] ≤ 1,000,000,000
- All positions are different

# Hints
1. Suppose the final spacing is d. What must be true about d and the distance between any two existing posts?
2. Fewest posts means the largest possible spacing. Which number divides all the distances and is as large as possible?
3. It is enough to look at distances from one fixed post. If d divides two of them, it divides their difference too.
4. The spacing is the greatest common divisor of all distances to the first post. The finished fence has (last − first) / d + 1 posts.

# Coach
## Two posts are 12 apart and two others 18 apart. Which spacings are possible?
- ( ) Any spacing up to 12 :: Spacing 5 does not hit both ends of a gap of 12.
- (x) 1, 2, 3 and 6 :: The spacing must divide both distances without remainder. The largest one, 6, needs the fewest posts.
- ( ) Only 36 :: That is the least common multiple. A spacing cannot be larger than the gap.

## Trying every spacing from the largest gap down to 1 is correct. What is the problem?
- ( ) It needs too much memory :: It needs none worth mentioning.
- (x) A gap can be 1,000,000,000, so there may be a billion candidates :: The number of candidates depends on the *size* of the values, not on how many posts there are.
- ( ) It may skip the best spacing :: It tries them all, so it cannot.

## Do you have to sort the posts?
- ( ) Yes, only neighbouring distances count :: Distances to any fixed post have the same common divisors. The neighbours' distances are differences of those.
- ( ) Yes, because the result depends on their order :: The set of positions decides, not the order in the list.
- (x) No, the smallest and largest position and the gcd are enough :: Each of them needs one pass, so O(n) plus the cost of the gcds.

# Brute
time: O(n · G), where G is the distance between the ends
space: O(1)
Try every spacing from the largest possible one downwards. The first one that divides the distance of every post from the leftmost post is the answer. The number of candidates can reach a billion.

```python
def even_fence(posts):
    first, last = min(posts), max(posts)
    if first == last:
        return 0
    for d in range(last - first, 0, -1):
        if all((p - first) % d == 0 for p in posts):
            return (last - first) // d + 1 - len(posts)
```

# Optimal
time: O(n + log G)
space: O(1)
A spacing d works if every post lies a multiple of d away from the leftmost one. So d must be a common divisor of all these distances, and the largest one gives the fewest posts. Fold the distances with Euclid's algorithm. The gcd only ever shrinks, so all the folds together need O(n + log G) steps.

```python
def even_fence(posts):
    first, last = min(posts), max(posts)
    spacing = 0
    for p in posts:
        a, b = spacing, p - first
        while b:                      # Euclid
            a, b = b, a % b
        spacing = a
    if spacing == 0:                  # a single post
        return 0
    return (last - first) // spacing + 1 - len(posts)
```

# Idiomatic
time: O(n + log G)
space: O(n)
`math.gcd` accepts any number of arguments and treats 0 as neutral, so the distance of the first post to itself does no harm.

```python
from math import gcd

def even_fence(posts):
    first, last = min(posts), max(posts)
    if first == last:
        return 0
    spacing = gcd(*(p - first for p in posts))
    return (last - first) // spacing + 1 - len(posts)
```

# Correctness
Let f be the leftmost post. In a finished fence with spacing d, every post stands at f + k · d. So d divides p − f for every existing post p. In the other direction, if d divides all these distances, then posts at f, f + d, f + 2d, ..., last include all existing ones. The valid spacings are therefore exactly the common divisors.

The finished fence has (last − f)/d + 1 posts. This number falls as d grows, so the greatest common divisor gives the minimum.

# Wrong turns
- Using the smallest gap as the spacing. For posts at 0, 4 and 10 the smallest gap is 4, but 10 is not a multiple of 4. The spacing is 2.
- Taking the gcd of the positions instead of the distances. Posts at 3, 7 and 11 are evenly spaced already, but their gcd is 1.
- Halving gaps until they match. That never produces a spacing such as 3 for a gap of 9.

# Interview
- Why is the total for all gcds O(n + log G) and not O(n log G)? => After the first step, each extra round of Euclid at least shrinks the running gcd by a constant factor every two rounds. It can only do that log G times in total.
- What if the ends may be extended? => It does not help. Extra posts outside only increase the number.
- What if positions could repeat? => Count distinct positions, for example with `len(set(posts))`.

# Edge cases
- A single post: nothing to add
- Two posts: they are evenly spaced already
- Posts that are evenly spaced already
- Distances with no common factor: spacing 1

# Bug
tag: wrong-init
The code takes the gcd of the positions. That is right only if the leftmost post stands at 0. A fence that starts elsewhere has distances with other divisors than its positions.

```python
from math import gcd

def even_fence(posts):
    if len(posts) == 1:
        return 0
    spacing = gcd(*posts)
    return (max(posts) - min(posts)) // spacing + 1 - len(posts)
```

# Tests
```tests
entry = "even_fence"
examples = [
    (([10, 0, 4],), 3, "Spacing 2: 0 2 4 6 8 10. Three of these six posts exist."),
    (([3, 11, 7],), 0, "The gaps are 4 and 4 already."),
    (([1, 13, 7, 22],), 4, "Distances 12, 6 and 21 share 3. The fence needs 8 posts."),
]
edges = [(([5],), "single"), (([2, 900],), "two posts"), (([0, 1, 1000],), "coprime"), (([100, 106, 115],), "far from zero"), (([9, 6, 3, 0],), "falling")]
def gen(rng):
    d = rng.randint(1, 4)
    start = rng.randint(0, 9)
    return ([start + d * k for k in rng.sample(range(12), rng.randint(1, 5))],)
def big(rng, n):
    base = rng.sample(range(10**8), n)
    return ([5 * x + 3 for x in base],)
sizes = [2000, 10000, 40000]
```
