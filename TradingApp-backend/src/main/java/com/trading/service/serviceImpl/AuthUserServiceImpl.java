package com.trading.service.serviceImpl;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.trading.entity.TwoFactorOTPEntity;
import com.trading.entity.UserEntity;
import com.trading.exceptions.EmailAlreadyExistsException;
import com.trading.models.response.AuthResponseModel;
import com.trading.repository.UserRepository;
import com.trading.security.JwtProvider;
import com.trading.service.AuthService;
import com.trading.service.AuthUserService;
import com.trading.service.EmailService;
import com.trading.service.TwoFactorOtpService;
import com.trading.utils.OtpUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthUserServiceImpl implements AuthUserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;
    private final TwoFactorOtpService twoFactorOtpService;
    private final EmailService emailService;

    @Override
    public AuthResponseModel register(UserEntity user) throws Exception {

        UserEntity existingUser = userRepository.findByEmail(user.getEmail());

        if (existingUser != null) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        String rawPassword = user.getPassword();
        user.setPassword(passwordEncoder.encode(rawPassword));

        userRepository.save(user);

        Authentication authentication =
                authService.authenticate(user.getEmail(), rawPassword);

        String jwt = JwtProvider.generateToken(authentication);

        AuthResponseModel response = new AuthResponseModel();
        response.setJwt(jwt);
        response.setStatus(true);
        response.setMessage("Registration Successful");

        return response;
    }

    @Override
    public AuthResponseModel signin(UserEntity user) {

        Authentication authentication = authService.authenticate(user.getEmail(), user.getPassword());

        UserEntity authUser = userRepository.findByEmail(user.getEmail());

        if (authUser == null) {
            throw new IllegalArgumentException("User not found");
        }

        if (authUser.getTwoFactorAuth() != null && authUser.getTwoFactorAuth().isEnabled()) {

            AuthResponseModel response = new AuthResponseModel();

            response.setMessage("Two factor auth is enabled");
            response.setTwoFactorAuthEnabled(true);

            String otp = OtpUtils.generateOTP();

            TwoFactorOTPEntity oldTwoFactorOTP =
                    twoFactorOtpService.findByUserId(authUser.getId());

            if (oldTwoFactorOTP != null) {
                twoFactorOtpService.deleteTwoFactorOtp(oldTwoFactorOTP);
            }

            TwoFactorOTPEntity newTwoFactorOTP = twoFactorOtpService.createTwoFactorOTP(authUser, otp, JwtProvider.generateToken(authentication));

            emailService.sendVerificationOtpEmail(user.getEmail(), otp);

            response.setSession(newTwoFactorOTP.getId());

            return response;
        }

        AuthResponseModel response = new AuthResponseModel();
        response.setJwt(JwtProvider.generateToken(authentication));
        response.setStatus(true);
        response.setMessage("Login Successful");

        return response;
    }

    @Override
    public AuthResponseModel verifyOTP(String otp, String id) throws Exception {

        TwoFactorOTPEntity twoFactorOTP = twoFactorOtpService.findById(id);

        if (twoFactorOTP != null
                && twoFactorOtpService.verifyTwoFactorOtp(twoFactorOTP, otp)) {

            AuthResponseModel response = new AuthResponseModel();

            response.setMessage("Two factor authentication verified");
            response.setTwoFactorAuthEnabled(true);
            response.setJwt(twoFactorOTP.getJwt());

            return response;
        }

        throw new Exception("Invalid OTP");
    }
}