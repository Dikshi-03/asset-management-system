package com.assetmanagement.asset_management_backend.repository;

import com.assetmanagement.asset_management_backend.entity.AssetHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AssetHistoryRepository extends JpaRepository<AssetHistory, Integer> {

}