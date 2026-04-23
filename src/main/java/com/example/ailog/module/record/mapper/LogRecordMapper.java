package com.example.ailog.module.record.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.ailog.module.record.entity.LogRecord;
import com.example.ailog.module.record.vo.ExceptionTopVO;
import com.example.ailog.module.record.vo.LogLevelStatVO;
import com.example.ailog.module.record.vo.LogSummaryVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LogRecordMapper extends BaseMapper<LogRecord> {

    @Select("""
            SELECT log_level AS logLevel, COUNT(*) AS count
            FROM t_log_record
            WHERE file_id = #{fileId}
            GROUP BY log_level
            ORDER BY count DESC
            """)
    List<LogLevelStatVO> selectLevelStatsByFileId(@Param("fileId") Long fileId);

    @Select("""
            SELECT exception_type AS exceptionType, COUNT(*) AS count
            FROM t_log_record
            WHERE file_id = #{fileId}
              AND exception_type IS NOT NULL
              AND exception_type <> ''
            GROUP BY exception_type
            ORDER BY count DESC
            LIMIT #{topN}
            """)
    List<ExceptionTopVO> selectExceptionTopByFileId(@Param("fileId") Long fileId, @Param("topN") Integer topN);

    @Select("""
            SELECT
                COUNT(*) AS totalCount,
                SUM(CASE WHEN log_level = 'INFO' THEN 1 ELSE 0 END) AS infoCount,
                SUM(CASE WHEN log_level = 'WARN' THEN 1 ELSE 0 END) AS warnCount,
                SUM(CASE WHEN log_level = 'ERROR' THEN 1 ELSE 0 END) AS errorCount
            FROM t_log_record
            WHERE file_id = #{fileId}
            """)
    LogSummaryVO selectSummaryByFileId(@Param("fileId") Long fileId);
}
