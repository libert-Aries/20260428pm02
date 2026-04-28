package com.hotel.ordering.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.ordering.common.Result;
import com.hotel.ordering.entity.TableReservation;
import com.hotel.ordering.service.TableReservationService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class TableReservationController {

    @Resource
    private TableReservationService tableReservationService;

    @GetMapping("/user/{userId}")
    public Result<List<TableReservation>> getByUserId(@PathVariable Long userId) {
        List<TableReservation> reservations = tableReservationService.getByUserId(userId);
        return Result.success(reservations);
    }

    @GetMapping
    public Result<List<TableReservation>> list() {
        List<TableReservation> reservations = tableReservationService.listWithDetail();
        return Result.success(reservations);
    }

    @GetMapping("/page")
    public Result<Page<TableReservation>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer status) {
        Page<TableReservation> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<TableReservation> queryWrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            queryWrapper.eq(TableReservation::getUserId, userId);
        }
        if (status != null) {
            queryWrapper.eq(TableReservation::getStatus, status);
        }
        queryWrapper.orderByDesc(TableReservation::getCreateTime);
        Page<TableReservation> result = tableReservationService.page(page, queryWrapper);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<TableReservation> getById(@PathVariable Long id) {
        TableReservation reservation = tableReservationService.getByIdWithDetail(id);
        if (reservation == null) {
            return Result.error("预订不存在");
        }
        return Result.success(reservation);
    }

    @PostMapping
    public Result<TableReservation> create(@RequestBody TableReservation reservation) {
        TableReservation createdReservation = tableReservationService.createReservation(reservation);
        if (createdReservation != null) {
            return Result.success("预订成功", createdReservation);
        }
        return Result.error("预订失败，桌位可能已被预订");
    }

    @PutMapping("/{id}/status")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = tableReservationService.updateReservationStatus(id, status);
        if (success) {
            return Result.success("状态更新成功", true);
        }
        return Result.error("状态更新失败");
    }

    @PostMapping("/{id}/cancel")
    public Result<Boolean> cancel(@PathVariable Long id) {
        boolean success = tableReservationService.cancelReservation(id);
        if (success) {
            return Result.success("取消成功", true);
        }
        return Result.error("取消失败");
    }
}