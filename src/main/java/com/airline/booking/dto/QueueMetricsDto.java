package com.airline.booking.dto;

public class QueueMetricsDto {
    private int currentQueueSize;
    private long totalRequestsProcessed;
    private long expressProcessed;
    private long regularProcessed;
    private double averageProcessingTimeMs;
    private long itemsUpgradedDueToStarvation;

    public QueueMetricsDto() {}

    public QueueMetricsDto(int currentQueueSize, long totalRequestsProcessed, long expressProcessed, long regularProcessed, double averageProcessingTimeMs, long itemsUpgradedDueToStarvation) {
        this.currentQueueSize = currentQueueSize;
        this.totalRequestsProcessed = totalRequestsProcessed;
        this.expressProcessed = expressProcessed;
        this.regularProcessed = regularProcessed;
        this.averageProcessingTimeMs = averageProcessingTimeMs;
        this.itemsUpgradedDueToStarvation = itemsUpgradedDueToStarvation;
    }

    public int getCurrentQueueSize() { return currentQueueSize; }
    public void setCurrentQueueSize(int currentQueueSize) { this.currentQueueSize = currentQueueSize; }

    public long getTotalRequestsProcessed() { return totalRequestsProcessed; }
    public void setTotalRequestsProcessed(long totalRequestsProcessed) { this.totalRequestsProcessed = totalRequestsProcessed; }

    public long getExpressProcessed() { return expressProcessed; }
    public void setExpressProcessed(long expressProcessed) { this.expressProcessed = expressProcessed; }

    public long getRegularProcessed() { return regularProcessed; }
    public void setRegularProcessed(long regularProcessed) { this.regularProcessed = regularProcessed; }

    public double getAverageProcessingTimeMs() { return averageProcessingTimeMs; }
    public void setAverageProcessingTimeMs(double averageProcessingTimeMs) { this.averageProcessingTimeMs = averageProcessingTimeMs; }

    public long getItemsUpgradedDueToStarvation() { return itemsUpgradedDueToStarvation; }
    public void setItemsUpgradedDueToStarvation(long itemsUpgradedDueToStarvation) { this.itemsUpgradedDueToStarvation = itemsUpgradedDueToStarvation; }
}
