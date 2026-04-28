package com.hotel.ordering.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.ordering.common.Result;
import com.hotel.ordering.entity.Table;
import com.hotel.ordering.service.TableService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/tables")
public class TableController {

    @Resource
    private TableService tableService;

    @GetMapping("/available")
    public Result<List<Table>> getAvailableTables() {
        List<Table> availableTables = tableService.getAvailableTables();
        return Result.success(availableTables);
    }

    @GetMapping
    public Result<List<Table>> list() {
        List<Table> tables = tableService.list();
        return Result.success(tables);
    }

    @GetMapping("/page")
    public Result<Page<Table>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        Page<Table> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Table> queryWrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            queryWrapper.eq(Table::getStatus, status);
        }
        queryWrapper.orderByAsc(Table::getTableNumber);
        Page<Table> result = tableService.page(page, queryWrapper);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Table> getById(@PathVariable Long id) {
        Table table = tableService.getById(id);
        if (table == null) {
            return Result.error("桌位不存在");
        }
        return Result.success(table);
    }

    @PostMapping
    public Result<Table> create(@RequestBody Table table) {
        table.setStatus(0);
        boolean success = tableService.save(table);
        if (success) {
            return Result.success("添加成功", table);
        }
        return Result.error("添加失败");
    }

    @PutMapping("/{id}")
    public Result<Table> update(@PathVariable Long id, @RequestBody Table table) {
        table.setId(id);
        boolean success = tableService.updateById(table);
        if (success) {
            return Result.success("更新成功", table);
        }
        return Result.error("更新失败");
    }

    @PutMapping("/{id}/status")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = tableService.updateTableStatus(id, status);
        if (success) {
            return Result.success("状态更新成功", true);
        }
        return Result.error("状态更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = tableService.removeById(id);
        if (success) {
            return Result.success("删除成功", true);
        }
        return Result.error("删除失败");
    }
}