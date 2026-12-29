# Research behind Unseen

What the evidence says, how strong it is, and what each finding changed in the product. Searches were run on 29 December 2026. For most papers I read abstracts, repository copies and secondary summaries, not every full text; where that limits a claim it is stated. Items marked *(textbook knowledge)* were not looked up again for this project.

## Learning science

| Finding | Source | What it changed |
|---|---|---|
| Of ten common study techniques, only **practice testing** and **distributed practice** earned a "high utility" rating. Interleaving, self-explanation and elaborative interrogation were moderate; rereading and highlighting low. | Dunlosky et al. 2013, *PSPI* 14(1), [doi:10.1177/1529100612453266](https://doi.org/10.1177/1529100612453266) | Lessons are made of predictions, exercises and recall cards. There is no "mark as read" and no highlighter. |
| **Interleaved** maths practice beat blocked practice on an unannounced test a month later (61% vs 38%, d = 0.83; preregistered, 54 classes). Students believed they learned *less* from it. | Rohrer et al. 2019, [copy](https://www.gwern.net/doc/psychology/spaced-repetition/2019-rohrer.pdf); [IES/WWC review](https://ies.ed.gov/ncee/wwc/Study/88770) | Practice is chosen across recent concepts, pattern names are hidden by default, and the app says why mixed practice feels harder. |
| **Parsons problems** (ordering given lines) take less time than writing code, with similar post-test results. Mostly from one research group. | [Hou, Ericson, Wang 2022](https://web.eecs.umich.edu/~xwanghci/papers/ICER22.pdf); [2023](https://par.nsf.gov/servlets/purl/10510497) | `order` blocks come before `write` blocks. They scaffold; they do not replace writing. |
| **Subgoal-labelled** worked examples improved novices' problem solving; given versus self-generated labels gave mixed results. | [Margulieux, Morrison, Decker](https://link.springer.com/content/pdf/10.1186/s40594-020-00222-7.pdf) | Worked code carries short purpose comments. |
| **Pattern-oriented instruction** improved novices' decomposition and solution construction. Conference papers 2004 to 2007; effect sizes not confirmed here. | Muller & Haberman, [summary](https://stemedhub.org/groups/cleerhub/wiki/article:1923) | Each pattern is taught with its recognition signals, its invariant and the cases where it fails. |
| In 24 experiments, **how learners use a visualisation mattered more than what it shows**. | Hundhausen, Douglas, Stasko 2002, [doi:10.1006/jvlc.2002.0237](https://doi.org/10.1006/jvlc.2002.0237) | Labs ask for a decision or prediction. Nothing autoplays as decoration. |
| Dynamic programming students fail in three places: **technique selection, recurrence building, inefficient implementation**. | Shindler et al. 2022, [doi:10.1080/08993408.2022.2079865](https://doi.org/10.1080/08993408.2022.2079865) | Stage 4 gives separate lessons to recognising DP, designing the state and writing transitions. |
| Being watched while thinking aloud raised stress and lowered whiteboard performance (48 students, randomised). The study cannot separate observation from talking. | [Behroozi et al. 2020](https://par.nsf.gov/biblio/10196170) | Mock interviews train explaining under time as its own skill, starting without a clock. |

## Course design

- **MIT 6.006** teaches recursive design as an explicit checklist (subproblems, relation, order, base case, original problem, time) before any DP problem. [Lecture 15](https://ocw.mit.edu/courses/6-006-introduction-to-algorithms-spring-2020/resources/lecture-15-dynamic-programming-part-1-srtbot-fib-dags-bowling/). Unseen's DP stage follows the same principle.
- **CLRS** and **Princeton's** course (Sedgewick & Wayne) put loop invariants and measured running times early *(textbook knowledge)*. Unseen teaches invariants in stage 1 and measures every solution on the learner's own device.
- **CSES, USACO Guide, AtCoder, Codeforces** order topics by technique and rely on constraints to signal the intended complexity *(textbook knowledge)*. Unseen gives "Reading the constraints" its own lesson, and the judge tells "wrong" from "too slow".
- **Interview lists** (NeetCode and similar) group problems by pattern *(general knowledge)*. That is good for first learning and poor for recognition, because the group heading gives the answer away. Unseen hides the grouping when you practise.

## From memorising to deriving

People who memorise solutions match on surface features: the story, the data type. People who solve new problems match on structure: monotonic, contiguous, repeated states. So the app:

1. Asks for the property and the bottleneck before code (Think tab).
2. Pairs each problem with tempting lookalikes (recognition rounds).
3. Tags disguised problems as *transfer* and measures them separately.
4. Counts one headline number: problems solved **unseen**, meaning on first contact, without hints or the solution.

## Spaced repetition

Scheduling uses **FSRS-6** with the published default parameters from the [reference implementation](https://github.com/open-spaced-repetition/py-fsrs). It predicts the probability of recall for each card, and that prediction drives both the review queue and the "fading" state on the map. The parameters are population defaults. They are not fitted to one learner.

## Ethics of engagement

No streaks, no points, no notifications, no countdown pressure outside the timed rounds you start yourself. Progress is shown as evidence: what you solved unaided, at what level, and what you still remember.
