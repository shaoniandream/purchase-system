package com.example.purchasesystem.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PurchasePageDTO {
    private Integer pageNum = 1;

    private Integer pageSize = 10;

    private String productName;

    private String applicant;

    private String status;
}
