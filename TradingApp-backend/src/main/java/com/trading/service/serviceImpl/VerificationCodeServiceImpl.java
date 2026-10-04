package com.trading.service.serviceImpl;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.trading.entity.UserEntity;
import com.trading.entity.VerificationCodeEntity;
import com.trading.enums.VerificationType;
import com.trading.repository.VerificationCodeRepository;
import com.trading.service.VerificationCodeService;
import com.trading.utils.OtpUtils;

@Service
public class VerificationCodeServiceImpl implements VerificationCodeService {

    @Autowired
    private VerificationCodeRepository verificationCodeRepository;

    @Override
    public VerificationCodeEntity sendVerificationCode(
            UserEntity user,
            VerificationType verificationType) {

        VerificationCodeEntity verificationCode = new VerificationCodeEntity();

        verificationCode.setOtp(OtpUtils.generateOTP());
        verificationCode.setVerificationType(verificationType);
        verificationCode.setUser(user);

        return verificationCodeRepository.save(verificationCode);
    }

    @Override
    public VerificationCodeEntity getVerificationCode(Long id)
            throws Exception {

        Optional<VerificationCodeEntity> verificationCode =
                verificationCodeRepository.findById(id);

        if (verificationCode.isPresent()) {
            return verificationCode.get();
        }

        throw new Exception("Verification code not found");
    }

    @Override
    public VerificationCodeEntity getVerificationCodeByUser(Long userId) {
        return verificationCodeRepository.findByUserId(userId);
    }

    @Override
    public void deleteVerificationCodeById(
            VerificationCodeEntity verificationCode) {

        verificationCodeRepository.delete(verificationCode);
    }
}