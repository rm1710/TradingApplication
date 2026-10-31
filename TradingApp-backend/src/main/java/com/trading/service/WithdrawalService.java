package com.trading.service;

import java.util.List;

import com.trading.entity.UserEntity;
import com.trading.entity.WithdrawalEntity;

public interface WithdrawalService {
	WithdrawalEntity requestWithdrawal(Long amount, UserEntity user);
	
	WithdrawalEntity proceedWithWithdrawal(Long withdrawalId, boolean accept) throws Exception;
	
	List<WithdrawalEntity> getUserWithdrawalHistory(UserEntity user);
	
	List<WithdrawalEntity> getAllWithdrawalRequest();
}
