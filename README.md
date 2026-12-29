# Unseen

An offline Android app that teaches data structures and algorithms in Python, from no programming to unfamiliar problems. No account, no permissions, no network.

## Build
Needs JDK 21 and the Android SDK (platform 36). Set `sdk.dir` in `local.properties`.

    ./gradlew :app:assembleRelease          # output: app/build/outputs/apk/release/app-release.apk
    python3.14 tools/build_content.py       # only after editing content/; also needs g++ and javac
    python3.14 runtime/py/test_runner.py    # execution engine tests
    ./gradlew :app:testDebugUnitTest           # learner model and lab tests
    ./gradlew :app:connectedDebugAndroidTest   # sandbox, screens and content on a device
    python3 tools/test_templates.py         # runs the Java and C++ handbook templates
    python3 tools/practice_gaps.py          # concepts without a fitting first problem

`runtime/build_runtime.sh` rebuilds the bundled Python. Its outputs are already in the tree, so a normal build needs no NDK.
The release APK is signed with the debug key. Use your own key before publishing.

## Layout
- `content/` lessons, problems and handbook in Markdown; `AUTHORING.md` is the format
- `tools/build_content.py` compiles content and refuses anything it has not executed
- `runtime/` JNI bridge, and the Python runner, judge and tracer
- `app/src/main/kotlin/app/unseen/` `data` (content, SQLite), `learn` (FSRS, learner model), `labs`, `runtime`, `ui`
- `docs/` RESEARCH, ARCHITECTURE, COVERAGE, STATUS
