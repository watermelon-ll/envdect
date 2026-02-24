package com.watermelon.envdect.detector;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.util.Log;

import androidx.core.app.ActivityCompat;
import java.util.UUID;

/**
 * 设备信息检测器
 */
public class DeviceInfoDetector extends BaseDetector {

    public DeviceInfoDetector(Context context) {
        super(context);
    }

    @Override
    public DetectionResult detect() {
        StringBuilder deviceInfo = new StringBuilder();
        
        // 获取设备型号
        String model = getDeviceModel();
        deviceInfo.append("设备型号: ").append(model).append("\n");

        // 获取设备品牌
        String brand = getDeviceBrand();
        deviceInfo.append("设备品牌: ").append(brand).append("\n");

        // 获取系统版本
        String androidVersion = getAndroidVersion();
        deviceInfo.append("Android版本: ").append(androidVersion).append("\n");

        // 获取API级别
        int apiLevel = getApiLevel();
        deviceInfo.append("API级别: ").append(apiLevel).append("\n");

        // 获取IMEI (需要权限)
        String imei = getIMEI();
        deviceInfo.append("IMEI: ").append(imei).append("\n");

        // 获取Android ID
        String androidId = getAndroidId();
        deviceInfo.append("Android ID: ").append(androidId).append("\n");

        // 获取设备序列号
        String serialNumber = getSerialNumber();
        deviceInfo.append("序列号: ").append(serialNumber).append("\n");

        // 获取设备唯一标识符 (DUI)
        String deviceUniqueId = getDeviceUniqueId();
        deviceInfo.append("设备唯一标识: ").append(deviceUniqueId).append("\n");
        
        //log输出
        Log.d("DeviceInfoDetector", deviceInfo.toString());

        return new DetectionResult(
            "设备信息",
            false, // 设备信息检测不判断异常，只是获取信息
            "设备信息获取完成",
            deviceInfo.toString().trim()
        );
    }

    /**
     * 获取设备型号
     */
    private String getDeviceModel() {
        return Build.MODEL != null ? Build.MODEL : "未知";
    }

    /**
     * 获取设备品牌
     */
    private String getDeviceBrand() {
        return Build.BRAND != null ? Build.BRAND : "未知";
    }

    /**
     * 获取Android版本
     */
    private String getAndroidVersion() {
        return Build.VERSION.RELEASE != null ? Build.VERSION.RELEASE : "未知";
    }

    /**
     * 获取API级别
     */
    private int getApiLevel() {
        return Build.VERSION.SDK_INT;
    }

    /**
     * 获取IMEI
     */
    @SuppressLint("MissingPermission")
    private String getIMEI() {
        try {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) 
                != PackageManager.PERMISSION_GRANTED) {
                return "需要READ_PHONE_STATE权限";
            }

            // Android 10 (API 29)及以上版本对IMEI访问有严格限制
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                return "Android 10+系统限制访问";
            }

            TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
            if (telephonyManager != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    return telephonyManager.getImei();
                } else {
                    return telephonyManager.getDeviceId();
                }
            }
        } catch (SecurityException e) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                return "Android 10+系统限制访问";
            } else {
                return "权限不足";
            }
        } catch (Exception e) {
            return "获取失败";
        }
        return "未知";
    }

    /**
     * 获取Android ID
     */
    private String getAndroidId() {
        try {
            String androidId = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
            return androidId != null ? androidId : "未知";
        } catch (Exception e) {
            return "获取失败: " + e.getMessage();
        }
    }

    /**
     * 获取设备序列号
     */
    private String getSerialNumber() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (ActivityCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) 
                    != PackageManager.PERMISSION_GRANTED) {
                    return "需要READ_PHONE_STATE权限";
                }
                
                // Android 10 (API 29)及以上版本对序列号访问有严格限制
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    return "Android 10+系统限制访问";
                }
                
                return Build.getSerial();
            } else {
                return Build.SERIAL != null ? Build.SERIAL : "未知";
            }
        } catch (SecurityException e) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                return "Android 10+系统限制访问";
            } else {
                return "权限不足";
            }
        } catch (Exception e) {
            return "获取失败";
        }
    }

    /**
     * 生成设备唯一标识符 (DUI - Device Unique Identifier)
     */
    private String getDeviceUniqueId() {
        try {
            // 使用多个设备特征生成唯一标识
            StringBuilder sb = new StringBuilder();
            sb.append(Build.BOARD).append("|");
            sb.append(Build.BRAND).append("|");
            sb.append(Build.DEVICE).append("|");
            sb.append(Build.HARDWARE).append("|");
            sb.append(Build.ID).append("|");
            sb.append(Build.MODEL).append("|");
            sb.append(Build.PRODUCT).append("|");
            sb.append(Build.SERIAL);

            // 生成UUID
            UUID uuid = UUID.nameUUIDFromBytes(sb.toString().getBytes());
            return uuid.toString();
        } catch (Exception e) {
            return "生成失败: " + e.getMessage();
        }
    }


    @Override
    public String getDetectorName() {
        return "设备信息检测器";
    }

    /**
     * 获取详细的设备硬件信息
     */
    public DetectionResult getDetailedHardwareInfo() {
        StringBuilder hardwareInfo = new StringBuilder();
        
        hardwareInfo.append("制造商: ").append(Build.MANUFACTURER).append("\n");
        hardwareInfo.append("主板: ").append(Build.BOARD).append("\n");
        hardwareInfo.append("硬件: ").append(Build.HARDWARE).append("\n");
        hardwareInfo.append("设备: ").append(Build.DEVICE).append("\n");
        hardwareInfo.append("产品: ").append(Build.PRODUCT).append("\n");
        hardwareInfo.append("构建ID: ").append(Build.ID).append("\n");
        hardwareInfo.append("构建时间: ").append(Build.TIME).append("\n");
        hardwareInfo.append("构建类型: ").append(Build.TYPE).append("\n");
        hardwareInfo.append("构建标签: ").append(Build.TAGS).append("\n");
        hardwareInfo.append("指纹: ").append(Build.FINGERPRINT).append("\n");

        return new DetectionResult(
            "详细硬件信息",
            false,
            "硬件信息获取完成",
            hardwareInfo.toString().trim()
        );
    }
}
