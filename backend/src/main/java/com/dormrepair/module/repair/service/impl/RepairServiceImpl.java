package com.dormrepair.module.repair.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dormrepair.common.exception.BusinessException;
import com.dormrepair.module.repair.dao.RepairDao;
import com.dormrepair.module.repair.dao.RepairImageDao;
import com.dormrepair.module.repair.entity.RepairImage;
import com.dormrepair.module.repair.entity.RepairRequest;
import com.dormrepair.module.repair.service.RepairService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class RepairServiceImpl implements RepairService {

    private final RepairDao repairDao;
    private final RepairImageDao repairImageDao;

    public RepairServiceImpl(RepairDao repairDao, RepairImageDao repairImageDao) {
        this.repairDao = repairDao;
        this.repairImageDao = repairImageDao;
    }

    @Override
    public Page<RepairRequest> page(int page, int size, Long studentId, String status) {
        LambdaQueryWrapper<RepairRequest> wrapper = new LambdaQueryWrapper<>();
        if (studentId != null) {
            wrapper.eq(RepairRequest::getStudentId, studentId);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(RepairRequest::getStatus, status);
        }
        wrapper.orderByDesc(RepairRequest::getCreateTime);
        return repairDao.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public RepairRequest getById(Long id) {
        RepairRequest request = repairDao.selectById(id);
        if (request == null) {
            throw new BusinessException("报修单不存在");
        }
        return request;
    }

    @Override
    @Transactional
    public RepairRequest submit(RepairRequest request, List<String> images) {
        request.setRequestNo("BX" + DateUtil.format(new Date(), "yyyyMMdd") + RandomUtil.randomNumbers(6));
        request.setStatus("PENDING");
        request.setEmergency(request.getEmergency() != null ? request.getEmergency() : 0);
        repairDao.insert(request);

        if (images != null) {
            for (int i = 0; i < images.size(); i++) {
                RepairImage img = new RepairImage();
                img.setRequestId(request.getId());
                img.setImageUrl(images.get(i));
                img.setSortOrder(i);
                repairImageDao.insert(img);
            }
        }
        return request;
    }

    @Override
    public RepairRequest cancel(Long id, Long studentId) {
        RepairRequest request = getById(id);
        if (!request.getStudentId().equals(studentId)) {
            throw new BusinessException("只能取消自己的报修单");
        }
        if (!"PENDING".equals(request.getStatus())) {
            throw new BusinessException("只有待审核状态的报修单可以取消");
        }
        request.setStatus("CANCELLED");
        repairDao.updateById(request);
        return request;
    }

    @Override
    public RepairRequest rate(Long id, Integer rating, String feedback) {
        RepairRequest request = getById(id);
        if (!"COMPLETED".equals(request.getStatus())) {
            throw new BusinessException("只能评价已完成的报修单");
        }
        request.setRating(rating);
        request.setFeedback(feedback);
        repairDao.updateById(request);
        return request;
    }

    @Override
    public List<Map<String, Object>> getImages(Long requestId) {
        List<RepairImage> images = repairImageDao.selectList(
                new LambdaQueryWrapper<RepairImage>()
                        .eq(RepairImage::getRequestId, requestId)
                        .orderByAsc(RepairImage::getSortOrder));
        List<Map<String, Object>> result = new ArrayList<>();
        for (RepairImage img : images) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", img.getId());
            map.put("url", img.getImageUrl());
            result.add(map);
        }
        return result;
    }
}
