---
id: dp-grid
claim: If you can only move right or down, your cell is the whole story. How you got there no longer matters.
minutes: 22
---
## say: Too many routes
A robot starts in the top left corner of a grid and may move only right or down. In a 10 × 10 grid there are 48,620 routes to the opposite corner. In a 20 × 20 grid there are more than 35 billion.

Yet there are only 400 cells. Thousands of routes run through each one, and from that point on they all face the same choices.

Apply the test from [[dp-state]]: do two routes that meet in a cell have the same futures? Yes. So the state is (row, column), and nothing about the route is needed.

## predict: Count by hand first
Every cell is reached from above or from the left. What is printed for 3 rows and 4 columns?

```python
rows, cols = 3, 4
ways = [[1] * cols for _ in range(rows)]
for r in range(1, rows):
    for c in range(1, cols):
        ways[r][c] = ways[r - 1][c] + ways[r][c - 1]
print(ways[-1])
```

- ( ) [1, 2, 3, 4] :: That is the second row. The third row adds another layer.
- ( ) [1, 3, 9, 27] :: Values add up, they do not triple. Each cell is the sum of two neighbours.
- (x) [1, 3, 6, 10] :: Each cell is the one above plus the one to the left: 1 + 2 = 3, 3 + 3 = 6, 6 + 4 = 10.

## watch: Filling row by row
Follow `r` and `c`. The cell above and the cell to the left are always finished.

```python
def cheapest(toll):
    rows, cols = len(toll), len(toll[0])
    cost = [[0] * cols for _ in range(rows)]
    for r in range(rows):
        for c in range(cols):
            before = []
            if r > 0:
                before.append(cost[r - 1][c])
            if c > 0:
                before.append(cost[r][c - 1])
            cost[r][c] = toll[r][c] + min(before, default=0)
    return cost[-1][-1]

print(cheapest([[1, 3, 1], [1, 5, 1], [4, 2, 1]]))
```

## quiz: The first row
In the counting version the whole first row holds 1. What is the reason?

- ( ) Tables are always initialised with 1 :: The starting value must follow from the meaning. For the cheapest route, the first row holds running sums instead.
- (x) Only one route leads there: straight right :: Nothing lies above it, so the recurrence has only one case there.
- ( ) The start cell is included in every route :: True, and it explains the 1 in the corner. It does not explain the rest of the row.

## key: Why a table works here
Every move increases row + column by one. So no route returns to a cell, and the cells have a natural order: any order that visits "above" and "left" first.

The one-way movement is what makes this dynamic programming possible.

## quiz: Now allow all four directions
The robot may also move up and left, and you want the cheapest route. What happens to the recurrence cost(cell) = toll + min over its neighbours?

- ( ) It still works if you add two more neighbours to the min :: Then cell A needs cell B, and B needs A. No fill order makes both final.
- ( ) It works if the table is filled twice :: Two rounds repair some cells. A winding route can need many more rounds than that.
- (x) It becomes circular, so a table filled in one pass is not enough :: You need a shortest path search on a graph, which decides the order while it runs. That is a later stage.

## fix: The cell that reads the wrong edge
The cheapest route again, but written without checks for the border. For `[[1, 9], [1, 1]]` it returns the wrong cost. No error appears. Find out which cell is being read.

- hint: What does `cost[r][c - 1]` mean in Python when `c` is 0?
- hint: Index −1 reads the last cell of the row, which still holds 0 and wins every `min`.
- hint: Outside the grid the cost must be a value that never wins. Give the table an extra row and column of infinity, and one 0 that lets the start in.

```python
def cheapest(toll):
    rows, cols = len(toll), len(toll[0])
    cost = [[0] * cols for _ in range(rows)]
    for r in range(rows):
        for c in range(cols):
            above, left = cost[r - 1][c], cost[r][c - 1]
            cost[r][c] = toll[r][c] + min(above, left)
    return cost[-1][-1]
```

```tests
entry = "cheapest"
cases = [(([[1, 9], [1, 1]],), 3), (([[1, 3, 1], [1, 5, 1], [4, 2, 1]],), 7), (([ [5] ],), 5, "one cell"), (([[1, 2, 3]],), 6, "one row"), (([[1], [2], [3]],), 6, "one column")]
```

```solution
def cheapest(toll):
    rows, cols = len(toll), len(toll[0])
    inf = float("inf")
    cost = [[inf] * (cols + 1) for _ in range(rows + 1)]
    cost[0][1] = 0
    for r in range(1, rows + 1):
        for c in range(1, cols + 1):
            above, left = cost[r - 1][c], cost[r][c - 1]
            cost[r][c] = toll[r - 1][c - 1] + min(above, left)
    return cost[-1][-1]
```

## say: Padding the border
The extra row and column are called a **border** or **sentinel**. They cost a few cells and remove every `if` from the inner loop.

What you put in them depends on the combination: infinity for `min`, minus infinity for `max`, 0 for counts. It is always the "impossible" value from [[dp-transitions]].

The price is a shift: the table's cell (r, c) belongs to the grid's cell (r − 1, c − 1). Name the shift once and stay with it.

## order: Routes with a diagonal step
The robot may also move diagonally, one down and one right at once. Build the count of routes.

```python
def routes(rows, cols):
    ways = [[1] * cols for _ in range(rows)]
    for r in range(1, rows):
        for c in range(1, cols):
            above = ways[r - 1][c]
            left = ways[r][c - 1]
            corner = ways[r - 1][c - 1]
            ways[r][c] = above + left + corner
    return ways[-1][-1]
print(routes(3, 3))
```

```distract
    ways = [[1] * cols] * rows
            corner = ways[r + 1][c + 1]
```

## lab: dp
Open a grid problem and predict the next cell before each step. Then ask which cells would change if one toll in the middle were raised.

## say: When the cell is not enough
Add a rule: the robot may break through **at most two** walls. Two routes meet in a cell, one has broken no wall and the other has broken two. Their futures differ, so the cell alone is too small a state.

Add what is missing: (row, column, walls broken). The table gets three layers, and stepping onto a wall moves you from one layer to the next.

The same trick covers "at most k turns" (remember the count and the direction you came from) and "collect at least k coins". The cost is rows × columns × the number of values you added.

## quiz: How large does it get?
A 200 × 200 grid, at most 5 walls may be broken, and each state looks at 2 earlier states. How many lookups are needed, roughly?

- ( ) 200,000 :: That counts only 40,000 cells times 5. There are 6 possible values, 0 to 5, and each state reads two others.
- (x) 480,000 :: 200 × 200 cells, times 6 values for walls broken, times 2 lookups. Well under a second.
- ( ) 40,000⁵ :: Extra information multiplies by its number of values. It is not an exponent.

## write: Enough battery
Each cell changes the robot's battery: positive cells charge it, negative cells drain it. The charge must never fall below 1, not at the start and not after any cell. The start cell counts too. The robot moves right or down to the opposite corner.

Return the smallest starting charge.

Be careful with the direction. "The most charge on arrival here" and "the lowest charge on the way here" pull in different directions, so a forward table has to remember both.

- hint: Define the state from the other end: `need[r][c]` is the least charge required *before entering* cell (r, c) in order to finish.
- hint: If the next cell needs x, then this cell must leave you with at least x. So it needs x minus its own effect, and never less than 1.
- hint: Fill from the bottom right. After the last cell you need 1. Outside the grid the need is infinite.

```python
def least_charge(grid):
    pass
```

```tests
entry = "least_charge"
cases = [(([[-2, -3, 3], [-5, -10, 1], [10, 30, -5]],), 7), (([ [0] ],), 1, "one empty cell"), (([ [-4] ],), 5, "one draining cell"), (([[3, -5]],), 3), (([[2, 2], [2, 2]],), 1, "only charging"), (([[1, -3, 3], [0, -2, 0], [-3, -3, -3]],), 3)]
def big(rng, n): return ([[rng.randint(-9, 5) for _ in range(n)] for _ in range(n)],)
sizes = [12, 60, 240]
```

```solution
def least_charge(grid):
    rows, cols = len(grid), len(grid[0])
    inf = float("inf")
    need = [[inf] * (cols + 1) for _ in range(rows + 1)]
    need[rows][cols - 1] = 1
    for r in reversed(range(rows)):
        for c in reversed(range(cols)):
            after = min(need[r + 1][c], need[r][c + 1])
            need[r][c] = max(1, after - grid[r][c])
    return need[0][0]
```

## recall: Why is the cell a sufficient state when you can only move right or down?
All routes that meet in a cell have the same remaining moves and costs. Nothing about the route changes what is possible afterwards.

## recall: Why does a grid DP fail when all four directions are allowed?
Cells depend on each other in circles, so no fill order makes every read final. Use a graph search instead.

## recall: What goes wrong if you read `cost[r][c - 1]` at column 0 in Python?
Index −1 silently reads the last cell of the row. Use a border of infinity (for min) or an explicit check.

## recall: A robot may break at most k walls. How does the state change?
Add the number of walls broken so far. The table grows by a factor of k + 1.

## recall: When should a grid DP be defined from the end instead of the start?
When the requirement comes from the future, such as "enough charge to finish". Then the least need after a cell determines the need before it.
