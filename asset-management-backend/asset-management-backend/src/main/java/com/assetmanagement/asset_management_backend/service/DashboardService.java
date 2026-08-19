package com.assetmanagement.asset_management_backend.service;

import com.assetmanagement.asset_management_backend.dto.DashboardSummary;
import com.assetmanagement.asset_management_backend.entity.Asset;
import com.assetmanagement.asset_management_backend.entity.AssetRequest;
import com.assetmanagement.asset_management_backend.repository.AssetRepository;
import com.assetmanagement.asset_management_backend.repository.HardwareRequestRepository;
import com.assetmanagement.asset_management_backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DashboardService {

    private final AssetRepository assetRepository;
    private final UserRepository userRepository;
    private final HardwareRequestRepository hardwareRequestRepository;

    public DashboardService(
            AssetRepository assetRepository,
            UserRepository userRepository,
            HardwareRequestRepository hardwareRequestRepository) {

        this.assetRepository = assetRepository;
        this.userRepository = userRepository;
        this.hardwareRequestRepository = hardwareRequestRepository;
    }

    public DashboardSummary getSummary() {

        // Basic counts
        long totalAssets = assetRepository.count();
        long totalUsers = userRepository.count();
        long totalRequests = hardwareRequestRepository.count();

        // Asset counts
        long availableAssets = 0;
        long assignedAssets = 0;

        List<Asset> assets = assetRepository.findAll();

        for (Asset asset : assets) {

            if (asset.getStatus() == null) {
                continue;
            }

            String status = asset.getStatus().trim().toUpperCase();

            if ("AVAILABLE".equals(status)) {
                availableAssets++;
            }

            if ("ALLOCATED".equals(status)) {
                assignedAssets++;
            }
        }

        // Request counts
        long pendingRequests = 0;

        List<AssetRequest> requests = hardwareRequestRepository.findAll();

        for (AssetRequest request : requests) {

            if (request.getRequestStatus() == null) {
                continue;
            }

            String status = request.getRequestStatus().trim().toUpperCase();

            if ("PENDING".equals(status)) {
                pendingRequests++;
            }
        }

        return new DashboardSummary(
                totalAssets,
                availableAssets,
                assignedAssets,
                totalUsers,
                totalRequests,
                pendingRequests
        );
    }
}