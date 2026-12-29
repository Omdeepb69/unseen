<p align="center"><img src="docs/images/logo.svg" width="96" alt="Unseen logo"></p>

<h1 align="center">Unseen</h1>

<p align="center">An Android app that teaches data structures and algorithms in Python,<br>from your first line of code to problems you have never seen before. Fully offline.</p>

<p align="center">
  <a href="https://github.com/Omdeepb69/unseen/releases/latest"><b>Download the APK</b></a> ·
  <a href="docs/COVERAGE.md">Curriculum</a> ·
  <a href="docs/ARCHITECTURE.md">Architecture</a> ·
  <a href="docs/STATUS.md">Test status and limits</a>
</p>

<p align="center">
  <img src="docs/images/home.png" width="24%" alt="Home screen: twenty ideas are fading, with a button to recall them, and 38 problems solved unseen">
  <img src="docs/images/lesson.png" width="24%" alt="A lesson step that asks what a short piece of code prints before showing the answer">
  <img src="docs/images/too-slow.png" width="24%" alt="A submission judged correct but too slow, with its running time plotted against the reference">
  <img src="docs/images/debugger.png" width="24%" alt="The debugger stopped at a loop, showing variables and the array with an index marker">
</p>

In a graph search, a vertex you have not reached yet is called *unseen*. The app treats the curriculum as such a graph, and it keeps one score: the number of problems you solved on first contact, without a hint or the solution.

There is no account, no ads and no tracking. The app requests no Android permissions, not even network access. It has no streaks, points or notifications.

## What is inside

| | |
|---|---|
| **141 lessons** | 8 stages: foundations, cost and proof, structures, patterns, dynamic programming, graphs, specialist topics, interviews |
| **185 original problems** | 5 levels, each with hints, brute force, optimal solution, correctness argument, wrong turns and interview follow-ups |
| **41 handbook patterns** | When to use it, what stays true, and templates in Python, Java and C++ |
| **11 labs** | Sorting, binary search, recursion, DP, graphs, windows, stacks, trees, hashing, memory, growth |
| **Interview practice** | 6 kinds of drill and 5 styles of mock interview |

### Python runs on the phone
A complete CPython 3.14 is built into the app. You write code in the editor, run it, and submit it to a judge with hidden tests. The judge compares your running time with a reference solution on your own device, so it can tell a wrong answer from one that is **correct, but too slow**.

The debugger records every step of a run, so you can move backwards as well as forwards. Variables that index into a list are drawn on that list.

### It decides what you should do next, and says why
Every topic is unseen, open, settled or fading. Finishing a lesson does not settle a topic; using it does. Review is scheduled with [FSRS](https://github.com/open-spaced-repetition), and each suggestion comes with its reason. All of this is computed on the phone.

<p align="center">
  <img src="docs/images/map.png" width="30%" alt="The curriculum map with settled, open and unseen topics in the patterns stage">
  <img src="docs/images/graph-lab.png" width="30%" alt="The graph lab running Dijkstra's algorithm step by step">
  <img src="docs/images/handbook.png" width="30%" alt="The handbook page for the sliding window pattern">
</p>

<p align="center"><sub>Screenshots are from the app on Android 14, filled with sample progress.</sub></p>

The teaching method follows published research on learning. [docs/RESEARCH.md](docs/RESEARCH.md) lists the sources, how strong they are, and what each one changed.

## Install

You need a 64-bit phone with Android 8 or later.

1. Download `unseen-<version>.apk` from the [latest release](https://github.com/Omdeepb69/unseen/releases/latest) on the phone.
2. Open it, and allow your browser to install apps if Android asks.

Newer versions install over older ones and keep your progress. You can also save a backup file under **You → Settings and backup**.

## Build it yourself

You need JDK 21 and the Android SDK with platform 36. Set `ANDROID_HOME`, or put `sdk.dir=...` in `local.properties`.

```sh
./gradlew :app:assembleDebug      # app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:assembleRelease    # smaller and faster, signed with your debug key
```

The Python runtime is already in the repository, so no NDK is needed. To rebuild it, use `runtime/build_runtime.sh`.

### Tests

```sh
python3.14 runtime/py/test_runner.py       # execution engine and judge
./gradlew :app:testDebugUnitTest           # learner model, scheduling, labs
python3.14 tools/build_content.py          # compiles the content and executes all of it; needs g++ and javac
python3 tools/test_templates.py            # Java and C++ templates
./gradlew :app:connectedDebugAndroidTest   # sandbox, screens and full learner sessions, on a device
```

GitHub runs the first four on every push to `main` and every pull request. The device tests need an emulator or a phone and are run by hand.

### Project layout

| Folder | Contents |
|---|---|
| `content/` | Lessons, problems and handbook in Markdown. [AUTHORING.md](content/AUTHORING.md) describes the format. |
| `tools/` | The content compiler, which rejects anything it has not executed, and audit scripts |
| `runtime/` | The Python runner, judge and tracer, and the JNI bridge |
| `app/` | The Android app in Kotlin and Jetpack Compose |
| `docs/` | Research, architecture, curriculum coverage, test status |

## Releasing

Push a version tag:

```sh
git tag v1.1.0
git push origin v1.1.0
```

Or open **Actions → Release → Run workflow** and enter the version. The [workflow](.github/workflows/release.yml) then

1. runs all the checks above except the device tests,
2. builds the APK with the version from the tag and signs it with the release key,
3. verifies the version, signature and alignment, and
4. publishes a release with the APK, its SHA-256 checksum and generated notes.

It needs two repository secrets: `UNSEEN_KEYSTORE_BASE64`, a PKCS12 keystore with a key named `unseen`, encoded as base64, and `UNSEEN_KEYSTORE_PASSWORD`. Keep a copy of the keystore somewhere safe. Android accepts an update only if it is signed with the same key.

## Known limits

- It has been tested on Android 9 and 14 emulators, not yet on a physical phone.
- Only Python runs. Android does not let apps run newly compiled programs, so Java and C++ are there to read.
- Programs get the standard library, about 384 MB of memory and ten seconds, but no files and no network.

[docs/STATUS.md](docs/STATUS.md) has the full list.

## Licence

The code, lessons and problems are under the [MIT licence](LICENSE).

The bundled third-party parts keep their own licences: CPython ([PSF licence](docs/PYTHON-LICENSE.txt)), Atkinson Hyperlegible Next and Mono by the Braille Institute ([SIL Open Font License](docs/FONT-LICENSE-OFL.txt)), and Jetpack Compose (Apache 2.0).
