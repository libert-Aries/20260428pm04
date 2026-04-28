package com.hotel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageResult;
import com.hotel.common.Result;
import com.hotel.entity.Dish;
import com.hotel.entity.DishCategory;
import com.hotel.service.DishCategoryService;
import com.hotel.service.DishService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dish")
public class DishController {

    @Autowired
    private DishService dishService;

    @Autowired
    private DishCategoryService categoryService;

    @GetMapping("/category/list")
    public Result<List<DishCategory>> getCategoryList() {
        List<DishCategory> categories = categoryService.getEnabledList();
        return Result.success(categories);
    }

    @PostMapping("/category")
    public Result<DishCategory> addCategory(@RequestBody DishCategory category) {
        category.setStatus(1);
        categoryService.save(category);
        return Result.success(category);
    }

    @PutMapping("/category/{id}")
    public Result<DishCategory> updateCategory(@PathVariable Long id, @RequestBody DishCategory category) {
        category.setId(id);
        categoryService.updateById(category);
        return Result.success(category);
    }

    @DeleteMapping("/category/{id}")
    public Result<Boolean> deleteCategory(@PathVariable Long id) {
        Long count = dishService.lambdaQuery().eq(Dish::getCategoryId, id).count();
        if (count > 0) {
            return Result.error("该分类下还有菜品，无法删除");
        }
        categoryService.removeById(id);
        return Result.success(true);
    }

    @GetMapping("/page")
    public Result<PageResult<Dish>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String dishName,
            @RequestParam(required = false) Integer status) {
        Page<Dish> page = dishService.getDishPage(pageNum, pageSize, categoryId, dishName, status);
        PageResult<Dish> result = new PageResult<>(page.getTotal(), page.getRecords());
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result<List<Dish>> list(@RequestParam(required = false) Long categoryId) {
        List<Dish> dishes;
        if (categoryId != null) {
            dishes = dishService.getDishesByCategory(categoryId);
        } else {
            dishes = dishService.lambdaQuery()
                    .eq(Dish::getStatus, 1)
                    .orderByAsc(Dish::getSort)
                    .list();
        }
        return Result.success(dishes);
    }

    @GetMapping("/featured")
    public Result<List<Dish>> getFeaturedDishes() {
        List<Dish> dishes = dishService.getFeaturedDishes();
        return Result.success(dishes);
    }

    @GetMapping("/non-popular")
    public Result<List<Dish>> getNonPopularDishes() {
        List<Dish> dishes = dishService.getNonPopularDishes();
        return Result.success(dishes);
    }

    @GetMapping("/{id}")
    public Result<Dish> getById(@PathVariable Long id) {
        Dish dish = dishService.getById(id);
        if (dish == null) {
            return Result.error("菜品不存在");
        }
        return Result.success(dish);
    }

    @PostMapping
    public Result<Dish> add(@RequestBody Dish dish) {
        dish.setStatus(1);
        dishService.save(dish);
        return Result.success(dish);
    }

    @PutMapping("/{id}")
    public Result<Dish> update(@PathVariable Long id, @RequestBody Dish dish) {
        dish.setId(id);
        dishService.updateById(dish);
        return Result.success(dish);
    }

    @PutMapping("/{id}/price")
    public Result<Dish> updatePrice(@PathVariable Long id, @RequestBody PriceUpdateRequest request) {
        Dish dish = dishService.getById(id);
        if (dish == null) {
            return Result.error("菜品不存在");
        }
        dish.setPrice(request.getPrice());
        dishService.updateById(dish);
        return Result.success(dish);
    }

    @PutMapping("/{id}/toggle-featured")
    public Result<Dish> toggleFeatured(@PathVariable Long id) {
        Dish dish = dishService.getById(id);
        if (dish == null) {
            return Result.error("菜品不存在");
        }
        dish.setIsFeatured(dish.getIsFeatured() == 1 ? 0 : 1);
        dishService.updateById(dish);
        return Result.success(dish);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        Dish dish = dishService.getById(id);
        if (dish == null) {
            return Result.error("菜品不存在");
        }
        if (dish.getIsPopular() == 1) {
            return Result.error("该菜品为大众口味，无法直接删除，请先标记为非大众口味");
        }
        dish.setStatus(0);
        dishService.updateById(dish);
        dishService.removeById(id);
        return Result.success(true);
    }

    @DeleteMapping("/non-popular/{id}")
    public Result<Boolean> deleteNonPopular(@PathVariable Long id) {
        boolean result = dishService.deleteNonPopularDish(id);
        if (!result) {
            return Result.error("删除失败，可能是菜品不存在或非非大众口味菜品");
        }
        return Result.success(true);
    }

    @lombok.Data
    public static class PriceUpdateRequest {
        private java.math.BigDecimal price;
    }
}
