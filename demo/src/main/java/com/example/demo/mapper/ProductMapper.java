package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 商品Mapper接口
 * 
 * @author 开发团队
 * @since 2025-09-25
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    /**
     * 根据商品编码查询商品
     */
    @Select("SELECT * FROM products WHERE product_code = #{productCode} AND is_delete = '0'")
    Product findByProductCode(@Param("productCode") String productCode);

    /**
     * 根据分类ID查询商品列表
     */
    @Select("SELECT * FROM products WHERE category_id = #{categoryId} AND is_delete = '0' AND status = '1'")
    List<Product> findByCategoryId(@Param("categoryId") Integer categoryId);

    /**
     * 根据商品名称模糊查询
     */
    @Select("SELECT * FROM products WHERE product_name LIKE CONCAT('%', #{productName}, '%') AND is_delete = '0' AND status = '1'")
    List<Product> findByProductNameLike(@Param("productName") String productName);
}
