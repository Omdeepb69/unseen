"""Turn Python exceptions into explanations a learner can act on. Pure rules, no I/O."""
import re

_RULES = [
    ("SyntaxError", r"expected ':'", "A line that opens a block (if, for, while, def, class, else) must end with a colon."),
    ("SyntaxError", r"was never closed", "An opening bracket has no partner. Count brackets from the marked character onward."),
    ("SyntaxError", r"unmatched|does not match", "There is a closing bracket with no matching opener. One of the brackets before it is missing or of a different kind."),
    ("SyntaxError", r"unterminated string|unterminated triple", "A string was opened with a quote but never closed on that line."),
    ("SyntaxError", r"Maybe you meant '=='|cannot assign", "A single = stores a value. To compare two values, use ==."),
    ("SyntaxError", r"invalid syntax\. Perhaps you forgot a comma", "Two values sit side by side with nothing between them. A comma or an operator is missing."),
    ("SyntaxError", r"'return' outside function", "return only makes sense inside a def. Check the indentation of this line."),
    ("SyntaxError", r"___|invalid", "Python could not read this line. Look at the marked spot and at the end of the line above it: the real mistake is often one line earlier."),
    ("IndentationError", r"expected an indented block", "After a line ending in a colon, the next line must be indented (four spaces)."),
    ("IndentationError", r"unindent does not match", "This line's indentation matches no block above it. Line it up exactly with the block it belongs to."),
    ("IndentationError", r"", "The spaces at the start of this line do not fit the block structure around it."),
    ("TabError", r"", "This file mixes tabs and spaces. Use four spaces everywhere."),
    ("NameError", r"name '(\w+)' is not defined", "Nothing called '{0}' exists yet at this point. Either it is spelled differently elsewhere, or this line runs before it is assigned."),
    ("UnboundLocalError", r"variable '(\w+)'", "Because this function assigns to '{0}' somewhere, Python treats it as local everywhere in the function. Here it is read before that assignment. Use nonlocal, or pass it in."),
    ("IndexError", r"(list|string|tuple|deque) index out of range", "You asked for a position past the end. Valid positions for length n are 0 to n-1. Which index had what value here, and could the {0} be empty?"),
    ("IndexError", r"pop from (an )?empty", "The container was already empty. Guard with `if stack:` before popping, or ask why it emptied earlier than you expected."),
    ("IndexError", r"", "An index went outside the valid range 0 to n-1."),
    ("KeyError", r"(.*)", "The dictionary has no key {0}. Use `d.get(key, default)`, check `key in d`, or use a defaultdict or Counter."),
    ("TypeError", r"'NoneType' object is not (subscriptable|iterable)|unsupported.*NoneType|NoneType.*unsupported", "A value here is None. Common causes: a function without a return, or a method such as list.sort() or append() that changes in place and returns None."),
    ("TypeError", r"unhashable type: '(\w+)'", "Dictionary keys and set members must never change, so a {0} is refused. Convert it first: tuple(x) for a list, frozenset(x) for a set."),
    ("TypeError", r"can only concatenate str|must be str, not int|unsupported operand type\(s\) for \+: 'int' and 'str'", "Text and numbers do not add. Convert one side: int(text) or str(number)."),
    ("TypeError", r"missing \d+ required positional", "The function was called with fewer arguments than its definition needs."),
    ("TypeError", r"takes \d+ positional arguments? but", "The function was called with more arguments than its definition accepts. Inside a class, did you forget self?"),
    ("TypeError", r"'(\w+)' object is not callable", "You put parentheses after a {0}, which is not a function. Has a variable name such as list, max or sum hidden the built-in?"),
    ("TypeError", r"not supported between instances of", "Python cannot order these two types. In a heap or a sort this often means a tie reached the second tuple element: add a counter as a tie-breaker."),
    ("TypeError", r"indices must be integers", "The index is not a whole number. Division with / always gives a float; use // for indexes."),
    ("TypeError", r"", "An operation received a type it cannot work with. Print type(x) for the values on this line."),
    ("AttributeError", r"'NoneType' object has no attribute '(\w+)'", "The object before .{0} is None. With linked lists and trees, check the node exists before reading from it: `while node and node.next`."),
    ("AttributeError", r"'(\w+)' object has no attribute '(\w+)'", "A {0} has no '{1}'. Check the spelling and whether this variable still holds the type you think it does."),
    ("ValueError", r"invalid literal for int\(\)", "int() received text that is not a whole number. An empty line or several numbers on one line are the usual causes: try .split()."),
    ("ValueError", r"unpack", "The number of names on the left differs from the number of values on the right."),
    ("ValueError", r"empty|max\(\)|min\(\)", "max() and min() need at least one item. Pass default=..., or handle the empty input first."),
    ("ValueError", r"", "The type was right but the value was not acceptable for this operation."),
    ("ZeroDivisionError", r"", "Something was divided by zero. What input makes the divisor 0?"),
    ("RecursionError", r"", "The calls went deeper than the limit. Either the base case is never reached (does every call move closer to it?), or the input is too deep for recursion and needs a loop with an explicit stack."),
    ("MemoryError", r"", "The program asked for more memory than the sandbox allows. Look for a structure that grows inside a loop, or a table bigger than the constraints permit."),
    ("EOFError", r"", "input() was called but no input was left. Put your input in the Input box, one line per input() call."),
    ("StopIteration", r"", "next() was called on an iterator that had finished. Use next(it, default)."),
    ("ModuleNotFoundError", r"No module named '([\w.]+)'", "'{0}' is not available. The sandbox carries the Python standard library only."),
    ("PermissionError", r"", "The sandbox has no file or network access. Work with values in memory instead."),
    ("AssertionError", r"", "An assert statement was false. The condition you claimed must hold at this line did not hold."),
    ("TimeLimit", r"", "The program was still running when time ran out. If the marked line is in a loop, ask which value is supposed to change so that the loop ends. If it does end, the approach does too much work."),
    ("OutputLimit", r"", "The program printed far more than the sandbox keeps. A print inside a loop that never ends is the usual cause."),
]


def explain(kind, message):
    for k, pattern, text in _RULES:
        if k == kind:
            m = re.search(pattern, message or "")
            if m:
                groups = [g for g in m.groups() if g is not None]
                try:
                    return text.format(*groups)
                except (IndexError, KeyError):
                    return text
    return "Python stopped with %s. Read the message, then look at the values on the marked line." % kind


# Which habit a failure points at. Consumed by the learner model.
def classify(kind):
    return {
        "IndexError": "bounds", "KeyError": "missing-key", "RecursionError": "base-case",
        "TimeLimit": "termination", "UnboundLocalError": "scope", "NameError": "names",
        "AttributeError": "null-node", "ZeroDivisionError": "zero", "MemoryError": "space",
    }.get(kind, "syntax" if kind in ("SyntaxError", "IndentationError", "TabError") else "types")
