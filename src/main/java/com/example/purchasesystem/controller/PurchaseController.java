package com.example.purchasesystem.controller;

import com.example.purchasesystem.common.PageResult;
import com.example.purchasesystem.common.Result;
import com.example.purchasesystem.dto.PurchaseCreateDTO;
import com.example.purchasesystem.dto.PurchasePageDTO;
import com.example.purchasesystem.dto.PurchaseUpdateDTO;
import com.example.purchasesystem.entity.PurchaseApply;
import com.example.purchasesystem.service.PurchaseService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class PurchaseController {
    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @GetMapping("/api/purchase/count")
    public Integer count() {
        return purchaseService.count();
    }


    @GetMapping("/api/purchase/list")
    public Result<List<PurchaseApply>> findList() {
        return Result.success(purchaseService.findList());
    }

    @GetMapping("/api/purchase/listPage")
    public Result<PageResult<PurchaseApply>> findListPage(PurchasePageDTO dto) {
        return Result.success("查询成功", purchaseService.finListPage(dto));
    }


    @GetMapping("/api/purchase/{id}")
    public Result<PurchaseApply> findById(@PathVariable Long id) {
        return Result.success(purchaseService.findById(id));
    }

    @PostMapping("/api/purchase/create")
    public Result<PurchaseApply> create(
            @Valid @RequestBody PurchaseCreateDTO dto) {
        return Result.success(
                "新增采购申请成功",
                purchaseService.create(dto)
        );
    }

    @PostMapping("/api/purchase/update")
    public Result<PurchaseApply> update(
            @Valid @RequestBody PurchaseUpdateDTO dto) {
        return Result.success(
                "编辑采购申请成功",
                purchaseService.update(dto)
        );
    }

    @DeleteMapping("/api/purchase/{id}")
    public Result<PurchaseApply> delete(@PathVariable Long id) {
        return Result.success(
                "删除成功",
                purchaseService.deleteById(id)
        );
    }


    @PostMapping("/api/purchase/transaction-test")
    public Result<Void> transactionTest(@Valid @RequestBody PurchaseCreateDTO dto) {
        purchaseService.createPurchaseWithStock(dto);
        return Result.success("事务测试成功", null);
    }


}
