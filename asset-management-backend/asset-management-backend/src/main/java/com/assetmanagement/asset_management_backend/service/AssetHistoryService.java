package com.assetmanagement.asset_management_backend.service;

import com.assetmanagement.asset_management_backend.entity.Asset;
import com.assetmanagement.asset_management_backend.entity.AssetHistory;
import com.assetmanagement.asset_management_backend.repository.AssetHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AssetHistoryService {

    private final AssetHistoryRepository repository;

    public AssetHistoryService(AssetHistoryRepository repository) {
        this.repository = repository;
    }

    public void log(Asset asset,
                    String action,
                    String performedBy,
                    String remarks) {

        AssetHistory history = new AssetHistory();

        history.setAssetId(asset.getAssetId());
        history.setAssetCode(asset.getAssetCode());
        history.setAssetName(asset.getAssetName());

        history.setAction(action);
        history.setPerformedBy(performedBy);
        history.setRemarks(remarks);

        repository.save(history);
    }

    public List<AssetHistory> getAllHistory() {
        return repository.findAll();
    }

}