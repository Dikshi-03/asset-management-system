package com.assetmanagement.asset_management_backend.service;

import com.assetmanagement.asset_management_backend.dto.BulkAssetRow;
import com.assetmanagement.asset_management_backend.dto.BulkValidationError;
import com.assetmanagement.asset_management_backend.dto.BulkValidationResult;
import com.assetmanagement.asset_management_backend.entity.Asset;
import com.assetmanagement.asset_management_backend.repository.AssetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class BulkAssetSaveService {

    private final AssetRepository assetRepository;

    public BulkAssetSaveService(
            AssetRepository assetRepository
    ) {
        this.assetRepository = assetRepository;
    }

    @Transactional
    public List<Asset> saveAll(
            BulkValidationResult validationResult
    ) {

        System.out.println(
                "BulkAssetSaveService.saveAll() started"
        );

        /*
         * Validation result must exist.
         */
        if (validationResult == null) {

            throw new IllegalArgumentException(
                    "Validation result is required."
            );
        }

        /*
         * NEVER save anything if validation errors exist.
         */
        if (validationResult.getErrors() != null
                && !validationResult.getErrors().isEmpty()) {

            int totalRows =
                    validationResult.getTotalRows();

            int affectedRows =
                    validationResult.getInvalidRows();

            /*
             * Safety fallback.
             */
            if (affectedRows == 0) {

                affectedRows =
                        (int) validationResult.getErrors()
                                .stream()
                                .map(
                                        BulkValidationError::getRowNumber
                                )
                                .filter(
                                        rowNumber -> rowNumber > 0
                                )
                                .distinct()
                                .count();
            }

            List<Integer> affectedRowNumbers =
                    validationResult.getErrors()
                            .stream()
                            .map(
                                    BulkValidationError::getRowNumber
                            )
                            .filter(
                                    rowNumber -> rowNumber > 0
                            )
                            .distinct()
                            .sorted()
                            .toList();

            String message =
                    "Bulk upload failed. "
                            + affectedRows
                            + " of "
                            + totalRows
                            + " rows contain errors. "
                            + "No assets were saved.";

            if (!affectedRowNumbers.isEmpty()) {

                message +=
                        " Affected rows: "
                                + affectedRowNumbers;
            }

            throw new IllegalArgumentException(message);
        }

        /*
         * Get uploaded rows.
         */
        List<BulkAssetRow> rows =
                validationResult.getRows();

        /*
         * Do not allow empty uploads.
         */
        if (rows == null || rows.isEmpty()) {

            throw new IllegalArgumentException(
                    "No valid asset rows were provided. "
                            + "No assets were saved."
            );
        }

        /*
         * Extra safety check.
         */
        if (validationResult.getInvalidRows() > 0
                || validationResult.getValidRows()
                != rows.size()
                || validationResult.getTotalRows()
                != rows.size()) {

            int totalRows =
                    validationResult.getTotalRows();

            int affectedRows =
                    validationResult.getInvalidRows();

            if (affectedRows == 0) {

                affectedRows =
                        Math.max(
                                0,
                                totalRows
                                        - validationResult
                                        .getValidRows()
                        );
            }

            throw new IllegalArgumentException(
                    "Bulk upload failed. "
                            + affectedRows
                            + " of "
                            + totalRows
                            + " rows are invalid. "
                            + "No assets were saved."
            );
        }

        /*
         * Convert DTOs into Asset entities.
         */
        List<Asset> assets =
                new ArrayList<>();

        for (BulkAssetRow row : rows) {

            System.out.println(
                    "Preparing asset: "
                            + row.getAssetCode()
            );

            Asset asset =
                    new Asset();

            asset.setAssetCode(
                    row.getAssetCode()
            );

            asset.setAssetName(
                    row.getAssetName()
            );

            asset.setAssetType(
                    row.getAssetType()
            );

            asset.setCategory(
                    row.getCategory()
            );

            asset.setBrand(
                    row.getBrand()
            );

            asset.setModel(
                    row.getModel()
            );

            asset.setVersion(
                    row.getVersion()
            );

            asset.setSerialNumber(
                    row.getSerialNumber()
            );

            asset.setLocation(
                    row.getLocation()
            );

            /*
             * New imported assets are AVAILABLE.
             */
            asset.setStatus(
                    "AVAILABLE"
            );

            assets.add(asset);
        }

        System.out.println(
                "Prepared "
                        + assets.size()
                        + " Asset entities."
        );

        /*
         * Save all assets.
         */
        try {

            List<Asset> savedAssets =
                    assetRepository.saveAll(assets);

            /*
             * Force Hibernate/JPA to execute SQL now.
             *
             * This is useful because saveAll() can defer
             * the actual INSERT until transaction flush.
             */
            assetRepository.flush();

            System.out.println(
                    "Successfully saved "
                            + savedAssets.size()
                            + " assets."
            );

            return savedAssets;

        } catch (Exception e) {

            System.out.println(
                    "DATABASE SAVE FAILED"
            );

            System.out.println(
                    "Exception: "
                            + e.getClass().getName()
            );

            System.out.println(
                    "Message: "
                            + e.getMessage()
            );

            e.printStackTrace();

            /*
             * Throw the original exception so the controller
             * can show the real reason.
             */
            throw e;
        }
    }
}