package com.hotel.ordering.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.ordering.entity.Table;

import java.util.List;

public interface TableService extends IService<Table> {

    List<Table> getAvailableTables();

    boolean updateTableStatus(Long tableId, Integer status);
}