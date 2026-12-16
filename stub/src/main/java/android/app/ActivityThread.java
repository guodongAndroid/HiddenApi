package android.app;

import android.os.Build;
import android.os.Handler;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.util.concurrent.Executor;

public class ActivityThread {

    public static ActivityThread systemMain() {
        throw new RuntimeException();
    }

    @Nullable
    public static ActivityThread currentActivityThread() {
        throw new RuntimeException();
    }

    @Nullable
    public static String currentOpPackageName() {
        throw new RuntimeException();
    }

    @Nullable
    public static String currentPackageName() {
        throw new RuntimeException();
    }

    @Nullable
    public static String currentProcessName() {
        throw new RuntimeException();
    }

    @Nullable
    public static Application currentApplication() {
        throw new RuntimeException();
    }

    @RequiresApi(Build.VERSION_CODES.S)
    public Handler getHandler() {
        throw new RuntimeException();
    }

    public IApplicationThread getApplicationThread() {
        throw new RuntimeException();
    }

    public Instrumentation getInstrumentation() {
        throw new RuntimeException();
    }

    @RequiresApi(Build.VERSION_CODES.P)
    public Executor getExecutor() {
        throw new RuntimeException();
    }

    public Application getApplication() {
        throw new RuntimeException();
    }

    @Nullable
    public String getProcessName() {
        throw new RuntimeException();
    }

    public ContextImpl getSystemContext() {
        throw new RuntimeException();
    }
}
