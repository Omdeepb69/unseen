---
id: bst-operations
title: Binary search tree operations
group: Trees
when: Keys keep arriving and leaving, and you need order questions such as next larger, range or k-th smallest.
concepts: [bst, balanced-trees]
tier: interview
time: O(h) per operation, O(log n) only if balanced
space: O(1) for search and insert, O(h) for an ordered walk
---
# Signals
- The input is called a binary search tree. Using only "tree" facts then misses something
- "Closest value", "next larger", "values between a and b"
- "k-th smallest" while elements change
- Sorted order is needed at any moment, not only at the end

# Reasoning
At each node, one comparison tells you which side can hold the key, so the other side needs no visit. A search is therefore a single way down, and its cost is the height. Inorder visits left, node, right, which gives the keys in sorted order. Most questions reduce to one of these two facts.

# Invariant
While searching: if the key is in the tree at all, it is in the subtree of the current node. For "next larger": `best` is the smallest key above x met so far, and any better one lies in the current subtree.

# Python
```python
class TreeNode:
    def __init__(self, val, left=None, right=None):
        self.val, self.left, self.right = val, left, right

def contains(node, x):
    while node and node.val != x:
        node = node.left if x < node.val else node.right
    return node is not None

def next_larger(node, x):
    best = None
    while node:
        if node.val > x:
            best, node = node.val, node.left    # try smaller
        else:
            node = node.right
    return best

def insert(node, x):                  # returns the subtree's root
    if node is None:
        return TreeNode(x)
    if x < node.val:
        node.left = insert(node.left, x)
    elif x > node.val:
        node.right = insert(node.right, x)
    return node

def delete(node, x):
    if node is None:
        return None
    if x < node.val:
        node.left = delete(node.left, x)
    elif x > node.val:
        node.right = delete(node.right, x)
    elif node.left is None or node.right is None:
        return node.left or node.right          # 0 or 1 child
    else:
        heir = node.right                       # 2 children
        while heir.left:
            heir = heir.left
        node.val = heir.val
        node.right = delete(node.right, heir.val)
    return node
```

# Java
```java
static class TreeNode {
    int val;
    TreeNode left, right;
    TreeNode(int val) { this.val = val; }
}

static boolean contains(TreeNode node, int x) {
    while (node != null && node.val != x)
        node = x < node.val ? node.left : node.right;
    return node != null;
}

static Integer nextLarger(TreeNode node, int x) {
    Integer best = null;
    while (node != null) {
        if (node.val > x) {
            best = node.val;
            node = node.left;
        } else {
            node = node.right;
        }
    }
    return best;
}

static TreeNode insert(TreeNode node, int x) {
    if (node == null) return new TreeNode(x);
    if (x < node.val) node.left = insert(node.left, x);
    else if (x > node.val) node.right = insert(node.right, x);
    return node;
}

static TreeNode delete(TreeNode node, int x) {
    if (node == null) return null;
    if (x < node.val) {
        node.left = delete(node.left, x);
    } else if (x > node.val) {
        node.right = delete(node.right, x);
    } else if (node.left == null) {
        return node.right;
    } else if (node.right == null) {
        return node.left;
    } else {
        TreeNode heir = node.right;
        while (heir.left != null) heir = heir.left;
        node.val = heir.val;
        node.right = delete(node.right, heir.val);
    }
    return node;
}
```

# C++
```cpp
struct TreeNode {
    int val;
    TreeNode *left = nullptr, *right = nullptr;
    TreeNode(int v) : val(v) {}
};

bool contains(TreeNode* node, int x) {
    while (node && node->val != x)
        node = x < node->val ? node->left : node->right;
    return node != nullptr;
}

optional<int> nextLarger(TreeNode* node, int x) {
    optional<int> best;
    while (node) {
        if (node->val > x) {
            best = node->val;
            node = node->left;
        } else {
            node = node->right;
        }
    }
    return best;
}

TreeNode* insert(TreeNode* node, int x) {
    if (!node) return new TreeNode(x);
    if (x < node->val) node->left = insert(node->left, x);
    else if (x > node->val) node->right = insert(node->right, x);
    return node;
}

TreeNode* erase(TreeNode* node, int x) {
    if (!node) return nullptr;
    if (x < node->val) {
        node->left = erase(node->left, x);
    } else if (x > node->val) {
        node->right = erase(node->right, x);
    } else if (!node->left || !node->right) {
        TreeNode* child = node->left ? node->left : node->right;
        delete node;
        return child;
    } else {
        TreeNode* heir = node->right;
        while (heir->left) heir = heir->left;
        node->val = heir->val;
        node->right = erase(node->right, heir->val);
    }
    return node;
}
```

# Check
```python
def inorder(n):
    return inorder(n.left) + [n.val] + inorder(n.right) if n else []

root = None
for v in [8, 4, 12, 2, 6, 10, 14, 6]:
    root = insert(root, v)
assert inorder(root) == [2, 4, 6, 8, 10, 12, 14]
assert contains(root, 6) and not contains(root, 7)
assert next_larger(root, 8) == 10 and next_larger(root, 14) is None
for v in [2, 4, 8, 99]:
    root = delete(root, v)
assert inorder(root) == [6, 10, 12, 14]
assert delete(TreeNode(1), 1) is None and next_larger(None, 1) is None
```

# Variations
- **Check validity**: inorder must rise strictly, or pass open limits (low, high) down.
- **k-th smallest**: inorder with a stack, stop after k. For many questions, store subtree sizes.
- **Lowest common ancestor**: go down while both keys lie on the same side.
- **Range sum or range list**: skip the left side if the node is below the range, and the right side if it is above.
- **From a sorted list**: take the middle as root, repeat on both halves.

# Mistakes
- Checking a node only against its children, not against all ancestors.
- Ignoring the return value of a recursive insert or delete.
- Quoting O(log n) without the word "balanced".
- Deleting a node with two children and forgetting to delete the heir's old node.

# Edge cases
- Empty tree
- Deleting the root
- Duplicates: agree on a rule before coding
- Keys that arrived sorted, so the tree is a chain

# Fails when
- Input arrives in sorted order: the height becomes n. Use a balanced tree, or a sorted list with bisect in Python.
- Only membership is needed. A hash set is quicker.
- Only the smallest element is needed. A heap is smaller and quicker.
