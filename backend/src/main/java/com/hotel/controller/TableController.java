package com.hotel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageResult;
import com.hotel.common.Result;
import com.hotel.entity.RestaurantTable;
import com.hotel.service.RestaurantTableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/table")
public class TableController {

    @Autowired
    private RestaurantTableService tableService;

    @GetMapping("/list")
    public Result<List<RestaurantTable>> list(@RequestParam(required = false) String status) {
        List<RestaurantTable> tables;
        if (status != null && !status.isEmpty()) {
            tables = tableService.lambdaQuery()
                    .eq(RestaurantTable::getStatus, status)
                    .orderByAsc(RestaurantTable::getTableName)
                    .list();
        } else {
            tables = tableService.lambdaQuery()
                    .orderByAsc(RestaurantTable::getTableName)
                    .list();
        }
        return Result.success(tables);
    }

    @GetMapping("/page")
    public Result<PageResult<RestaurantTable>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status) {
        Page<RestaurantTable> page = tableService.getTablePage(pageNum, pageSize, status);
        PageResult<RestaurantTable> result = new PageResult<>(page.getTotal(), page.getRecords());
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<RestaurantTable> getById(@PathVariable Long id) {
        RestaurantTable table = tableService.getById(id);
        if (table == null) {
            return Result.error("餐桌不存在");
        }
        return Result.success(table);
    }

    @PostMapping
    public Result<RestaurantTable> add(@RequestBody RestaurantTable table) {
        table.setStatus("available");
        tableService.save(table);
        return Result.success(table);
    }

    @PutMapping("/{id}")
    public Result<RestaurantTable> update(@PathVariable Long id, @RequestBody RestaurantTable table) {
        table.setId(id);
        tableService.updateById(table);
        return Result.success(table);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        RestaurantTable table = tableService.getById(id);
        if (table == null) {
            return Result.error("餐桌不存在");
        }
        if ("reserved".equals(table.getStatus()) || "occupied".equals(table.getStatus())) {
            return Result.error("该餐桌正在使用中，无法删除");
        }
        tableService.removeById(id);
        return Result.success(true);
    }
}
