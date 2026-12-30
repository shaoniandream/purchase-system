package com.example.purchasesystem.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductStockMapper {
    @Update("""
            UPDATE product_stock
            SET stock = stock - #{quantity}
            WHERE product_name = #{productName}
            AND stock >= #{quantity}
            """)
    int deductStock(@Param("productName") String productName, @Param("quantity") Integer quantity);

    @Select("""
            SELECT stock
            FROM product_stock
            WHERE product_name = #{productName}
            """)
    Integer getStock(@Param("productName") String productName);
}
