package app.unseen.runtime

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.os.Parcel
import android.os.ParcelFileDescriptor
import android.os.Process

internal object PythonNative {
    @JvmStatic external fun start(stdlib: String, libs: String, input: Int, output: Int, memoryMb: Int): Boolean
}

/**
 * Hosts CPython in an isolated process. The only channel in or out is the pair of pipes handed over
 * in START. KILL arrives on a binder thread, so it works even while Python is stuck in a C loop.
 */
class RunnerService : Service() {
    private var started = false

    private val binder = object : Binder() {
        override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean = when (code) {
            START -> {
                // One interpreter per process. A second client means the old process is on its way out.
                if (started) Process.killProcess(Process.myPid())
                started = true
                val input = data.readPipe()!!.detachFd()
                val output = data.readPipe()!!.detachFd()
                val memory = data.readInt()
                System.loadLibrary("python3.14")
                System.loadLibrary("unseen_python")
                PythonNative.start(applicationInfo.sourceDir + "/assets/py", applicationInfo.nativeLibraryDir, input, output, memory)
            }
            KILL -> { Process.killProcess(Process.myPid()); true }
            else -> super.onTransact(code, data, reply, flags)
        }
    }

    override fun onBind(intent: Intent?): IBinder = binder

    companion object {
        const val START = IBinder.FIRST_CALL_TRANSACTION
        const val KILL = IBinder.FIRST_CALL_TRANSACTION + 1
    }
}

internal fun Parcel.readPipe(): ParcelFileDescriptor? =
    if (readInt() != 0) ParcelFileDescriptor.CREATOR.createFromParcel(this) else null

internal fun Parcel.writePipe(fd: ParcelFileDescriptor) { writeInt(1); fd.writeToParcel(this, 0) }
