package com.vihaan.empik.codingtask.error;

import lombok.Getter;

@Getter
public class ApplicationException extends RuntimeException {

    private final String apiMessage = "Internal Server Error";

    public ApplicationException() {
        super("Unexpected application error");
    }

    public ApplicationException(Throwable cause) {
        super("Unexpected application error", cause);
    }
}
