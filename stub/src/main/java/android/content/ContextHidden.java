package android.content;

import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.UserHandle;

import dev.rikka.tools.refine.RefineAs;

@RefineAs(Context.class)
public class ContextHidden {

    public UserHandle getUser() {
        throw new RuntimeException();
    }

    public int getUserId() {
        throw new RuntimeException();
    }

    public Intent registerReceiverAsUser(
            BroadcastReceiver receiver,
            UserHandle user,
            IntentFilter filter,
            String broadcastPermission,
            Handler scheduler
    ) {
        throw new RuntimeException();
    }

    public Context createPackageContextAsUser(
            String packageName, int flags, UserHandle user)
            throws PackageManager.NameNotFoundException {
        throw new RuntimeException();
    }

    // Android10之前是隐藏方法
    public String getOpPackageName() {
        throw new RuntimeException();
    }
}
