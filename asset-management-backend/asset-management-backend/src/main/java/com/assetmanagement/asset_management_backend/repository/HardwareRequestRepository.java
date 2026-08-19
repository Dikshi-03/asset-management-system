package com.assetmanagement.asset_management_backend.repository;

import com.assetmanagement.asset_management_backend.entity.AssetRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HardwareRequestRepository
        extends JpaRepository<AssetRequest, Integer> {

    // ============================================================
    // EXISTING REQUEST METHODS
    // ============================================================

    Optional<AssetRequest> findByRequestNo(String requestNo);

    List<AssetRequest> findByRequestStatus(String requestStatus);

    List<AssetRequest> findByAssetStatus(String assetStatus);

    List<AssetRequest> findBySubmittedBy(String submittedBy);

    // ============================================================
    // BULK VALIDATION
    // ============================================================
    //
    // These methods are used by the bulk upload validation service.
    //
    // IMPORTANT:
    // We do NOT use findAll() for bulk validation.
    //
    // Instead, we only ask the database for values that are
    // actually present in the uploaded file.
    //
    // ============================================================

    // ------------------------------------------------------------
    // EXISTING REQUEST NUMBERS
    // ------------------------------------------------------------

    @Query("""
        SELECT r.requestNo
        FROM AssetRequest r
        WHERE LOWER(TRIM(r.requestNo)) IN :requestNumbers
    """)
    List<String> findExistingRequestNumbers(
            @Param("requestNumbers")
            List<String> requestNumbers
    );

    // ------------------------------------------------------------
    // EXISTING ASSET CODES
    // ------------------------------------------------------------

    @Query("""
        SELECT r.assetCode
        FROM AssetRequest r
        WHERE LOWER(TRIM(r.assetCode)) IN :assetCodes
    """)
    List<String> findExistingAssetCodes(
            @Param("assetCodes")
            List<String> assetCodes
    );

    // ------------------------------------------------------------
    // EXISTING SERIAL NUMBERS
    // ------------------------------------------------------------

    @Query("""
        SELECT r.serialNumber
        FROM AssetRequest r
        WHERE LOWER(TRIM(r.serialNumber)) IN :serialNumbers
    """)
    List<String> findExistingSerialNumbers(
            @Param("serialNumbers")
            List<String> serialNumbers
    );

    // ============================================================
    // DASHBOARD
    // ============================================================

    long countByRequestStatusIgnoreCase(
            String requestStatus
    );

    // ------------------------------------------------------------
    // REQUEST STATUS PIE CHART
    // ------------------------------------------------------------

    @Query("""
        SELECT r.requestStatus, COUNT(r)
        FROM AssetRequest r
        WHERE r.requestStatus IS NOT NULL
        GROUP BY r.requestStatus
        ORDER BY COUNT(r) DESC
    """)
    List<Object[]> countRequestsByStatus();

    // ------------------------------------------------------------
    // RECENT 5 REQUESTS
    // ------------------------------------------------------------

    List<AssetRequest> findTop5ByOrderByCreatedAtDesc();
}