// Starts CPython on its own large-stack thread inside the isolated process.
// Everything after start-up happens in Python, over two pipe file descriptors.
#include <Python.h>
#include <android/log.h>
#include <jni.h>
#include <pthread.h>
#include <stdlib.h>
#include <string.h>

#define LOG(...) __android_log_print(ANDROID_LOG_ERROR, "UnseenPython", __VA_ARGS__)

typedef struct { char *stdlib; char *libs; int in, out, memory_mb; } Args;

// Extension modules ship as lib/<abi>/libpy_<name>.so because Android only installs lib*.so.
static const char *BOOT =
    "import sys\n"
    "from importlib.machinery import ExtensionFileLoader, ModuleSpec\n"
    "class _Native:\n"
    "    def __init__(self, root, names): self.root, self.names = root, names\n"
    "    def find_spec(self, name, path=None, target=None):\n"
    "        if name in self.names:\n"
    "            file = self.root + '/libpy_' + name + '.so'\n"
    "            return ModuleSpec(name, ExtensionFileLoader(name, file), origin=file)\n"
    "import posix\n"
    "sys.meta_path.insert(0, _Native(_libs, {n[6:-3] for n in posix.listdir(_libs) if n.startswith('libpy_')}))\n"
    "del posix\n"
    "import unseen_runner\n"
    "unseen_runner.serve(_in, _out, _memory)\n";

static void *run(void *raw) {
    Args *a = raw;
    PyConfig config;
    PyConfig_InitIsolatedConfig(&config);
    config.site_import = 0;
    config.install_signal_handlers = 0;
    config.write_bytecode = 0;
    config.buffered_stdio = 1;
    config.module_search_paths_set = 1;
    wchar_t *path = Py_DecodeLocale(a->stdlib, NULL);
    PyWideStringList_Append(&config.module_search_paths, path);
    PyConfig_SetString(&config, &config.home, path);
    PyConfig_SetString(&config, &config.program_name, L"python3");
    PyStatus status = Py_InitializeFromConfig(&config);
    PyConfig_Clear(&config);
    if (PyStatus_Exception(status)) {
        LOG("init failed: %s: %s", status.func ? status.func : "?", status.err_msg ? status.err_msg : "?");
        _exit(70);
    }
    PyObject *main = PyImport_AddModule("__main__");
    PyObject *ns = PyModule_GetDict(main);
    PyObject *v;
    PyDict_SetItemString(ns, "_libs", v = PyUnicode_FromString(a->libs)); Py_DECREF(v);
    PyDict_SetItemString(ns, "_in", v = PyLong_FromLong(a->in)); Py_DECREF(v);
    PyDict_SetItemString(ns, "_out", v = PyLong_FromLong(a->out)); Py_DECREF(v);
    PyDict_SetItemString(ns, "_memory", v = PyLong_FromLong(a->memory_mb)); Py_DECREF(v);
    PyObject *result = PyRun_String(BOOT, Py_file_input, ns, ns);
    if (!result) {
        PyObject *exc = PyErr_GetRaisedException();
        PyObject *text = exc ? PyObject_Repr(exc) : NULL;
        LOG("bootstrap failed: %s", text ? PyUnicode_AsUTF8(text) : "?");
        _exit(71);
    }
    _exit(0);  // the parent closed the pipe: nothing left to do
}

JNIEXPORT jboolean JNICALL
Java_app_unseen_runtime_PythonNative_start(JNIEnv *env, jclass cls, jstring stdlib, jstring libs,
                                           jint in, jint out, jint memory_mb) {
    Args *a = calloc(1, sizeof(Args));
    const char *s = (*env)->GetStringUTFChars(env, stdlib, NULL);
    const char *l = (*env)->GetStringUTFChars(env, libs, NULL);
    a->stdlib = strdup(s); a->libs = strdup(l); a->in = in; a->out = out; a->memory_mb = memory_mb;
    (*env)->ReleaseStringUTFChars(env, stdlib, s);
    (*env)->ReleaseStringUTFChars(env, libs, l);
    pthread_attr_t attr;
    pthread_attr_init(&attr);
    pthread_attr_setstacksize(&attr, 256u << 20);  // reserved, not committed: room for deep recursion
    pthread_attr_setdetachstate(&attr, PTHREAD_CREATE_DETACHED);
    pthread_t t;
    return pthread_create(&t, &attr, run, a) == 0;
}
