package com.hotel.ordering.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.ordering.entity.Table;
import com.hotel.ordering.mapper.TableMapper;
import com.hotel.ordering.service.TableService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TableServiceImpl extends ServiceImpl<TableMapper, Table> implements TableService {

    @Override
    public List<Table> getAvailableTables() {
        LambdaQueryWrapper<Table> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Table::getStatus, 0);
        return list(queryWrapper);
    }

    @Override
    public boolean updateTableStatus(Long tableId, Integer status) {
        Table table = getById(tableId);
        if (table == null) {
            return false;
        }
        table.setStatus(status);
        return updateById(table);
    }
}