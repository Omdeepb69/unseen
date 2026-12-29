---
id: tree-traversal
title: Tree traversal
group: Trees
when: You must visit every node of a tree, and the answer depends on what lies above, below or beside each node.
concepts: [tree-traversals, trees]
tier: core
time: O(n)
space: O(h) for depth-first, O(width) for level order
---
# Signals
- "Depth", "height", "balanced", "same tree", "path from the root"
- A node's answer is built from its children's answers
- "Level", "row", "nearest leaf", "view from the side"
- Sorted values are wanted from a search tree

# Reasoning
Information in a tree flows in one of three directions. If a node needs facts from above, such as a running sum, pass them down as arguments: preorder. If it needs results from below, such as heights, compute the children first and return a value: postorder. If it needs its neighbours at the same depth, process level by level with a queue. Decide the direction first. The code follows from it.

# Invariant
Depth-first: the stack holds the part of the work that is still open, at most one path plus the siblings along it. Level order: at the start of each round, the queue holds exactly one complete level, from left to right.

# Python
```python
from collections import deque

class TreeNode:
    def __init__(self, val=0, left=None, right=None):
        self.val, self.left, self.right = val, left, right

def height(node):                     # postorder: from below
    if node is None:
        return 0
    return 1 + max(height(node.left), height(node.right))

def inorder(root):                    # no recursion limit
    out, stack, node = [], [], root
    while stack or node:
        while node:                   # 1. go left, remember the way
            stack.append(node)
            node = node.left
        node = stack.pop()            # 2. next in order
        out.append(node.val)
        node = node.right             # 3. same for the right side
    return out

def levels(root):
    out, queue = [], deque([root] if root else [])
    while queue:
        row = []
        for _ in range(len(queue)):   # exactly this level
            node = queue.popleft()
            row.append(node.val)
            queue.extend(c for c in (node.left, node.right) if c)
        out.append(row)
    return out
```

# Java
```java
static class TreeNode {
    int val;
    TreeNode left, right;
    TreeNode(int val, TreeNode left, TreeNode right) {
        this.val = val;
        this.left = left;
        this.right = right;
    }
}

static int height(TreeNode node) {
    if (node == null) return 0;
    return 1 + Math.max(height(node.left), height(node.right));
}

static List<Integer> inorder(TreeNode root) {
    List<Integer> out = new ArrayList<>();
    Deque<TreeNode> stack = new ArrayDeque<>();
    TreeNode node = root;
    while (node != null || !stack.isEmpty()) {
        while (node != null) {
            stack.push(node);
            node = node.left;
        }
        node = stack.pop();
        out.add(node.val);
        node = node.right;
    }
    return out;
}

static List<List<Integer>> levels(TreeNode root) {
    List<List<Integer>> out = new ArrayList<>();
    Deque<TreeNode> queue = new ArrayDeque<>();
    if (root != null) queue.add(root);
    while (!queue.isEmpty()) {
        List<Integer> row = new ArrayList<>();
        for (int k = queue.size(); k > 0; k--) {
            TreeNode node = queue.poll();
            row.add(node.val);
            if (node.left != null) queue.add(node.left);
            if (node.right != null) queue.add(node.right);
        }
        out.add(row);
    }
    return out;
}
```

# C++
```cpp
struct TreeNode {
    int val;
    TreeNode *left, *right;
};

int height(TreeNode* node) {
    if (!node) return 0;
    return 1 + max(height(node->left), height(node->right));
}

vector<int> inorder(TreeNode* node) {
    vector<int> out;
    stack<TreeNode*> st;
    while (node || !st.empty()) {
        while (node) {
            st.push(node);
            node = node->left;
        }
        node = st.top();
        st.pop();
        out.push_back(node->val);
        node = node->right;
    }
    return out;
}

vector<vector<int>> levels(TreeNode* root) {
    vector<vector<int>> out;
    queue<TreeNode*> q;
    if (root) q.push(root);
    while (!q.empty()) {
        vector<int> row;
        for (int k = q.size(); k > 0; k--) {
            TreeNode* node = q.front();
            q.pop();
            row.push_back(node->val);
            if (node->left) q.push(node->left);
            if (node->right) q.push(node->right);
        }
        out.push_back(row);
    }
    return out;
}
```

# Check
```python
t = TreeNode(4, TreeNode(2, TreeNode(1), TreeNode(3)), TreeNode(6))
assert height(t) == 3 and height(None) == 0
assert inorder(t) == [1, 2, 3, 4, 6] and inorder(None) == []
assert levels(t) == [[4], [2, 6], [1, 3]] and levels(None) == []
chain = None
for x in range(5000):
    chain = TreeNode(x, chain)
assert inorder(chain) == list(range(5000))
```

# Variations
- **Preorder with a stack**: pop, record, push the right child, then the left.
- **Path information**: push pairs such as (node, sum so far).
- **Two results per node**: return a tuple, for example (height, best path inside).
- **Two trees in step**: put pairs of nodes on the stack or into the call.
- **Any number of children**: loop over the child list. Inorder has no meaning there.

# Mistakes
- Treating a node with one child as a leaf. A leaf has neither child.
- Reading `node.left` before testing whether `node` is None.
- Measuring the queue inside the level loop, while it is growing.
- Measuring heights again at every node, which makes a tall tree O(n²).
- Recursing on a chain of 100,000 nodes in Python.

# Edge cases
- Empty tree
- A single node
- A chain to the left or to the right
- Repeated values

# Fails when
- The structure can contain rings or shared nodes. Then it is a graph: keep a set of visited nodes.
- The answer needs both the part below a node and the part above it. One pass is not enough. Do a second pass downwards that hands over the part above.
