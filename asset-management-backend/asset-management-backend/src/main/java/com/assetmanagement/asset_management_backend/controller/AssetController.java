package com.assetmanagement.asset_management_backend.controller;

import com.assetmanagement.asset_management_backend.entity.Asset;
import com.assetmanagement.asset_management_backend.service.AssetService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/assets")
@CrossOrigin(origins = "http://localhost:4200")
public class AssetController {

    private final AssetService service;

    public AssetController(AssetService service) {
        this.service = service;
    }

    // Create Asset
    @PostMapping
    public Asset createAsset(@RequestBody Asset asset) {
        return service.saveAsset(asset);
    }

    // Get All Assets
    @GetMapping
    public List<Asset> getAllAssets() {
        return service.getAllAssets();
    }

    // Get Asset By ID
    @GetMapping("/{id}")
    public Optional<Asset> getAssetById(@PathVariable Integer id) {
        return service.getAssetById(id);
    }

    // Update Asset
    @PutMapping("/{id}")
    public Asset updateAsset(@PathVariable Integer id,
                             @RequestBody Asset asset) {
        return service.updateAsset(id, asset);
    }

    // Delete Asset
    @DeleteMapping("/{id}")
    public void deleteAsset(@PathVariable Integer id) {
        service.deleteAsset(id);
    }
}