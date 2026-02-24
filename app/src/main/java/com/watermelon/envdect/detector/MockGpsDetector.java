package com.watermelon.envdect.detector;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.util.Log;

import androidx.core.app.ActivityCompat;

/**
 * Mock GPS检测器
 */
public class MockGpsDetector extends BaseDetector {
    private LocationManager locationManager;
    private boolean isDetecting = false;
    private DetectionResult lastResult;
    private static final String TAG = "MockGpsDetector";

    public MockGpsDetector(Context context) {
        super(context);
        locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
    }

    @Override
    public DetectionResult detect() {
        if (!hasLocationPermission()) {
            return new DetectionResult(
                "Mock GPS检测",
                false,
                "需要位置权限",
                "请授予位置权限以进行Mock GPS检测"
            );
        }

        try {
            Location lastKnownLocation = getLastKnownLocation();
            if (lastKnownLocation != null) {
                boolean isMock = checkIfLocationIsMock(lastKnownLocation);
                return new DetectionResult(
                    "Mock GPS检测",
                    isMock,
                    isMock ? "检测到Mock GPS" : "未检测到Mock GPS",
                    isMock ? "当前位置可能来自虚拟定位应用" : "当前位置来源正常"
                );
            } else {
                return new DetectionResult(
                    "Mock GPS检测",
                    false,
                    "无法获取位置信息",
                    "请确保GPS已开启并获得位置权限"
                );
            }
        } catch (Exception e) {
            return new DetectionResult(
                "Mock GPS检测",
                false,
                "检测异常",
                "检测过程中发生错误: " + e.getMessage()
            );
        }
    }

    private boolean hasLocationPermission() {
        return ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) 
                == PackageManager.PERMISSION_GRANTED ||
               ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) 
                == PackageManager.PERMISSION_GRANTED;
    }

    private Location getLastKnownLocation() {
        if (!hasLocationPermission()) {
            return null;
        }

        Location gpsLocation = null;
        Location networkLocation = null;

        try {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                gpsLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            }
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                networkLocation = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            }
        } catch (SecurityException e) {
            return null;
        }

        // 返回最新的位置
        if (gpsLocation != null && networkLocation != null) {
            return gpsLocation.getTime() > networkLocation.getTime() ? gpsLocation : networkLocation;
        } else if (gpsLocation != null) {
            return gpsLocation;
        } else {
            return networkLocation;
        }
    }

    private boolean checkIfLocationIsMock(Location location) {
        boolean isMock = false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            isMock = location.isMock();
        } else {
            isMock = location.isFromMockProvider();
        }
        Log.d(TAG, "Mock检测结果: " + (isMock ? "检测到Mock" : "未检测到Mock"));
        return isMock;
    }

    @Override
    public String getDetectorName() {
        return "Mock GPS检测器";
    }

    /**
     * 请求实时位置检测
     */
    public void requestLocationUpdate(LocationUpdateCallback callback) {
        if (!hasLocationPermission() || isDetecting) {
            return;
        }

        isDetecting = true;
        LocationListener locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                boolean isMock = checkIfLocationIsMock(location);
                DetectionResult result = new DetectionResult(
                    "Mock GPS检测",
                    isMock,
                    isMock ? "检测到Mock GPS" : "未检测到Mock GPS",
                    String.format("纬度: %.6f, 经度: %.6f, 精度: %.2fm, Mock: %s", 
                        location.getLatitude(), location.getLongitude(), 
                        location.getAccuracy(), isMock ? "是" : "否")
                );
                lastResult = result;
                callback.onLocationUpdate(result);
                
                // 停止位置更新
                locationManager.removeUpdates(this);
                isDetecting = false;
            }
        };

        try {
            locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER, 
                1000, 
                1, 
                locationListener
            );
        } catch (SecurityException e) {
            isDetecting = false;
        }
    }

    public interface LocationUpdateCallback {
        void onLocationUpdate(DetectionResult result);
    }
}
