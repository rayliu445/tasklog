package com.company.order.controller;

import com.company.order.dto.OrderQueryDTO;
import com.company.order.service.OrderExportService;
import com.company.tasklog.core.TaskEventPublisher;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final TaskEventPublisher taskEventPublisher;
    private final OrderExportService orderExportService;

    public OrderController(TaskEventPublisher taskEventPublisher, OrderExportService orderExportService) {
        this.taskEventPublisher = taskEventPublisher;
        this.orderExportService = orderExportService;
    }

    @PostMapping("/export")
    public Map<String, String> export(@RequestBody(required = false) OrderQueryDTO query,
                                     @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (query == null) {
            query = new OrderQueryDTO();
        }
        Map<String, Object> params = new HashMap<>();
        params.put("status", query.getStatus());
        params.put("startDate", query.getStartDate());
        params.put("endDate", query.getEndDate());
        params.put("limit", query.getLimit());

        String taskNo = taskEventPublisher.initTask("ORDER_EXPORT", "订单导出.xlsx", params);
        orderExportService.doExport(taskNo, query);
        return Map.of("taskNo", taskNo);
    }
}
