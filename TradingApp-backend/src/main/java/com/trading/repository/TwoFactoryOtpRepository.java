package com.trading.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.trading.entity.TwoFactorOTPEntity;

@Repository
public interface TwoFactoryOtpRepository extends JpaRepository<TwoFactorOTPEntity, String> {

	TwoFactorOTPEntity findByUserId(Long userId);

}