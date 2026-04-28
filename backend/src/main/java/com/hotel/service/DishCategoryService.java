package com.hotel.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.entity.DishCategory;

import java.util.List;

public interface DishCategoryService extends IService<DishCategory> {
    List<DishCategory> getEnabledList();
}
