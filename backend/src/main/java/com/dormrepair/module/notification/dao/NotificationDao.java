package com.dormrepair.module.notification.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dormrepair.module.notification.entity.Notification;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface NotificationDao extends BaseMapper<Notification> {
}
