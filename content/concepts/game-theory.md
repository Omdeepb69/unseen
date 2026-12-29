---
id: game-theory
claim: A position's value is the smallest number its moves cannot reach. Separate games add up with XOR.
minutes: 28
---
## say: Who wins with 21 matches?
21 matches lie on the table. Two players take turns removing 1, 2 or 3. Whoever takes the last one wins. Both play perfectly. Do you want to go first?

You could try all games, but there are more than 220,000 different ones from 21 matches. Most of them reach the same few situations: "14 left, my turn" is the same question no matter how it came about.

So ask about **positions**, not about games.

## say: What to expect
Interviews do ask about two-player games, usually as a [[memoization]] exercise: "can the first player win?" The first part of this lesson covers that.

Combining several games with XOR, the second part, is contest material. Nim itself is the exception. It turns up as a puzzle, because the answer is one line long.

## say: Winning and losing
Work backwards from the end. With 0 matches on your turn, you have lost: the opponent took the last one.

- A position is **winning** if at least one move leads to a losing position for the opponent.
- A position is **losing** if every move leads to a winning position.

This holds for every game in which positions never repeat, nothing is hidden, and there is no chance.

## predict: The pattern
Which numbers of matches are losing for the player whose turn it is?

```python
win = [False]
for n in range(1, 14):
    moves = [win[n - k] for k in (1, 2, 3) if k <= n]
    win.append(not all(moves))
print([n for n in range(14) if not win[n]])
```

- ( ) [0, 3, 6, 9, 12] :: From 3 you may take all three and win at once.
- (x) [0, 4, 8, 12] :: From 4 every move leaves 1, 2 or 3, and the opponent takes the rest. Then the pattern repeats.
- ( ) [0, 1, 2, 3] :: 1, 2 and 3 are won in a single move.

## say: Two tables at once
Now there are two piles, and in each turn you play on **one** of them. Is it enough to know for each pile whether it is winning?

No. Take ordinary Nim: you may remove any number from one pile. Every pile above 0 is winning on its own. But together:

- Piles 1 and 1: you take one, the opponent takes the other. **Losing.**
- Piles 1 and 2: you make it 1 and 1. **Winning.**

Both are "winning + winning", with different results. A yes or no per pile is too little. We need a number.

## say: Nim: finding balance
With two equal piles the second player wins by copying each move. Equal piles cancel out.

With more piles, write the sizes in binary and look at each column. If every column has an even number of ones, everything cancels in pairs. This is what XOR tests: it is 0 exactly when all columns are even.

**From 0, every move destroys the balance.** One pile changes, so at least one column gets one more or one fewer.

**From anything else, one move restores it.** Let x be the XOR. Take a pile p that has a one in the highest column of x. Then p XOR x is smaller than p, so you may reduce the pile to it.

The end, no matches at all, has XOR 0. So whoever faces 0 loses.

## predict: The balancing move
Piles 3, 4 and 6. Which reductions leave the opponent an XOR of 0?

```python
piles = [3, 4, 6]
x = 0
for p in piles:
    x ^= p
print(x, [(p, p ^ x) for p in piles if p ^ x < p])
```

- (x) 1 [(3, 2)] :: 3 ^ 4 ^ 6 = 1. Only 3 has a one in the last column, so 3 becomes 2. Check: 2 ^ 4 ^ 6 = 0.
- ( ) 1 [(3, 2), (4, 5), (6, 7)] :: 4 ^ 1 = 5 would mean adding a match. Piles may only shrink.
- ( ) 13 [] :: 13 is the ordinary sum. The columns are added without carrying.

## key: The number of a position
The **Grundy number** of a position is the smallest number 0, 1, 2, ... that none of its moves leads to. 0 means losing.

A position with value g behaves like a Nim pile of size g. Several independent games together are worth the XOR of their numbers.

## say: Why any game is a Nim pile
Suppose the moves of a position lead to the numbers 0, 1, 2 and 5. The smallest missing one is 3.

You can move to 0, 1 or 2, exactly as from a pile of 3. You can also move to 5, which a pile of 3 cannot do. Does that help? No. From a position worth 5 the opponent can move **back to 3**, because all smaller numbers are reachable. You have gained nothing.

You can never stay at 3, since 3 is missing among the moves. So the strategy for Nim works word for word. "Smallest missing number" is often called **mex**, for minimum excluded.

This is the Sprague-Grundy theorem.

## watch: Grundy numbers of a small game
Allowed: remove 1, 3 or 4. `reach` holds the numbers of the next positions, and `g` climbs to the first one missing.

```python
moves = (1, 3, 4)
grundy = [0]
for n in range(1, 10):
    reach = {grundy[n - k] for k in moves if k <= n}
    g = 0
    while g in reach:
        g += 1
    grundy.append(g)
print(grundy)
```

## quiz: Adding up two games
Two heaps under the rule above have Grundy numbers 2 and 2. Whose position is it?

- ( ) The player to move wins, both heaps are winning :: Each alone is winning. Together the opponent can answer every move in the other heap.
- ( ) It depends on the exact heap sizes :: For the question of who wins, the numbers contain everything about the heaps.
- (x) The player to move loses, 2 XOR 2 is 0 :: Any move changes one of the numbers, and the opponent can make them equal again.

## order: Grundy numbers by recursion
Positions can be anything hashable. Here a heap is **split** into two unequal heaps, and who cannot move loses. A move leads to two games at once, so its value is an XOR. Put the lines in order.

```python
from functools import cache
@cache
def grundy(n):
    reach = set()
    for a in range(1, (n + 1) // 2):
        reach.add(grundy(a) ^ grundy(n - a))
    g = 0
    while g in reach:
        g += 1
    return g
print([grundy(n) for n in range(1, 12)])
```

```distract
        reach.add(grundy(a) + grundy(n - a))
    g = max(reach) + 1
```

## fix: The largest is not the point
Several heaps, and in each turn you remove a number from `moves` from one heap. Who cannot move loses. `first_wins` should return whether the first player wins. For moves (2, 3) it is sometimes wrong.

- hint: Compute by hand for moves (2, 3): positions 0 and 1 have number 0, position 2 has number 1.
- hint: What are the reachable numbers from position 5, and which number is the smallest one missing?
- hint: `max(reach) + 1` skips gaps. Count up from 0 instead.

```python
def first_wins(heaps, moves):
    grundy = [0]
    for n in range(1, max(heaps, default=0) + 1):
        reach = {grundy[n - k] for k in moves if k <= n}
        grundy.append(max(reach, default=-1) + 1)
    x = 0
    for h in heaps:
        x ^= grundy[h]
    return x != 0
```

```tests
entry = "first_wins"
cases = [(([5], (2, 3)), False, "a gap below the maximum"), (([1], (2, 3)), False, "no move"), (([4, 4], (2, 3)), False, "equal heaps"), (([2, 4], (2, 3)), True), (([], (1,)), False, "nothing there"), (([21], (1, 2, 3)), True), (([4, 8], (1, 2, 3)), False)]
```

```solution
def first_wins(heaps, moves):
    grundy = [0]
    for n in range(1, max(heaps, default=0) + 1):
        reach = {grundy[n - k] for k in moves if k <= n}
        g = 0
        while g in reach:
            g += 1
        grundy.append(g)
    x = 0
    for h in heaps:
        x ^= grundy[h]
    return x != 0
```

## write: Knights on a board
A knight stands on an n × n board. It may move by (−2, −1), (−2, +1), (−1, −2) or (+1, −2), as (row, column), so it always gets closer to the corner (0, 0). Several knights may share a square. In each turn a player moves **one** knight. Who cannot move loses.

Return whether the first player wins, given the list of positions.

- hint: Each knight is a game of its own. Compute one Grundy number per square.
- hint: The knights are combined with XOR.
- hint: Every move lowers row + column, so the recursion ends. Cache the squares, since many knights reach the same ones.

```python
def knights(n, places):
    pass
```

```tests
entry = "knights"
cases = [((4, [(0, 0)]), False, "stuck in the corner"), ((4, [(2, 1)]), True), ((8, [(3, 3), (3, 3)]), False, "two alike"), ((8, []), False, "no knights"), ((8, [(3, 3)]), True), ((8, [(7, 7), (2, 1)]), True)]
def big(rng, n): return (n, [(rng.randrange(n), rng.randrange(n)) for _ in range(200)])
sizes = [10, 40, 120]
```

```solution
from functools import cache

def knights(n, places):
    steps = ((-2, -1), (-2, 1), (-1, -2), (1, -2))

    @cache
    def grundy(r, c):
        reach = set()
        for dr, dc in steps:
            a, b = r + dr, c + dc
            if 0 <= a < n and 0 <= b < n:
                reach.add(grundy(a, b))
        g = 0
        while g in reach:
            g += 1
        return g

    x = 0
    for r, c in places:
        x ^= grundy(r, c)
    return x != 0
```

## say: Large numbers and patterns
If heaps have 10¹² matches, no table will do. Compute the first hundred Grundy numbers and look at them. For a fixed set of moves they are **periodic** sooner or later, since each number depends only on the last few. "Remove 1 to k" gives n mod (k + 1).

A pattern in a table is a conjecture. Before you rely on it, prove it by induction, or test it far beyond the point where it appears.

## say: Where the theory does not apply
- **Points instead of a last move**: "who collects more?" needs a DP over the best difference in score. XOR says nothing about scores.
- **Different moves for the two players**, as in chess. Grundy numbers require that both have the same moves in the same position.
- **Whoever moves last loses.** For Nim the strategy changes only when all heaps have size 1. For other games it can be much harder.
- **Positions that repeat**: then a game can last for ever, and draws appear.

## recall: What makes a position losing, and what makes it winning?
Losing: every move leads to a winning position, or there is no move. Winning: at least one move leads to a losing position.

## recall: Why does XOR 0 mean that the player to move loses at Nim?
Every move changes one pile and breaks the balance. From any unbalanced state there is a move back to XOR 0. So the opponent can always restore it, down to the empty table.

## recall: Why does a move to a larger Grundy number not help?
From a position of value 5 all smaller values are reachable, so the opponent can move back to the old value. Only moves to smaller values matter.

## recall: Why is "winning or losing" not enough for a combination of games?
Piles 1 and 1 lose, piles 1 and 2 win, although each pile alone is winning. The combination depends on the full number, which XOR joins.

## recall: Name two kinds of games where Grundy numbers do not work.
Games decided by score, and games in which the two players have different moves. Also games that can repeat positions, and those where the last move loses.
