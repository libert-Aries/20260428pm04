package com.hotel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.entity.RestaurantTable;

public interface RestaurantTableService extends IService<RestaurantTable> {
    Page<RestaurantTable> getTablePage(Integer pageNum, Integer pageSize, String status);
}
