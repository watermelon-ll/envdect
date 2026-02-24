package com.watermelon.envdect.detector;

/**
 * 检测结果数据类
 */
public class DetectionResult {
    private String name;
    private boolean isAbnormal;
    private String description;
    private String details;

    public DetectionResult(String name, boolean isAbnormal, String description, String details) {
        this.name = name;
        this.isAbnormal = isAbnormal;
        this.description = description;
        this.details = details;
    }

    public String getName() {
        return name;
    }

    public boolean isAbnormal() {
        return isAbnormal;
    }

    public String getDescription() {
        return description;
    }

    public String getDetails() {
        return details;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAbnormal(boolean abnormal) {
        isAbnormal = abnormal;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}
