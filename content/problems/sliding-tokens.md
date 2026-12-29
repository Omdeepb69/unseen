---
id: sliding-tokens
title: Tokens on the strip
level: 5
concepts: [game-theory, bits]
lookalikes: [memoization, greedy, two-pointers]
tier: contest
minutes: 40
signature: def first_player_wins(tokens: list[int]) -> bool:
tell: Two players, the same moves for both, last move wins, and far too many positions to search.
transfer: true
related: [every-kth-seat]
---
# Statement
A long strip of paper has squares numbered 0, 1, 2, ... from the left. Tokens lie on some squares, never two on the same one. `tokens` lists their squares in any order.

Two players take turns. In each turn, a player picks **one** token and slides it any number of squares to the left, at least one. A token may not jump over another token, may not land on one, and may not leave the strip.

The player who cannot move loses. Both play perfectly. Return `True` if the player who moves first wins.

# Constraints
- 0 ≤ len(tokens) ≤ 100,000
- 0 ≤ tokens[i] ≤ 1,000,000,000, all different

# Hints
1. Play with two tokens that lie side by side somewhere in the middle. The opponent moves the left one by 5. What can you do?
2. So the exact places matter less than the gaps. Pair up the tokens, starting from the right. Which moves make the gap inside a pair smaller, and which make it larger?
3. Moving the right token of a pair is like taking matches from a pile. Moving the left one makes the pile larger. Can the opponent undo that?
4. The gaps inside the pairs are the piles of a Nim game. If the number of tokens is odd, the leftmost token is paired with the left edge.

# Coach
## Why is a search over all positions impossible?
- (x) The number of positions explodes with the number of tokens and squares :: 5 tokens on 1,000 squares already have over 8,000,000,000,000 placements.
- ( ) The game can go on for ever :: Every move goes to the left, so the sum of all squares falls. The game always ends.
- ( ) The players have different moves :: Both may move any token.

## Two tokens on 10 and 11, no others. The first player moves the left one from 10 to 4. What is a winning reply?
- ( ) Move the same token on to 0 :: Then the first player can move the other one next to it, to 1, and you have no move left.
- (x) Move the right one from 11 to 5 :: The gap is 0 again. Every such move can be answered, until the left token cannot move any more.
- ( ) Move the right one from 11 to 6 :: That leaves a gap of 1, and the first player closes it.

## Tokens on 2, 5, 6, 9 and 14. Which gaps count?
- ( ) All gaps between neighbours: 2, 0, 2, 4 :: Moving one token changes two of them. So they are not independent piles.
- ( ) The gaps in the pairs (2, 5) and (6, 9): 2 and 2 :: The pairs must be formed from the right. Otherwise the token on 14 is left over, although it has the most freedom.
- (x) The gaps in the pairs (9, 14) and (5, 6), and the free squares left of 2: 4, 0, 2 :: With an odd number, the leftmost token is paired with the edge. It has two free squares.

# Brute
time: exponential
space: exponential
Try all moves and remember the results. A position is winning if some move leads to a losing one. This serves to check the theory on small strips.

```python
from functools import cache

def first_player_wins(tokens):
    @cache
    def wins(state):
        for i, here in enumerate(state):
            wall = state[i - 1] if i else -1
            for to in range(wall + 1, here):
                if not wins(state[:i] + (to,) + state[i + 1:]):
                    return True
        return False
    return wins(tuple(sorted(tokens)))
```

# Optimal
time: O(n log n)
space: O(n)
Sort the tokens. Pair them from the right, and pair a leftover token with the edge, which acts like a token on square −1. The free squares inside each pair are the piles of Nim. The first player wins exactly if their XOR is not 0.

```python
def first_player_wins(tokens):
    line = sorted(tokens)
    if len(line) % 2:
        line.insert(0, -1)               # the edge as partner
    x = 0
    for i in range(0, len(line), 2):
        x ^= line[i + 1] - line[i] - 1
    return x != 0
```

# Idiomatic
time: O(n log n)
space: O(n)
Sorted from the right, the pairs are neighbours at even places, and `zip_longest` supplies the edge if a partner is missing.

```python
from functools import reduce
from itertools import zip_longest
from operator import xor

def first_player_wins(tokens):
    line = sorted(tokens, reverse=True)
    pairs = zip_longest(line[::2], line[1::2], fillvalue=-1)
    return reduce(xor, (b - a - 1 for b, a in pairs), 0) != 0
```

# Correctness
Let X be the XOR of the gaps inside the pairs. We show: with X ≠ 0 the player to move wins, with X = 0 they lose. By induction over the sum of all squares, which falls with every move.

**X ≠ 0.** As in Nim, some gap g can be reduced to g XOR X. Slide the right token of that pair to the left by the difference. This is possible, because only free squares lie in the gap. Now X = 0.

**X = 0.** Each move changes exactly one gap, since each token belongs to one pair. If a right token moves, its gap shrinks and X becomes nonzero. If a left token moves by d squares, its gap grows by d. The opponent answers by moving the right token of the same pair by d squares, and X is 0 again. In both cases the opponent can hand back X = 0. If no move is possible, the player loses, and in that position all gaps are 0, so X = 0.

# Wrong turns
- Taking all gaps between neighbours as piles. A move changes two gaps at once.
- Pairing from the left. With tokens on 0, 1 and 5, the token on 5 would be the leftover. The first player wins by moving it to 2.
- Counting whether the total number of free squares is odd. A player may move several squares at once.

# Interview
- Which move wins? => Find a pair whose gap g satisfies g XOR X < g, and move its right token until the gap is g XOR X.
- Why does making a gap larger not help? => The opponent restores the old gap at once. Since the tokens only move left, this can happen only a limited number of times.
- What if a token may move at most 3 squares? => Replace each gap by its remainder by 4. That is the Grundy number of a pile from which at most 3 are taken. The answer to a growing gap still works.

# Edge cases
- No tokens: the first player cannot move and loses.
- One token on square 0: no move.
- One token elsewhere: the first player moves it to 0 and wins.
- All tokens packed at the left edge.

# Bug
tag: missing-case
The tokens are paired from the left, and a leftover token on the right is ignored. But that token can move, and its moves matter.

```python
def first_player_wins(tokens):
    line = sorted(tokens)
    x = 0
    for i in range(0, len(line) - 1, 2):
        x ^= line[i + 1] - line[i] - 1
    return x != 0
```

# Tests
```tests
entry = "first_player_wins"
examples = [
    (([10, 11],), False, "every move of the left token is answered with the right one"),
    (([3],), True, "slide it to square 0, and the opponent is stuck"),
    (([5, 0, 1],), True, "sliding 5 to 2 leaves no moves"),
]
edges = [(([],), "empty"), (([0],), "single"), (([2, 1, 0],), "packed"), (([0, 2, 4, 6],), "equal gaps"), (([14, 2, 9, 5, 6],), "odd number")]
def gen(rng): return (rng.sample(range(9), rng.randint(0, 4)),)
def big(rng, n):
    return (rng.sample(range(10**9), n),)
sizes = [2000, 8000, 30000]
```
