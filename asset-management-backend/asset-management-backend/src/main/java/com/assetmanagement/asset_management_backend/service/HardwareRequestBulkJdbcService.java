package com.assetmanagement.asset_management_backend.service;

import com.assetmanagement.asset_management_backend.dto.BulkRequestRow;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class HardwareRequestBulkJdbcService {

    private static final int BATCH_SIZE = 1000;

    private final JdbcTemplate jdbcTemplate;

    public HardwareRequestBulkJdbcService(
            JdbcTemplate jdbcTemplate
    ) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ============================================================
    // JDBC BULK SAVE
    // ============================================================

    @Transactional
    public int saveAll(
            List<BulkRequestRow> rows
    ) {

        // --------------------------------------------------------
        // EMPTY CHECK
        // --------------------------------------------------------

        if (rows == null || rows.isEmpty()) {
            return 0;
        }

        // ========================================================
        // INSERT SQL
        // ========================================================

        String sql = """
                INSERT INTO asset_requests (
                    request_no,
                    request_type,
                    asset_name,
                    asset_code,
                    brand,
                    model,
                    version,
                    category,
                    serial_number,
                    location,
                    submitted_by,
                    assigned_to,
                    asset_status,
                    request_status,
                    created_at,
                    updated_at
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        int saved = 0;

        // ========================================================
        // PROCESS IN BATCHES OF 1000
        // ========================================================

        for (
                int start = 0;
                start < rows.size();
                start += BATCH_SIZE
        ) {

            int end =
                    Math.min(
                            start + BATCH_SIZE,
                            rows.size()
                    );

            List<BulkRequestRow> batch =
                    rows.subList(start, end);

            // ----------------------------------------------------
            // ONE TIMESTAMP FOR THIS BATCH
            // ----------------------------------------------------

            Timestamp now =
                    Timestamp.valueOf(
                            LocalDateTime.now()
                    );

            // ====================================================
            // JDBC BATCH INSERT
            // ====================================================

            jdbcTemplate.batchUpdate(
                    sql,
                    batch,
                    batch.size(),
                    (ps, row) -> {

                        ps.setString(
                                1,
                                clean(row.getRequestNo())
                        );

                        ps.setString(
                                2,
                                clean(row.getRequestType())
                        );

                        ps.setString(
                                3,
                                clean(row.getAssetName())
                        );

                        ps.setString(
                                4,
                                clean(row.getAssetCode())
                        );

                        ps.setString(
                                5,
                                clean(row.getBrand())
                        );

                        ps.setString(
                                6,
                                clean(row.getModel())
                        );

                        ps.setString(
                                7,
                                clean(row.getVersion())
                        );

                        ps.setString(
                                8,
                                clean(row.getCategory())
                        );

                        ps.setString(
                                9,
                                clean(row.getSerialNumber())
                        );

                        ps.setString(
                                10,
                                clean(row.getLocation())
                        );

                        ps.setString(
                                11,
                                clean(row.getSubmittedBy())
                        );

                        ps.setString(
                                12,
                                clean(row.getAssignedTo())
                        );

                        // Default asset status
                        ps.setString(
                                13,
                                "AVAILABLE"
                        );

                        // Default request status
                        ps.setString(
                                14,
                                "PENDING"
                        );

                        ps.setTimestamp(
                                15,
                                now
                        );

                        ps.setTimestamp(
                                16,
                                now
                        );
                    }
            );

            // ----------------------------------------------------
            // COUNT SUCCESSFULLY PROCESSED ROWS
            // ----------------------------------------------------

            saved += batch.size();
        }

        return saved;
    }

    // ============================================================
    // CLEAN STRING
    // ============================================================

    private String clean(
            String value
    ) {

        if (value == null) {
            return null;
        }

        String cleaned =
                value.trim();

        return cleaned.isEmpty()
                ? null
                : cleaned;
    }
}