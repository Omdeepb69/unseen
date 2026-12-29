---
id: geometry
claim: One subtraction of two products tells left from right. Most geometry is built from that sign.
minutes: 28
---
## say: Left or right?
You drive from A to B and then on to C. Do you turn left, turn right, or go straight on?

Your eye sees it at once. In code the first idea is to compare slopes: the slope of AB is (B.y − A.y) / (B.x − A.x). That breaks when AB is vertical, since you divide by 0. It also gets confused when you drive leftwards. And division produces rounding errors.

There is a test without division and without special cases. It carries almost everything in this lesson.

## say: Where geometry shows up
Interviews stay on the edge of this field: do two rectangles overlap, which k points are closest, how many points lie on one line. For those you need clean case handling and the first half of this lesson.

Convex hulls and intersecting segments are contest material. They are used in maps, games and robotics.

## predict: Why not decimals?
The three points (0, 0), (0.1, 0.3) and (0.3, 0.9) lie on a line. Does this test agree?

```python
print(0.1 * 0.9 == 0.3 * 0.3, 0.1 * 3 == 0.3)
```

- ( ) True True :: 0.1 and 0.3 cannot be stored exactly in binary, so products can differ in the last place.
- ( ) True False :: The first comparison also involves rounded factors, and here the results differ.
- (x) False False :: The two sides differ by about one part in 10¹⁶. With whole numbers the same test would be exact.

## say: The signed area
Take two arrows from A: to B with (x1, y1), and to C with (x2, y2). They span a parallelogram. Its area is

x1·y2 − y1·x2

To see this, draw the box around both arrows and cut off the corners. What matters more is the **sign**. Test it: with the arrow (1, 0) to the right and (0, 1) upwards the value is 1 · 1 − 0 · 0 = +1. Exchange the two and it is −1.

So the value is positive when the second arrow points to the left of the first, negative when it points right, and 0 when both lie on one line. It is called the **cross product**. For whole numbers Python computes it exactly, however large they are.

## predict: Three turns
What prints?

```python
def cross(a, b, c):
    return ((b[0] - a[0]) * (c[1] - a[1])
            - (b[1] - a[1]) * (c[0] - a[0]))

a, b = (0, 0), (4, 2)
print(cross(a, b, (1, 3)), cross(a, b, (3, 0)),
      cross(a, b, (6, 3)))
```

- (x) 10 -6 0 :: (1, 3) lies to the left of the line, (3, 0) to the right, and (6, 3) on it.
- ( ) -10 6 0 :: That is the result for the drive from b to a. Turning around exchanges left and right.
- ( ) 10 -6 6 :: (6, 3) continues the direction (4, 2), since 6/4 = 3/2. There is no area.

## quiz: What the size says
`cross(a, b, c)` is 10. Besides "left turn", what else do you know?

- ( ) c is 10 away from the line :: The distance is 10 divided by the length of ab. The value grows with that length.
- ( ) The angle at a is 10 degrees :: The value mixes the angle with both lengths, so it cannot be read as an angle.
- (x) The triangle a, b, c has area 5 :: The value is the area of the parallelogram, twice the triangle.

## say: Do two segments cross?
Segment AB and segment CD cross properly when each one separates the ends of the other:

- C and D lie on different sides of the line AB, and
- A and B lie on different sides of the line CD.

One condition alone is not enough: CD can pass the **line** AB far outside the segment.

The delicate cases have a cross product of 0: an end touches the other segment, or all four points are on one line. Then a second question decides: is the point inside the box of the segment, between the smallest and the largest x and y?

## key: The sign
cross(a, b, c) is positive for a left turn, negative for a right turn, 0 on a line.

It uses only subtraction and multiplication. With whole numbers it is exact, without slopes, angles or special cases for vertical lines.

## say: A rubber band around the points
Put a rubber band around nails in a board. It touches only the outer ones: the **convex hull**.

Walk along the band counterclockwise and you only ever turn left. That is the whole idea of the algorithm:

1. Sort the points by x, then y ([[sort-patterns]]).
2. Go from left to right and keep a list of points of the lower edge.
3. When the new point would cause a turn that is not to the left, the last point is not on the edge. Remove it and check again.

The upper edge is built in the same way, from right to left.

## watch: The lower edge
`hull` is a stack. Watch (2, 2) be added and then removed, because (3, 0) lies below it.

```python
def cross(a, b, c):
    return ((b[0] - a[0]) * (c[1] - a[1])
            - (b[1] - a[1]) * (c[0] - a[0]))

def lower(points):
    hull = []
    for p in sorted(points):
        while len(hull) >= 2 and cross(hull[-2], hull[-1], p) <= 0:
            hull.pop()               # not a left turn
        hull.append(p)
    return hull

print(lower([(2, 2), (0, 1), (5, 1), (3, 0), (4, 3), (1, 0)]))
```

## quiz: Why is a removed point gone for good?
`b` is removed because a → b → p is not a left turn. Might b belong to the lower edge after all, thanks to a later point?

- (x) No, b lies on or above the segment from a to p :: Later points only push the edge further down, so b stays on or above it.
- ( ) Yes, so b must be tried again at the end :: The band already passes below b with a and p alone. More points never lift it.
- ( ) No, because the points are sorted by x :: Sorting makes the walk possible, but it does not show that b is useless.

## order: Area of a polygon
The corners are given in order. Add the cross products of neighbouring corners as seen from the origin. Parts outside the polygon are counted once positively and once negatively. Put the lines in order.

```python
def area(corners):
    twice = 0
    for i in range(len(corners)):
        x1, y1 = corners[i - 1]
        x2, y2 = corners[i]
        twice += x1 * y2 - y1 * x2
    return abs(twice) / 2
print(area([(0, 0), (4, 0), (4, 3), (0, 3)]))
print(area([(1, 1), (5, 1), (1, 4)]))
```

```distract
        twice += abs(x1 * y2 - y1 * x2)
        x2, y2 = corners[i + 1]
```

## fix: Points on the way
`on_segment(a, b, p)` should say whether p lies on the segment from a to b, ends included. It answers True for some points that are not on it.

- hint: Try a = (0, 0), b = (2, 2), p = (5, 5).
- hint: A cross product of 0 says that p is on the **line**. The line does not end at b.
- hint: Also check that p lies between a and b, in x and in y. Both are needed when the segment is vertical or horizontal.

```python
def on_segment(a, b, p):
    turn = ((b[0] - a[0]) * (p[1] - a[1])
            - (b[1] - a[1]) * (p[0] - a[0]))
    return turn == 0
```

```tests
entry = "on_segment"
cases = [(((0, 0), (2, 2), (5, 5)), False, "beyond the end"), (((0, 0), (4, 2), (2, 1)), True), (((3, 1), (3, 5), (3, 9)), False, "vertical"), (((3, 5), (3, 1), (3, 2)), True, "vertical, downwards"), (((0, 0), (4, 0), (4, 0)), True, "end point"), (((0, 0), (4, 2), (2, 2)), False)]
```

```solution
def on_segment(a, b, p):
    turn = ((b[0] - a[0]) * (p[1] - a[1])
            - (b[1] - a[1]) * (p[0] - a[0]))
    return (turn == 0
            and min(a[0], b[0]) <= p[0] <= max(a[0], b[0])
            and min(a[1], b[1]) <= p[1] <= max(a[1], b[1]))
```

## write: Do the paths meet?
Return whether the segments `a`-`b` and `c`-`d` share at least one point. Touching counts. A segment may lie on top of the other, or be a single point.

- hint: Compute four signs: c and d against the line ab, a and b against the line cd.
- hint: If the signs differ in both pairs, the segments cross.
- hint: Otherwise they can only meet where a sign is 0 and that point lies in the box of the other segment.

```python
def meet(a, b, c, d):
    pass
```

```tests
entry = "meet"
cases = [(((0, 0), (4, 4), (0, 4), (4, 0)), True, "proper crossing"), (((0, 0), (4, 0), (2, 0), (2, 3)), True, "touching"), (((0, 0), (1, 1), (2, 2), (3, 3)), False, "same line, apart"), (((0, 0), (3, 3), (2, 2), (5, 5)), True, "overlapping"), (((0, 0), (4, 0), (5, -1), (5, 1)), False, "crosses the line only"), (((0, 0), (4, 0), (0, 1), (4, 1)), False, "parallel"), (((1, 1), (1, 1), (0, 0), (2, 2)), True, "a single point"), (((0, 0), (2, 2), (2, 2), (4, 0)), True, "shared corner")]
```

```solution
def meet(a, b, c, d):
    def side(p, q, r):
        v = ((q[0] - p[0]) * (r[1] - p[1])
             - (q[1] - p[1]) * (r[0] - p[0]))
        return (v > 0) - (v < 0)

    def in_box(p, q, r):
        return (min(p[0], q[0]) <= r[0] <= max(p[0], q[0])
                and min(p[1], q[1]) <= r[1] <= max(p[1], q[1]))

    s1, s2 = side(a, b, c), side(a, b, d)
    s3, s4 = side(c, d, a), side(c, d, b)
    if s1 != s2 and s3 != s4:
        return True
    return (s1 == 0 and in_box(a, b, c)
            or s2 == 0 and in_box(a, b, d)
            or s3 == 0 and in_box(c, d, a)
            or s4 == 0 and in_box(c, d, b))
```

## say: Habits that prevent trouble
- **Stay with whole numbers.** Compare squared distances instead of taking roots. Compare fractions a/b < c/d as a·d < c·b for positive b and d.
- **If floats are unavoidable**, never test for == 0. Use `abs(v) < 1e-9`, or `math.isclose`.
- **To group slopes in a dictionary**, store the direction as a reduced pair: divide by `math.gcd(dx, dy)` and fix the sign.
- **Think of the bad inputs first**: equal points, all points on one line, fewer than three points, vertical segments.

For distances use `math.hypot` or `math.dist`. For sorting by angle, `math.atan2` is convenient, but not exact.

## recall: What does the sign of cross(a, b, c) tell you, and why is it better than comparing slopes?
Positive is a left turn, negative a right turn, 0 means on one line. It needs no division, so vertical lines are no special case, and it is exact for whole numbers.

## recall: Why do you need two side tests to decide whether two segments cross?
One test only shows that the ends of one segment lie on both sides of the other's infinite line. The crossing may be outside the segment. Both segments must separate each other.

## recall: Why may the hull algorithm throw away a point for ever?
If a → b → p is not a left turn, b lies on or above the segment from a to p. Further points can only move the lower edge down, never up to b.

## recall: What does a cross product of 0 not tell you?
Whether the point is on the segment. It is only on the infinite line. You also have to check that it lies between the ends.

## recall: What is the running time of the hull algorithm, and which part dominates?
O(n log n), from sorting. The walk itself is O(n), since each point is added once and removed at most once per edge.
