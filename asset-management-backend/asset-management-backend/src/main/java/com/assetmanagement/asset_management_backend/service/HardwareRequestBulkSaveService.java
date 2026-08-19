package com.assetmanagement.asset_management_backend.service;

import com.assetmanagement.asset_management_backend.dto.BulkRequestRow;
import com.assetmanagement.asset_management_backend.dto.BulkRequestValidationResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HardwareRequestBulkSaveService {

    private final HardwareRequestBulkJdbcService jdbcService;

    public HardwareRequestBulkSaveService(
            HardwareRequestBulkJdbcService jdbcService
    ) {
        this.jdbcService = jdbcService;
    }

    // ============================================================
    // SAVE ALL REQUESTS
    // ============================================================

    @Transactional
    public int saveAll(
            BulkRequestValidationResult validationResult
    ) {

        // --------------------------------------------------------
        // VALIDATION RESULT MUST EXIST
        // --------------------------------------------------------

        if (validationResult == null) {

            throw new IllegalArgumentException(
                    "Validation result is required."
            );
        }

        // --------------------------------------------------------
        // GET UPLOADED ROWS
        // --------------------------------------------------------

        List<BulkRequestRow> rows =
                validationResult.getRows();

        // --------------------------------------------------------
        // DO NOT ALLOW EMPTY UPLOAD
        // --------------------------------------------------------

        if (rows == null || rows.isEmpty()) {

            throw new IllegalArgumentException(
                    "No valid request rows were provided. "
                            + "No requests were saved."
            );
        }

        // ========================================================
        // CRITICAL ALL-OR-NOTHING VALIDATION
        // ========================================================

        boolean hasErrors =
                validationResult.getErrors() != null
                        && !validationResult.getErrors().isEmpty();

        boolean hasInvalidRows =
                validationResult.getInvalidRows() != 0;

        boolean notAllRowsValid =
                validationResult.getValidRows()
                        != validationResult.getTotalRows();

        boolean rowCountMismatch =
                validationResult.getTotalRows()
                        != rows.size();

        // --------------------------------------------------------
        // DO NOT SAVE IF ANYTHING IS WRONG
        // --------------------------------------------------------

        if (
                hasErrors
                        || hasInvalidRows
                        || notAllRowsValid
                        || rowCountMismatch
        ) {

            int totalRows =
                    validationResult.getTotalRows();

            int invalidRows =
                    validationResult.getInvalidRows();

            throw new IllegalArgumentException(
                    "Bulk request upload failed. "
                            + invalidRows
                            + " of "
                            + totalRows
                            + " rows contain errors. "
                            + "No requests were saved."
            );
        }

        // ========================================================
        // FINAL SAFETY CHECK
        // ========================================================

        if (
                rows.size()
                        != validationResult.getTotalRows()
        ) {

            throw new IllegalArgumentException(
                    "Bulk request upload failed. "
                            + "The number of uploaded rows does not "
                            + "match the validation result. "
                            + "No requests were saved."
            );
        }

        // ========================================================
        // JDBC BATCH SAVE
        // ========================================================

        int savedRows =
                jdbcService.saveAll(rows);

        // ========================================================
        // FINAL SAVE COUNT CHECK
        // ========================================================

        if (savedRows != rows.size()) {

            throw new IllegalArgumentException(
                    "Bulk request upload failed. "
                            + "Expected to save "
                            + rows.size()
                            + " rows but only saved "
                            + savedRows
                            + " rows. "
                            + "No requests were saved."
            );
        }

        // ========================================================
        // SUCCESS
        // ========================================================

        return savedRows;
    }
}