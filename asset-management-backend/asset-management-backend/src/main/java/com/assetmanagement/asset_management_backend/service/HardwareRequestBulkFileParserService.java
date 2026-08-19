package com.assetmanagement.asset_management_backend.service;

import com.assetmanagement.asset_management_backend.dto.BulkRequestRow;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class HardwareRequestBulkFileParserService {

    private static final String[] EXPECTED_HEADERS = {

            "Request No",
            "Request Type",
            "Asset Name",
            "Asset Code",
            "Brand",
            "Model",
            "Version",
            "Category",
            "Serial Number",
            "Location",
            "Submitted By",
            "Assigned To"
    };

    // ============================================================
    // MAIN PARSER
    // ============================================================

    public List<BulkRequestRow> parse(
            MultipartFile file
    ) throws IOException {

        if (file == null || file.isEmpty()) {

            throw new IllegalArgumentException(
                    "No file was selected."
            );
        }

        String fileName =
                file.getOriginalFilename();

        if (fileName == null || fileName.isBlank()) {

            throw new IllegalArgumentException(
                    "The uploaded file has no filename."
            );
        }

        String lowerCaseFileName =
                fileName.toLowerCase();

        // --------------------------------------------------------
        // CSV
        // --------------------------------------------------------

        if (lowerCaseFileName.endsWith(".csv")) {

            return parseCsv(file);
        }

        // --------------------------------------------------------
        // XLSX
        // --------------------------------------------------------

        if (lowerCaseFileName.endsWith(".xlsx")) {

            return parseExcel(
                    file,
                    false
            );
        }

        // --------------------------------------------------------
        // XLS
        // --------------------------------------------------------

        if (lowerCaseFileName.endsWith(".xls")) {

            return parseExcel(
                    file,
                    true
            );
        }

        throw new IllegalArgumentException(
                "Unsupported file type. "
                        + "Please upload a .xlsx, .xls, or .csv file."
        );
    }

    // ============================================================
    // CSV PARSER
    // ============================================================

    private List<BulkRequestRow> parseCsv(
            MultipartFile file
    ) throws IOException {

        List<BulkRequestRow> rows =
                new ArrayList<>();

        try (
                Reader reader =
                        new InputStreamReader(
                                file.getInputStream(),
                                StandardCharsets.UTF_8
                        );

                CSVParser parser =
                        CSVFormat.DEFAULT.builder()
                                .setHeader()
                                .setSkipHeaderRecord(true)
                                .setIgnoreEmptyLines(false)
                                .setTrim(true)
                                .build()
                                .parse(reader)
        ) {

            validateCsvHeaders(
                    parser.getHeaderNames()
            );

            for (
                    CSVRecord record
                    : parser
            ) {

                BulkRequestRow row =
                        new BulkRequestRow();

                /*
                 * Header is row 1.
                 *
                 * First data row is row 2.
                 */
                row.setRowNumber(
                        (int) record.getRecordNumber() + 1
                );

                row.setRequestNo(
                        getCsvValue(record, 0)
                );

                row.setRequestType(
                        getCsvValue(record, 1)
                );

                row.setAssetName(
                        getCsvValue(record, 2)
                );

                row.setAssetCode(
                        getCsvValue(record, 3)
                );

                row.setBrand(
                        getCsvValue(record, 4)
                );

                row.setModel(
                        getCsvValue(record, 5)
                );

                row.setVersion(
                        getCsvValue(record, 6)
                );

                row.setCategory(
                        getCsvValue(record, 7)
                );

                row.setSerialNumber(
                        getCsvValue(record, 8)
                );

                row.setLocation(
                        getCsvValue(record, 9)
                );

                row.setSubmittedBy(
                        getCsvValue(record, 10)
                );

                row.setAssignedTo(
                        getCsvValue(record, 11)
                );

                rows.add(row);
            }
        }

        return rows;
    }

    // ============================================================
    // EXCEL PARSER
    // ============================================================

    private List<BulkRequestRow> parseExcel(
            MultipartFile file,
            boolean oldExcelFormat
    ) throws IOException {

        List<BulkRequestRow> rows =
                new ArrayList<>();

        try (
                InputStream inputStream =
                        file.getInputStream();

                Workbook workbook =
                        oldExcelFormat
                                ? new HSSFWorkbook(inputStream)
                                : new XSSFWorkbook(inputStream)
        ) {

            // ----------------------------------------------------
            // Check worksheet
            // ----------------------------------------------------

            if (workbook.getNumberOfSheets() == 0) {

                throw new IllegalArgumentException(
                        "The Excel file does not contain a worksheet."
                );
            }

            Sheet sheet =
                    workbook.getSheetAt(0);

            if (sheet.getPhysicalNumberOfRows() == 0) {

                throw new IllegalArgumentException(
                        "The Excel file is empty."
                );
            }

            // ----------------------------------------------------
            // Header
            // ----------------------------------------------------

            Row headerRow =
                    sheet.getRow(0);

            if (headerRow == null) {

                throw new IllegalArgumentException(
                        "The Excel file does not contain column headers."
                );
            }

            validateExcelHeaders(
                    headerRow
            );

            DataFormatter formatter =
                    new DataFormatter();

            // ----------------------------------------------------
            // Data rows
            // ----------------------------------------------------

            for (
                    int rowIndex = 1;
                    rowIndex <= sheet.getLastRowNum();
                    rowIndex++
            ) {

                Row excelRow =
                        sheet.getRow(rowIndex);

                /*
                 * IMPORTANT:
                 *
                 * We keep empty rows.
                 *
                 * Validation service will detect them.
                 */
                BulkRequestRow row =
                        new BulkRequestRow();

                row.setRowNumber(
                        rowIndex + 1
                );

                row.setRequestNo(
                        getExcelValue(
                                excelRow,
                                0,
                                formatter
                        )
                );

                row.setRequestType(
                        getExcelValue(
                                excelRow,
                                1,
                                formatter
                        )
                );

                row.setAssetName(
                        getExcelValue(
                                excelRow,
                                2,
                                formatter
                        )
                );

                row.setAssetCode(
                        getExcelValue(
                                excelRow,
                                3,
                                formatter
                        )
                );

                row.setBrand(
                        getExcelValue(
                                excelRow,
                                4,
                                formatter
                        )
                );

                row.setModel(
                        getExcelValue(
                                excelRow,
                                5,
                                formatter
                        )
                );

                row.setVersion(
                        getExcelValue(
                                excelRow,
                                6,
                                formatter
                        )
                );

                row.setCategory(
                        getExcelValue(
                                excelRow,
                                7,
                                formatter
                        )
                );

                row.setSerialNumber(
                        getExcelValue(
                                excelRow,
                                8,
                                formatter
                        )
                );

                row.setLocation(
                        getExcelValue(
                                excelRow,
                                9,
                                formatter
                        )
                );

                row.setSubmittedBy(
                        getExcelValue(
                                excelRow,
                                10,
                                formatter
                        )
                );

                row.setAssignedTo(
                        getExcelValue(
                                excelRow,
                                11,
                                formatter
                        )
                );

                rows.add(row);
            }
        }

        return rows;
    }

    // ============================================================
    // CSV HEADER VALIDATION
    // ============================================================

    private void validateCsvHeaders(
            List<String> actualHeaders
    ) {

        if (
                actualHeaders.size()
                        != EXPECTED_HEADERS.length
        ) {

            throw new IllegalArgumentException(
                    "Invalid columns. Expected exactly "
                            + EXPECTED_HEADERS.length
                            + " columns."
            );
        }

        for (
                int i = 0;
                i < EXPECTED_HEADERS.length;
                i++
        ) {

            String expected =
                    EXPECTED_HEADERS[i];

            String actual =
                    actualHeaders.get(i);

            if (
                    actual == null
                            || !expected.equalsIgnoreCase(
                            actual.trim()
                    )
            ) {

                throw new IllegalArgumentException(
                        "Invalid column at position "
                                + (i + 1)
                                + ". Expected '"
                                + expected
                                + "' but found '"
                                + actual
                                + "'."
                );
            }
        }
    }

    // ============================================================
    // EXCEL HEADER VALIDATION
    // ============================================================

    private void validateExcelHeaders(
            Row headerRow
    ) {

        for (
                int i = 0;
                i < EXPECTED_HEADERS.length;
                i++
        ) {

            Cell cell =
                    headerRow.getCell(i);

            String actual =
                    cell == null
                            ? ""
                            : cell.toString().trim();

            String expected =
                    EXPECTED_HEADERS[i];

            if (
                    !expected.equalsIgnoreCase(
                            actual
                    )
            ) {

                throw new IllegalArgumentException(
                        "Invalid column at position "
                                + (i + 1)
                                + ". Expected '"
                                + expected
                                + "' but found '"
                                + actual
                                + "'."
                );
            }
        }
    }

    // ============================================================
    // CSV VALUE
    // ============================================================

    private String getCsvValue(
            CSVRecord record,
            int index
    ) {

        if (index >= record.size()) {
            return "";
        }

        String value =
                record.get(index);

        return value == null
                ? ""
                : value.trim();
    }

    // ============================================================
    // EXCEL VALUE
    // ============================================================

    private String getExcelValue(
            Row row,
            int columnIndex,
            DataFormatter formatter
    ) {

        if (row == null) {
            return "";
        }

        Cell cell =
                row.getCell(columnIndex);

        if (cell == null) {
            return "";
        }

        return formatter
                .formatCellValue(cell)
                .trim();
    }
}