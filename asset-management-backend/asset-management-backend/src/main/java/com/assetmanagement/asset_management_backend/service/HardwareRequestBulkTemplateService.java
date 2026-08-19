package com.assetmanagement.asset_management_backend.service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class HardwareRequestBulkTemplateService {

    private static final String[] HEADERS = {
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

    public byte[] generateTemplate() throws IOException {

        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet =
                    workbook.createSheet("Bulk Requests");

            // ====================================================
            // HEADER STYLE
            // ====================================================

            CellStyle headerStyle =
                    workbook.createCellStyle();

            Font headerFont =
                    workbook.createFont();

            headerFont.setBold(true);

            headerStyle.setFont(headerFont);

            // ====================================================
            // HEADER ROW
            // ====================================================

            Row headerRow =
                    sheet.createRow(0);

            for (
                    int i = 0;
                    i < HEADERS.length;
                    i++
            ) {

                Cell cell =
                        headerRow.createCell(i);

                cell.setCellValue(
                        HEADERS[i]
                );

                cell.setCellStyle(
                        headerStyle
                );
            }

            // ====================================================
            // EXAMPLE ROW
            // ====================================================

            Row exampleRow =
                    sheet.createRow(1);

            exampleRow.createCell(0)
                    .setCellValue("REQ-001");

            exampleRow.createCell(1)
                    .setCellValue("NEW");

            exampleRow.createCell(2)
                    .setCellValue("Example Laptop");

            exampleRow.createCell(3)
                    .setCellValue("AST-001");

            exampleRow.createCell(4)
                    .setCellValue("Dell");

            exampleRow.createCell(5)
                    .setCellValue("Latitude 5440");

            exampleRow.createCell(6)
                    .setCellValue("V1");

            exampleRow.createCell(7)
                    .setCellValue("Laptop");

            exampleRow.createCell(8)
                    .setCellValue("SN-EXAMPLE-001");

            exampleRow.createCell(9)
                    .setCellValue("Chennai");

            exampleRow.createCell(10)
                    .setCellValue("admin");

            exampleRow.createCell(11)
                    .setCellValue("employee");

            // ====================================================
            // AUTO-SIZE COLUMNS
            // ====================================================

            for (
                    int i = 0;
                    i < HEADERS.length;
                    i++
            ) {

                sheet.autoSizeColumn(i);

                int width =
                        sheet.getColumnWidth(i);

                sheet.setColumnWidth(
                        i,
                        Math.min(
                                width + 1000,
                                15000
                        )
                );
            }

            // ====================================================
            // FREEZE HEADER
            // ====================================================

            sheet.createFreezePane(
                    0,
                    1
            );

            // ====================================================
            // CREATE FILE
            // ====================================================

            try (
                    ByteArrayOutputStream output =
                            new ByteArrayOutputStream()
            ) {

                workbook.write(output);

                return output.toByteArray();
            }
        }
    }
}