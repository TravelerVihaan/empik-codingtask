package com.vihaan.empik.codingtask.util;

import com.vihaan.empik.codingtask.error.ApplicationException;
import com.vihaan.empik.codingtask.error.CouponException;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class JpaTransactionRunner {

    @Transactional(propagation = Propagation.REQUIRED)
    public void runInTransaction(Runnable runnable) {
        runnable.run();
    }

    @Retry(name = "optimistic-locking-retry", fallbackMethod = "retryFallback")
    @Transactional(propagation = Propagation.REQUIRED)
    public void runInTransactionWithRetry(Runnable runnable) {
        runnable.run();
    }

    private void retryFallback(Runnable runnable, Throwable cause) throws Throwable {
        if (!(cause instanceof CouponException)) {
            throw new ApplicationException();
        }
        throw cause;
    }
}