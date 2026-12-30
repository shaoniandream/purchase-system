package com.example.purchasesystem.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PurchaseUpdateDTO {

    @NotNull(message = "id不能为空")
    private Long id;

    @NotBlank(message = "商品名称不能为空")
    private String productName;

    @NotNull(message = "采购数量不能为空")
    @Min(value = 1, message = "采购数量必须大于0")
    private Integer quantity;

    private String specification;

    @NotBlank(message = "申请人不能为空")
    private String applicant;

    // 可选：不传则保持原状态不变
    private String status;
}
