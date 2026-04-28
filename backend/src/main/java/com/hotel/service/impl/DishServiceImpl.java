package com.hotel.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.entity.Dish;
import com.hotel.mapper.DishMapper;
import com.hotel.service.DishService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DishServiceImpl extends ServiceImpl<DishMapper, Dish> implements DishService {

    @Override
    public Page<Dish> getDishPage(Integer pageNum, Integer pageSize, Long categoryId, String dishName, Integer status) {
        Page<Dish> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<>();
        if (categoryId != null) {
            wrapper.eq(Dish::getCategoryId, categoryId);
        }
        if (StrUtil.isNotBlank(dishName)) {
            wrapper.like(Dish::getDishName, dishName);
        }
        if (status != null) {
            wrapper.eq(Dish::getStatus, status);
        }
        wrapper.orderByAsc(Dish::getSort).orderByDesc(Dish::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public List<Dish> getFeaturedDishes() {
        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dish::getIsFeatured, 1);
        wrapper.eq(Dish::getStatus, 1);
        wrapper.orderByAsc(Dish::getSort);
        return this.list(wrapper);
    }

    @Override
    public List<Dish> getDishesByCategory(Long categoryId) {
        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dish::getCategoryId, categoryId);
        wrapper.eq(Dish::getStatus, 1);
        wrapper.orderByAsc(Dish::getSort);
        return this.list(wrapper);
    }

    @Override
    public List<Dish> getNonPopularDishes() {
        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dish::getIsPopular, 0);
        wrapper.eq(Dish::getStatus, 1);
        return this.list(wrapper);
    }

    @Override
    public boolean deleteNonPopularDish(Long id) {
        Dish dish = this.getById(id);
        if (dish != null && dish.getIsPopular() == 0) {
            dish.setStatus(0);
            dish.setDeleted(1);
            return this.updateById(dish);
        }
        return false;
    }
}
