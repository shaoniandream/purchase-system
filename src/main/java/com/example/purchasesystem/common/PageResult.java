package com.example.purchasesystem.common;

import lombok.Getter;

import java.util.List;

@Getter
public class PageResult<T> {
    private Long total;

    private Integer pageNum;

    private Integer pageSize;

    private List<T> records;

    public PageResult(Long total, Integer pageNum,
                      Integer pageSize, List<T> records) {
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.records = records;
    }


}
