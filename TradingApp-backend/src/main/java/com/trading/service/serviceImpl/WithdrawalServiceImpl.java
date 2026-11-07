package com.trading.service.serviceImpl;

import static com.trading.enums.WithdrawalStatus.PENDING;
import static com.trading.enums.WithdrawalStatus.SUCCESS;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.trading.entity.UserEntity;
import com.trading.entity.WithdrawalEntity;
import com.trading.repository.WithdrawalRepository;
import com.trading.service.WithdrawalService;

@Service
public class WithdrawalServiceImpl implements WithdrawalService{
	
	@Autowired
	private WithdrawalRepository withdrawalRepository;
	
	@Override
	public WithdrawalEntity requestWithdrawal(Long amount, UserEntity user) {
		WithdrawalEntity withdrawal= new WithdrawalEntity();
		withdrawal.setAmount(amount);
		withdrawal.setUser(user);
		withdrawal.setStatus(PENDING);
		return withdrawalRepository.save(withdrawal);
	}

	@Override
	public WithdrawalEntity proceedWithWithdrawal(Long withdrawalId, boolean accept) throws Exception {
		Optional<WithdrawalEntity> withdrawal= withdrawalRepository.findById(withdrawalId);
		if(withdrawal.isEmpty()) {
			throw new Exception("withdrawal not found");
		}
		
		WithdrawalEntity withdrawal1= withdrawal.get();
		withdrawal1.setDate(LocalDateTime.now());
		
		if(accept) {
			withdrawal1.setStatus(SUCCESS);
		}else {
			withdrawal1.setStatus(PENDING);
		}
		return null;
	}

	@Override
	public List<WithdrawalEntity> getUserWithdrawalHistory(UserEntity user) {
		return withdrawalRepository.findByUserId(user.getId());
	}

	@Override
	public List<WithdrawalEntity> getAllWithdrawalRequest() {
		return withdrawalRepository.findAll();
	}

}
