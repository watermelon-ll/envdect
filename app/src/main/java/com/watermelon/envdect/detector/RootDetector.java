package com.watermelon.envdect.detector;

import android.content.Context;
import java.io.File;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Root环境检测器
 */
public class RootDetector extends BaseDetector {

    // 常见的Root相关文件路径
    private static final String[] ROOT_PATHS = {
        "/system/app/Superuser.apk",
        "/sbin/su",
        "/system/bin/su",
        "/system/xbin/su",
        "/data/local/xbin/su",
        "/data/local/bin/su",
        "/system/sd/xbin/su",
        "/system/bin/failsafe/su",
        "/data/local/su",
        "/su/bin/su",
        "/system/xbin/daemonsu",
        "/system/etc/init.d/99SuperSUDaemon",
        "/dev/com.koushikdutta.superuser.daemon/",
        "/system/app/SuperSU.apk"
    };

    // 常见的Root管理应用包名
    private static final String[] ROOT_PACKAGES = {
        "com.noshufou.android.su",
        "com.noshufou.android.su.elite",
        "eu.chainfire.supersu",
        "com.koushikdutta.superuser",
        "com.thirdparty.superuser",
        "com.yellowes.su",
        "com.koushikdutta.rommanager",
        "com.koushikdutta.rommanager.license",
        "com.dimonvideo.luckypatcher",
        "com.chelpus.lackypatch",
        "com.ramdroid.appquarantine",
        "com.ramdroid.appquarantinepro",
        "com.topjohnwu.magisk"
    };

    public RootDetector(Context context) {
        super(context);
    }

    @Override
    public DetectionResult detect() {
        List<String> detectedMethods = new ArrayList<>();
        boolean isRooted = false;

        // 检测方法1: 检查su文件
        if (checkSuFiles()) {
            isRooted = true;
            detectedMethods.add("发现su可执行文件");
        }

        // 检测方法2: 检查Root管理应用
        List<String> rootApps = checkRootApps();
        if (!rootApps.isEmpty()) {
            isRooted = true;
            detectedMethods.add("发现Root管理应用: " + String.join(", ", rootApps));
        }

        // 检测方法3: 尝试执行su命令
        if (checkSuCommand()) {
            isRooted = true;
            detectedMethods.add("su命令可执行");
        }

        // 检测方法4: 检查系统属性
        if (checkSystemProperties()) {
            isRooted = true;
            detectedMethods.add("系统属性异常");
        }

        // 检测方法5: 检查build标签
        if (checkBuildTags()) {
            isRooted = true;
            detectedMethods.add("Build标签异常");
        }

        String details = isRooted ? 
            "检测到Root环境，方法: " + String.join("; ", detectedMethods) :
            "未检测到Root环境";

        return new DetectionResult(
            "Root环境检测",
            isRooted,
            isRooted ? "检测到Root环境" : "未检测到Root环境",
            details
        );
    }

    /**
     * 检查su相关文件
     */
    private boolean checkSuFiles() {
        for (String path : ROOT_PATHS) {
            try {
                File file = new File(path);
                if (file.exists()) {
                    return true;
                }
            } catch (Exception e) {
                // 忽略异常，继续检查其他路径
            }
        }
        return false;
    }

    /**
     * 检查Root管理应用
     */
    private List<String> checkRootApps() {
        List<String> foundApps = new ArrayList<>();
        for (String packageName : ROOT_PACKAGES) {
            try {
                context.getPackageManager().getPackageInfo(packageName, 0);
                foundApps.add(packageName);
            } catch (Exception e) {
                // 应用未安装，继续检查
            }
        }
        return foundApps;
    }

    /**
     * 尝试执行su命令
     */
    private boolean checkSuCommand() {
        Process process = null;
        try {
            process = Runtime.getRuntime().exec(new String[]{"which", "su"});
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line = reader.readLine();
            return line != null && !line.isEmpty();
        } catch (Exception e) {
            return false;
        } finally {
            if (process != null) {
                process.destroy();
            }
        }
    }

    /**
     * 检查系统属性
     */
    private boolean checkSystemProperties() {
        try {
            // 检查ro.debuggable属性
            String debuggable = getSystemProperty("ro.debuggable");
            if ("1".equals(debuggable)) {
                return true;
            }

            // 检查ro.secure属性
            String secure = getSystemProperty("ro.secure");
            if ("0".equals(secure)) {
                return true;
            }
        } catch (Exception e) {
            // 忽略异常
        }
        return false;
    }

    /**
     * 获取系统属性
     */
    private String getSystemProperty(String property) {
        Process process = null;
        try {
            process = Runtime.getRuntime().exec("getprop " + property);
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            return reader.readLine();
        } catch (Exception e) {
            return null;
        } finally {
            if (process != null) {
                process.destroy();
            }
        }
    }

    /**
     * 检查Build标签
     */
    private boolean checkBuildTags() {
        try {
            String buildTags = android.os.Build.TAGS;
            return buildTags != null && buildTags.contains("test-keys");
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String getDetectorName() {
        return "Root环境检测器";
    }
}
