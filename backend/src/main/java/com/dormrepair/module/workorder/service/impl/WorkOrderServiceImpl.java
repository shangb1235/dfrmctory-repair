package com.dormrepair.module.workorder.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dormrepair.common.exception.BusinessException;
import com.dormrepair.module.repair.dao.RepairDao;
import com.dormrepair.module.repair.entity.RepairRequest;
import com.dormrepair.module.workorder.dao.WorkOrderDao;
import com.dormrepair.module.workorder.entity.WorkOrder;
import com.dormrepair.module.workorder.service.WorkOrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class WorkOrderServiceImpl implements WorkOrderService {

    private final WorkOrderDao workOrderDao;
    private final RepairDao repairDao;

    public WorkOrderServiceImpl(WorkOrderDao workOrderDao, RepairDao repairDao) {
        this.workOrderDao = workOrderDao;
        this.repairDao = repairDao;
    }

    @Override
    public Page<WorkOrder> page(int page, int size, Long staffId, String status) {
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<>();
        if (staffId != null) {
            wrapper.eq(WorkOrder::getStaffId, staffId);
        }
        wrapper.orderByDesc(WorkOrder::getCreateTime);
        return workOrderDao.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public WorkOrder getByRequestId(Long requestId) {
        return workOrderDao.selectOne(new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getRequestId, requestId));
    }

    @Override
    @Transactional
    public WorkOrder review(Long requestId, Long reviewerId, boolean approved, String comment) {
        RepairRequest request = repairDao.selectById(requestId);
        if (request == null) {
            throw new BusinessException("报修单不存在");
        }
        if (!"PENDING".equals(request.getStatus())) {
            throw new BusinessException("报修单状态不允许审核");
        }

        WorkOrder workOrder = new WorkOrder();
        workOrder.setRequestId(requestId);
        workOrder.setReviewerId(reviewerId);
        workOrder.setReviewTime(LocalDateTime.now());
        workOrder.setReviewComment(comment);
        workOrderDao.insert(workOrder);

        if (approved) {
            request.setStatus("APPROVED");
        } else {
            request.setStatus("REJECTED");
            request.setRejectReason(comment);
        }
        repairDao.updateById(request);
        return workOrder;
    }

    @Override
    @Transactional
    public WorkOrder assign(Long requestId, Long staffId) {
        RepairRequest request = repairDao.selectById(requestId);
        if (request == null || !"APPROVED".equals(request.getStatus())) {
            throw new BusinessException("报修单状态不允许派单");
        }

        WorkOrder workOrder = getByRequestId(requestId);
        if (workOrder == null) {
            throw new BusinessException("工单不存在，请先审核");
        }
        workOrder.setStaffId(staffId);
        workOrder.setAssignTime(LocalDateTime.now());
        workOrderDao.updateById(workOrder);

        request.setStatus("REPAIRING");
        repairDao.updateById(request);
        return workOrder;
    }

    @Override
    @Transactional
    public WorkOrder startWork(Long requestId, Long staffId) {
        RepairRequest request = repairDao.selectById(requestId);
        if (request == null || !"REPAIRING".equals(request.getStatus())) {
            throw new BusinessException("报修单状态不允许开始维修");
        }
        WorkOrder workOrder = getByRequestId(requestId);
        if (!staffId.equals(workOrder.getStaffId())) {
            throw new BusinessException("只有指派的维修工可以开始维修");
        }
        workOrder.setStartTime(LocalDateTime.now());
        workOrderDao.updateById(workOrder);
        return workOrder;
    }

    @Override
    @Transactional
    public WorkOrder finishWork(Long requestId, Long staffId, String repairNotes, String materialsUsed) {
        RepairRequest request = repairDao.selectById(requestId);
        if (request == null || !"REPAIRING".equals(request.getStatus())) {
            throw new BusinessException("报修单状态不允许完工");
        }
        WorkOrder workOrder = getByRequestId(requestId);
        if (!staffId.equals(workOrder.getStaffId())) {
            throw new BusinessException("只有指派的维修工可以完工");
        }
        workOrder.setFinishTime(LocalDateTime.now());
        workOrder.setRepairNotes(repairNotes);
        workOrder.setMaterialsUsed(materialsUsed);
        workOrderDao.updateById(workOrder);

        request.setStatus("WAITING_ACCEPT");
        repairDao.updateById(request);
        return workOrder;
    }

    @Override
    @Transactional
    public WorkOrder accept(Long requestId, Long acceptorId, boolean passed, String comment) {
        RepairRequest request = repairDao.selectById(requestId);
        if (request == null || !"WAITING_ACCEPT".equals(request.getStatus())) {
            throw new BusinessException("报修单状态不允许验收");
        }
        WorkOrder workOrder = getByRequestId(requestId);
        workOrder.setAcceptorId(acceptorId);
        workOrder.setAcceptTime(LocalDateTime.now());
        workOrder.setAcceptResult(passed ? "PASS" : "FAIL");
        workOrder.setAcceptComment(comment);
        workOrderDao.updateById(workOrder);

        if (passed) {
            request.setStatus("COMPLETED");
        } else {
            request.setStatus("REPAIRING"); // 验收不通过，退回维修
        }
        repairDao.updateById(request);
        return workOrder;
    }
}
