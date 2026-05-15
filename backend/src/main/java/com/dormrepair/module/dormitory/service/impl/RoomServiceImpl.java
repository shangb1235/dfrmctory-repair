package com.dormrepair.module.dormitory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dormrepair.common.exception.BusinessException;
import com.dormrepair.module.dormitory.dao.BedDao;
import com.dormrepair.module.dormitory.dao.RoomDao;
import com.dormrepair.module.dormitory.entity.Bed;
import com.dormrepair.module.dormitory.entity.Room;
import com.dormrepair.module.dormitory.service.RoomService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RoomServiceImpl implements RoomService {

    private final RoomDao roomDao;
    private final BedDao bedDao;

    public RoomServiceImpl(RoomDao roomDao, BedDao bedDao) {
        this.roomDao = roomDao;
        this.bedDao = bedDao;
    }

    @Override
    public Page<Room> page(int page, int size, Long buildingId) {
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        if (buildingId != null) {
            wrapper.eq(Room::getBuildingId, buildingId);
        }
        wrapper.orderByAsc(Room::getRoomNumber);
        return roomDao.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public Room getById(Long id) {
        Room room = roomDao.selectById(id);
        if (room == null) {
            throw new BusinessException("房间不存在");
        }
        return room;
    }

    @Override
    public Room create(Room room) {
        room.setOccupied(0);
        roomDao.insert(room);
        // 根据 capacity 自动生成床位
        for (int i = 1; i <= room.getCapacity(); i++) {
            Bed bed = new Bed();
            bed.setRoomId(room.getId());
            bed.setBedNumber(String.valueOf(i));
            bed.setStatus(1);
            bedDao.insert(bed);
        }
        return room;
    }

    @Override
    public Room update(Room room) {
        getById(room.getId());
        roomDao.updateById(room);
        return room;
    }

    @Override
    public void delete(Long id) {
        Room room = getById(id);
        if (room.getOccupied() > 0) {
            throw new BusinessException("房间内还有学生入住，无法删除");
        }
        bedDao.delete(new LambdaQueryWrapper<Bed>().eq(Bed::getRoomId, id));
        roomDao.deleteById(id);
    }

    @Override
    public List<Bed> getBeds(Long roomId) {
        return bedDao.selectList(new LambdaQueryWrapper<Bed>()
                .eq(Bed::getRoomId, roomId)
                .orderByAsc(Bed::getBedNumber));
    }

    @Override
    @Transactional
    public void assignBed(Long bedId, Long studentId) {
        Bed bed = bedDao.selectById(bedId);
        if (bed == null) {
            throw new BusinessException("床位不存在");
        }
        if (bed.getStatus() != 1) {
            throw new BusinessException("床位不可分配");
        }
        bed.setStudentId(studentId);
        bed.setCheckinTime(LocalDateTime.now());
        bed.setStatus(2);
        bedDao.updateById(bed);

        // 更新房间入住人数
        Room room = getById(bed.getRoomId());
        room.setOccupied(room.getOccupied() + 1);
        roomDao.updateById(room);
    }

    @Override
    @Transactional
    public void checkoutBed(Long bedId) {
        Bed bed = bedDao.selectById(bedId);
        if (bed == null || bed.getStatus() != 2) {
            throw new BusinessException("床位无人入住");
        }
        bed.setStudentId(null);
        bed.setCheckinTime(null);
        bed.setStatus(1);
        bedDao.updateById(bed);

        Room room = getById(bed.getRoomId());
        room.setOccupied(Math.max(0, room.getOccupied() - 1));
        roomDao.updateById(room);
    }
}
