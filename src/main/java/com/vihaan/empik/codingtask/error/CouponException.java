package com.vihaan.empik.codingtask.error;

import lombok.Getter;

@Getter
public abstract class CouponException extends RuntimeException {

    private final String apiMessage;

    protected CouponException(String technicalMessage, String apiMessage) {
        super(technicalMessage);
        this.apiMessage = apiMessage;
    }
}
