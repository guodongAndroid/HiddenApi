package android.app.role;

import android.os.Build;
import android.os.UserHandle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.annotation.RequiresPermission;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

import dev.rikka.tools.refine.RefineAs;

/**
 * Created by guodongAndroid on 2026/12/17
 */
@RefineAs(RoleManager.class)
public class RoleManagerHidden {

    @RequiresPermission(anyOf = {"android.permission.MANAGE_ROLE_HOLDERS", "android.permission.GET_ROLE_HOLDERS"})
    public List<String> getRoleHoldersAsUser(@NonNull String roleName, @NonNull UserHandle user) {
        throw new RuntimeException();
    }

    @RequiresPermission("android.permission.MANAGE_ROLE_HOLDERS")
    public void addRoleHolderAsUser(@NonNull String roleName, @NonNull String packageName,
                                    int flags, @NonNull UserHandle user,
                                    @NonNull Executor executor, @NonNull Consumer<Boolean> callback) {
        throw new RuntimeException();
    }

    @RequiresPermission("android.permission.MANAGE_ROLE_HOLDERS")
    public void removeRoleHolderAsUser(@NonNull String roleName, @NonNull String packageName,
                                       int flags, @NonNull UserHandle user,
                                       @NonNull Executor executor, @NonNull Consumer<Boolean> callback) {
        throw new RuntimeException();
    }

    @RequiresPermission("android.permission.MANAGE_ROLE_HOLDERS")
    public void clearRoleHoldersAsUser(@NonNull String roleName, int flags,
                                       @NonNull UserHandle user, @NonNull Executor executor,
                                       @NonNull Consumer<Boolean> callback) {
        throw new RuntimeException();
    }

    /**
     * Get package name of the application holding the role for a default application.
     *
     * @param roleName the name of the default application role to get
     * @return a package name of the role holder or null if not set.
     */
    @Nullable
    @RequiresPermission("android.permission.MANAGE_DEFAULT_APPLICATIONS")
    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    public String getDefaultApplication(@NonNull String roleName) {
        throw new RuntimeException();
    }

    /**
     * Set a specific application as the default application.
     */
    @RequiresPermission("android.permission.MANAGE_DEFAULT_APPLICATIONS")
    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    public void setDefaultApplication(@NonNull String roleName, @Nullable String packageName,
                                      int flags, @NonNull Executor executor,
                                      @NonNull Consumer<Boolean> callback) {
        throw new RuntimeException();
    }
}
