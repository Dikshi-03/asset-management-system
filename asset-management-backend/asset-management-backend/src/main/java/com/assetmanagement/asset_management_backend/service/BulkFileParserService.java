package com.assetmanagement.asset_management_backend.service;

import com.assetmanagement.asset_management_backend.dto.BulkAssetRow;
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
public class BulkFileParserService {

    private static final String[] EXPECTED_HEADERS = {
            "Asset Name",
            "Asset Code",
            "Asset Type",
            "Category",
            "Brand",
            "Model",
            "Version",
            "Serial Number",
            "Location"
    };

    public List<BulkAssetRow> parse(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("No file was selected.");
        }

        String fileName = file.getOriginalFilename();

        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException(
                    "The uploaded file has no filename."
            );
        }

        String lowerCaseFileName =
                fileName.toLowerCase();

        if (lowerCaseFileName.endsWith(".csv")) {
            return parseCsv(file);
        }

        if (lowerCaseFileName.endsWith(".xlsx")) {
            return parseExcel(file, false);
        }

        if (lowerCaseFileName.endsWith(".xls")) {
            return parseExcel(file, true);
        }

        throw new IllegalArgumentException(
                "Unsupported file type. Please upload a .xlsx, .xls, or .csv file."
        );
    }

    private List<BulkAssetRow> parseCsv(
            MultipartFile file
    ) throws IOException {

        List<BulkAssetRow> rows =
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

            for (CSVRecord record : parser) {

                BulkAssetRow row =
                        new BulkAssetRow();

                /*
                 * CSV:
                 *
                 * Row 1 = headers
                 * Row 2 = first asset
                 *
                 * CSVRecord starts at 1 for the first
                 * data record, so +1 gives the actual
                 * spreadsheet row number.
                 */
                row.setRowNumber(
                        (int) record.getRecordNumber() + 1
                );

                row.setAssetName(
                        getCsvValue(record, 0)
                );

                row.setAssetCode(
                        getCsvValue(record, 1)
                );

                row.setAssetType(
                        getCsvValue(record, 2)
                );

                row.setCategory(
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

                row.setSerialNumber(
                        getCsvValue(record, 7)
                );

                row.setLocation(
                        getCsvValue(record, 8)
                );

                rows.add(row);
            }
        }

        return rows;
    }

    private List<BulkAssetRow> parseExcel(
            MultipartFile file,
            boolean oldExcelFormat
    ) throws IOException {

        List<BulkAssetRow> rows =
                new ArrayList<>();

        try (
                InputStream inputStream =
                        file.getInputStream();

                Workbook workbook =
                        oldExcelFormat
                                ? new HSSFWorkbook(inputStream)
                                : new XSSFWorkbook(inputStream)
        ) {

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

            Row headerRow =
                    sheet.getRow(0);

            if (headerRow == null) {

                throw new IllegalArgumentException(
                        "The Excel file does not contain column headers."
                );
            }

            validateExcelHeaders(headerRow);

            DataFormatter formatter =
                    new DataFormatter();

            for (
                    int rowIndex = 1;
                    rowIndex <= sheet.getLastRowNum();
                    rowIndex++
            ) {

                Row excelRow =
                        sheet.getRow(rowIndex);

                /*
                 * Keep empty rows.
                 *
                 * The validation service will report
                 * them instead of silently ignoring them.
                 */
                BulkAssetRow row =
                        new BulkAssetRow();

                row.setRowNumber(
                        rowIndex + 1
                );

                row.setAssetName(
                        getExcelValue(
                                excelRow,
                                0,
                                formatter
                        )
                );

                row.setAssetCode(
                        getExcelValue(
                                excelRow,
                                1,
                                formatter
                        )
                );

                row.setAssetType(
                        getExcelValue(
                                excelRow,
                                2,
                                formatter
                        )
                );

                row.setCategory(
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

                row.setSerialNumber(
                        getExcelValue(
                                excelRow,
                                7,
                                formatter
                        )
                );

                row.setLocation(
                        getExcelValue(
                                excelRow,
                                8,
                                formatter
                        )
                );

                rows.add(row);
            }
        }

        return rows;
    }

    private void validateCsvHeaders(
            List<String> actualHeaders
    ) {

        if (actualHeaders.size()
                != EXPECTED_HEADERS.length) {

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

            if (!expected.equalsIgnoreCase(
                    actual.trim()
            )) {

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

            if (!expected.equalsIgnoreCase(
                    actual
            )) {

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