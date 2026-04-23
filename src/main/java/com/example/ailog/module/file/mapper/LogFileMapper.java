package com.example.ailog.module.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.ailog.module.file.entity.LogFile;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LogFileMapper extends BaseMapper<LogFile> {
}
