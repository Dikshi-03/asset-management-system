package com.assetmanagement.asset_management_backend.dto;

public class DashboardSummary {

    private long totalAssets;
    private long availableAssets;
    private long assignedAssets;

    private long totalUsers;
    private long totalRequests;
    private long pendingRequests;

    public DashboardSummary() {
    }

    public DashboardSummary(
            long totalAssets,
            long availableAssets,
            long assignedAssets,
            long totalUsers,
            long totalRequests,
            long pendingRequests) {

        this.totalAssets = totalAssets;
        this.availableAssets = availableAssets;
        this.assignedAssets = assignedAssets;
        this.totalUsers = totalUsers;
        this.totalRequests = totalRequests;
        this.pendingRequests = pendingRequests;
    }

    public long getTotalAssets() {
        return totalAssets;
    }

    public void setTotalAssets(long totalAssets) {
        this.totalAssets = totalAssets;
    }

    public long getAvailableAssets() {
        return availableAssets;
    }

    public void setAvailableAssets(long availableAssets) {
        this.availableAssets = availableAssets;
    }

    public long getAssignedAssets() {
        return assignedAssets;
    }

    public void setAssignedAssets(long assignedAssets) {
        this.assignedAssets = assignedAssets;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getTotalRequests() {
        return totalRequests;
    }

    public void setTotalRequests(long totalRequests) {
        this.totalRequests = totalRequests;
    }

    public long getPendingRequests() {
        return pendingRequests;
    }

    public void setPendingRequests(long pendingRequests) {
        this.pendingRequests = pendingRequests;
    }

}
