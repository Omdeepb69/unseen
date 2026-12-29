---
id: classes
claim: A class keeps data and the only functions allowed to change it in one place.
minutes: 28
---
## say: A rule with no home
A bank keeps an account as a dictionary. The balance must never fall below 0, and one function takes care of that.

```python
account = {"owner": "Ann", "balance": 50}

def withdraw(account, amount):
    if amount <= account["balance"]:
        account["balance"] -= amount
```

Somewhere else in the program a line says `account["balance"] -= 80`. Nothing stops it. The rule lives in one place and the data in another, and only your discipline connects them.

You would like the data and its functions to travel together.

## run: A blueprint and an object
A **class** is a blueprint. `Account("Ann", 50)` builds an **object** from it. Python calls `__init__` with your values, and it stores them on the new object.

Functions inside a class are **methods**. Call them with a dot. Try to withdraw 80.

```python
class Account:
    def __init__(self, owner, balance):
        self.owner = owner
        self.balance = balance

    def withdraw(self, amount):
        if amount > self.balance:
            return False
        self.balance -= amount
        return True

a = Account("Ann", 50)
print(a.withdraw(30))
print(a.balance)
```

## say: What self means
There can be a thousand accounts and there is only one `withdraw`. It has to know **which** account it is working on.

`a.withdraw(30)` is short for `Account.withdraw(a, 30)`. The object before the dot becomes the first parameter, and by convention that parameter is called `self`.

- `self.balance` belongs to the object and lives as long as the object does. It is an **attribute**.
- `amount` belongs to the call and is gone when the call ends.

If a value must still be there at the next call, it needs `self.`

## watch: Two objects, one class
Step through. Both boxes have the same attribute names, and each has its own values. Look at `self` in every call.

```python
class Tally:
    def __init__(self):
        self.n = 0

    def add(self, k):
        self.n += k

red = Tally()
blue = Tally()
red.add(2)
blue.add(5)
red.add(1)
print(red.n, blue.n)
```

## predict: One list for all
Here the list is created in the class body and not in `__init__`. What does this print?

```python
class Basket:
    items = []

    def add(self, x):
        self.items.append(x)

mine = Basket()
yours = Basket()
mine.add("bread")
print(yours.items)
```

- ( ) [] :: That is what you want, and it needs `self.items = []` inside `__init__`.
- (x) ['bread'] :: The class body runs once, so there is one list, shared by every basket. It is the same trap as a list as a default value.
- ( ) AttributeError :: `yours` has no own `items`, but Python then looks in the class and finds it there.

## run: How an object shows itself
Printing an object gives something like `<Point object at 0x7f...>`. If you define `__repr__`, Python uses the text it returns.

Methods with two underscores on each side are hooks. You define them and Python calls them: `__init__` when an object is built, `__repr__` when it is shown.

```python
class Point:
    def __init__(self, x, y):
        self.x = x
        self.y = y

    def __repr__(self):
        return f"Point({self.x}, {self.y})"

print(Point(2, 5))
print([Point(0, 0), Point(1, 3)])
```

## predict: Same values, equal objects?
What does this print?

```python
class Point:
    def __init__(self, x, y):
        self.x = x
        self.y = y

print(Point(2, 5) == Point(2, 5))
```

- ( ) True :: Python does not know which attributes matter to you. You have to tell it.
- ( ) TypeError :: Asking whether two objects are equal is always allowed.
- (x) False :: Without instructions, an object is equal only to itself. These are two objects.

## run: Say what equal means
`a == b` calls `a.__eq__(b)`.

Dictionaries and sets also need a number computed from the object, its **hash**, which tells them where to look. Equal objects must have equal hashes, or a set would search in the wrong place. So `__hash__` uses exactly the values that `__eq__` compares, packed into a tuple.

```python
class Point:
    def __init__(self, x, y):
        self.x = x
        self.y = y

    def __eq__(self, other):
        return self.x == other.x and self.y == other.y

    def __hash__(self):
        return hash((self.x, self.y))

print(Point(2, 5) == Point(2, 5))
print(len({Point(2, 5), Point(2, 5), Point(1, 1)}))
```

## quiz: Equality without a hash
You define `__eq__` and forget `__hash__`. Then you add an object to a set. What happens?

- (x) TypeError: unhashable type :: A loud error is better than a set that contains two equal objects.
- ( ) It works, using the object's place in memory :: That is what happens when you define neither. Python switches it off when you define `__eq__` alone, because equal objects would then have different hashes.
- ( ) The set compares the object with every member :: Then a set would be as slow as a list.

## run: Say what smaller means
`sorted`, `min` and `max` only ask one question: is a smaller than b? That is `__lt__`, for "less than". Define it once, and all of them work.

Here: higher priority first, and on a tie the older ticket.

```python
class Ticket:
    def __init__(self, number, priority):
        self.number = number
        self.priority = priority

    def __lt__(self, other):
        if self.priority != other.priority:
            return self.priority > other.priority
        return self.number < other.number

tickets = [Ticket(1, 2), Ticket(2, 9), Ticket(3, 9)]
for t in sorted(tickets):
    print(t.number, t.priority)
```

## say: When not to write a class
A class pays off when data has **rules** or lives through **many calls**: a cache, a queue, a node of a tree, a game board.

For a pair of values that you pass on once, a tuple is enough. For a lookup table, a dictionary is enough. A class with only `__init__` and one method is often a function in a costume.

If you want a class that mainly stores values, `@dataclass` from the module `dataclasses` writes `__init__`, `__repr__` and `__eq__` for you.

## order: A lift with a limit
Build a class that never lets more people in than allowed.

```python
class Lift:
    def __init__(self, limit):
        self.limit = limit
        self.people = 0
    def enter(self):
        if self.people < self.limit:
            self.people += 1
        return self.people
lift = Lift(2)
lift.enter()
lift.enter()
print(lift.enter())
```

```distract
        people = 0
    def enter():
```

## fix: The forgetful thermometer
`record(t)` stores a temperature and returns the highest so far. The second call crashes or gives a wrong answer.

- hint: What belongs to the call, and what must survive until the next call?
- hint: `highest = t` creates a name that is gone when the method ends.

```python
class Thermometer:
    def __init__(self):
        self.highest = None

    def record(self, t):
        if self.highest is None or t > self.highest:
            highest = t
        return self.highest
```

```tests
entry = "Thermometer"
kind = "class"
cases = [((["Thermometer", "record", "record", "record"], [[], [12], [9], [15]]), [None, 12, 12, 15]), ((["Thermometer", "record", "record"], [[], [-5], [-8]]), [None, -5, -5], "below zero"), ((["Thermometer", "record"], [[], [0]]), [None, 0], "zero")]
```

```solution
class Thermometer:
    def __init__(self):
        self.highest = None

    def record(self, t):
        if self.highest is None or t > self.highest:
            self.highest = t
        return self.highest
```

## write: Scoreboard
Write a class `Scoreboard`.

- `add(name, points)` adds points to a player's total. A new player starts at 0. Return the player's new total.
- `total(name)` returns the total, or 0 for an unknown name.
- `leader()` returns the name with the highest total. On a tie, the name that comes first in the alphabet. With no players, return `None`.

- hint: Which container answers "what is the total of this name?" at once? Create it in `__init__`.
- hint: For `leader`, walk through the pairs and keep the best name so far. Write the tie rule as a second condition.

```python
class Scoreboard:
    def __init__(self):
        pass

    def add(self, name, points):
        pass

    def total(self, name):
        pass

    def leader(self):
        pass
```

```tests
entry = "Scoreboard"
kind = "class"
cases = [((["Scoreboard", "add", "add", "add", "leader", "total"], [[], ["Bo", 5], ["Ann", 3], ["Ann", 4], [], ["Bo"]]), [None, 5, 3, 7, "Ann", 5]), ((["Scoreboard", "leader", "total"], [[], [], ["Eve"]]), [None, None, 0], "nobody yet"), ((["Scoreboard", "add", "add", "leader"], [[], ["Cem", 2], ["Bo", 2], []]), [None, 2, 2, "Bo"], "a tie"), ((["Scoreboard", "add", "leader"], [[], ["Dia", -4], []]), [None, -4, "Dia"], "negative total")]
```

```solution
class Scoreboard:
    def __init__(self):
        self.points = {}

    def add(self, name, points):
        self.points[name] = self.points.get(name, 0) + points
        return self.points[name]

    def total(self, name):
        return self.points.get(name, 0)

    def leader(self):
        best = None
        for name, p in self.points.items():
            if best is None or p > self.points[best]:
                best = name
            elif p == self.points[best] and name < best:
                best = name
        return best
```

## key: Data with its rules
Decide what must always be true of an object. `__init__` makes it true, and every method keeps it true.

Then code outside the class can use the object without knowing how it works inside.

## recall: What is self, and why does a method need it?
The object before the dot. There is one method for all objects, so it must be told which one to work on. Values that must survive the call are stored as `self.name`.

## recall: Why must a list attribute be created in __init__ and not in the class body?
The class body runs once, so all objects would share one list. `__init__` runs for every object and gives each its own.

## recall: Why do __eq__ and __hash__ belong together?
A set or dictionary uses the hash to decide where to look. If equal objects had different hashes, it would search in the wrong place and treat them as different.

## recall: Which method makes sorted and min work on your own objects?
`__lt__(self, other)`, which returns True if self comes before other. [[sort-keys]] shows how to do it without touching the class.

## recall: When is a class more than you need?
When the values are passed on once and have no rules: a tuple is enough. When you only look things up: a dictionary is enough.
