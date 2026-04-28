package com.hotel.ordering.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.ordering.entity.Table;
import com.hotel.ordering.entity.TableReservation;
import com.hotel.ordering.mapper.TableMapper;
import com.hotel.ordering.mapper.TableReservationMapper;
import com.hotel.ordering.service.TableReservationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service
public class TableReservationServiceImpl extends ServiceImpl<TableReservationMapper, TableReservation> implements TableReservationService {

    @Resource
    private TableMapper tableMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TableReservation createReservation(TableReservation reservation) {
        String reservationNo = "RES" + IdUtil.getSnowflakeNextIdStr();
        reservation.setReservationNo(reservationNo);
        reservation.setStatus(0);

        Table table = tableMapper.selectById(reservation.getTableId());
        if (table == null || table.getStatus() != 0) {
            return null;
        }

        table.setStatus(1);
        tableMapper.updateById(table);

        save(reservation);
        return reservation;
    }

    @Override
    public List<TableReservation> getByUserId(Long userId) {
        return baseMapper.getByUserIdWithDetail(userId);
    }

    @Override
    public List<TableReservation> listWithDetail() {
        return baseMapper.listWithDetail();
    }

    @Override
    public TableReservation getByIdWithDetail(Long id) {
        return baseMapper.getByIdWithDetail(id);
    }

    @Override
    public boolean updateReservationStatus(Long reservationId, Integer status) {
        TableReservation reservation = getById(reservationId);
        if (reservation == null) {
            return false;
        }
        reservation.setStatus(status);
        return updateById(reservation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelReservation(Long reservationId) {
        TableReservation reservation = getById(reservationId);
        if (reservation == null) {
            return false;
        }
        if (reservation.getStatus() == 2 || reservation.getStatus() == 3) {
            return false;
        }
        reservation.setStatus(3);
        updateById(reservation);

        Table table = tableMapper.selectById(reservation.getTableId());
        if (table != null) {
            table.setStatus(0);
            tableMapper.updateById(table);
        }

        return true;
    }
}