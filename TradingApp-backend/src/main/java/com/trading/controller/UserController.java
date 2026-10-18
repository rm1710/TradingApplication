package com.trading.controller;

import com.trading.entity.ForgotPasswordTokenEntity;
import com.trading.entity.UserEntity;
import com.trading.entity.VerificationCodeEntity;
import com.trading.enums.VerificationType;
import com.trading.models.request.ForgotPasswordTokenRequestModel;
import com.trading.models.request.ResetPasswordRequestModel;
import com.trading.models.response.ApiResponseModel;
import com.trading.models.response.AuthResponseModel;
import com.trading.service.EmailService;
import com.trading.service.ForgotPasswordService;
import com.trading.service.UserService;
import com.trading.service.VerificationCodeService;
import com.trading.utils.OtpUtils;

import lombok.RequiredArgsConstructor;

import static com.trading.enums.VerificationType.EMAIL;
import static org.springframework.http.HttpStatus.ACCEPTED;
import static org.springframework.http.HttpStatus.OK;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

	@Autowired
    private final UserService userService;
	
	@Autowired
	private VerificationCodeService verificationCodeService;
	
	@Autowired
    private final EmailService emailService;
	
	@Autowired
	private ForgotPasswordService forgotPasswordService;

    @GetMapping("/profile")
    public ResponseEntity<UserEntity> getUserProfile(
            @RequestHeader("Authorization") String jwt) throws Exception {

        return new ResponseEntity<>(userService.findUserProfileByJwt(jwt),HttpStatus.OK);
    }

    @PostMapping("/verification/{verificationType}/send-otp")
    public ResponseEntity<String> sendVerificationOtp(
            @RequestHeader("Authorization") String jwt,
            @PathVariable VerificationType verificationType) throws Exception {

        UserEntity user = userService.findUserProfileByJwt(jwt);
        
        VerificationCodeEntity verificationCode=verificationCodeService.getVerificationCodeByUser(user.getId());
        		
        if(verificationCode==null) {
        	verificationCode=verificationCodeService.sendVerificationCode(user,verificationType);
        }
        if(verificationType.equals(EMAIL)) {
        	emailService.sendVerificationOtpEmail(user.getEmail(), verificationCode.getOtp());
        }
        return new ResponseEntity<>("OTP sent successfully",OK);
    }

    @PatchMapping("/enable-two-factor/verify-otp/{otp}")
    public ResponseEntity<UserEntity> enableTwoFactorAuthentication(
    		@PathVariable String otp,
            @RequestHeader("Authorization") String jwt) throws Exception {
    	UserEntity user= userService.findUserProfileByJwt(jwt);
    	
    	VerificationCodeEntity verificationCode= verificationCodeService.getVerificationCodeByUser(user.getId());
    	
    	String sendTo= verificationCode.getVerificationType().equals(EMAIL)?verificationCode.getEmail():verificationCode.getMobile();
    	
    	boolean isVerified= verificationCode.getOtp().equals(otp);
    	
    	if(isVerified) {
    		UserEntity updatedUser=userService.enableTwoFactorAuthentication(verificationCode.getVerificationType(), sendTo, user);
    		
    		verificationCodeService.deleteVerificationCodeById(verificationCode);
    		
    		return new ResponseEntity<>(updatedUser,OK);
    	}
    	
    	throw new Exception("wrong otp inserted");
    }
    
    
    @PostMapping("/reset-password/send-otp")
    public ResponseEntity<AuthResponseModel> sendForgotPasswordOtp(
            @RequestHeader("Authorization") String jwt,
            @RequestBody ForgotPasswordTokenRequestModel req) throws Exception{
    	UserEntity user = userService.findUserByEmail(req.getSendTo());
    	String otp= OtpUtils.generateOTP();
    	UUID uuid = UUID.randomUUID();
    	String id= uuid.toString();
    	
    	ForgotPasswordTokenEntity token = forgotPasswordService.findByUser(id);
    	
    	if(token == null) {
    		token=forgotPasswordService.createToken(user, id, otp,req.getVerificationType(),req.getSendTo());
    	}
    	
    	if(req.getVerificationType().equals(EMAIL)) {
    		emailService.sendVerificationOtpEmail(
    				user.getEmail(),
    				token.getOtp());
    	}
    	
    	AuthResponseModel response= new AuthResponseModel();
    	response.setSession(token.getId());
    	response.setMessage("Password reset otp sent successfully");
    	
    	
        return new ResponseEntity<>(response,OK);
    }
    
    @PatchMapping("/reset-password/verify-otp")
    public ResponseEntity<ApiResponseModel> resetPassword(
    		@RequestParam String id,
    		@RequestBody ResetPasswordRequestModel req,
            @RequestHeader("Authorization") String jwt) throws Exception {
    	
    	ForgotPasswordTokenEntity forgotPasswordToken= forgotPasswordService.findById(id);
    	
    	boolean isVerified= forgotPasswordToken.getOtp().equals(req.getOtp());
    	
    	if(isVerified) {
    		userService.updatePassword(forgotPasswordToken.getUser(), req.getPassword());
    		ApiResponseModel res= new ApiResponseModel();
    		res.setMessage("password update successfully");
    		return new ResponseEntity<>(res,ACCEPTED);
    	}
    	throw new Exception("wrong otp");
    } 
}