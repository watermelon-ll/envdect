package com.watermelon.envdect.detector;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.telephony.CellInfo;
import android.telephony.CellInfoGsm;
import android.telephony.CellInfoLte;
import android.telephony.CellInfoWcdma;
import android.telephony.TelephonyManager;
import android.util.Log;
import androidx.core.app.ActivityCompat;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * 位置信息检测器
 */
public class LocationDetector extends BaseDetector {
    private LocationManager locationManager;
    private static final String TAG = "LocationDetector";
    private static final int LOCATION_TIMEOUT = 3; // 3秒超时

    public LocationDetector(Context context) {
        super(context);
        locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
    }

    @Override
    public DetectionResult detect() {
        if (!hasLocationPermission()) {
            return new DetectionResult(
                "位置信息检测",
                false,
                "需要位置权限",
                "请授予位置权限以获取当前经纬度"
            );
        }

        if (!isLocationEnabled()) {
            return new DetectionResult(
                "位置信息检测",
                false,
                "位置服务未开启",
                "请在系统设置中开启位置服务"
            );
        }

        try {
            StringBuilder locationInfo = new StringBuilder();
            boolean hasAnyLocation = false;
            
            // 获取GPS位置信息
            Location gpsLocation = getLocationFromProvider(LocationManager.GPS_PROVIDER);
            if (gpsLocation != null) {
                hasAnyLocation = true;
                locationInfo.append("=== GPS定位 ===\n");
                locationInfo.append(formatLocationInfo(gpsLocation));
                locationInfo.append("\n");
            } else {
                locationInfo.append("=== GPS定位 ===\n");
                locationInfo.append("GPS定位: 不可用\n");
                locationInfo.append("状态: ").append(locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ? "已启用但无信号" : "未启用").append("\n\n");
            }
            
            // 获取网络位置信息
            Location networkLocation = getLocationFromProvider(LocationManager.NETWORK_PROVIDER);
            if (networkLocation != null) {
                hasAnyLocation = true;
                locationInfo.append("=== 网络定位 ===\n");
                locationInfo.append(formatLocationInfo(networkLocation));
                locationInfo.append("\n");
            } else {
                locationInfo.append("=== 网络定位 ===\n");
                locationInfo.append("网络定位: 不可用\n");
                locationInfo.append("状态: ").append(locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ? "已启用但无信号" : "未启用").append("\n\n");
            }
            
            // 获取被动定位信息
            Location passiveLocation = getLocationFromProvider(LocationManager.PASSIVE_PROVIDER);
            if (passiveLocation != null) {
                hasAnyLocation = true;
                locationInfo.append("=== 被动定位 ===\n");
                locationInfo.append(formatLocationInfo(passiveLocation));
                locationInfo.append("\n");
            } else {
                locationInfo.append("=== 被动定位 ===\n");
                locationInfo.append("被动定位: 不可用\n");
                locationInfo.append("状态: 无其他应用位置数据\n\n");
            }
            
            // 获取基站定位信息
            String cellLocationInfo = getCellLocationInfo();
            locationInfo.append("=== 基站信息 ===\n");
            locationInfo.append(cellLocationInfo).append("\n");
            
            // 获取WiFi定位信息
            String wifiLocationInfo = getWifiLocationInfo();
            locationInfo.append("=== WiFi信息 ===\n");
            locationInfo.append(wifiLocationInfo).append("\n");
            
            // 获取所有可用提供者
            String providersInfo = getProvidersInfo();
            locationInfo.append("=== 定位提供者 ===\n");
            locationInfo.append(providersInfo).append("\n");
            
            // 比较位置差异（如果有多个位置）
            Location[] locations = {gpsLocation, networkLocation, passiveLocation};
            String comparisonInfo = compareLocations(locations);
            if (!comparisonInfo.isEmpty()) {
                locationInfo.append("=== 位置对比 ===\n");
                locationInfo.append(comparisonInfo);
            }

            Log.d(TAG, "位置信息获取完成: " + locationInfo.toString());
            
            if (hasAnyLocation) {
                return new DetectionResult(
                    "位置信息检测",
                    false,
                    "位置信息获取成功",
                    locationInfo.toString().trim()
                );
            } else {
                return new DetectionResult(
                    "位置信息检测",
                    false,
                    "无法获取位置信息",
                    locationInfo.toString().trim() + "\n\n请确保GPS已开启并在空旷地带重试"
                );
            }
        } catch (Exception e) {
            Log.e(TAG, "位置信息获取异常", e);
            return new DetectionResult(
                "位置信息检测",
                false,
                "检测异常",
                "获取位置信息时发生错误: " + e.getMessage()
            );
        }
    }

    /**
     * 检查是否有位置权限
     */
    private boolean hasLocationPermission() {
        return ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) 
                == PackageManager.PERMISSION_GRANTED ||
               ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) 
                == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * 检查位置服务是否开启
     */
    private boolean isLocationEnabled() {
        if (locationManager == null) {
            return false;
        }
        
        boolean gpsEnabled = false;
        boolean networkEnabled = false;
        
        try {
            gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        } catch (Exception e) {
            Log.e(TAG, "检查GPS状态异常", e);
        }
        
        try {
            networkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        } catch (Exception e) {
            Log.e(TAG, "检查网络定位状态异常", e);
        }
        
        return gpsEnabled || networkEnabled;
    }

    /**
     * 从指定提供者获取位置信息
     */
    private Location getLocationFromProvider(String provider) {
        if (!hasLocationPermission()) {
            return null;
        }

        try {
            if (!locationManager.isProviderEnabled(provider)) {
                Log.d(TAG, provider + " 提供者未启用");
                return null;
            }

            // 首先尝试获取最后已知位置
            Location lastKnownLocation = locationManager.getLastKnownLocation(provider);
            if (lastKnownLocation != null && isLocationRecent(lastKnownLocation)) {
                Log.d(TAG, "使用" + provider + "最后已知位置");
                return lastKnownLocation;
            }

            // 如果没有最近的位置，请求新的位置更新
            Log.d(TAG, "请求" + provider + "新位置更新");
            return requestLocationUpdateFromProvider(provider);
            
        } catch (SecurityException e) {
            Log.e(TAG, "获取" + provider + "位置失败", e);
            return null;
        }
    }

    /**
     * 格式化位置信息
     */
    private String formatLocationInfo(Location location) {
        StringBuilder info = new StringBuilder();
        
        info.append("纬度: ").append(String.format("%.6f", location.getLatitude())).append("\n");
        info.append("经度: ").append(String.format("%.6f", location.getLongitude())).append("\n");
        info.append("精度: ").append(String.format("%.2f米", location.getAccuracy())).append("\n");
        info.append("提供者: ").append(location.getProvider()).append("\n");
        info.append("时间: ").append(new java.util.Date(location.getTime()).toString()).append("\n");
        
        // 检查是否为Mock位置
        boolean isMock = checkIfLocationIsMock(location);
        info.append("Mock状态: ").append(isMock ? "是" : "否").append("\n");
        
        // 海拔信息（如果有）
        if (location.hasAltitude()) {
            info.append("海拔: ").append(String.format("%.2f米", location.getAltitude())).append("\n");
        }
        
        // 速度信息（如果有）
        if (location.hasSpeed()) {
            info.append("速度: ").append(String.format("%.2f m/s", location.getSpeed())).append("\n");
        }
        
        // 方向信息（如果有）
        if (location.hasBearing()) {
            info.append("方向: ").append(String.format("%.2f°", location.getBearing())).append("\n");
        }
        
        return info.toString();
    }

    /**
     * 获取最后已知位置
     */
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
        } catch (SecurityException e) {
            Log.e(TAG, "获取GPS最后位置失败", e);
        }

        try {
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                networkLocation = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            }
        } catch (SecurityException e) {
            Log.e(TAG, "获取网络最后位置失败", e);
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

    /**
     * 检查位置是否是最近的（5分钟内）
     */
    private boolean isLocationRecent(Location location) {
        long currentTime = System.currentTimeMillis();
        long locationTime = location.getTime();
        return (currentTime - locationTime) < 5 * 60 * 1000; // 5分钟
    }

    /**
     * 从指定提供者请求位置更新
     */
    private Location requestLocationUpdateFromProvider(String provider) {
        if (!hasLocationPermission()) {
            return null;
        }

        final CountDownLatch latch = new CountDownLatch(1);
        final Location[] result = new Location[1];
        final Exception[] exception = new Exception[1];

        LocationListener locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                result[0] = location;
                latch.countDown();
                // 在主线程中移除监听器
                new Handler(Looper.getMainLooper()).post(() -> {
                    try {
                        locationManager.removeUpdates(this);
                    } catch (Exception e) {
                        Log.e(TAG, "移除位置监听器失败", e);
                    }
                });
            }
        };

        // 在主线程中请求位置更新
        Handler mainHandler = new Handler(Looper.getMainLooper());
        mainHandler.post(() -> {
            try {
                if (locationManager.isProviderEnabled(provider)) {
                    locationManager.requestLocationUpdates(
                        provider, 
                        1000, 
                        1, 
                        locationListener,
                        Looper.getMainLooper()  // 指定在主线程的Looper中处理
                    );
                    Log.d(TAG, "已请求" + provider + "位置更新");
                } else {
                    Log.w(TAG, provider + " 提供者未启用");
                    exception[0] = new RuntimeException(provider + " 提供者未启用");
                    latch.countDown();
                }
            } catch (SecurityException e) {
                Log.e(TAG, "请求" + provider + "位置更新失败", e);
                exception[0] = e;
                latch.countDown();
            } catch (Exception e) {
                Log.e(TAG, "请求" + provider + "位置更新异常", e);
                exception[0] = e;
                latch.countDown();
            }
        });

        try {
            // 等待位置更新，最多等待10秒
            boolean received = latch.await(LOCATION_TIMEOUT, TimeUnit.SECONDS);
            
            // 确保清理监听器
            mainHandler.post(() -> {
                try {
                    locationManager.removeUpdates(locationListener);
                } catch (Exception e) {
                    Log.e(TAG, "清理" + provider + "监听器失败", e);
                }
            });
            
            if (exception[0] != null) {
                Log.e(TAG, provider + " 位置请求失败: " + exception[0].getMessage());
                return null;
            }
            
            if (received && result[0] != null) {
                Log.d(TAG, "成功从" + provider + "获取新位置更新");
                return result[0];
            } else {
                Log.w(TAG, provider + " 位置更新超时");
                return null;
            }
            
        } catch (InterruptedException e) {
            Log.e(TAG, provider + " 位置更新被中断", e);
            Thread.currentThread().interrupt();
            // 确保清理监听器
            mainHandler.post(() -> {
                try {
                    locationManager.removeUpdates(locationListener);
                } catch (Exception ex) {
                    Log.e(TAG, "中断时清理" + provider + "监听器失败", ex);
                }
            });
            return null;
        }
    }

    /**
     * 检查位置是否为Mock
     */
    private boolean checkIfLocationIsMock(Location location) {
        boolean isMock = false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            isMock = location.isMock();
        } else {
            isMock = location.isFromMockProvider();
        }
        return isMock;
    }

    /**
     * 获取基站定位信息
     */
    private String getCellLocationInfo() {
        StringBuilder cellInfo = new StringBuilder();
        
        try {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) 
                != PackageManager.PERMISSION_GRANTED) {
                return "需要ACCESS_FINE_LOCATION权限获取基站信息";
            }
            
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) 
                != PackageManager.PERMISSION_GRANTED) {
                return "需要READ_PHONE_STATE权限获取基站信息";
            }
            
            TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
            if (telephonyManager == null) {
                return "无法获取电话服务";
            }
            
            // 获取网络运营商信息
            String networkOperator = telephonyManager.getNetworkOperatorName();
            cellInfo.append("运营商: ").append(networkOperator.isEmpty() ? "未知" : networkOperator).append("\n");
            
            String networkType = getNetworkTypeString(telephonyManager.getNetworkType());
            cellInfo.append("网络类型: ").append(networkType).append("\n");
            
            // 获取基站信息
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                List<CellInfo> cellInfoList = telephonyManager.getAllCellInfo();
                if (cellInfoList != null && !cellInfoList.isEmpty()) {
                    cellInfo.append("基站数量: ").append(cellInfoList.size()).append("\n");
                    
                    for (int i = 0; i < Math.min(cellInfoList.size(), 3); i++) {
                        CellInfo cell = cellInfoList.get(i);
                        cellInfo.append("基站").append(i + 1).append(": ");
                        
                        if (cell instanceof CellInfoGsm) {
                            CellInfoGsm gsmCell = (CellInfoGsm) cell;
                            cellInfo.append("GSM, 信号强度: ").append(gsmCell.getCellSignalStrength().getDbm()).append("dBm");
                        } else if (cell instanceof CellInfoLte) {
                            CellInfoLte lteCell = (CellInfoLte) cell;
                            cellInfo.append("LTE, 信号强度: ").append(lteCell.getCellSignalStrength().getDbm()).append("dBm");
                        } else if (cell instanceof CellInfoWcdma) {
                            CellInfoWcdma wcdmaCell = (CellInfoWcdma) cell;
                            cellInfo.append("WCDMA, 信号强度: ").append(wcdmaCell.getCellSignalStrength().getDbm()).append("dBm");
                        } else {
                            cellInfo.append("其他类型");
                        }
                        cellInfo.append("\n");
                    }
                } else {
                    cellInfo.append("无基站信息\n");
                }
            } else {
                cellInfo.append("系统版本过低，无法获取详细基站信息\n");
            }
            
        } catch (SecurityException e) {
            cellInfo.append("权限不足: ").append(e.getMessage()).append("\n");
        } catch (Exception e) {
            cellInfo.append("获取失败: ").append(e.getMessage()).append("\n");
        }
        
        return cellInfo.toString();
    }
    
    /**
     * 获取WiFi定位信息
     */
    private String getWifiLocationInfo() {
        StringBuilder wifiInfo = new StringBuilder();
        
        try {
            // 检查WiFi权限
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_WIFI_STATE) 
                != PackageManager.PERMISSION_GRANTED) {
                return "需要ACCESS_WIFI_STATE权限";
            }
            
            WifiManager wifiManager = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if (wifiManager == null) {
                return "无法获取WiFi服务";
            }
            
            if (!wifiManager.isWifiEnabled()) {
                wifiInfo.append("WiFi状态: 未启用\n");
                return wifiInfo.toString();
            }
            
            wifiInfo.append("WiFi状态: 已启用\n");
            
            WifiInfo currentWifi = wifiManager.getConnectionInfo();
            if (currentWifi != null) {
                String ssid = currentWifi.getSSID();
                if (ssid != null && !ssid.equals("<unknown ssid>")) {
                    wifiInfo.append("当前WiFi: ").append(ssid).append("\n");
                    wifiInfo.append("信号强度: ").append(currentWifi.getRssi()).append("dBm\n");
                    
                    String bssid = currentWifi.getBSSID();
                    if (bssid != null) {
                        wifiInfo.append("MAC地址: ").append(bssid).append("\n");
                    }
                    
                    int linkSpeed = currentWifi.getLinkSpeed();
                    wifiInfo.append("连接速度: ").append(linkSpeed).append("Mbps\n");
                } else {
                    wifiInfo.append("未连接到WiFi网络\n");
                }
            } else {
                wifiInfo.append("无法获取WiFi连接信息\n");
            }
            
            // 检查网络连接状态
            ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (connectivityManager != null) {
                NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();
                if (networkInfo != null && networkInfo.isConnected()) {
                    wifiInfo.append("网络连接: ").append(networkInfo.getTypeName()).append("\n");
                } else {
                    wifiInfo.append("网络连接: 无连接\n");
                }
            }
            
        } catch (Exception e) {
            wifiInfo.append("获取失败: ").append(e.getMessage()).append("\n");
        }
        
        return wifiInfo.toString();
    }
    
    /**
     * 获取所有定位提供者信息
     */
    private String getProvidersInfo() {
        StringBuilder providersInfo = new StringBuilder();
        
        try {
            List<String> allProviders = locationManager.getAllProviders();
            providersInfo.append("所有提供者: ").append(allProviders.toString()).append("\n");
            
            List<String> enabledProviders = locationManager.getProviders(true);
            providersInfo.append("已启用提供者: ").append(enabledProviders.toString()).append("\n");
            
            // 检查每个提供者的详细状态
            for (String provider : allProviders) {
                boolean isEnabled = locationManager.isProviderEnabled(provider);
                providersInfo.append(provider).append(": ").append(isEnabled ? "已启用" : "未启用");
                
                if (isEnabled) {
                    try {
                        Location lastKnown = locationManager.getLastKnownLocation(provider);
                        if (lastKnown != null) {
                            long ageMinutes = (System.currentTimeMillis() - lastKnown.getTime()) / (1000 * 60);
                            providersInfo.append(" (最后位置: ").append(ageMinutes).append("分钟前)");
                        } else {
                            providersInfo.append(" (无历史位置)");
                        }
                    } catch (SecurityException e) {
                        providersInfo.append(" (权限不足)");
                    }
                }
                providersInfo.append("\n");
            }
            
        } catch (Exception e) {
            providersInfo.append("获取失败: ").append(e.getMessage()).append("\n");
        }
        
        return providersInfo.toString();
    }
    
    /**
     * 比较多个位置的差异
     */
    private String compareLocations(Location[] locations) {
        StringBuilder comparison = new StringBuilder();
        
        // 过滤出非空位置
        Location[] validLocations = new Location[locations.length];
        int validCount = 0;
        for (Location loc : locations) {
            if (loc != null) {
                validLocations[validCount++] = loc;
            }
        }
        
        if (validCount < 2) {
            return ""; // 少于2个位置，无法比较
        }
        
        // 比较每两个位置之间的差异
        for (int i = 0; i < validCount - 1; i++) {
            for (int j = i + 1; j < validCount; j++) {
                Location loc1 = validLocations[i];
                Location loc2 = validLocations[j];
                
                float distance = loc1.distanceTo(loc2);
                long timeDiff = Math.abs(loc1.getTime() - loc2.getTime());
                float accuracyDiff = Math.abs(loc1.getAccuracy() - loc2.getAccuracy());
                
                comparison.append(loc1.getProvider()).append(" vs ").append(loc2.getProvider()).append(":\n");
                comparison.append("  距离差: ").append(String.format("%.2f米", distance)).append("\n");
                comparison.append("  时间差: ").append(timeDiff / 1000).append("秒\n");
                comparison.append("  精度差: ").append(String.format("%.2f米", accuracyDiff)).append("\n");
            }
        }
        
        return comparison.toString();
    }
    
    /**
     * 获取网络类型字符串
     */
    private String getNetworkTypeString(int networkType) {
        switch (networkType) {
            case TelephonyManager.NETWORK_TYPE_GPRS:
                return "GPRS";
            case TelephonyManager.NETWORK_TYPE_EDGE:
                return "EDGE";
            case TelephonyManager.NETWORK_TYPE_UMTS:
                return "UMTS";
            case TelephonyManager.NETWORK_TYPE_HSDPA:
                return "HSDPA";
            case TelephonyManager.NETWORK_TYPE_HSUPA:
                return "HSUPA";
            case TelephonyManager.NETWORK_TYPE_HSPA:
                return "HSPA";
            case TelephonyManager.NETWORK_TYPE_LTE:
                return "LTE";
            case TelephonyManager.NETWORK_TYPE_NR:
                return "5G NR";
            default:
                return "未知(" + networkType + ")";
        }
    }

    @Override
    public String getDetectorName() {
        return "位置信息检测器";
    }
}
