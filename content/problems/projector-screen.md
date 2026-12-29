---
id: projector-screen
title: The widest screen
level: 3
concepts: [two-pointers]
lookalikes: [monotonic-stack, sliding-window, sort-patterns]
tier: interview
minutes: 25
signature: def largest_screen(posts: list[int]) -> int:
tell: Two positions are chosen, and the value is distance times the smaller of the two, so only one side limits it.
transfer: false
related: [counterweights, neutral-trios]
---
# Statement
Posts stand in a straight line, one metre apart. `posts[i]` is the height of post i.

You want to hang a rectangular screen between two posts. Its lower edge touches the ground, its width is the distance between the two posts, and it can be no taller than the **shorter** of them. Posts standing between the two can be folded away, so they do not matter.

Return the largest possible area of the screen.

# Constraints
- 2 ≤ len(posts) ≤ 100,000
- 0 ≤ posts[i] ≤ 10,000

# Hints
1. Which pair of posts gives the widest possible screen? What would a narrower one need in order to beat it?
2. Start with the two outermost posts. One is shorter. If you keep that shorter post and move the other one inwards, can the area grow?
3. Every remaining pair that uses the shorter post is narrower and no taller. What does that allow you to do with this post?
4. Always move the pointer at the shorter post inwards, and keep the best area seen.

# Coach
## Two posts have heights 3 and 8. What limits the screen?
- ( ) The 8, because it carries more :: A screen of height 8 would stick out above the post of height 3.
- (x) The 3, together with the distance :: Area = distance × 3. The extra height of the other post is not used.
- ( ) The average of 3 and 8 :: The screen is a rectangle, so its top is level and must stay below both posts.

## You are looking at the outermost pair, heights 3 and 8. Which posts can be ruled out?
- (x) The post of height 3 :: This pair is the widest one it can be part of, and its height already limits the area. No other partner improves it.
- ( ) The post of height 8 :: It was limited by its partner. Together with another tall post it may give a much bigger screen.
- ( ) Neither, without looking at the posts in between :: The posts in between can only make the pair narrower, and the 3 stays the limit. That is enough to decide.

## Why is sorting the posts by height a poor start?
- ( ) Sorting is slower than O(n²) :: Sorting costs O(n log n), which is less.
- ( ) Several posts may have an equal height :: Equal heights cause no problem for sorting.
- (x) It hides how far apart the posts are :: You could carry the positions along, but the direct argument needs no sorting at all.

# Brute
time: O(n²)
space: O(1)
Compute the area for every pair of posts and keep the largest. For 100,000 posts that is about 5,000,000,000 pairs.

```python
def largest_screen(posts):
    best = 0
    n = len(posts)
    for i in range(n):
        for j in range(i + 1, n):
            best = max(best, (j - i) * min(posts[i], posts[j]))
    return best
```

# Optimal
time: O(n)
space: O(1)
Begin with the widest pair. Measure it, then drop the shorter post, because it has already had its widest partner. Repeat until the pointers meet. If both have the same height, either may go.

```python
def largest_screen(posts):
    left, right = 0, len(posts) - 1
    best = 0
    while left < right:
        height = min(posts[left], posts[right])
        best = max(best, height * (right - left))
        if posts[left] < posts[right]:
            left += 1
        else:
            right -= 1
    return best
```

# Idiomatic
time: O(n)
space: O(1)
The same argument, with a shortcut: after measuring, skip every post that is no taller than the current height. Such a post would give a narrower and no taller screen. It often saves many steps in practice.

```python
def largest_screen(posts):
    left, right = 0, len(posts) - 1
    best = 0
    while left < right:
        h = min(posts[left], posts[right])
        best = max(best, h * (right - left))
        while left < right and posts[left] <= h:
            left += 1
        while left < right and posts[right] <= h:
            right -= 1
    return best
```

# Correctness
**Claim.** When a post is dropped, no pair that includes it and lies within `left..right` is larger than the area measured now.

Say the left post is dropped, so `posts[left] ≤ posts[right]`. Any other partner k lies between them. The width k − left is smaller than right − left, and the height is at most `posts[left]`, the height measured now. So its area is not larger. The case for the right post is the mirror image.

Every pair is therefore either measured directly or covered by a measured pair that is at least as large. The maximum is never missed.

# Wrong turns
- Moving the taller post. For `[2, 9, 9]` that drops a 9 first and loses the best pair, 9 and 9.
- Mixing this up with trapped rain water, where the posts in between do matter.
- Using the taller post's height, or using `right - left + 1` as the width. The distance between posts 0 and 1 is 1, not 2.

# Interview
- What if the heights are equal, which pointer moves? => Either one. Both posts are limited by the same height at their widest, so both are finished.
- What if you also need the two posts? => Store `left` and `right` whenever the best area improves.
- What if posts in between could not be folded away? => Then the lowest post in a stretch limits the height. That is the largest rectangle in a histogram, solved with a monotonic stack.

# Edge cases
- Two posts: the only pair.
- A post of height 0 at an end.
- All posts equal: the outermost pair wins.
- Two very tall posts next to each other: width 1 may still win.

# Bug
tag: wrong-pointer
The pointer at the **taller** post moves. The shorter post stays and keeps limiting the area while the width shrinks, so better pairs further in are thrown away.

```python
def largest_screen(posts):
    left, right = 0, len(posts) - 1
    best = 0
    while left < right:
        height = min(posts[left], posts[right])
        best = max(best, height * (right - left))
        if posts[left] > posts[right]:
            left += 1
        else:
            right -= 1
    return best
```

# Tests
```tests
entry = "largest_screen"
examples = [
    (([2, 9, 4, 8, 3],), 16, "posts 1 and 3: distance 2, height 8"),
    (([4, 1, 1, 4],), 12, "the outermost posts: distance 3, height 4"),
    (([1, 1],), 1, "only one pair"),
]
edges = [(([0, 0, 0],), "zeros"), (([5, 5, 5, 5],), "all-equal"), (([1, 2, 3, 4, 5],), "rising"), (([1, 50, 50, 1],), "tall-middle"), (([0, 7],), "boundary")]
def gen(rng):
    n = rng.randint(2, 9)
    return ([rng.randint(0, 9) for _ in range(n)],)
def big(rng, n):
    return ([rng.randint(0, 10000) for _ in range(n)],)
sizes = [2000, 6000, 18000]
```
