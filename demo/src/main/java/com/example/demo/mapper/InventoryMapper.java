package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 库存Mapper接口
 * 
 * @author 开发团队
 * @since 2025-09-25
 */
@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {

    /**
     * 根据仓库ID查询库存列表
     */
    @Select("SELECT * FROM inventory WHERE warehouse_id = #{warehouseId}")
    List<Inventory> findByWarehouseId(@Param("warehouseId") Integer warehouseId);

    /**
     * 根据商品ID查询库存列表
     */
    @Select("SELECT * FROM inventory WHERE product_id = #{productId}")
    List<Inventory> findByProductId(@Param("productId") Integer productId);

    /**
     * 查询库存总量
     */
    @Select("SELECT SUM(quantity) FROM inventory WHERE product_id = #{productId}")
    Integer getTotalQuantityByProductId(@Param("productId") Integer productId);

    /**
     * 查询可用库存总量
     */
    @Select("SELECT SUM(available_quantity) FROM inventory WHERE product_id = #{productId}")
    Integer getAvailableQuantityByProductId(@Param("productId") Integer productId);
}
