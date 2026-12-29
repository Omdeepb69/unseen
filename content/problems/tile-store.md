---
id: tile-store
title: The map tile store
level: 3
concepts: [hash-tables, linked-lists]
lookalikes: [heaps, monotonic-queue, sort-patterns]
tier: interview
minutes: 35
signature: class TileStore:\n    def __init__(self, capacity: int):\n        pass\n\n    def load(self, tile: int) -> int:\n        pass\n\n    def save(self, tile: int, image: int) -> None:\n        pass
tell: Limited room, and the entry that has gone unused for the longest time has to leave.
transfer: false
related: [flight-recorder, raffle-drum]
---
# Statement
A map app keeps map tiles on the device so that they need not be downloaded again. There is room for `capacity` tiles only. When a new tile needs room, the one that has **not been used for the longest time** is deleted.

Design the class `TileStore`:

- `TileStore(capacity)` creates an empty store.
- `load(tile)` returns the image number of the tile, or -1 if it is not stored. A successful load counts as a use.
- `save(tile, image)` stores the image for the tile, or replaces it if the tile exists. This counts as a use too. If the store would then hold more than `capacity` tiles, the least recently used one is deleted.

Both operations should take O(1) time on average.

# Constraints
- 1 ≤ capacity ≤ 10,000
- 0 ≤ tile, image ≤ 1,000,000,000
- At most 100,000 calls

# Hints
1. Finding a tile quickly is one task. Knowing which tile was unused the longest is another. Which structure solves the first?
2. Imagine the tiles in a row, ordered by last use. What happens to the row when a tile in the middle is used?
3. The tile leaves its place and goes to the end. In which structure can an element leave the middle without moving all others?
4. A linked list can do that if you already hold the node and know both neighbours. The dictionary can hand you the node.

# Coach
## A dictionary alone finds tiles in O(1). What is missing?
- ( ) A way to replace the image of a tile :: An assignment does that.
- (x) A quick way to find the tile that was unused the longest :: You could store times of use, but finding the smallest one means looking at all entries: O(n) for each deletion.
- ( ) A way to count the entries :: `len` answers in O(1).

## Which operation makes a plain list too slow for the order of use?
- ( ) Appending a tile at the end :: That is O(1).
- ( ) Reading the first tile :: Also O(1).
- (x) Taking a tile out of the middle :: Finding it is O(n), and all later ones move one place. Each successful load does this.

## Why must each node of the linked list know its predecessor?
- (x) To unlink itself without a search :: Removing a node changes the `next` of the one before it. In a one-way chain, you would have to walk there.
- ( ) To print the tiles backwards :: Nobody asks for that.
- ( ) To make the dictionary smaller :: The dictionary has one entry per tile in either case.

# Brute
time: O(capacity) per call
space: O(capacity)
Keep pairs in a list, the least recently used first. Each call searches the list. A tile that is used is taken out and appended at the end.

```python
class TileStore:
    def __init__(self, capacity):
        self.capacity = capacity
        self.row = []        # [tile, image], oldest use first

    def _find(self, tile):
        for i, (t, _) in enumerate(self.row):
            if t == tile:
                return i
        return -1

    def load(self, tile):
        i = self._find(tile)
        if i == -1:
            return -1
        self.row.append(self.row.pop(i))
        return self.row[-1][1]

    def save(self, tile, image):
        i = self._find(tile)
        if i != -1:
            self.row.pop(i)
        elif len(self.row) == self.capacity:
            self.row.pop(0)
        self.row.append([tile, image])
```

# Optimal
time: O(1) per call on average
space: O(capacity)
Two structures share the same nodes. The dictionary leads from a tile to its node. A doubly linked list holds the nodes in order of use, between two dummy nodes `old` and `new`. A use unlinks the node and links it in directly before `new`. The tile to delete is always the one directly after `old`. The dummies make sure that every node has two neighbours.

```python
class Node:
    __slots__ = ("tile", "image", "prev", "next")

    def __init__(self, tile=0, image=0):
        self.tile, self.image = tile, image
        self.prev = self.next = None


class TileStore:
    def __init__(self, capacity):
        self.capacity = capacity
        self.nodes = {}
        self.old, self.new = Node(), Node()  # dummies
        self.old.next, self.new.prev = self.new, self.old

    def _unlink(self, node):
        node.prev.next, node.next.prev = node.next, node.prev

    def _link_newest(self, node):
        last = self.new.prev
        last.next, node.prev = node, last
        node.next, self.new.prev = self.new, node

    def load(self, tile):
        node = self.nodes.get(tile)
        if node is None:
            return -1
        self._unlink(node)
        self._link_newest(node)
        return node.image

    def save(self, tile, image):
        node = self.nodes.get(tile)
        if node is not None:
            node.image = image
            self._unlink(node)
        else:
            if len(self.nodes) == self.capacity:
                oldest = self.old.next
                self._unlink(oldest)
                del self.nodes[oldest.tile]
            node = self.nodes[tile] = Node(tile, image)
        self._link_newest(node)
```

# Idiomatic
time: O(1) per call on average
space: O(capacity)
`OrderedDict` is this very combination, a hash table with a doubly linked list. `move_to_end` marks a use, and `popitem(last=False)` removes the oldest entry. In an interview, mention it, and be ready to build the version above.

```python
from collections import OrderedDict

class TileStore:
    def __init__(self, capacity):
        self.capacity = capacity
        self.tiles = OrderedDict()

    def load(self, tile):
        if tile not in self.tiles:
            return -1
        self.tiles.move_to_end(tile)
        return self.tiles[tile]

    def save(self, tile, image):
        self.tiles[tile] = image
        self.tiles.move_to_end(tile)
        if len(self.tiles) > self.capacity:
            self.tiles.popitem(last=False)
```

# Correctness
**Invariant.** The dictionary and the linked list contain the same tiles. From `old` to `new`, the list is ordered by the time of last use. There are at most `capacity` tiles.

A use makes a tile the most recently used one and changes nothing in the order of the others. Unlinking and linking at the end does exactly that. A new tile is the most recent as well. If the store is full, the node after `old` is the one with the earliest last use, so it is the right one to delete, and it is removed from both structures.

# Wrong turns
- Counting a load as no use. The store then deletes by age, and a tile that is needed constantly gets lost.
- Deleting the oldest tile when an *existing* tile is saved into a full store. Nothing needs room in that case.
- Storing only the image in the node. When a node is deleted, you need its tile number to remove the dictionary entry.

# Interview
- Why not a heap of last uses? => Each use changes the time of an entry in the middle of the heap. With lazy deletion that costs O(log n), and O(1) is possible.
- What changes if the tile with the *fewest* uses has to go? => That is LFU. Group the tiles by number of uses, keep an order of use inside each group, and remember the smallest number.
- What if several threads use the store? => A load changes the order too, so reading needs a lock as well. Real systems split the store into parts or accept an approximate order.

# Edge cases
- Capacity 1: each new tile removes the previous one
- Saving an existing tile into a full store
- Loading the oldest tile directly before a new one is saved
- Loading a tile that has been deleted

# Bug
tag: stale-state
A successful load returns the image but does not move the tile. The order then shows the time of saving, not of last use, and a tile that was needed a moment ago is deleted.

```python
from collections import OrderedDict

class TileStore:
    def __init__(self, capacity):
        self.capacity = capacity
        self.tiles = OrderedDict()

    def load(self, tile):
        return self.tiles.get(tile, -1)

    def save(self, tile, image):
        self.tiles[tile] = image
        self.tiles.move_to_end(tile)
        if len(self.tiles) > self.capacity:
            self.tiles.popitem(last=False)
```

# Tests
```tests
entry = "TileStore"
kind = "class"
examples = [
    ((["TileStore", "save", "save", "load", "save", "load", "load"], [[2], [1, 10], [2, 20], [1], [3, 30], [2], [1]]),
     [None, None, None, 10, None, -1, 10], "Tile 1 was used after tile 2, so tile 2 has to go."),
    ((["TileStore", "save", "save", "save", "load", "load"], [[2], [1, 10], [2, 20], [1, 11], [2], [1]]),
     [None, None, None, None, 20, 11], "Replacing an image deletes nothing."),
]
edges = [
    ((["TileStore", "load"], [[3], [7]]), "empty"),
    ((["TileStore", "save", "save", "load", "load"], [[1], [1, 5], [2, 6], [1], [2]]), "capacity one"),
    ((["TileStore", "save", "save", "save", "save", "load", "load", "load"], [[2], [1, 1], [2, 2], [1, 3], [3, 4], [1], [2], [3]]), "saving is a use"),
    ((["TileStore", "save", "load"], [[2], [0, 0], [0]]), "zero"),
]
def gen(rng):
    ops, params = ["TileStore"], [[rng.randint(1, 3)]]
    for _ in range(rng.randint(1, 16)):
        if rng.random() < 0.5:
            ops.append("save")
            params.append([rng.randint(0, 4), rng.randint(0, 99)])
        else:
            ops.append("load")
            params.append([rng.randint(0, 4)])
    return (ops, params)
def big(rng, n):
    ops, params = ["TileStore"], [(n,)]
    for i in range(n):
        ops.append("save")
        params.append([i, i])
    for i in range(n):
        ops += ["load", "load"]
        params += [[n + i], [rng.randrange(n)]]
    return (ops, params)
sizes = [500, 2500, 8000]
```
