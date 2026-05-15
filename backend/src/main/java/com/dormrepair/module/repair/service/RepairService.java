package com.dormrepair.module.repair.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dormrepair.module.repair.entity.RepairRequest;
import java.util.List;
import java.util.Map;

public interface RepairService {
    Page<RepairRequest> page(int page, int size, Long studentId, String status);
    RepairRequest getById(Long id);
    RepairRequest submit(RepairRequest request, List<String> images);
    RepairRequest cancel(Long id, Long studentId);
    RepairRequest rate(Long id, Integer rating, String feedback);
    List<Map<String, Object>> getImages(Long requestId);
}
