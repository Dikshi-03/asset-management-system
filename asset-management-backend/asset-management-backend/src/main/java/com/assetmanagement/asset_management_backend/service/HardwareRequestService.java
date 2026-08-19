package com.assetmanagement.asset_management_backend.service;

import com.assetmanagement.asset_management_backend.entity.Asset;
import com.assetmanagement.asset_management_backend.entity.AssetRequest;
import com.assetmanagement.asset_management_backend.exception.ResourceNotFoundException;
import com.assetmanagement.asset_management_backend.repository.AssetRepository;
import com.assetmanagement.asset_management_backend.repository.HardwareRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class HardwareRequestService {

    private final HardwareRequestRepository repository;
    private final AssetRepository assetRepository;

    public HardwareRequestService(HardwareRequestRepository repository,
                                  AssetRepository assetRepository) {

        this.repository = repository;
        this.assetRepository = assetRepository;

    }

    // ==========================
    // SAVE REQUEST
    // ==========================
    // NOTE: with self-healing approve (below), this strict validation is
    // optional. Kept here because it still gives fast, clear feedback at
    // creation time. Remove this block entirely if you'd rather requests
    // be creatable even before the matching asset exists.

    public AssetRequest saveRequest(AssetRequest request) {

        String assetCode = request.getAssetCode();

        if (assetCode == null || assetCode.trim().isEmpty()) {
            throw new IllegalArgumentException("assetCode is required and cannot be empty");
        }

        request.setAssetCode(assetCode.trim());

        return repository.save(request);

    }

    // ==========================
    // GET ALL REQUESTS
    // ==========================

    public List<AssetRequest> getAllRequests() {

        return repository.findAll();

    }

    // ==========================
    // GET REQUEST BY ID
    // ==========================

    public Optional<AssetRequest> getRequestById(Integer id) {

        return repository.findById(id);

    }

    // ==========================
    // DELETE REQUEST
    // ==========================

    public void deleteRequest(Integer id) {

        repository.deleteById(id);

    }

    // ==========================
    // FIND BY REQUEST NUMBER
    // ==========================

    public Optional<AssetRequest> getRequestByRequestNo(String requestNo) {

        return repository.findByRequestNo(requestNo);

    }

    // ==========================
    // FIND BY REQUEST STATUS
    // ==========================

    public List<AssetRequest> getRequestsByStatus(String status) {

        return repository.findByRequestStatus(status);

    }

    // ==========================
    // FIND BY ASSET STATUS
    // ==========================

    public List<AssetRequest> getRequestsByAssetStatus(String assetStatus) {

        return repository.findByAssetStatus(assetStatus);

    }

    // ==========================
    // FIND BY SUBMITTED BY
    // ==========================

    public List<AssetRequest> getRequestsBySubmittedBy(String submittedBy) {

        return repository.findBySubmittedBy(submittedBy);

    }

    // ==========================
    // APPROVE REQUEST
    // ==========================
    // Self-healing: if the asset referenced by this request doesn't exist
    // yet in the assets table, it's created automatically from the
    // details already stored on the request, instead of hard-failing.

    @Transactional
    public AssetRequest approveRequest(Integer id) {

        AssetRequest request = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found for id: " + id));

        request.setRequestStatus("APPROVED");

        repository.save(request);

        Asset asset = assetRepository.findByAssetCode(request.getAssetCode())
                .or(() -> assetRepository.findBySerialNumber(request.getSerialNumber()))
                .orElseGet(() -> {

                    Asset newAsset = new Asset();
                    newAsset.setAssetCode(request.getAssetCode());
                    newAsset.setAssetName(request.getAssetName());
                    newAsset.setAssetType(request.getCategory());
                    newAsset.setCategory(request.getCategory());
                    newAsset.setBrand(request.getBrand());
                    newAsset.setModel(request.getModel());
                    newAsset.setSerialNumber(request.getSerialNumber());
                    newAsset.setLocation(request.getLocation());
                    newAsset.setStatus("AVAILABLE");

                    return newAsset;

                });

        // If we found the asset by serial number but its stored code was
        // wrong/outdated, sync it to what this request has — self-healing
        // the bad asset_code data instead of creating a duplicate row.
        asset.setAssetCode(request.getAssetCode() != null && !request.getAssetCode().isBlank()
                ? request.getAssetCode()
                : asset.getAssetCode());

        asset.setStatus("ALLOCATED");

        assetRepository.save(asset);

        return request;

    }

    // ==========================
    // CANCEL REQUEST
    // ==========================

    @Transactional
    public AssetRequest cancelRequest(Integer id) {

        AssetRequest request = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found for id: " + id));

        request.setRequestStatus("CANCELLED");

        repository.save(request);

        return request;

    }

}