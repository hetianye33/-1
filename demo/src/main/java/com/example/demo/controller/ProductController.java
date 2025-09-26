package com.example.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.Result;
import com.example.demo.entity.Product;
import com.example.demo.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品控制器
 * 
 * @author 开发团队
 * @since 2025-09-25
 */
// 临时禁用 - 依赖数据库
// @RestController
// @RequestMapping("/product")
@CrossOrigin
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * 获取商品列表（分页）
     */
    @GetMapping("/list")
    public Result<Page<Product>> getProductList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) String productCode,
            @RequestParam(required = false) Integer categoryId) {

        Page<Product> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        
        if (productName != null && !productName.trim().isEmpty()) {
            queryWrapper.like("product_name", productName);
        }
        if (productCode != null && !productCode.trim().isEmpty()) {
            queryWrapper.like("product_code", productCode);
        }
        if (categoryId != null) {
            queryWrapper.eq("category_id", categoryId);
        }
        
        queryWrapper.eq("is_delete", "0");
        queryWrapper.orderByDesc("create_time");

        Page<Product> result = productService.page(page, queryWrapper);
        return Result.success(result);
    }

    /**
     * 根据ID获取商品信息
     */
    @GetMapping("/{id}")
    public Result<Product> getProductById(@PathVariable Integer id) {
        Product product = productService.getById(id);
        if (product != null) {
            return Result.success(product);
        } else {
            return Result.error("商品不存在");
        }
    }

    /**
     * 添加商品
     */
    @PostMapping
    public Result<String> addProduct(@RequestBody Product product) {
        // 检查商品编码是否已存在
        Product existingProduct = productService.findByProductCode(product.getProductCode());
        if (existingProduct != null) {
            return Result.error("商品编码已存在");
        }

        product.setStatus("1"); // 默认启用
        product.setIsDelete("0");
        
        boolean success = productService.save(product);
        if (success) {
            return Result.success("添加成功");
        } else {
            return Result.error("添加失败");
        }
    }

    /**
     * 更新商品信息
     */
    @PutMapping("/{id}")
    public Result<String> updateProduct(@PathVariable Integer id, @RequestBody Product product) {
        Product existingProduct = productService.getById(id);
        if (existingProduct == null) {
            return Result.error("商品不存在");
        }

        // 如果修改了商品编码，检查新编码是否已存在
        if (!existingProduct.getProductCode().equals(product.getProductCode())) {
            Product codeCheck = productService.findByProductCode(product.getProductCode());
            if (codeCheck != null) {
                return Result.error("商品编码已存在");
            }
        }

        product.setProductId(id);
        boolean success = productService.updateById(product);
        if (success) {
            return Result.success("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }

    /**
     * 删除商品（逻辑删除）
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteProduct(@PathVariable Integer id) {
        boolean success = productService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }

    /**
     * 根据分类ID获取商品列表
     */
    @GetMapping("/category/{categoryId}")
    public Result<List<Product>> getProductsByCategory(@PathVariable Integer categoryId) {
        List<Product> products = productService.findByCategoryId(categoryId);
        return Result.success(products);
    }

    /**
     * 搜索商品
     */
    @GetMapping("/search")
    public Result<List<Product>> searchProducts(@RequestParam String keyword) {
        List<Product> products = productService.findByProductNameLike(keyword);
        return Result.success(products);
    }
}
