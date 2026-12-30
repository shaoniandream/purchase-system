package com.example.purchasesystem.mapper;

import com.example.purchasesystem.entity.PurchaseApply;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PurchaseMapper {

    @Select("SELECT COUNT(*) FROM purchase_apply")
    Integer count();

    @Select("""
            SELECT
                id,
                product_name,
                quantity,
                specification,
                applicant,
                status,
                created_at
            FROM purchase_apply
            ORDER BY id DESC
            """)
    List<PurchaseApply> findList();

    @Select("""
            SELECT
                id,
                product_name,
                quantity,
                specification,
                applicant,
                status,
                created_at
            FROM purchase_apply
            WHERE id = #{id}
            """)
    PurchaseApply findById(@Param("id") Long id);


    @Insert("""
            INSERT INTO purchase_apply
            (product_name, quantity, specification, applicant, status)
            VALUES
            (#{productName}, #{quantity}, #{specification}, #{applicant}, #{status})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PurchaseApply purchaseApply);


    @Update("""
            UPDATE purchase_apply
            SET
                product_name = #{productName},
                quantity = #{quantity},
                specification = #{specification},
                applicant = #{applicant},
                status = #{status}
            WHERE id = #{id}
            """)
    int update(PurchaseApply purchaseApply);

    @Delete("""
            DELETE FROM purchase_apply
            WHERE id = #{id}
            """)
    int deleteById(@Param("id") Long id);


    Long countByCondition(
            @Param("productName") String productName,
            @Param("applicant") String applicant,
            @Param("status") String status
    );

    List<PurchaseApply> selectPage(
            @Param("productName") String productName,
            @Param("applicant") String applicant,
            @Param("status") String status,
            @Param("pageSize") Integer pageSize,
            @Param("offset") Integer offset
    );
}