package com.assetmanagement.asset_management_backend.dto;

import java.util.ArrayList;
import java.util.List;

public class BulkRequestValidationResult {

    private int totalRows;
    private int validRows;
    private int invalidRows;

    private List<BulkRequestRow> rows = new ArrayList<>();

    private List<BulkValidationErrorRequest> errors = new ArrayList<>();

    public BulkRequestValidationResult() {
    }

    // ============================================================
    // TOTAL ROWS
    // ============================================================

    public int getTotalRows() {
        return totalRows;
    }

    public void setTotalRows(int totalRows) {
        this.totalRows = totalRows;
    }

    // ============================================================
    // VALID ROWS
    // ============================================================

    public int getValidRows() {
        return validRows;
    }

    public void setValidRows(int validRows) {
        this.validRows = validRows;
    }

    // ============================================================
    // INVALID ROWS
    // ============================================================

    public int getInvalidRows() {
        return invalidRows;
    }

    public void setInvalidRows(int invalidRows) {
        this.invalidRows = invalidRows;
    }

    // ============================================================
    // REQUEST ROWS
    // ============================================================

    public List<BulkRequestRow> getRows() {
        return rows;
    }

    public void setRows(List<BulkRequestRow> rows) {
        this.rows = rows;
    }

    // ============================================================
    // VALIDATION ERRORS
    // ============================================================

    public List<BulkValidationErrorRequest> getErrors() {
        return errors;
    }

    public void setErrors(
            List<BulkValidationErrorRequest> errors
    ) {
        this.errors = errors;
    }
}