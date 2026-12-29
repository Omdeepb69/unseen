# Architecture

**One learner model.** `Learner` walks the concept graph like a graph search: *unseen* (prerequisites missing), *frontier* (open), *settled* (used successfully), *fading* (predicted recall below 80%). It is deterministic and local, and every suggestion carries its reason. Reading a lesson does not settle a concept; exercises and problems do.

**Memory.** FSRS-6 with default parameters, checked against an independent calculation (`tools/fsrs_reference.py`).

**Execution.** Official CPython 3.14 runs in an Android `isolatedProcess` service: its own user id, no permissions, no network, no view of app files. The app and Python talk over two pipes, one JSON object per line. Three layers stop runaway code: an exception at the time limit (which reports the line), an address-space limit, and killing the process. The standard library is imported straight from the APK.

**Judging.** Examples, tagged edge cases and random cases are compared with a reference solution. Then both run on growing inputs *on this device*. "Too slow" means over 0.8 s and 10 times the reference, or 100 times the reference, or clearly steeper growth. Slow and wrong are separate verdicts.

**Tracing.** `sys.settrace` records every line, so the debugger can move both ways. Index variables are matched to arrays by reading the source.

**Content.** Markdown compiled to JSON. The compiler runs every snippet, checks predicted outputs, compares optimal with brute force on random cases, requires brute force to be judged slow, and requires each planted bug to fail.

**Storage.** One SQLite file, additive migrations, and a plain JSON backup through the system file picker. No Room, no navigation library, no dependency injection: Compose is the only large dependency.
