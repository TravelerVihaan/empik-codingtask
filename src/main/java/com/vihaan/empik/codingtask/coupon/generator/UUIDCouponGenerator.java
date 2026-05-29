package com.vihaan.empik.codingtask.coupon.generator;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Qualifier("uuidCouponGenerator")
public class UUIDCouponGenerator implements CouponGenerator {

    @Override
    public String generate() {
        return UUID.randomUUID().toString().replace("-","");
    }
}
