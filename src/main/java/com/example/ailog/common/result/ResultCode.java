package com.example.ailog.common.result;

import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ResultCode {
    SUCCESS(0, "success"),
    PARAM_ERROR(40001, "param error"),
    NOT_FOUND(40004, "resource not found"),
    BIZ_ERROR(50001, "business exception"),
    SYSTEM_ERROR(50000, "system error");

    private final Integer code;
    private final String message;
}
