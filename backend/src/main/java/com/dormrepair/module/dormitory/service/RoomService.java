package com.dormrepair.module.dormitory.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dormrepair.module.dormitory.entity.Bed;
import com.dormrepair.module.dormitory.entity.Room;
import java.util.List;

public interface RoomService {
    Page<Room> page(int page, int size, Long buildingId);
    Room getById(Long id);
    Room create(Room room);
    Room update(Room room);
    void delete(Long id);
    List<Bed> getBeds(Long roomId);
    void assignBed(Long bedId, Long studentId);
    void checkoutBed(Long bedId);
}
