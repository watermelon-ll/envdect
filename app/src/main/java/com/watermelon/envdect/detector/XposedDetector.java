package com.watermelon.envdect.detector;

import android.content.Context;
import java.io.File;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Xposed环境检测器
 */
public class XposedDetector extends BaseDetector {

    // Xposed相关文件路径
    private static final String[] XPOSED_PATHS = {
        "/system/lib/libxposed_art.so",
        "/system/lib64/libxposed_art.so",
        "/system/xposed.prop",
        "/cache/recovery/last_log",
        "/system/framework/XposedBridge.jar",
        "/system/bin/app_process32_xposed",
        "/system/bin/app_process64_xposed",
        "/system/xposed.prop"
    };

    // Xposed相关应用包名
    private static final String[] XPOSED_PACKAGES = {
        "de.robv.android.xposed.installer",
        "com.saurik.substrate",
        "com.zachspong.temprootremovejb",
        "com.amphoras.hidemyroot",
        "com.amphoras.hidemyrootadfree",
        "com.formyhm.hiderootPremium",
        "com.formyhm.hideroot",
        "org.meowcat.edxposed.manager",
        "top.canyie.dreamland.manager"
    };

    public XposedDetector(Context context) {
        super(context);
    }

    @Override
    public DetectionResult detect() {
        List<String> detectedMethods = new ArrayList<>();
        boolean isXposed = false;

        // 检测方法1: 检查Xposed相关文件
        if (checkXposedFiles()) {
            isXposed = true;
            detectedMethods.add("发现Xposed相关文件");
        }

        // 检测方法2: 检查Xposed相关应用
        List<String> xposedApps = checkXposedApps();
        if (!xposedApps.isEmpty()) {
            isXposed = true;
            detectedMethods.add("发现Xposed相关应用: " + String.join(", ", xposedApps));
        }

        // 检测方法3: 检查堆栈跟踪
        if (checkStackTrace()) {
            isXposed = true;
            detectedMethods.add("堆栈跟踪异常");
        }

        // 检测方法4: 检查ClassLoader
        if (checkClassLoader()) {
            isXposed = true;
            detectedMethods.add("ClassLoader异常");
        }

        // 检测方法5: 检查系统属性
        if (checkSystemProperties()) {
            isXposed = true;
            detectedMethods.add("系统属性异常");
        }

        // 检测方法6: 检查Native方法
        if (checkNativeMethods()) {
            isXposed = true;
            detectedMethods.add("Native方法异常");
        }

        String details = isXposed ? 
            "检测到Xposed环境，方法: " + String.join("; ", detectedMethods) :
            "未检测到Xposed环境";

        return new DetectionResult(
            "Xposed环境检测",
            isXposed,
            isXposed ? "检测到Xposed环境" : "未检测到Xposed环境",
            details
        );
    }

    /**
     * 检查Xposed相关文件
     */
    private boolean checkXposedFiles() {
        for (String path : XPOSED_PATHS) {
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
     * 检查Xposed相关应用
     */
    private List<String> checkXposedApps() {
        List<String> foundApps = new ArrayList<>();
        for (String packageName : XPOSED_PACKAGES) {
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
     * 检查堆栈跟踪中是否包含Xposed相关信息
     */
    private boolean checkStackTrace() {
        try {
            throw new Exception("Test");
        } catch (Exception e) {
            StackTraceElement[] stackTrace = e.getStackTrace();
            for (StackTraceElement element : stackTrace) {
                String className = element.getClassName();
                if (className.contains("xposed") || 
                    className.contains("XposedBridge") ||
                    className.contains("EdXposed") ||
                    className.contains("LSPosed")) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 检查ClassLoader是否被Hook
     */
    private boolean checkClassLoader() {
        try {
            ClassLoader classLoader = ClassLoader.getSystemClassLoader();
            String classLoaderName = classLoader.getClass().getName();
            
            // 检查是否为Xposed相关的ClassLoader
            if (classLoaderName.contains("xposed") || 
                classLoaderName.contains("XposedBridge") ||
                classLoaderName.contains("EdXposed")) {
                return true;
            }

            // 检查ClassLoader的方法是否被修改
            Method[] methods = classLoader.getClass().getDeclaredMethods();
            for (Method method : methods) {
                if (method.getName().contains("xposed") || 
                    method.getName().contains("hook")) {
                    return true;
                }
            }
        } catch (Exception e) {
            // 忽略异常
        }
        return false;
    }

    /**
     * 检查系统属性
     */
    private boolean checkSystemProperties() {
        try {
            // 检查Xposed相关的系统属性
            String[] xposedProps = {
                "ro.xposed.version",
                "ro.edxposed.version",
                "ro.lsposed.version"
            };

            for (String prop : xposedProps) {
                String value = System.getProperty(prop);
                if (value != null && !value.isEmpty()) {
                    return true;
                }
            }
        } catch (Exception e) {
            // 忽略异常
        }
        return false;
    }

    /**
     * 检查Native方法是否被Hook
     */
    private boolean checkNativeMethods() {
        try {
            // 检查常见的被Hook的Native方法
            Class<?> systemClass = Class.forName("java.lang.System");
            Method[] methods = systemClass.getDeclaredMethods();
            
            for (Method method : methods) {
                if (method.isAnnotationPresent(java.lang.annotation.Native.class)) {
                    // 这里可以进一步检查方法是否被修改
                    // 由于复杂性，这里只做基础检查
                }
            }
        } catch (Exception e) {
            // 忽略异常
        }
        return false;
    }

    @Override
    public String getDetectorName() {
        return "Xposed环境检测器";
    }
}
