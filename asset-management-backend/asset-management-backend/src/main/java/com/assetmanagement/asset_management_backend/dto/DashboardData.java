package com.assetmanagement.asset_management_backend.dto;

import java.util.List;
import java.util.Map;

public class DashboardData {

    private DashboardSummary summary;

    private List<Map<String,Object>> assetCategory;

    private List<Map<String,Object>> requestStatus;

    private List<Map<String,Object>> monthlyRequests;

    private List<Map<String,Object>> recentRequests;

    public DashboardSummary getSummary() {
        return summary;
    }

    public void setSummary(DashboardSummary summary) {
        this.summary = summary;
    }

    public List<Map<String, Object>> getAssetCategory() {
        return assetCategory;
    }

    public void setAssetCategory(List<Map<String, Object>> assetCategory) {
        this.assetCategory = assetCategory;
    }

    public List<Map<String, Object>> getRequestStatus() {
        return requestStatus;
    }

    public void setRequestStatus(List<Map<String, Object>> requestStatus) {
        this.requestStatus = requestStatus;
    }

    public List<Map<String, Object>> getMonthlyRequests() {
        return monthlyRequests;
    }

    public void setMonthlyRequests(List<Map<String, Object>> monthlyRequests) {
        this.monthlyRequests = monthlyRequests;
    }

    public List<Map<String, Object>> getRecentRequests() {
        return recentRequests;
    }

    public void setRecentRequests(List<Map<String, Object>> recentRequests) {
        this.recentRequests = recentRequests;
    }
}