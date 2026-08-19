package com.assetmanagement.asset_management_backend.controller;

import com.assetmanagement.asset_management_backend.dto.BulkAssetRow;
import com.assetmanagement.asset_management_backend.dto.BulkValidationError;
import com.assetmanagement.asset_management_backend.dto.BulkValidationResult;
import com.assetmanagement.asset_management_backend.entity.Asset;
import com.assetmanagement.asset_management_backend.service.BulkAssetSaveService;
import com.assetmanagement.asset_management_backend.service.BulkFileParserService;
import com.assetmanagement.asset_management_backend.service.BulkValidationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/requests/bulk")
@CrossOrigin(origins = "http://localhost:4200")
public class BulkRequestController {

    private final BulkFileParserService bulkFileParserService;
    private final BulkValidationService bulkValidationService;
    private final BulkAssetSaveService bulkAssetSaveService;

    public BulkRequestController(
            BulkFileParserService bulkFileParserService,
            BulkValidationService bulkValidationService,
            BulkAssetSaveService bulkAssetSaveService
    ) {
        this.bulkFileParserService = bulkFileParserService;
        this.bulkValidationService = bulkValidationService;
        this.bulkAssetSaveService = bulkAssetSaveService;
    }

    // =========================================================
    // UPLOAD + VALIDATE
    // =========================================================

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<BulkValidationResult> upload(
            @RequestParam("file") MultipartFile file
    ) {

        System.out.println("=================================");
        System.out.println("BULK /upload CALLED");
        System.out.println("=================================");

        try {

            List<BulkAssetRow> rows =
                    bulkFileParserService.parse(file);

            System.out.println(
                    "Parsed rows: " + rows.size()
            );

            BulkValidationResult result =
                    bulkValidationService.validate(rows);

            System.out.println(
                    "Validation completed."
            );

            System.out.println(
                    "Total rows: "
                            + result.getTotalRows()
            );

            System.out.println(
                    "Valid rows: "
                            + result.getValidRows()
            );

            System.out.println(
                    "Invalid rows: "
                            + result.getInvalidRows()
            );

            System.out.println(
                    "Errors: "
                            + result.getErrors().size()
            );

            /*
             * IMPORTANT:
             *
             * /upload ONLY validates.
             *
             * It does NOT save to database.
             */
            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException e) {

            e.printStackTrace();

            BulkValidationResult result =
                    new BulkValidationResult();

            result.getErrors().add(
                    new BulkValidationError(
                            0,
                            "File",
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Invalid uploaded file."
                    )
            );

            result.setInvalidRows(1);

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(result);

        } catch (IOException e) {

            e.printStackTrace();

            BulkValidationResult result =
                    new BulkValidationResult();

            result.getErrors().add(
                    new BulkValidationError(
                            0,
                            "File",
                            "Unable to read the uploaded file: "
                                    + (
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Unknown file error."
                            )
                    )
            );

            result.setInvalidRows(1);

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(result);

        } catch (Exception e) {

            e.printStackTrace();

            BulkValidationResult result =
                    new BulkValidationResult();

            result.getErrors().add(
                    new BulkValidationError(
                            0,
                            "File",
                            "Bulk upload failed: "
                                    + e.getClass().getSimpleName()
                                    + " - "
                                    + (
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Unknown error."
                            )
                    )
            );

            result.setInvalidRows(1);

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(result);
        }
    }

    // =========================================================
    // SAVE VALIDATED ASSETS
    // =========================================================

    @PostMapping(
            value = "/save",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> save(
            @RequestBody BulkValidationResult validationResult
    ) {

        System.out.println("=================================");
        System.out.println("BULK /save CALLED");
        System.out.println("=================================");

        try {

            if (validationResult == null) {

                return ResponseEntity
                        .badRequest()
                        .body(
                                Map.of(
                                        "message",
                                        "Validation result is required."
                                )
                        );
            }

            System.out.println(
                    "Total rows received: "
                            + validationResult.getTotalRows()
            );

            System.out.println(
                    "Valid rows received: "
                            + validationResult.getValidRows()
            );

            System.out.println(
                    "Invalid rows received: "
                            + validationResult.getInvalidRows()
            );

            System.out.println(
                    "Rows received: "
                            + (
                            validationResult.getRows() == null
                                    ? 0
                                    : validationResult.getRows().size()
                    )
            );

            System.out.println(
                    "Errors received: "
                            + (
                            validationResult.getErrors() == null
                                    ? 0
                                    : validationResult.getErrors().size()
                    )
            );

            /*
             * Do not save if validation errors exist.
             */
            if (validationResult.getErrors() != null
                    && !validationResult.getErrors().isEmpty()) {

                return ResponseEntity
                        .badRequest()
                        .body(
                                Map.of(
                                        "message",
                                        "Cannot save. Validation errors exist.",
                                        "errors",
                                        validationResult.getErrors()
                                )
                        );
            }

            /*
             * Call the actual save service.
             */
            System.out.println(
                    "Calling BulkAssetSaveService.saveAll()..."
            );

            List<Asset> savedAssets =
                    bulkAssetSaveService.saveAll(
                            validationResult
                    );

            System.out.println(
                    "SAVE COMPLETED. Assets saved: "
                            + savedAssets.size()
            );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(savedAssets);

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "SAVE VALIDATION FAILED: "
                            + e.getMessage()
            );

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(
                            Map.of(
                                    "message",
                                    e.getMessage()
                            )
                    );

        } catch (Exception e) {

            System.out.println(
                    "DATABASE SAVE FAILED"
            );

            e.printStackTrace();

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(
                            Map.of(
                                    "message",
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Unable to save bulk assets.",
                                    "exception",
                                    e.getClass().getSimpleName()
                            )
                    );
        }
    }
}