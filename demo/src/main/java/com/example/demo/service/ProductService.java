package com.example.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.Product;

import java.util.List;

/**
 * 商品服务接口
 * 
 * @author 开发团队
 * @since 2025-09-25
 */
public interface ProductService extends IService<Product> {

    /**
     * 根据商品编码查询商品
     */
    Product findByProductCode(String productCode);

    /**
     * 根据分类ID查询商品列表
     */
    List<Product> findByCategoryId(Integer categoryId);

    /**
     * 根据商品名称模糊查询
     */
    List<Product> findByProductNameLike(String productName);
}
