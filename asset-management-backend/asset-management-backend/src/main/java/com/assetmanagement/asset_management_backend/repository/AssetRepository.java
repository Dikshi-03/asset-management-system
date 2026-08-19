package com.assetmanagement.asset_management_backend.repository;

import com.assetmanagement.asset_management_backend.entity.Asset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssetRepository extends JpaRepository<Asset, Integer> {

    Optional<Asset> findByAssetCode(String assetCode);

    Optional<Asset> findBySerialNumber(String serialNumber);

    // Dashboard summary
    long countByStatusIgnoreCase(String status);

    // Dashboard pie chart - assets grouped by category
    @Query("""
        SELECT a.category, COUNT(a)
        FROM Asset a
        WHERE a.category IS NOT NULL
        GROUP BY a.category
        ORDER BY COUNT(a) DESC
    """)
    List<Object[]> countAssetsByCategory();
}