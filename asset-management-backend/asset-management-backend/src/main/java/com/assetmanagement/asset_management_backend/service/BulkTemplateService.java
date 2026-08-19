package com.assetmanagement.asset_management_backend.service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class BulkTemplateService {

    private static final String[] HEADERS = {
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

    public byte[] generateTemplate() throws IOException {

        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Bulk Assets");

            // Header style
            CellStyle headerStyle = workbook.createCellStyle();

            Font headerFont = workbook.createFont();
            headerFont.setBold(true);

            headerStyle.setFont(headerFont);

            // Header row
            Row headerRow = sheet.createRow(0);

            for (int i = 0; i < HEADERS.length; i++) {

                Cell cell = headerRow.createCell(i);

                cell.setCellValue(HEADERS[i]);

                cell.setCellStyle(headerStyle);
            }

            // Example row
            Row exampleRow = sheet.createRow(1);

            exampleRow.createCell(0)
                    .setCellValue("Example Laptop");

            exampleRow.createCell(1)
                    .setCellValue("AST-001");

            exampleRow.createCell(2)
                    .setCellValue("Laptop");

            exampleRow.createCell(3)
                    .setCellValue("Laptop");

            exampleRow.createCell(4)
                    .setCellValue("Dell");

            exampleRow.createCell(5)
                    .setCellValue("Latitude 5440");

            exampleRow.createCell(6)
                    .setCellValue("V1");

            exampleRow.createCell(7)
                    .setCellValue("SN-EXAMPLE-001");

            exampleRow.createCell(8)
                    .setCellValue("Chennai");

            // Automatically resize columns
            for (int i = 0; i < HEADERS.length; i++) {
                sheet.autoSizeColumn(i);

                int width = sheet.getColumnWidth(i);

                sheet.setColumnWidth(
                        i,
                        Math.min(width + 1000, 15000)
                );
            }

            // Keep header visible while scrolling
            sheet.createFreezePane(0, 1);

            // Convert Excel workbook to byte[]
            try (ByteArrayOutputStream output =
                         new ByteArrayOutputStream()) {

                workbook.write(output);

                return output.toByteArray();
            }
        }
    }
}