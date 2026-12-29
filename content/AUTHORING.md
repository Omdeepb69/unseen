# Authoring guide

Unseen takes someone who has never programmed to solving unfamiliar algorithm problems on their own. Python is the only required language. Content lives in Markdown files that a compiler **executes**. Read the three exemplars in full first; they set the quality bar:

- `content/concepts/sliding-window.md` (lesson)
- `content/problems/calm-stretch.md` (problem)
- `content/handbook/sliding-window.md` (handbook pattern)

Validate as you go, a few files at a time, and fix until every file prints `ok`:

```
JOBS=2 python3.14 tools/build_content.py --check content/concepts/a.md content/problems/b.md
```

## Teaching rules (from the research in docs/RESEARCH.md)

1. **Start from wasted work or a real question**, never from a definition. Name things after the learner has met them.
2. **Predict before reveal.** Ask what happens, then show it. Quiz options must be real misconceptions, and every option's feedback says why someone would pick it and what breaks.
3. **Derive, don't announce.** Show how a person would get from brute force to the idea. State the invariant or the exchange argument that makes it correct.
4. **Fade the scaffolding** inside each lesson: watch or run → order or fill or fix → write from nothing.
5. **Show the edge of validity.** Every technique gets an input where it fails, and what to use instead.
6. **Connect.** Link earlier ideas with `[[concept-id]]`. A lesson may rely only on concepts that are its ancestors in `curriculum.json`.
7. Worked code uses short purpose comments for its sub-goals ("# one leaves"), not narration.
8. Python must be idiomatic Python 3.14, using what good Python programmers use (heapq, deque, bisect, Counter, defaultdict, lru_cache/cache, enumerate, zip, sorting keys). Mention real Python costs where they matter (slicing copies, `in` on lists, recursion limit and iterative alternatives, tuple comparison in heaps).

## Voice

Plain, precise, warm but not chatty. Short sentences. Second person. No hype, no "let's dive in", no exclamation marks, no emoji, no praise. No em dashes. Do not mention other platforms, companies, or problem numbers. Never write "simply", "just", "obviously". Concrete numbers beat adjectives. A phone screen is small: paragraphs of 1 to 3 sentences, code lines under 60 characters where possible (hard limit 72).

Prose Markdown that renders: paragraphs, `- ` and `1. ` lists, `**bold**`, `*italic*`, `` `code` ``, fenced code, `[[links]]`. No tables, no headings, no HTML, no images, no LaTeX (write O(n²), 2ⁿ, ≤, ×, ⌊n/2⌋ in Unicode).

## Lesson files: `content/concepts/<id>.md` (stage 7: `content/interview/<id>.md`)

Front matter: `id`, `claim` (one sentence, the insight itself, at most 130 characters; it is shown in huge type, so make it worth reading), `minutes`. Title, stage and prerequisites come from `curriculum.json`.

Body: blocks, each starting `## kind: title`. Aim for 10 to 15 blocks.

| kind | contents |
|---|---|
| `say: title` | prose, at most 190 words, may include ```` ```python ```` fences |
| `run: title` | prose + python fence the learner can edit and run. Optional `stdin` fence. Add an empty-ish `raises` fence if it is meant to crash |
| `watch: title` | prose + python fence that opens in the time-travel debugger (arrays with index markers, stack, variables). Under 900 steps, ideally under 150; under 25 lines. Give index variables clear names (i, j, left, right, lo, hi, mid, slow, fast) because they are drawn as pointers |
| `predict: question` | prose + python fence + options. The `(x)` option must equal the real output exactly (use `\n` for line breaks, or the exception name such as IndexError). Leave options out to make the learner type the output |
| `quiz: question` | options, optional python fence |
| `order: title` | prose + python fence with the correct program, 4 to 14 lines, that prints something (or a `check` fence with asserts). Optional `distract` fence with wrong lines |
| `fill` / `fix` / `write` / `optimise: title` | an exercise: prose, `- hint: ...` lines (2 or 3), then fences `python` (starter), `tests`, `solution`. `fill` marks blanks with `___`. `fix` has one realistic bug. `optimise` starts correct but too slow, and its tests need `big`/`sizes` |
| `lab: id` | prose telling the learner what to try. Ids: sorting, binary-search, recursion, dp, graph, memory, growth, window, stack, tree (heap/BST/segment/Fenwick/union-find), hash |
| `key: title` | the invariant or insight, at most 70 words. Shown large |
| `recall: question` | the answer as text. 3 to 6 per lesson, at the end. These become spaced-repetition cards: ask for reasons, conditions and failure cases, not vocabulary |

Options: `- (x) text :: feedback` and `- ( ) text :: feedback`. 3 or 4 options, exactly one `(x)`, feedback on every one. Vary the position of the correct option and do not make it the longest.

Required per lesson: a `key`, at least 2 of predict/quiz, 1 of run/watch, 1 of order/fill/fix, 1 of write/optimise, 3 recalls. Stage 7 articles need 2 quizzes, 3 recalls and at least 6 blocks; coding exercises are optional there.

### `tests` fences

```tests
entry = "name"                       # function (or class) the judge calls
cases = [((arg1, arg2), expected), ((arg1, arg2), expected, "short label")]
```

- One argument still needs a tuple: `(([1, 2],), 3)`.
- Whole programs (stage 0): `kind = "program"` and `cases = [("stdin text", "expected output")]`; the starter uses `input()` and `print()`.
- Classes: `kind = "class"`, a case is `((["LRU", "put", "get"], [[2], [1, 1], [1]]), [None, None, 1])`.
- Linked lists and trees: `takes = ["linked", None]`, `returns = "linked"`. Adapters in: `linked`, `linked-many`, `linked-cycle` (pair `[values, cycle_index]`), `tree` (level order with None). Out: `linked`, `linked-many`, `tree`, `node-value`. `ListNode(val, next)` and `TreeNode(val, left, right)` are predefined: do not redefine them in solutions.
- In-place functions: `inplace = 0` judges argument 0 after the call.
- `compare = "unordered"` (outer order free), `"unordered-deep"`, `"float"`; or define `def check(args, got): return bool` or `def check(args, got, want)` when several answers are valid.
- Slow code is detected with `def big(rng, n): return (args...)` and `sizes = [small, medium, large]`, three sizes, reference under about 150 ms at the largest.

## Problem files: `content/problems/<id>.md`

Write an **original** statement: your own scenario, title and wording, even when the underlying idea is classic. Never copy text from any problem site.

Front matter: `id`, `title`, `level` (1 first steps, 2 easy interview, 3 medium, 4 hard, 5 expert), `concepts` (main one first), `lookalikes` (3 concept ids a learner might wrongly reach for; used in pattern-recognition rounds, so choose tempting ones that are clearly wrong), `tier` (core, interview, cs, contest), `minutes`, `signature` (with type hints; for a class give the full stub with `\n`), `tell` (one sentence: what in the statement gives the approach away), `transfer` (true if the pattern is disguised and this tests real transfer), `related`, and optionally `brute_ok: true` when brute force has the same complexity as the optimal.

Sections, all required except Idiomatic and Bug: `# Statement`, `# Constraints`, `# Hints` (3 to 5, from a nudge that asks a question to nearly the full idea, never code), `# Coach` (3 or 4 `## question` blocks with options: about constraints, the bottleneck, the property to exploit, the state or invariant), `# Brute`, `# Optimal` (both with `time:` and `space:` lines, prose, python), `# Idiomatic` (a different, more Pythonic or easier-to-write version), `# Correctness` (a real argument: invariant, exchange or induction), `# Wrong turns` (real mistakes and a small counterexample), `# Interview` (`- question => answer`), `# Edge cases`, `# Bug` (`tag:` + explanation + python that fails a test; tags such as off-by-one, stale-state, empty-input, wrong-order, aliasing, overcounting, missing-visited, wrong-init), `# Tests`.

`# Tests` fence: `entry`, `examples` (2 or 3, explicit expected values you worked out by hand; third element explains the answer), `edges` (3 to 8 `(args, "tag")`, tags such as empty, single, duplicates, negatives, all-equal, boundary; expected values come from the optimal solution and are cross-checked by brute force), `gen(rng)` (small random args, brute force must finish instantly), `big(rng, n)` and `sizes`. Give a Bug to at least two thirds of your problems.

The compiler checks: optimal passes; brute agrees on 150 random cases; brute is judged slow at scale; the bug really fails.

## Handbook files: `content/handbook/<id>.md`

As the exemplar. `group` is one of: Scan a sequence, Search an ordered space, Hash and count, Order and choose, Explore choices, Trees, Graphs, Optimal substructure, Range queries, Strings, Mathematics. Python, Java and C++ must all compile; the Python must pass the asserts in `# Check`. Java goes inside a class, so use static methods or static nested classes. C++ has bits/stdc++.h and `using namespace std`.
