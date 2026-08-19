package com.assetmanagement.asset_management_backend.dto;

import java.util.ArrayList;
import java.util.List;

public class BulkValidationResult {

    private int totalRows;
    private int validRows;
    private int invalidRows;

    private List<BulkAssetRow> rows =
            new ArrayList<>();

    private List<BulkValidationError> errors =
            new ArrayList<>();

    public BulkValidationResult() {
    }

    public int getTotalRows() {
        return totalRows;
    }

    public void setTotalRows(int totalRows) {
        this.totalRows = totalRows;
    }

    public int getValidRows() {
        return validRows;
    }

    public void setValidRows(int validRows) {
        this.validRows = validRows;
    }

    public int getInvalidRows() {
        return invalidRows;
    }

    public void setInvalidRows(int invalidRows) {
        this.invalidRows = invalidRows;
    }

    public List<BulkAssetRow> getRows() {
        return rows;
    }

    public void setRows(List<BulkAssetRow> rows) {
        this.rows = rows;
    }

    public List<BulkValidationError> getErrors() {
        return errors;
    }

    public void setErrors(List<BulkValidationError> errors) {
        this.errors = errors;
    }
}