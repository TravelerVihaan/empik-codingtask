package com.vihaan.empik.codingtask.api.mapper;

import com.vihaan.empik.codingtask.api.dto.CouponCreateResponse;
import com.vihaan.empik.codingtask.coupon.dao.Coupon;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CouponMapper {

    CouponCreateResponse toCreateResponse(Coupon coupon);
}

