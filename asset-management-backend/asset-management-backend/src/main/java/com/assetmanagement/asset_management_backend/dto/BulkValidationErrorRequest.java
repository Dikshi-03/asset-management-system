package com.assetmanagement.asset_management_backend.dto;

public class BulkValidationErrorRequest {

    private int rowNumber;
    private String field;
    private String message;

    public BulkValidationErrorRequest() {
    }

    public BulkValidationErrorRequest(
            int rowNumber,
            String field,
            String message
    ) {
        this.rowNumber = rowNumber;
        this.field = field;
        this.message = message;
    }

    public int getRowNumber() {
        return rowNumber;
    }

    public void setRowNumber(int rowNumber) {
        this.rowNumber = rowNumber;
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}