package com.example.purchasesystem.service;

import com.example.purchasesystem.common.PageResult;
import com.example.purchasesystem.dto.PurchaseCreateDTO;
import com.example.purchasesystem.dto.PurchasePageDTO;
import com.example.purchasesystem.dto.PurchaseUpdateDTO;
import com.example.purchasesystem.entity.PurchaseApply;
import com.example.purchasesystem.exception.BusinessException;
import com.example.purchasesystem.mapper.PurchaseMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PurchaseService {

    private final PurchaseMapper purchaseMapper;

    public PurchaseService(PurchaseMapper purchaseMapper) {
        this.purchaseMapper = purchaseMapper;
    }

    public Integer count() {
        return purchaseMapper.count();
    }

    public List<PurchaseApply> findList() {
        return purchaseMapper.findList();
    }

    public PurchaseApply findById(Long id) {
        return purchaseMapper.findById(id);
    }

    public PurchaseApply create(PurchaseCreateDTO dto) {

        PurchaseApply purchaseApply = new PurchaseApply();

        purchaseApply.setProductName(dto.getProductName());
        purchaseApply.setQuantity(dto.getQuantity());
        purchaseApply.setSpecification(dto.getSpecification());
        purchaseApply.setApplicant(dto.getApplicant());

        // 后端控制初始状态
        purchaseApply.setStatus("PENDING");

        int rows = purchaseMapper.insert(purchaseApply);

        if (rows != 1) {
            throw new BusinessException("新增采购申请失败");
        }

        return purchaseApply;
    }


    public PurchaseApply update(PurchaseUpdateDTO dto) {
        PurchaseApply purchaseApply = purchaseMapper.findById(dto.getId());

        if (purchaseApply == null) {
            throw new BusinessException(404, "采购申请不存在，id=" + dto.getId());
        }

        purchaseApply.setProductName(dto.getProductName());
        purchaseApply.setQuantity(dto.getQuantity());
        purchaseApply.setSpecification(dto.getSpecification());
        purchaseApply.setApplicant(dto.getApplicant());

        // 没传 status 时保持原状态不变
        if (dto.getStatus() != null && !dto.getStatus().isBlank()) {
            purchaseApply.setStatus(dto.getStatus());
        }

        int rows = purchaseMapper.update(purchaseApply);

        if (rows != 1) {
            throw new BusinessException("修改采购申请失败");
        }
        return purchaseApply;
    }

    public PurchaseApply deleteById(Long id) {
        PurchaseApply purchaseApply = purchaseMapper.findById(id);

        if (purchaseApply == null) {
            throw new BusinessException(404, "采购申请不存在，id=" + id);
        }

        int rows = purchaseMapper.deleteById(id);

        if (rows != 1) {
            throw new BusinessException("删除采购申请失败");
        }
        return purchaseApply;
    }

    public PageResult<PurchaseApply> finListPage(PurchasePageDTO dto) {

        Integer pageNum = dto.getPageNum();
        Integer pageSize = dto.getPageSize();

        if (pageNum == null || pageNum < 1) {
            throw new BusinessException(400, "页码必须大于0");
        }
        if (pageSize == null || pageSize < 1 || pageSize > 100) {
            throw new BusinessException(400, "每页数量必须在1到100之间");
        }
        int offset = (pageNum - 1) * pageSize;

        Long total = purchaseMapper.countByCondition(
                dto.getProductName(),
                dto.getApplicant(),
                dto.getStatus()
        );

        List<PurchaseApply> records = purchaseMapper.selectPage(
                dto.getProductName(),
                dto.getApplicant(),
                dto.getStatus(),
                pageSize,
                offset
        );
        return new PageResult<>(total, pageNum, pageSize, records);
    }
}