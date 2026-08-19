package com.assetmanagement.asset_management_backend.service;

import com.assetmanagement.asset_management_backend.dto.BulkAssetRow;
import com.assetmanagement.asset_management_backend.dto.BulkValidationError;
import com.assetmanagement.asset_management_backend.dto.BulkValidationResult;
import com.assetmanagement.asset_management_backend.repository.AssetRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Service
public class BulkValidationService {

    private static final int MAX_ROWS = 100100;

    private final AssetRepository assetRepository;
    private final Executor bulkUploadExecutor;

    public BulkValidationService(
            AssetRepository assetRepository,
            @Qualifier("bulkUploadExecutor") Executor bulkUploadExecutor
    ) {
        this.assetRepository = assetRepository;
        this.bulkUploadExecutor = bulkUploadExecutor;
    }

    public BulkValidationResult validate(
            List<BulkAssetRow> rows
    ) {

        BulkValidationResult result =
                new BulkValidationResult();

        result.setTotalRows(rows.size());
        result.setRows(rows);

        if (rows.size() > MAX_ROWS) {

            result.getErrors().add(
                    new BulkValidationError(
                            0,
                            "File",
                            "Maximum 500 rows are allowed."
                    )
            );

            result.setInvalidRows(rows.size());
            result.setValidRows(0);

            return result;
        }

        /*
         * Load existing asset codes once.
         *
         * We intentionally do not query the database once per
         * uploaded row.
         */
        Set<String> existingAssetCodes =
                assetRepository.findAll()
                        .stream()
                        .map(asset ->
                                normalize(asset.getAssetCode())
                        )
                        .filter(value ->
                                !value.isBlank()
                        )
                        .collect(
                                HashSet::new,
                                Set::add,
                                Set::addAll
                        );

        /*
         * Load existing serial numbers once.
         */
        Set<String> existingSerialNumbers =
                assetRepository.findAll()
                        .stream()
                        .map(asset ->
                                normalize(asset.getSerialNumber())
                        )
                        .filter(value ->
                                !value.isBlank()
                        )
                        .collect(
                                HashSet::new,
                                Set::add,
                                Set::addAll
                        );

        /*
         * Each worker thread produces its own error list.
         *
         * This avoids multiple threads modifying the same
         * ArrayList at the same time.
         */
        List<List<BulkValidationError>> workerResults =
                new ArrayList<>();

        /*
         * We use four worker tasks.
         *
         * The actual threads are supplied by the configured
         * bulkUploadExecutor.
         */
        int numberOfThreads = 4;

        if (rows.isEmpty()) {
            result.setValidRows(0);
            result.setInvalidRows(0);
            return result;
        }

        int chunkSize =
                Math.max(
                        1,
                        (int) Math.ceil(
                                (double) rows.size()
                                        / numberOfThreads
                        )
                );

        List<CompletableFuture<List<BulkValidationError>>>
                futures =
                new ArrayList<>();

        /*
         * Divide the uploaded rows into chunks.
         */
        for (
                int start = 0;
                start < rows.size();
                start += chunkSize
        ) {

            int end =
                    Math.min(
                            start + chunkSize,
                            rows.size()
                    );

            List<BulkAssetRow> chunk =
                    rows.subList(start, end);

            CompletableFuture<List<BulkValidationError>> future =
                    CompletableFuture.supplyAsync(
                            () -> validateChunk(
                                    chunk,
                                    existingAssetCodes,
                                    existingSerialNumbers
                            ),
                            bulkUploadExecutor
                    );

            futures.add(future);
        }

        /*
         * Wait for every worker thread to finish.
         */
        for (
                CompletableFuture<List<BulkValidationError>> future
                : futures
        ) {

            workerResults.add(
                    future.join()
            );
        }

        /*
         * IMPORTANT:
         *
         * Do NOT use:
         *
         * .toList()
         *
         * directly here because the resulting list can be
         * unmodifiable.
         *
         * We need to call addAll() and sort() below.
         */
        List<BulkValidationError> allErrors =
                new ArrayList<>();

        for (
                List<BulkValidationError> workerErrors
                : workerResults
        ) {

            allErrors.addAll(workerErrors);
        }

        /*
         * Check duplicates inside the uploaded file itself.
         */
        allErrors.addAll(
                findDuplicateErrors(rows)
        );

        /*
         * Sort errors by spreadsheet row number.
         */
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

        result.setErrors(allErrors);

        /*
         * Determine which spreadsheet rows contain errors.
         */
        Set<Integer> invalidRowNumbers =
                new HashSet<>();

        for (
                BulkValidationError error
                : allErrors
        ) {

            if (error.getRowNumber() > 0) {

                invalidRowNumbers.add(
                        error.getRowNumber()
                );
            }
        }

        int invalidRows =
                invalidRowNumbers.size();

        result.setInvalidRows(
                invalidRows
        );

        result.setValidRows(
                rows.size() - invalidRows
        );

        return result;
    }

    /*
     * Validation executed by each worker thread.
     */
    private List<BulkValidationError> validateChunk(
            List<BulkAssetRow> rows,
            Set<String> existingAssetCodes,
            Set<String> existingSerialNumbers
    ) {

        List<BulkValidationError> errors =
                new ArrayList<>();

        for (
                BulkAssetRow row
                : rows
        ) {

            validateRequiredFields(
                    row,
                    errors
            );

            validateExistingAssetCode(
                    row,
                    existingAssetCodes,
                    errors
            );

            validateExistingSerialNumber(
                    row,
                    existingSerialNumbers,
                    errors
            );
        }

        return errors;
    }

    private void validateRequiredFields(
            BulkAssetRow row,
            List<BulkValidationError> errors
    ) {

        /*
         * Detect completely empty rows.
         */
        if (
                isBlank(row.getAssetName())
                        && isBlank(row.getAssetCode())
                        && isBlank(row.getAssetType())
                        && isBlank(row.getCategory())
                        && isBlank(row.getBrand())
                        && isBlank(row.getModel())
                        && isBlank(row.getVersion())
                        && isBlank(row.getSerialNumber())
                        && isBlank(row.getLocation())
        ) {

            errors.add(
                    new BulkValidationError(
                            row.getRowNumber(),
                            "Row",
                            "Empty row."
                    )
            );

            return;
        }

        if (isBlank(row.getAssetName())) {

            errors.add(
                    new BulkValidationError(
                            row.getRowNumber(),
                            "Asset Name",
                            "Asset Name is required."
                    )
            );
        }

        if (isBlank(row.getAssetCode())) {

            errors.add(
                    new BulkValidationError(
                            row.getRowNumber(),
                            "Asset Code",
                            "Asset Code is required."
                    )
            );
        }

        if (isBlank(row.getAssetType())) {

            errors.add(
                    new BulkValidationError(
                            row.getRowNumber(),
                            "Asset Type",
                            "Asset Type is required."
                    )
            );
        }

        if (isBlank(row.getCategory())) {

            errors.add(
                    new BulkValidationError(
                            row.getRowNumber(),
                            "Category",
                            "Category is required."
                    )
            );
        }

        if (isBlank(row.getBrand())) {

            errors.add(
                    new BulkValidationError(
                            row.getRowNumber(),
                            "Brand",
                            "Brand is required."
                    )
            );
        }

        if (isBlank(row.getModel())) {

            errors.add(
                    new BulkValidationError(
                            row.getRowNumber(),
                            "Model",
                            "Model is required."
                    )
            );
        }

        if (isBlank(row.getSerialNumber())) {

            errors.add(
                    new BulkValidationError(
                            row.getRowNumber(),
                            "Serial Number",
                            "Serial Number is required."
                    )
            );
        }

        if (isBlank(row.getLocation())) {

            errors.add(
                    new BulkValidationError(
                            row.getRowNumber(),
                            "Location",
                            "Location is required."
                    )
            );
        }
    }

    private void validateExistingAssetCode(
            BulkAssetRow row,
            Set<String> existingAssetCodes,
            List<BulkValidationError> errors
    ) {

        if (isBlank(row.getAssetCode())) {
            return;
        }

        String assetCode =
                normalize(row.getAssetCode());

        if (
                existingAssetCodes.contains(
                        assetCode
                )
        ) {

            errors.add(
                    new BulkValidationError(
                            row.getRowNumber(),
                            "Asset Code",
                            "Asset Code is already registered."
                    )
            );
        }
    }

    private void validateExistingSerialNumber(
            BulkAssetRow row,
            Set<String> existingSerialNumbers,
            List<BulkValidationError> errors
    ) {

        if (isBlank(row.getSerialNumber())) {
            return;
        }

        String serialNumber =
                normalize(
                        row.getSerialNumber()
                );

        if (
                existingSerialNumbers.contains(
                        serialNumber
                )
        ) {

            errors.add(
                    new BulkValidationError(
                            row.getRowNumber(),
                            "Serial Number",
                            "Serial Number is already registered."
                    )
            );
        }
    }

    private List<BulkValidationError> findDuplicateErrors(
            List<BulkAssetRow> rows
    ) {

        List<BulkValidationError> errors =
                new ArrayList<>();

        Set<String> assetCodes =
                new HashSet<>();

        Set<String> serialNumbers =
                new HashSet<>();

        for (
                BulkAssetRow row
                : rows
        ) {

            String assetCode =
                    normalize(
                            row.getAssetCode()
                    );

            if (
                    !assetCode.isBlank()
                            && !assetCodes.add(
                            assetCode
                    )
            ) {

                errors.add(
                        new BulkValidationError(
                                row.getRowNumber(),
                                "Asset Code",
                                "Duplicate Asset Code in uploaded file."
                        )
                );
            }

            String serialNumber =
                    normalize(
                            row.getSerialNumber()
                    );

            if (
                    !serialNumber.isBlank()
                            && !serialNumbers.add(
                            serialNumber
                    )
            ) {

                errors.add(
                        new BulkValidationError(
                                row.getRowNumber(),
                                "Serial Number",
                                "Duplicate Serial Number in uploaded file."
                        )
                );
            }
        }

        return errors;
    }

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

        return value.trim().toLowerCase();
    }
}