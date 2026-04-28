package com.hotel.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.entity.RestaurantTable;
import com.hotel.mapper.RestaurantTableMapper;
import com.hotel.service.RestaurantTableService;
import org.springframework.stereotype.Service;

@Service
public class RestaurantTableServiceImpl extends ServiceImpl<RestaurantTableMapper, RestaurantTable> implements RestaurantTableService {

    @Override
    public Page<RestaurantTable> getTablePage(Integer pageNum, Integer pageSize, String status) {
        Page<RestaurantTable> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<RestaurantTable> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(RestaurantTable::getStatus, status);
        }
        wrapper.orderByAsc(RestaurantTable::getTableName);
        return this.page(page, wrapper);
    }
}
