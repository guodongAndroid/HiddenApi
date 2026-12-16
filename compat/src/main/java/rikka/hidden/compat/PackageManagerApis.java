package rikka.hidden.compat;

import static rikka.hidden.compat.Services.packageManager;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.IPackageDataObserver;
import android.content.pm.IPackageDeleteObserver2;
import android.content.pm.IPackageInstallObserver2;
import android.content.pm.IPackageManager;
import android.content.pm.IPackageManagerV37;
import android.content.pm.PackageInfo;
import android.content.pm.ParceledListSlice;
import android.content.pm.ProviderInfo;
import android.content.pm.ResolveInfo;
import android.os.Build;
import android.os.RemoteException;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dev.rikka.tools.refine.Refine;

@SuppressWarnings("unused")
public class PackageManagerApis {

    @SuppressLint("NewApi")
    @Nullable
    public static PackageInfo getPackageInfo(@Nullable String packageName, long flags, int userId) throws RemoteException {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return packageManager.get().getPackageInfo(packageName, flags, userId);
        } else {
            return packageManager.get().getPackageInfo(packageName, (int) flags, userId);
        }
    }

    @SuppressLint("NewApi")
    @Nullable
    public static ApplicationInfo getApplicationInfo(@Nullable String packageName, long flags, int userId) throws RemoteException {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return packageManager.get().getApplicationInfo(packageName, flags, userId);
        } else {
            return packageManager.get().getApplicationInfo(packageName, (int) flags, userId);
        }
    }

    @Nullable
    public static PackageInfo getPackageInfoNoThrow(@Nullable String packageName, long flags, int userId) {
        try {
            return getPackageInfo(packageName, flags, userId);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Nullable
    public static ApplicationInfo getApplicationInfoNoThrow(@Nullable String packageName, long flags, int userId) {
        try {
            return getApplicationInfo(packageName, flags, userId);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Nullable
    public static String[] getPackagesForUid(int uid) throws RemoteException {
        return packageManager.get().getPackagesForUid(uid);
    }

    @SuppressLint("NewApi")
    @Nullable
    public static ParceledListSlice<ApplicationInfo> getInstalledApplications(long flags, int userId) throws RemoteException {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return packageManager.get().getInstalledApplications(flags, userId);
        } else {
            return packageManager.get().getInstalledApplications((int) flags, userId);
        }
    }

    @SuppressLint("NewApi")
    @Nullable
    public static ParceledListSlice<PackageInfo> getInstalledPackages(long flags, int userId) throws RemoteException {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN) {
            return Refine.<IPackageManagerV37>unsafeCast(packageManager.get())
                    .getInstalledPackages(flags, userId);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return packageManager.get().getInstalledPackages(flags, userId);
        } else {
            return packageManager.get().getInstalledPackages((int) flags, userId);
        }
    }

    @NonNull
    public static List<PackageInfo> getInstalledPackagesNoThrow(long flags, int userId) {
        try {
            ParceledListSlice<PackageInfo> parceledListSlice = getInstalledPackages(flags, userId);
            if (parceledListSlice != null && parceledListSlice.getList() != null) {
                return parceledListSlice.getList();
            }
        } catch (Throwable ignored) {
        }
        return Collections.emptyList();
    }

    @NonNull
    public static List<ApplicationInfo> getInstalledApplicationsNoThrow(long flags, int userId) {
        try {
            ParceledListSlice<ApplicationInfo> parceledListSlice = getInstalledApplications(flags, userId);
            if (parceledListSlice != null && parceledListSlice.getList() != null) {
                return parceledListSlice.getList();
            }
        } catch (Throwable ignored) {
        }
        return Collections.emptyList();
    }

    @NonNull
    public static List<String> getPackagesForUidNoThrow(int uid) {
        ArrayList<String> packages = new ArrayList<>();

        try {
            String[] packagesArray = getPackagesForUid(uid);
            if (packagesArray != null) {
                for (String packageName : packagesArray) {
                    if (packageName != null) {
                        packages.add(packageName);
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        return packages;
    }

    @SuppressLint("NewApi")
    public static int getPackageUid(String packageName, long flags, int userId) throws RemoteException {
        IPackageManager pm = packageManager.get();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return pm.getPackageUid(packageName, flags, userId);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return pm.getPackageUid(packageName, (int) flags, userId);
        } else {
            return pm.getPackageUid(packageName, userId);
        }
    }


    public static int getUidForSharedUser(String sharedUserName) throws RemoteException {
        return packageManager.get().getUidForSharedUser(sharedUserName);
    }

    public static int getUidForSharedUserNoThrow(String sharedUserName) {
        try {
            return getUidForSharedUser(sharedUserName);
        } catch (Throwable tr) {
            return -1;
        }
    }

    @SuppressLint("NewApi")
    @Nullable
    public static ProviderInfo resolveContentProvider(String name, long flags, int userId) throws RemoteException {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return packageManager.get().resolveContentProvider(name, flags, userId);
        } else {
            return packageManager.get().resolveContentProvider(name, (int) flags, userId);
        }
    }

    public static boolean getApplicationHiddenSettingAsUser(String packageName, int userId) throws RemoteException {
        return packageManager.get().getApplicationHiddenSettingAsUser(packageName, userId);
    }

    public static boolean getApplicationHiddenSettingAsUserNoThrow(String packageName, int userId) {
        try {
            return getApplicationHiddenSettingAsUser(packageName, userId);
        } catch (Throwable tr) {
            return true;
        }
    }

    public int checkSignatures(String pkg1, String pkg2) throws RemoteException {
        return packageManager.get().checkSignatures(pkg1, pkg2);
    }

    public int checkUidSignatures(int uid1, int uid2) throws RemoteException {
        return packageManager.get().checkUidSignatures(uid1, uid2);
    }

    public static void replacePreferredActivity(IntentFilter filter, int match, ComponentName[] set, ComponentName activity, int userId) throws RemoteException {
        packageManager.get().replacePreferredActivity(filter, match, set, activity, userId);
    }

    public static void replacePreferredActivityNoThrow(IntentFilter filter, int match, ComponentName[] set, ComponentName activity, int userId) {
        try {
            packageManager.get().replacePreferredActivity(filter, match, set, activity, userId);
        } catch (Throwable ignore) {
        }
    }

    @RequiresApi(24)
    public static void installPackageAsUser(String originPath, IPackageInstallObserver2 observer, int flags, String installerPackageName, int userId)
            throws RemoteException {
        packageManager.get().installPackageAsUser(originPath, observer, flags, installerPackageName, userId);
    }

    @RequiresApi(24)
    public static void installPackageAsUserNoThrow(String originPath, IPackageInstallObserver2 observer, int flags, String installerPackageName, int userId) {
        try {
            packageManager.get().installPackageAsUser(originPath, observer, flags, installerPackageName, userId);
        } catch (Throwable e) {
            try {
                observer.onPackageInstalled("", -1, e.getMessage(), null);
            } catch (RemoteException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    @RequiresApi(24)
    public static void deletePackage(String packageName, IPackageDeleteObserver2 observer, int userId, int flags)
            throws RemoteException {
        packageManager.get().deletePackage(packageName, observer, userId, flags);
    }

    @RequiresApi(24)
    public static void deletePackageNoThrow(String packageName, IPackageDeleteObserver2 observer, int userId, int flags) {
        try {
            packageManager.get().deletePackage(packageName, observer, userId, flags);
        } catch (Throwable e) {
            try {
                observer.onPackageDeleted(packageName, -1, e.getMessage());
            } catch (RemoteException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    public static void clearApplicationUserData(String packageName, IPackageDataObserver observer, int userId) throws RemoteException {
        packageManager.get().clearApplicationUserData(packageName, observer, userId);
    }

    public static void clearApplicationUserDataNoThrow(String packageName, IPackageDataObserver observer, int userId) {
        try {
            packageManager.get().clearApplicationUserData(packageName, observer, userId);
        } catch (Throwable e) {
            try {
                observer.onRemoveCompleted(packageName, false);
            } catch (RemoteException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    @Nullable
    public static ComponentName getHomeActivities(@NonNull List<ResolveInfo> outHomeCandidates)
            throws RemoteException {
        return packageManager.get().getHomeActivities(outHomeCandidates);
    }

    @Nullable
    public static ComponentName getHomeActivitiesNoThrow(@NonNull List<ResolveInfo> outHomeCandidates) {
        try {
            return packageManager.get().getHomeActivities(outHomeCandidates);
        } catch (Throwable ignore) {
            return null;
        }
    }

    @RequiresApi(Build.VERSION_CODES.N)
    public static void setHomeActivity(ComponentName className, int userId) throws RemoteException {
        packageManager.get().setHomeActivity(className, userId);
    }

    @RequiresApi(Build.VERSION_CODES.N)
    public static void setHomeActivityNoThrow(ComponentName className, int userId) {
        try {
            packageManager.get().setHomeActivity(className, userId);
        } catch (Throwable ignore) {
        }
    }
}
