package com.hotel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.entity.Dish;

import java.util.List;

public interface DishService extends IService<Dish> {
    Page<Dish> getDishPage(Integer pageNum, Integer pageSize, Long categoryId, String dishName, Integer status);

    List<Dish> getFeaturedDishes();

    List<Dish> getDishesByCategory(Long categoryId);

    List<Dish> getNonPopularDishes();

    boolean deleteNonPopularDish(Long id);
}
