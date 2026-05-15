package com.dormrepair.module.workorder.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dormrepair.module.workorder.entity.WorkOrder;

public interface WorkOrderService {
    Page<WorkOrder> page(int page, int size, Long staffId, String status);
    WorkOrder getByRequestId(Long requestId);
    WorkOrder review(Long requestId, Long reviewerId, boolean approved, String comment);
    WorkOrder assign(Long requestId, Long staffId);
    WorkOrder startWork(Long requestId, Long staffId);
    WorkOrder finishWork(Long requestId, Long staffId, String repairNotes, String materialsUsed);
    WorkOrder accept(Long requestId, Long acceptorId, boolean passed, String comment);
}
