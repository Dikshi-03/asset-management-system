package com.assetmanagement.asset_management_backend.controller;

import com.assetmanagement.asset_management_backend.entity.AssetHistory;
import com.assetmanagement.asset_management_backend.service.AssetHistoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/asset-history")
@CrossOrigin(origins = "http://localhost:4200")
public class AssetHistoryController {

    private final AssetHistoryService service;

    public AssetHistoryController(AssetHistoryService service) {
        this.service = service;
    }

    @GetMapping
    public List<AssetHistory> getHistory() {
        return service.getAllHistory();
    }

}