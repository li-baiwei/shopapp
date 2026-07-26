package com.example.shopapp.common;

public enum ResultStatus {
    SUCCESS(200, "操作成功"),
    FAILURE(500, "操作失败");

    private final Integer code;
    private final String message;

    ResultStatus(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
