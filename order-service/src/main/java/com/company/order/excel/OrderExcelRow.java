package com.company.order.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class OrderExcelRow {
    @ExcelProperty("订单ID")
    private Long orderId;
    @ExcelProperty("订单号")
    private String orderNo;
    @ExcelProperty("金额")
    private Double amount;
    @ExcelProperty("状态")
    private String status;
}
