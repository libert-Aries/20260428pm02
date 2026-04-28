package com.hotel.ordering.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.ordering.entity.TableReservation;

import java.util.List;

public interface TableReservationService extends IService<TableReservation> {

    TableReservation createReservation(TableReservation reservation);

    List<TableReservation> getByUserId(Long userId);

    List<TableReservation> listWithDetail();

    TableReservation getByIdWithDetail(Long id);

    boolean updateReservationStatus(Long reservationId, Integer status);

    boolean cancelReservation(Long reservationId);
}