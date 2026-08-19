package com.assetmanagement.asset_management_backend.controller;

import com.assetmanagement.asset_management_backend.dto.BulkRequestRow;
import com.assetmanagement.asset_management_backend.dto.BulkRequestValidationResult;
import com.assetmanagement.asset_management_backend.service.HardwareRequestBulkFileParserService;
import com.assetmanagement.asset_management_backend.service.HardwareRequestBulkSaveService;
import com.assetmanagement.asset_management_backend.service.HardwareRequestBulkTemplateService;
import com.assetmanagement.asset_management_backend.service.HardwareRequestBulkValidationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/hardware-requests")
@CrossOrigin(origins = "http://localhost:4200")
public class HardwareRequestBulkController {

    private final HardwareRequestBulkFileParserService parserService;
    private final HardwareRequestBulkValidationService validationService;
    private final HardwareRequestBulkSaveService saveService;
    private final HardwareRequestBulkTemplateService templateService;

    public HardwareRequestBulkController(
            HardwareRequestBulkFileParserService parserService,
            HardwareRequestBulkValidationService validationService,
            HardwareRequestBulkSaveService saveService,
            HardwareRequestBulkTemplateService templateService
    ) {

        this.parserService = parserService;
        this.validationService = validationService;
        this.saveService = saveService;
        this.templateService = templateService;
    }

    // ============================================================
    // BULK UPLOAD REQUESTS
    // ============================================================

    @PostMapping(
            value = "/bulk-upload",
            consumes = "multipart/form-data"
    )
    public ResponseEntity<?> bulkUpload(
            @RequestParam("file") MultipartFile file
    ) {

        try {

            // ====================================================
            // STEP 1: PARSE FILE
            // ====================================================

            List<BulkRequestRow> rows =
                    parserService.parse(file);

            // ====================================================
            // STEP 2: VALIDATE COMPLETE FILE
            // ====================================================

            BulkRequestValidationResult validationResult =
                    validationService.validate(rows);

            // ====================================================
            // STEP 3: IF THERE IS EVEN ONE ERROR,
            //          DO NOT SAVE ANYTHING
            // ====================================================

            if (
                    validationResult.getErrors() != null
                            && !validationResult.getErrors().isEmpty()
            ) {

                return ResponseEntity
                        .badRequest()
                        .body(validationResult);
            }

            // ====================================================
            // STEP 4: EXTRA SAFETY CHECK
            //
            // Only continue when:
            //
            // invalidRows = 0
            // validRows = totalRows
            // ====================================================

            if (
                    validationResult.getInvalidRows() != 0
                            || validationResult.getValidRows()
                            != validationResult.getTotalRows()
            ) {

                return ResponseEntity
                        .badRequest()
                        .body(validationResult);
            }

            // ====================================================
            // STEP 5: SAVE ALL REQUESTS
            //
            // HardwareRequestBulkSaveService now uses JDBC
            // batch inserts internally.
            //
            // It returns the number of rows actually saved.
            // ====================================================

            int savedRows =
                    saveService.saveAll(
                            validationResult
                    );

            // ====================================================
            // STEP 6: SUCCESS RESPONSE
            // ====================================================

            Map<String, Object> response =
                    new HashMap<>();

            response.put(
                    "success",
                    true
            );

            response.put(
                    "message",
                    "Bulk request upload successful."
            );

            response.put(
                    "totalRows",
                    validationResult.getTotalRows()
            );

            response.put(
                    "validRows",
                    validationResult.getValidRows()
            );

            response.put(
                    "invalidRows",
                    validationResult.getInvalidRows()
            );

            response.put(
                    "savedRows",
                    savedRows
            );

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {

            // ====================================================
            // VALIDATION / FILE ERROR
            // ====================================================

            Map<String, Object> response =
                    new HashMap<>();

            response.put(
                    "success",
                    false
            );

            response.put(
                    "message",
                    e.getMessage()
            );

            return ResponseEntity
                    .badRequest()
                    .body(response);

        } catch (Exception e) {

            // ====================================================
            // UNEXPECTED SERVER ERROR
            // ====================================================

            e.printStackTrace();

            Map<String, Object> response =
                    new HashMap<>();

            response.put(
                    "success",
                    false
            );

            response.put(
                    "message",
                    "Bulk request upload failed due to a server error."
            );

            return ResponseEntity
                    .internalServerError()
                    .body(response);
        }
    }

    // ============================================================
    // DOWNLOAD BULK REQUEST TEMPLATE
    // ============================================================

    @GetMapping("/bulk-template")
    public ResponseEntity<byte[]> downloadBulkTemplate() {

        try {

            // ====================================================
            // GENERATE EXCEL TEMPLATE
            // ====================================================

            byte[] template =
                    templateService.generateTemplate();

            // ====================================================
            // RETURN EXCEL FILE
            // ====================================================

            return ResponseEntity
                    .ok()
                    .header(
                            "Content-Disposition",
                            "attachment; filename=hardware-request-bulk-template.xlsx"
                    )
                    .header(
                            "Content-Type",
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                    )
                    .body(template);

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .internalServerError()
                    .build();
        }
    }
}