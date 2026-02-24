package com.watermelon.envdect.detector;

import android.content.Context;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 检测管理器 - 统一管理所有检测器
 */
public class DetectionManager {
    private Context context;
    private List<BaseDetector> detectors;
    private ExecutorService executorService;

    public DetectionManager(Context context) {
        this.context = context;
        this.detectors = new ArrayList<>();
        this.executorService = Executors.newFixedThreadPool(4);
        initDetectors();
    }

    /**
     * 初始化所有检测器
     */
    private void initDetectors() {
        detectors.add(new MockGpsDetector(context));
        detectors.add(new RootDetector(context));
        detectors.add(new XposedDetector(context));
        detectors.add(new LocationDetector(context));
        detectors.add(new DeviceInfoDetector(context));
    }

    /**
     * 执行所有检测
     */
    public void runAllDetections(DetectionCallback callback) {
        List<DetectionResult> results = new ArrayList<>();
        
        executorService.execute(() -> {
            for (BaseDetector detector : detectors) {
                try {
                    DetectionResult result = detector.detect();
                    results.add(result);
                } catch (Exception e) {
                    DetectionResult errorResult = new DetectionResult(
                        detector.getDetectorName(),
                        false,
                        "检测异常",
                        "检测过程中发生错误: " + e.getMessage()
                    );
                    results.add(errorResult);
                }
            }
            
            // 回调结果
            if (callback != null) {
                callback.onDetectionComplete(results);
            }
        });
    }

    /**
     * 执行单个检测
     */
    public void runSingleDetection(Class<? extends BaseDetector> detectorClass, DetectionCallback callback) {
        executorService.execute(() -> {
            for (BaseDetector detector : detectors) {
                if (detector.getClass().equals(detectorClass)) {
                    try {
                        DetectionResult result = detector.detect();
                        List<DetectionResult> results = new ArrayList<>();
                        results.add(result);
                        if (callback != null) {
                            callback.onDetectionComplete(results);
                        }
                    } catch (Exception e) {
                        DetectionResult errorResult = new DetectionResult(
                            detector.getDetectorName(),
                            false,
                            "检测异常",
                            "检测过程中发生错误: " + e.getMessage()
                        );
                        List<DetectionResult> results = new ArrayList<>();
                        results.add(errorResult);
                        if (callback != null) {
                            callback.onDetectionComplete(results);
                        }
                    }
                    return;
                }
            }
        });
    }

    /**
     * 获取所有检测器
     */
    public List<BaseDetector> getAllDetectors() {
        return new ArrayList<>(detectors);
    }

    /**
     * 销毁资源
     */
    public void destroy() {
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }

    /**
     * 检测回调接口
     */
    public interface DetectionCallback {
        void onDetectionComplete(List<DetectionResult> results);
    }
}
