package com.hotel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.entity.DishCategory;
import com.hotel.mapper.DishCategoryMapper;
import com.hotel.service.DishCategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DishCategoryServiceImpl extends ServiceImpl<DishCategoryMapper, DishCategory> implements DishCategoryService {

    @Override
    public List<DishCategory> getEnabledList() {
        LambdaQueryWrapper<DishCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DishCategory::getStatus, 1);
        wrapper.orderByAsc(DishCategory::getSort);
        return this.list(wrapper);
    }
}
