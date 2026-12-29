# Status, 29 December 2026

## Verified

| What | Where | Result |
|---|---|---|
| Execution engine | Python 3.14 on the build machine | 23 of 23 tests |
| Learner model, FSRS, editor, labs | JVM unit tests | 29 of 29 |
| Content: 141 lessons, 185 problems, 41 patterns | compiler, executes every Python snippet and solution | 0 failures |
| Java and C++ handbook templates | run against known answers, C++ with memory checks | 41 of 41 each |
| Sandbox: no network, no app data, endless loops, memory bombs, deep recursion, cancelled starts | Android 14 and Android 9 | 9 of 9 on both |
| Every screen: all lessons, problems, concepts, patterns, labs, rounds | Android 14 and Android 9 | 6 of 6 on both |
| All reference solutions (3,628 cases) and 294 lesson exercises, judged by the app's own Python | Android 9; the earlier set of 178 problems also on Android 14 | all accepted |
| Every brute force is judged slow, every planted bug fails | Android 9 and Android 14 | all as intended |
| Learner journeys: first launch, placement both ways, lesson to memory, hints, wrong then slow then solved, debugger, review, stop | Android 14 and Android 9 | 11 of 11 on both |
| Backup round trip, database upgrade, recovery after the system kills the app | Android 9 | pass |
| Release APK: install, start, run Python, submit | Android 14 (previous build) and Android 9 | pass |

All device tests ran in airplane mode on emulators with 1.5 GB of RAM requested. Release build on the Android 14 emulator: cold start about 0.4 s, 32 MB of memory before Python starts. The app requests no Android permissions.

Looked at by eye: onboarding, home, map, concept, lesson blocks, key pages, all eleven labs, debugger, problem tabs, verdicts, handbook, interview screens, settings, progress, light and dark themes, 160% text, typing on the on-screen keyboard.

## Not verified
1. **No physical phone.** All device testing used x86_64 emulators. The arm64 build uses the same sources and python.org's official arm64 Python, but has not been run.
2. TalkBack. Controls have labels, roles and 44 to 48 dp targets, but nobody has listened to it.
3. Battery use over a long session, tablets and landscape.
4. The learning outcome. The method follows published evidence, but no learner has used the app yet.

## Limits by design
- Only Python runs. Android blocks running newly compiled programs, so Java and C++ are read-only.
- 64-bit phones, Android 8 or later. Python.org publishes no 32-bit Android build.
- Standard library only, about 384 MB of memory, ten seconds a run, no files or network.
- The code editor asks keyboards for their password layout to stop autocorrect. Swipe typing and suggestions are therefore off while coding.
- Speed verdicts compare with a reference on the same phone. Heat or battery saving can blur close calls.
- Ten concepts have no problem that fits directly after their lesson (`tools/practice_gaps.py`). Their first problem comes with one of the next lessons.
- Memory scheduling uses population defaults, not settings fitted to one learner.
- Releases on GitHub are signed with the project's own key. The first private build was signed with a debug key, so it must be uninstalled before a release can be installed. Save a backup first.
