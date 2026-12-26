package com.company.order.dto;

import lombok.Data;

@Data
public class OrderQueryDTO {
    private String status;
    private String startDate;
    private String endDate;
    private Integer limit;
}
