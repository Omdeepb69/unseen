"""Compiles the parts of the standard library a learner can use, plus Unseen's runner, to .pyc files.
They are stored uncompressed in the APK and imported from it in place with zipimport."""
import importlib._bootstrap_external as be, pathlib, shutil, sys
src, dst = map(pathlib.Path, sys.argv[1:3])
DROP = {"test", "idlelib", "tkinter", "turtledemo", "ensurepip", "venv", "lib2to3", "pydoc_data", "site-packages", "lib-dynload",
        "ctypes", "distutils", "sqlite3", "dbm", "curses", "multiprocessing", "wsgiref", "xmlrpc", "http", "email", "asyncio",
        "unittest", "xml", "logging", "concurrent", "urllib", "_pyrepl", "__phello__", "compression", "zipfile", "pathlib", "tomllib",
        "zoneinfo", "turtle.py", "pydoc.py", "doctest.py", "pdb.py", "smtplib.py", "imaplib.py", "ftplib.py", "poplib.py", "tarfile.py",
        "mailbox.py", "webbrowser.py", "socketserver.py", "ssl.py", "subprocess.py", "_apple_support.py",
        "_ios_support.py", "_osx_support.py", "nturl2path.py", "ntpath.py", "cProfile.py", "profile.py", "pstats.py", "plistlib.py",
        "_strptime.py", "_sitebuiltins.py", "_aix_support.py", "_pyio.py", "optparse.py", "getpass.py", "netrc.py", "pickletools.py",
        "bdb.py", "cmd.py", "code.py", "trace.py", "tracemalloc.py", "zipapp.py", "py_compile.py", "compileall.py",
        "socket.py", "selectors.py", "shelve.py", "ipaddress.py", "mimetypes.py", "wave.py", "colorsys.py", "pty.py", "tty.py",
        "rlcompleter.py", "modulefinder.py", "runpy.py", "site.py", "this.py", "antigravity.py", "sched.py"}
KEEP_ENC = {"__init__", "aliases", "ascii", "latin_1", "utf_8", "utf_8_sig", "utf_16", "utf_16_le", "utf_16_be", "utf_32", "idna", "cp437", "raw_unicode_escape", "unicode_escape"}
shutil.rmtree(dst, ignore_errors=True)
def put(path, rel):
    code = compile(path.read_bytes(), rel, "exec", dont_inherit=True, optimize=2 if not rel.startswith("unseen") else 0)
    out = (dst / rel).with_suffix(".pyc")
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_bytes(be._code_to_hash_pyc(code, b"\0" * 8, False))
n = 0
for p in sorted(src.rglob("*.py")):
    rel = p.relative_to(src)
    if rel.parts[0] in DROP or "__pycache__" in rel.parts: continue
    if rel.parts[0] == "encodings" and p.stem not in KEEP_ENC: continue
    if rel.parts[0].startswith("_sysconfig") or rel.parts[0] in ("sysconfig", "config-3.14"): continue
    put(p, str(rel)); n += 1
for name in ("unseen_runner.py", "unseen_errors.py"):
    put(pathlib.Path(__file__).parent / "py" / name, name)
print(n + 2, "modules")
