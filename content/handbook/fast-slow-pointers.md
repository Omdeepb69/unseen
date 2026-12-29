---
id: fast-slow-pointers
title: Fast and slow pointers
group: Scan a sequence
when: You follow single next-links, in a list or by a rule, with constant memory and without knowing the length.
concepts: [fast-slow, linked-lists]
tier: interview
time: O(n)
space: O(1)
---
# Signals
- Linked list: middle, k-th from the end, "is there a loop", "where does it begin"
- A rule produces the next state from the current one and may repeat
- Values that are valid positions of the same list
- "Constant extra memory" where a visited set would be the natural answer

# Reasoning
You cannot jump or go back, so distances must be measured by walking. Two walkers with a fixed relation measure for you. At double speed, one is at the end when the other is in the middle. Inside a loop the gap between them shrinks by one per round, so they must meet.

# Invariant
After t rounds slow has made t steps and fast 2t. When they meet in a loop, t is a multiple of the loop's length.

# Python
```python
class Node:
    def __init__(self, val, next=None):
        self.val, self.next = val, next

def middle(head):                 # second middle if even
    slow = fast = head
    while fast and fast.next:
        slow, fast = slow.next, fast.next.next
    return slow

def loop_start(head):
    slow = fast = head
    while fast and fast.next:
        slow, fast = slow.next, fast.next.next
        if slow is fast:          # inside the loop
            slow = head
            while slow is not fast:
                slow, fast = slow.next, fast.next
            return slow
    return None

def loop_length(f, x):            # rule instead of list
    slow, fast = f(x), f(f(x))
    while slow != fast:
        slow, fast = f(slow), f(f(fast))
    length, y = 1, f(slow)
    while y != slow:
        length, y = length + 1, f(y)
    return length
```

# Java
```java
static class Node {
    int val;
    Node next;
    Node(int val, Node next) { this.val = val; this.next = next; }
}

static Node middle(Node head) {
    Node slow = head, fast = head;
    while (fast != null && fast.next != null) {
        slow = slow.next;
        fast = fast.next.next;
    }
    return slow;
}

static Node loopStart(Node head) {
    Node slow = head, fast = head;
    while (fast != null && fast.next != null) {
        slow = slow.next;
        fast = fast.next.next;
        if (slow == fast) {
            slow = head;
            while (slow != fast) {
                slow = slow.next;
                fast = fast.next;
            }
            return slow;
        }
    }
    return null;
}

static int loopLength(LongUnaryOperator f, long x) {
    long slow = f.applyAsLong(x);
    long fast = f.applyAsLong(slow);
    while (slow != fast) {
        slow = f.applyAsLong(slow);
        fast = f.applyAsLong(f.applyAsLong(fast));
    }
    int length = 1;
    for (long y = f.applyAsLong(slow); y != slow; y = f.applyAsLong(y))
        length++;
    return length;
}
```

# C++
```cpp
struct Node {
    int val;
    Node* next;
};

Node* middle(Node* head) {
    Node *slow = head, *fast = head;
    while (fast && fast->next) {
        slow = slow->next;
        fast = fast->next->next;
    }
    return slow;
}

Node* loopStart(Node* head) {
    Node *slow = head, *fast = head;
    while (fast && fast->next) {
        slow = slow->next;
        fast = fast->next->next;
        if (slow == fast) {
            slow = head;
            while (slow != fast) {
                slow = slow->next;
                fast = fast->next;
            }
            return slow;
        }
    }
    return nullptr;
}

template <class F>
int loopLength(F f, long long x) {
    long long slow = f(x), fast = f(f(x));
    while (slow != fast) {
        slow = f(slow);
        fast = f(f(fast));
    }
    int length = 1;
    for (long long y = f(slow); y != slow; y = f(y)) length++;
    return length;
}
```

# Check
```python
c = Node(3)
b = Node(2, c)
a = Node(1, b)
assert middle(a) is b
assert middle(None) is None
assert loop_start(a) is None
c.next = b
assert loop_start(a) is b
assert loop_length(lambda v: (v * v + 1) % 10, 2) == 6
```

# Variations
- **k-th from the end**: same speed, k steps apart. When the front one falls off, the back one is there.
- **First middle** for even lengths: loop while `fast.next and fast.next.next`.
- **Palindrome list**: find the middle, reverse the second half, compare.
- **Repeated number in 1..n with n + 1 places**: read `nums[i]` as the next position, start at 0, find the loop's start.

# Mistakes
- Checking `fast.next` but not `fast`, or the other way round.
- Comparing before the first move: both start on the same node.
- Comparing values instead of nodes.
- Returning the meeting point as the start of the loop.

# Edge cases
- Empty list, one node
- One node that points to itself
- The whole list is the loop
- Even and odd lengths

# Fails when
- A node has several successors. Use graph search with states for "on the current path".
- The rule is random or depends on more than the current state.
- Memory is no issue. A visited set is shorter and calls the rule fewer times.
