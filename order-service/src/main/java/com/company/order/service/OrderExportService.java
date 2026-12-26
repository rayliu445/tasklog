package com.company.order.service;

import com.alibaba.excel.EasyExcel;
import com.company.order.dto.OrderQueryDTO;
import com.company.order.excel.OrderExcelRow;
import com.company.tasklog.core.ProgressReporter;
import com.company.tasklog.core.TaskEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrderExportService {

    private final TaskEventPublisher taskEventPublisher;
    private final ProgressReporter progressReporter;

    public OrderExportService(TaskEventPublisher taskEventPublisher, ProgressReporter progressReporter) {
        this.taskEventPublisher = taskEventPublisher;
        this.progressReporter = progressReporter;
    }

    @Async("exportTaskExecutor")
    public void doExport(String taskNo, OrderQueryDTO query) {
        long startTime = System.currentTimeMillis();
        File tempFile = null;
        try {
            taskEventPublisher.publishStarted(taskNo, "ORDER_EXPORT");
            progressReporter.report(taskNo, 10);

            int totalRows = query == null || query.getLimit() == null ? 100 : Math.max(1, query.getLimit());
            List<OrderExcelRow> rows = new ArrayList<>(totalRows);
            for (int i = 1; i <= totalRows; i++) {
                OrderExcelRow row = new OrderExcelRow();
                row.setOrderId((long) i);
                row.setOrderNo("ORD" + String.format("%06d", i));
                row.setAmount(ThreadLocalRandom.current().nextDouble(10, 1000));
                row.setStatus(query == null || query.getStatus() == null ? "PAID" : query.getStatus());
                rows.add(row);
                if (i % Math.max(1, totalRows / 10) == 0) {
                    progressReporter.report(taskNo, 10 + (i * 80 / totalRows));
                }
            }

            tempFile = File.createTempFile("order-export-", ".xlsx");
            EasyExcel.write(tempFile, OrderExcelRow.class).sheet("orders").doWrite(rows);
            progressReporter.report(taskNo, 95);

            taskEventPublisher.publishCompleted(taskNo, "ORDER_EXPORT", tempFile, totalRows, startTime);
            progressReporter.report(taskNo, 100);
        } catch (Exception e) {
            taskEventPublisher.publishFailed(taskNo, "ORDER_EXPORT", e, startTime);
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
        }
    }
}
