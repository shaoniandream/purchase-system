package com.example.purchasesystem.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseApply {

    private Long id;

    private String productName;

    private Integer quantity;

    private String specification;

    private String applicant;

    private String status;

    private LocalDateTime createdAt;
}
