package com.example.demo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.entity.Product;
import com.example.demo.mapper.ProductMapper;
import com.example.demo.service.ProductService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品服务实现类
 * 
 * @author 开发团队
 * @since 2025-09-25
 */
// 临时禁用 - 依赖数据库
// @Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Override
    public Product findByProductCode(String productCode) {
        return baseMapper.findByProductCode(productCode);
    }

    @Override
    public List<Product> findByCategoryId(Integer categoryId) {
        return baseMapper.findByCategoryId(categoryId);
    }

    @Override
    public List<Product> findByProductNameLike(String productName) {
        return baseMapper.findByProductNameLike(productName);
    }
}
