package com.watermelon.envdect.detector;

import android.content.Context;

/**
 * 检测器基础接口
 */
public abstract class BaseDetector {
    protected Context context;

    public BaseDetector(Context context) {
        this.context = context;
    }

    /**
     * 执行检测
     * @return 检测结果
     */
    public abstract DetectionResult detect();

    /**
     * 获取检测器名称
     * @return 检测器名称
     */
    public abstract String getDetectorName();
}
