package rikka.hidden.compat;

import static rikka.hidden.compat.Services.packageManager;

import android.app.ActivityThread;
import android.app.Application;
import android.app.role.RoleManager;
import android.app.role.RoleManagerHidden;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextHidden;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.IPackageManager;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Build;
import android.os.RemoteException;
import android.os.UserHandle;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import dev.rikka.tools.refine.Refine;
import rikka.hidden.compat.util.RunSuspend;

/**
 * Created by guodongAndroid on 2025/8/8
 */
public class LauncherApis {

    private static final String TAG = "LauncherApis";

    private static final Executor executor = Executors.newSingleThreadExecutor();

    @Nullable
    public static ComponentName getLauncher() throws RemoteException {
        ComponentName packageName = resolveHomeActivity();
        if (packageName != null) {
            return packageName;
        }

        return getHomeActivities();
    }

    @Nullable
    private static ComponentName resolveHomeActivity() {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_HOME);
        intent.addCategory(Intent.CATEGORY_DEFAULT);

        Application application = ActivityThread.currentApplication();

        ResolveInfo resolveInfo = application.getPackageManager().resolveActivity(
                intent,
                PackageManager.MATCH_DEFAULT_ONLY
        );

        if (resolveInfo == null) {
            return null;
        }

        ActivityInfo activityInfo = resolveInfo.activityInfo;
        if (activityInfo == null) {
            return null;
        }

        return new ComponentName(activityInfo.packageName, activityInfo.name);
    }

    @Nullable
    public static ComponentName getLauncherNoThrow() {
        try {
            return getLauncher();
        } catch (Throwable ignore) {
            return null;
        }
    }

    @Nullable
    private static ComponentName getHomeActivities() throws RemoteException {
        List<ResolveInfo> resolveInfos = new ArrayList<>();
        return packageManager.get().getHomeActivities(resolveInfos);
    }

    public static boolean setLauncher(@NonNull Context context, @NonNull String packageName)
            throws RemoteException, PackageManager.NameNotFoundException {
        ComponentName launchComponentName = getAppLaunchComponentName(context, packageName);
        if (launchComponentName == null) {
            String appName = getAppName(context, packageName);
            Log.d(
                    TAG, "setLauncher: App(" + appName + ")缺少以下两个属性\n" +
                            "<category android:name=\"android.intent.category.HOME\"/>\n" +
                            "<category android:name=\"android.intent.category.DEFAULT\"/>"
            );
            return false;
        }

        boolean result;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            result = setLauncherApi34(context, packageName);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            result = setLauncherApi29(context, packageName);
        } else {
            result = setLauncherLegacy(context, launchComponentName);
        }

        clearPersistentPreferredActivities(context, launchComponentName);
        addPersistentPreferredActivity(context, launchComponentName);

        return result;
    }

    private static void addPersistentPreferredActivity(@NonNull Context context, @NonNull ComponentName launchComponentName) throws RemoteException {
        IPackageManager manager = packageManager.get();
        int userId = Refine.<ContextHidden>unsafeCast(context).getUserId();

        IntentFilter homeFilter = new IntentFilter(Intent.ACTION_MAIN);
        homeFilter.addCategory(Intent.CATEGORY_HOME);
        homeFilter.addCategory(Intent.CATEGORY_DEFAULT);

        manager.addPersistentPreferredActivity(homeFilter, launchComponentName, userId);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            manager.flushPackageRestrictionsAsUser(userId);
        }
    }

    private static void clearPersistentPreferredActivities(@NonNull Context context, @NonNull ComponentName launchComponentName) throws RemoteException {
        IPackageManager manager = packageManager.get();
        int userId = Refine.<ContextHidden>unsafeCast(context).getUserId();

        manager.clearPackagePersistentPreferredActivities(launchComponentName.getPackageName(), userId);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            IntentFilter filter = new IntentFilter(Intent.ACTION_MAIN);
            filter.addCategory(Intent.CATEGORY_HOME);
            filter.addCategory(Intent.CATEGORY_DEFAULT);
            manager.clearPersistentPreferredActivity(filter, userId);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            manager.flushPackageRestrictionsAsUser(userId);
        }
    }

    public static boolean setLauncherNoThrow(@NonNull Context context, @NonNull String packageName) {
        try {
            return setLauncher(context, packageName);
        } catch (Throwable ignore) {
            return false;
        }
    }

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    private static boolean setLauncherApi34(@NonNull Context context, @NonNull String packageName) {
        RoleManagerHidden roleManager = Refine.unsafeCast(context.getSystemService(RoleManager.class));
        RunSuspend<Boolean> suspend = new RunSuspend<>();
        roleManager.setDefaultApplication(RoleManager.ROLE_HOME, packageName, 0, executor, suspend::resumeWith);
        return suspend.await();
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private static boolean setLauncherApi29(@NonNull Context context, @NonNull String packageName) {
        RoleManagerHidden roleManager = Refine.unsafeCast(context.getSystemService(RoleManager.class));
        UserHandle user = Refine.<ContextHidden>unsafeCast(context).getUser();
        RunSuspend<Boolean> suspend = new RunSuspend<>();
        roleManager.addRoleHolderAsUser(RoleManager.ROLE_HOME, packageName, 0, user, executor, suspend::resumeWith);
        return suspend.await(RunSuspend.DEFAULT_AWAIT_TIMEOUT_DURATION);
    }

    private static boolean setLauncherLegacy(@NonNull Context context, @NonNull ComponentName launchComponentName) throws RemoteException {
        IPackageManager manager = packageManager.get();
        int userId = Refine.<ContextHidden>unsafeCast(context).getUserId();

        IntentFilter homeFilter = new IntentFilter(Intent.ACTION_MAIN);
        homeFilter.addCategory(Intent.CATEGORY_HOME);
        homeFilter.addCategory(Intent.CATEGORY_DEFAULT);
        homeFilter.addCategory(Intent.CATEGORY_LAUNCHER);

        manager.replacePreferredActivity(
                homeFilter,
                IntentFilter.MATCH_CATEGORY_EMPTY,
                new ComponentName[]{},
                launchComponentName,
                userId);

        return true;
    }

    @Nullable
    private static ComponentName getAppLaunchComponentName(@NonNull Context context, @NonNull String packageName) {
        Intent homeIntent = new Intent(Intent.ACTION_MAIN);
        homeIntent.addCategory(Intent.CATEGORY_HOME)
                .addCategory(Intent.CATEGORY_DEFAULT)
                .addCategory(Intent.CATEGORY_LAUNCHER);

        PackageManager manager = context.getPackageManager();
        List<ResolveInfo> resolveInfos = manager.queryIntentActivities(homeIntent, 0);
        if (resolveInfos.isEmpty()) {
            return null;
        }

        for (ResolveInfo resolveInfo : resolveInfos) {
            ActivityInfo activityInfo = resolveInfo.activityInfo;
            if (TextUtils.equals(activityInfo.packageName, packageName)) {
                return new ComponentName(activityInfo.packageName, activityInfo.name);
            }
        }

        return null;
    }

    private static String getAppName(@NonNull Context context, @NonNull String packageName) throws PackageManager.NameNotFoundException {
        PackageManager manager = context.getPackageManager();
        ApplicationInfo applicationInfo = manager.getApplicationInfo(packageName, 0);
        return manager.getApplicationLabel(applicationInfo).toString();
    }
}
