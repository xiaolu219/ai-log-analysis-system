package com.example.ailog.module.record.service;

import com.example.ailog.module.record.dto.LogRecordQueryDTO;
import com.example.ailog.module.record.vo.LogRecordDetailVO;
import com.example.ailog.module.record.vo.LogRecordPageVO;

public interface LogRecordService {
    LogRecordPageVO query(LogRecordQueryDTO queryDTO);

    LogRecordDetailVO detail(Long id);
}
