package com.assetmanagement.asset_management_backend.service;

import com.assetmanagement.asset_management_backend.dto.BulkRequestRow;
import com.assetmanagement.asset_management_backend.dto.BulkRequestValidationResult;
import com.assetmanagement.asset_management_backend.dto.BulkValidationErrorRequest;
import com.assetmanagement.asset_management_backend.repository.HardwareRequestRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class HardwareRequestBulkValidationService {

    private static final int MAX_ROWS = 100000;

    /*
     * Database lookup batch size.
     *
     * We do NOT send 100,000 values in a single IN query.
     */
    private static final int DATABASE_BATCH_SIZE = 1000;

    private final HardwareRequestRepository requestRepository;

    public HardwareRequestBulkValidationService(
            HardwareRequestRepository requestRepository
    ) {
        this.requestRepository = requestRepository;
    }

    // ============================================================
    // VALIDATE COMPLETE FILE
    // ============================================================

    public BulkRequestValidationResult validate(
            List<BulkRequestRow> rows
    ) {

        BulkRequestValidationResult result =
                new BulkRequestValidationResult();

        // --------------------------------------------------------
        // NULL FILE
        // --------------------------------------------------------

        if (rows == null) {

            throw new IllegalArgumentException(
                    "No request rows were provided."
            );
        }

        result.setTotalRows(rows.size());
        result.setRows(rows);

        // --------------------------------------------------------
        // EMPTY FILE
        // --------------------------------------------------------

        if (rows.isEmpty()) {

            result.setValidRows(0);
            result.setInvalidRows(0);

            result.getErrors().add(
                    new BulkValidationErrorRequest(
                            0,
                            "File",
                            "The uploaded file does not contain any request rows."
                    )
            );

            return result;
        }

        // --------------------------------------------------------
        // MAXIMUM ROW VALIDATION
        // --------------------------------------------------------

        if (rows.size() > MAX_ROWS) {

            result.getErrors().add(
                    new BulkValidationErrorRequest(
                            0,
                            "File",
                            "Maximum "
                                    + MAX_ROWS
                                    + " rows are allowed."
                    )
            );

            result.setInvalidRows(rows.size());
            result.setValidRows(0);

            return result;
        }

        // ========================================================
        // ALL VALIDATION ERRORS
        // ========================================================

        List<BulkValidationErrorRequest> allErrors =
                new ArrayList<>();

        // ========================================================
        // REQUIRED FIELD VALIDATION
        // ========================================================

        for (BulkRequestRow row : rows) {

            validateRequiredFields(
                    row,
                    allErrors
            );
        }

        // ========================================================
        // DUPLICATES INSIDE UPLOADED FILE
        // ========================================================

        allErrors.addAll(
                findDuplicateRequestErrors(rows)
        );

        // ========================================================
        // BUILD UNIQUE DATABASE LOOKUP VALUES
        // ========================================================

        Set<String> uploadedRequestNumbers =
                new HashSet<>();

        Set<String> uploadedAssetCodes =
                new HashSet<>();

        Set<String> uploadedSerialNumbers =
                new HashSet<>();

        for (BulkRequestRow row : rows) {

            // ----------------------------------------------------
            // REQUEST NUMBER
            // ----------------------------------------------------

            String requestNo =
                    normalize(
                            row.getRequestNo()
                    );

            if (!requestNo.isBlank()) {

                uploadedRequestNumbers.add(
                        requestNo
                );
            }

            // ----------------------------------------------------
            // ASSET CODE
            // ----------------------------------------------------

            String assetCode =
                    normalize(
                            row.getAssetCode()
                    );

            if (!assetCode.isBlank()) {

                uploadedAssetCodes.add(
                        assetCode
                );
            }

            // ----------------------------------------------------
            // SERIAL NUMBER
            // ----------------------------------------------------

            String serialNumber =
                    normalize(
                            row.getSerialNumber()
                    );

            if (!serialNumber.isBlank()) {

                uploadedSerialNumbers.add(
                        serialNumber
                );
            }
        }

        // ========================================================
        // DATABASE LOOKUPS
        // ========================================================
        //
        // Only values from the uploaded file are checked.
        //
        // We process them in batches of 1,000.
        //
        // This avoids:
        //
        // requestRepository.findAll()
        //
        // and avoids loading the entire asset_requests table
        // into Hibernate entities.
        // ========================================================

        Set<String> existingRequestNumbers =
                findExistingRequestNumbers(
                        uploadedRequestNumbers
                );

        Set<String> existingAssetCodes =
                findExistingAssetCodes(
                        uploadedAssetCodes
                );

        Set<String> existingSerialNumbers =
                findExistingSerialNumbers(
                        uploadedSerialNumbers
                );

        // ========================================================
        // CHECK EVERY UPLOADED ROW AGAINST DATABASE
        // ========================================================

        for (BulkRequestRow row : rows) {

            // ----------------------------------------------------
            // EXISTING REQUEST NUMBER
            // ----------------------------------------------------

            validateExistingRequestNo(
                    row,
                    existingRequestNumbers,
                    allErrors
            );

            // ----------------------------------------------------
            // EXISTING ASSET CODE
            // ----------------------------------------------------

            validateExistingAssetCode(
                    row,
                    existingAssetCodes,
                    allErrors
            );

            // ----------------------------------------------------
            // EXISTING SERIAL NUMBER
            // ----------------------------------------------------

            validateExistingSerialNumber(
                    row,
                    existingSerialNumbers,
                    allErrors
            );
        }

        // ========================================================
        // SORT ERRORS
        // ========================================================

        allErrors.sort(
                (a, b) -> {

                    int rowCompare =
                            Integer.compare(
                                    a.getRowNumber(),
                                    b.getRowNumber()
                            );

                    if (rowCompare != 0) {
                        return rowCompare;
                    }

                    String fieldA =
                            a.getField() == null
                                    ? ""
                                    : a.getField();

                    String fieldB =
                            b.getField() == null
                                    ? ""
                                    : b.getField();

                    return fieldA.compareToIgnoreCase(
                            fieldB
                    );
                }
        );

        // ========================================================
        // SET ALL ERRORS
        // ========================================================

        result.setErrors(
                allErrors
        );

        // ========================================================
        // FIND INVALID ROW NUMBERS
        // ========================================================

        Set<Integer> invalidRowNumbers =
                new HashSet<>();

        for (
                BulkValidationErrorRequest error
                : allErrors
        ) {

            /*
             * Row number 0 means file-level error.
             *
             * Actual row errors have rowNumber > 0.
             */
            if (error.getRowNumber() > 0) {

                invalidRowNumbers.add(
                        error.getRowNumber()
                );
            }
        }

        // ========================================================
        // CALCULATE VALID / INVALID ROWS
        // ========================================================

        int invalidRows =
                invalidRowNumbers.size();

        int validRows =
                rows.size() - invalidRows;

        result.setInvalidRows(
                invalidRows
        );

        result.setValidRows(
                validRows
        );

        return result;
    }

    // ============================================================
    // DATABASE: EXISTING REQUEST NUMBERS
    // ============================================================

    private Set<String> findExistingRequestNumbers(
            Set<String> requestNumbers
    ) {

        Set<String> existing =
                new HashSet<>();

        if (
                requestNumbers == null
                        || requestNumbers.isEmpty()
        ) {
            return existing;
        }

        List<String> values =
                new ArrayList<>(
                        requestNumbers
                );

        for (
                int start = 0;
                start < values.size();
                start += DATABASE_BATCH_SIZE
        ) {

            int end =
                    Math.min(
                            start + DATABASE_BATCH_SIZE,
                            values.size()
                    );

            List<String> batch =
                    values.subList(
                            start,
                            end
                    );

            List<String> found =
                    requestRepository
                            .findExistingRequestNumbers(
                                    batch
                            );

            if (found != null) {

                for (String value : found) {

                    String normalized =
                            normalize(value);

                    if (!normalized.isBlank()) {

                        existing.add(
                                normalized
                        );
                    }
                }
            }
        }

        return existing;
    }

    // ============================================================
    // DATABASE: EXISTING ASSET CODES
    // ============================================================

    private Set<String> findExistingAssetCodes(
            Set<String> assetCodes
    ) {

        Set<String> existing =
                new HashSet<>();

        if (
                assetCodes == null
                        || assetCodes.isEmpty()
        ) {
            return existing;
        }

        List<String> values =
                new ArrayList<>(
                        assetCodes
                );

        for (
                int start = 0;
                start < values.size();
                start += DATABASE_BATCH_SIZE
        ) {

            int end =
                    Math.min(
                            start + DATABASE_BATCH_SIZE,
                            values.size()
                    );

            List<String> batch =
                    values.subList(
                            start,
                            end
                    );

            List<String> found =
                    requestRepository
                            .findExistingAssetCodes(
                                    batch
                            );

            if (found != null) {

                for (String value : found) {

                    String normalized =
                            normalize(value);

                    if (!normalized.isBlank()) {

                        existing.add(
                                normalized
                        );
                    }
                }
            }
        }

        return existing;
    }

    // ============================================================
    // DATABASE: EXISTING SERIAL NUMBERS
    // ============================================================

    private Set<String> findExistingSerialNumbers(
            Set<String> serialNumbers
    ) {

        Set<String> existing =
                new HashSet<>();

        if (
                serialNumbers == null
                        || serialNumbers.isEmpty()
        ) {
            return existing;
        }

        List<String> values =
                new ArrayList<>(
                        serialNumbers
                );

        for (
                int start = 0;
                start < values.size();
                start += DATABASE_BATCH_SIZE
        ) {

            int end =
                    Math.min(
                            start + DATABASE_BATCH_SIZE,
                            values.size()
                    );

            List<String> batch =
                    values.subList(
                            start,
                            end
                    );

            List<String> found =
                    requestRepository
                            .findExistingSerialNumbers(
                                    batch
                            );

            if (found != null) {

                for (String value : found) {

                    String normalized =
                            normalize(value);

                    if (!normalized.isBlank()) {

                        existing.add(
                                normalized
                        );
                    }
                }
            }
        }

        return existing;
    }

    // ============================================================
    // REQUIRED FIELD VALIDATION
    // ============================================================

    private void validateRequiredFields(
            BulkRequestRow row,
            List<BulkValidationErrorRequest> errors
    ) {

        // --------------------------------------------------------
        // COMPLETELY EMPTY ROW
        // --------------------------------------------------------

        if (
                isBlank(row.getRequestNo())
                        && isBlank(row.getRequestType())
                        && isBlank(row.getAssetName())
                        && isBlank(row.getAssetCode())
                        && isBlank(row.getBrand())
                        && isBlank(row.getModel())
                        && isBlank(row.getVersion())
                        && isBlank(row.getCategory())
                        && isBlank(row.getSerialNumber())
                        && isBlank(row.getLocation())
                        && isBlank(row.getSubmittedBy())
                        && isBlank(row.getAssignedTo())
        ) {

            errors.add(
                    new BulkValidationErrorRequest(
                            row.getRowNumber(),
                            "Row",
                            "Empty row."
                    )
            );

            return;
        }

        // --------------------------------------------------------
        // REQUEST NO
        // --------------------------------------------------------

        if (isBlank(row.getRequestNo())) {

            errors.add(
                    new BulkValidationErrorRequest(
                            row.getRowNumber(),
                            "Request No",
                            "Request No is required."
                    )
            );
        }

        // --------------------------------------------------------
        // REQUEST TYPE
        // --------------------------------------------------------

        if (isBlank(row.getRequestType())) {

            errors.add(
                    new BulkValidationErrorRequest(
                            row.getRowNumber(),
                            "Request Type",
                            "Request Type is required."
                    )
            );
        }

        // --------------------------------------------------------
        // ASSET NAME
        // --------------------------------------------------------

        if (isBlank(row.getAssetName())) {

            errors.add(
                    new BulkValidationErrorRequest(
                            row.getRowNumber(),
                            "Asset Name",
                            "Asset Name is required."
                    )
            );
        }

        // --------------------------------------------------------
        // ASSET CODE
        // --------------------------------------------------------

        if (isBlank(row.getAssetCode())) {

            errors.add(
                    new BulkValidationErrorRequest(
                            row.getRowNumber(),
                            "Asset Code",
                            "Asset Code is required."
                    )
            );
        }

        // --------------------------------------------------------
        // BRAND
        // --------------------------------------------------------

        if (isBlank(row.getBrand())) {

            errors.add(
                    new BulkValidationErrorRequest(
                            row.getRowNumber(),
                            "Brand",
                            "Brand is required."
                    )
            );
        }

        // --------------------------------------------------------
        // MODEL
        // --------------------------------------------------------

        if (isBlank(row.getModel())) {

            errors.add(
                    new BulkValidationErrorRequest(
                            row.getRowNumber(),
                            "Model",
                            "Model is required."
                    )
            );
        }

        // --------------------------------------------------------
        // VERSION
        // --------------------------------------------------------

        if (isBlank(row.getVersion())) {

            errors.add(
                    new BulkValidationErrorRequest(
                            row.getRowNumber(),
                            "Version",
                            "Version is required."
                    )
            );
        }

        // --------------------------------------------------------
        // CATEGORY
        // --------------------------------------------------------

        if (isBlank(row.getCategory())) {

            errors.add(
                    new BulkValidationErrorRequest(
                            row.getRowNumber(),
                            "Category",
                            "Category is required."
                    )
            );
        }

        // --------------------------------------------------------
        // SERIAL NUMBER
        // --------------------------------------------------------

        if (isBlank(row.getSerialNumber())) {

            errors.add(
                    new BulkValidationErrorRequest(
                            row.getRowNumber(),
                            "Serial Number",
                            "Serial Number is required."
                    )
            );
        }

        // --------------------------------------------------------
        // LOCATION
        // --------------------------------------------------------

        if (isBlank(row.getLocation())) {

            errors.add(
                    new BulkValidationErrorRequest(
                            row.getRowNumber(),
                            "Location",
                            "Location is required."
                    )
            );
        }

        // --------------------------------------------------------
        // SUBMITTED BY
        // --------------------------------------------------------

        if (isBlank(row.getSubmittedBy())) {

            errors.add(
                    new BulkValidationErrorRequest(
                            row.getRowNumber(),
                            "Submitted By",
                            "Submitted By is required."
                    )
            );
        }

        // --------------------------------------------------------
        // ASSIGNED TO
        // --------------------------------------------------------

        if (isBlank(row.getAssignedTo())) {

            errors.add(
                    new BulkValidationErrorRequest(
                            row.getRowNumber(),
                            "Assigned To",
                            "Assigned To is required."
                    )
            );
        }
    }

    // ============================================================
    // EXISTING REQUEST NUMBER
    // ============================================================

    private void validateExistingRequestNo(
            BulkRequestRow row,
            Set<String> existingRequestNumbers,
            List<BulkValidationErrorRequest> errors
    ) {

        if (isBlank(row.getRequestNo())) {
            return;
        }

        String requestNo =
                normalize(
                        row.getRequestNo()
                );

        if (existingRequestNumbers.contains(requestNo)) {

            errors.add(
                    new BulkValidationErrorRequest(
                            row.getRowNumber(),
                            "Request No",
                            "Request No is already registered."
                    )
            );
        }
    }

    // ============================================================
    // EXISTING ASSET CODE
    // ============================================================

    private void validateExistingAssetCode(
            BulkRequestRow row,
            Set<String> existingAssetCodes,
            List<BulkValidationErrorRequest> errors
    ) {

        if (isBlank(row.getAssetCode())) {
            return;
        }

        String assetCode =
                normalize(
                        row.getAssetCode()
                );

        if (existingAssetCodes.contains(assetCode)) {

            errors.add(
                    new BulkValidationErrorRequest(
                            row.getRowNumber(),
                            "Asset Code",
                            "Asset Code is already used in an existing request."
                    )
            );
        }
    }

    // ============================================================
    // EXISTING SERIAL NUMBER
    // ============================================================

    private void validateExistingSerialNumber(
            BulkRequestRow row,
            Set<String> existingSerialNumbers,
            List<BulkValidationErrorRequest> errors
    ) {

        if (isBlank(row.getSerialNumber())) {
            return;
        }

        String serialNumber =
                normalize(
                        row.getSerialNumber()
                );

        if (existingSerialNumbers.contains(serialNumber)) {

            errors.add(
                    new BulkValidationErrorRequest(
                            row.getRowNumber(),
                            "Serial Number",
                            "Serial Number is already used in an existing request."
                    )
            );
        }
    }

    // ============================================================
    // DUPLICATES INSIDE UPLOADED FILE
    // ============================================================

    private List<BulkValidationErrorRequest>
    findDuplicateRequestErrors(
            List<BulkRequestRow> rows
    ) {

        List<BulkValidationErrorRequest> errors =
                new ArrayList<>();

        Set<String> requestNumbers =
                new HashSet<>();

        Set<String> assetCodes =
                new HashSet<>();

        Set<String> serialNumbers =
                new HashSet<>();

        for (BulkRequestRow row : rows) {

            // ----------------------------------------------------
            // REQUEST NO DUPLICATE
            // ----------------------------------------------------

            String requestNo =
                    normalize(
                            row.getRequestNo()
                    );

            if (
                    !requestNo.isBlank()
                            && !requestNumbers.add(requestNo)
            ) {

                errors.add(
                        new BulkValidationErrorRequest(
                                row.getRowNumber(),
                                "Request No",
                                "Duplicate Request No in uploaded file."
                        )
                );
            }

            // ----------------------------------------------------
            // ASSET CODE DUPLICATE
            // ----------------------------------------------------

            String assetCode =
                    normalize(
                            row.getAssetCode()
                    );

            if (
                    !assetCode.isBlank()
                            && !assetCodes.add(assetCode)
            ) {

                errors.add(
                        new BulkValidationErrorRequest(
                                row.getRowNumber(),
                                "Asset Code",
                                "Duplicate Asset Code in uploaded file."
                        )
                );
            }

            // ----------------------------------------------------
            // SERIAL NUMBER DUPLICATE
            // ----------------------------------------------------

            String serialNumber =
                    normalize(
                            row.getSerialNumber()
                    );

            if (
                    !serialNumber.isBlank()
                            && !serialNumbers.add(serialNumber)
            ) {

                errors.add(
                        new BulkValidationErrorRequest(
                                row.getRowNumber(),
                                "Serial Number",
                                "Duplicate Serial Number in uploaded file."
                        )
                );
            }
        }

        return errors;
    }

    // ============================================================
    // STRING HELPERS
    // ============================================================

    private boolean isBlank(
            String value
    ) {

        return value == null
                || value.trim().isEmpty();
    }

    private String normalize(
            String value
    ) {

        if (value == null) {
            return "";
        }

        return value
                .trim()
                .toLowerCase();
    }
}