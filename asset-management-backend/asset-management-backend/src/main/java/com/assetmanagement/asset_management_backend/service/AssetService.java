package com.assetmanagement.asset_management_backend.service;

import com.assetmanagement.asset_management_backend.entity.Asset;
import com.assetmanagement.asset_management_backend.repository.AssetRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AssetService {

    private final AssetRepository repository;

    public AssetService(AssetRepository repository) {
        this.repository = repository;
    }

    // Create Asset
    public Asset saveAsset(Asset asset) {
        return repository.save(asset);
    }

    // Get All Assets
    public List<Asset> getAllAssets() {
        return repository.findAll();
    }

    // Get Asset By ID
    public Optional<Asset> getAssetById(Integer id) {
        return repository.findById(id);
    }

    // Update Asset
    public Asset updateAsset(Integer id, Asset updatedAsset) {

        Asset asset = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Asset not found"));

        asset.setAssetCode(updatedAsset.getAssetCode());
        asset.setAssetName(updatedAsset.getAssetName());
        asset.setAssetType(updatedAsset.getAssetType());
        asset.setCategory(updatedAsset.getCategory());
        asset.setBrand(updatedAsset.getBrand());
        asset.setModel(updatedAsset.getModel());
        asset.setVersion(updatedAsset.getVersion());
        asset.setSerialNumber(updatedAsset.getSerialNumber());
        asset.setLocation(updatedAsset.getLocation());
        asset.setStatus(updatedAsset.getStatus());

        return repository.save(asset);
    }

    // Delete Asset
    public void deleteAsset(Integer id) {

        Asset asset = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Asset not found"));

        repository.delete(asset);
    }
}