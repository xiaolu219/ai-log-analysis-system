package com.example.ailog.module.file.service;

import com.example.ailog.module.file.dto.LogFilePageQueryDTO;
import com.example.ailog.module.file.vo.LogFilePageVO;
import com.example.ailog.module.file.vo.LogFileUploadVO;
import com.example.ailog.module.file.vo.LogParseResultVO;
import org.springframework.web.multipart.MultipartFile;

public interface LogFileService {
    LogFileUploadVO upload(MultipartFile file);

    LogFilePageVO pageQuery(LogFilePageQueryDTO queryDTO);

    LogParseResultVO parse(Long id);
}
