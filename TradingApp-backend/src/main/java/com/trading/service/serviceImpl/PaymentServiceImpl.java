package com.trading.service.serviceImpl;


import java.math.BigDecimal;
import java.time.Instant;

import static com.trading.enums.PaymentMethod.PAYU;
import static com.trading.enums.PaymentMethod.RAZORPAY;
import static com.trading.enums.PaymentOrderStatus.FAILED;
import static com.trading.enums.PaymentOrderStatus.PENDING;
import static com.trading.enums.PaymentOrderStatus.SUCCESS;
import static org.springframework.http.MediaType.APPLICATION_FORM_URLENCODED;
import static org.springframework.http.MediaType.APPLICATION_JSON;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import tools.jackson.databind.JsonNode;
import com.razorpay.Payment;
import com.razorpay.PaymentLink;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.trading.entity.PaymentOrderEntity;
import com.trading.entity.UserEntity;
import com.trading.enums.PaymentMethod;
import com.trading.models.response.PaymentResponse;
import com.trading.repository.PaymentOrderRepository;
import com.trading.service.PaymentService;

@Service
public class PaymentServiceImpl implements PaymentService {

	private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);

	private static final String CURRENCY = "INR";
	private static final long PAISE_MULTIPLIER = 100L;

	private final PaymentOrderRepository paymentOrderRepository;
	private final RestClient restClient;

	@Value("${spring.razorpay.api.key}")
	private String apiKey;

	@Value("${spring.razorpay.api.secret}")
	private String razorPaySecretKey;

	@Value("${spring.payu.client.id}")
	private String payuClientId;

	@Value("${spring.payu.client.secret}")
	private String payuClientSecret;

	@Value("${spring.payu.merchant.id}")
	private String payuMerchantId;

	@Value("${spring.payu.auth-base-url}")
	private String payuAuthBaseUrl;

	@Value("${spring.payu.payment-base-url}")
	private String payuPaymentBaseUrl;

	@Value("${spring.payu.scope}")
	private String payuScope;

	@Value("${spring.app.frontend-url}")
	private String frontendUrl;

	private volatile String accessToken;
	private volatile Instant tokenExpiry;

	public PaymentServiceImpl(PaymentOrderRepository paymentOrderRepository) {
		this.paymentOrderRepository = paymentOrderRepository;
		this.restClient = RestClient.builder().build();
	}

	@Override
	@Transactional
	public PaymentOrderEntity createOrder(UserEntity user, Long amount, PaymentMethod paymentMethod) {

		validateAmount(amount);

		if (user == null || paymentMethod == null) {
			throw new IllegalArgumentException("User and payment method are required");
		}

		PaymentOrderEntity paymentOrder = new PaymentOrderEntity();

		paymentOrder.setUser(user);
		paymentOrder.setAmount(amount);
		paymentOrder.setPaymentMethod(paymentMethod);
		paymentOrder.setStatus(PENDING);

		return paymentOrderRepository.save(paymentOrder);
	}

	@Override
	@Transactional(readOnly = true)
	public PaymentOrderEntity getpaymentOrderById(Long id) throws Exception {
		if (id == null) {
			throw new IllegalArgumentException("Payment order ID is required");
		}
		return paymentOrderRepository.findById(id).orElseThrow(() -> new Exception("Payment order not found"));
	}

	@Override
	@Transactional
	public Boolean ProceedPaymentOrder(PaymentOrderEntity paymentOrder, String paymentId) throws Exception {

		if (paymentOrder == null || !StringUtils.hasText(paymentId)) {
			throw new IllegalArgumentException("Payment order and payment ID are required");
		}

		if (!PENDING.equals(paymentOrder.getStatus())) {
			return SUCCESS.equals(paymentOrder.getStatus());
		}

		boolean isPaymentSuccessful;

		try {

			if (RAZORPAY.equals(paymentOrder.getPaymentMethod())) {
				isPaymentSuccessful = verifyRazorpayPayment(paymentOrder, paymentId);
			} else if (PAYU.equals(paymentOrder.getPaymentMethod())) {
				isPaymentSuccessful = verifyPayUPayment(paymentOrder, paymentId);
			} else {
				throw new IllegalArgumentException("Unsupported payment method");
			}

			if (isPaymentSuccessful) {
				paymentOrder.setStatus(SUCCESS);
			} else {
				paymentOrder.setStatus(FAILED);
			}

			paymentOrderRepository.save(paymentOrder);

			return isPaymentSuccessful;

		} catch (RazorpayException e) {

			log.error("Razorpay verification failed for order: {}", paymentOrder.getId(), e);

			throw new IllegalStateException("Payment verification failed", e);
		}
	}

	private boolean verifyRazorpayPayment(PaymentOrderEntity paymentOrder, String paymentId) throws RazorpayException {

		RazorpayClient razorpay = new RazorpayClient(apiKey, razorPaySecretKey);

		Payment payment = razorpay.payments.fetch(paymentId);

		if (payment == null) {
			return false;
		}

		return "captured".equalsIgnoreCase(payment.get("status")) && CURRENCY.equalsIgnoreCase(payment.get("currency"))
				&& payment.get("amount") != null
				&& ((Number) payment.get("amount")).longValue() == convertToPaise(paymentOrder.getAmount());
	}

	private boolean verifyPayUPayment(PaymentOrderEntity paymentOrder, String invoiceNumber) {

		JsonNode response = restClient.get().uri(payuPaymentBaseUrl + "/payment-links/" + invoiceNumber)
				.header("Authorization", "Bearer " + getPayUAccessToken()).header("merchantId", payuMerchantId)
				.retrieve().body(JsonNode.class);

		if (response == null || response.path("status").asInt(-1) != 0) {
			return false;
		}

		JsonNode result = response.path("result");

		String status = result.path("status").stringValue();

		BigDecimal amountCollected = result.path("totalAmountCollected").decimalValue();

		return "paid".equalsIgnoreCase(status) && amountCollected.compareTo(BigDecimal.valueOf(paymentOrder.getAmount())) == 0;
	}

	@Override
	public PaymentResponse createRazorpayPaymentLink(UserEntity user, Long amount) throws Exception {

		validateAmount(amount);

		if (user == null) {
			throw new IllegalArgumentException("User is required");
		}

		try {

			RazorpayClient razorpay = new RazorpayClient(apiKey, razorPaySecretKey);

			JSONObject paymentLinkRequest = new JSONObject();

			paymentLinkRequest.put("amount", convertToPaise(amount));
			paymentLinkRequest.put("currency", CURRENCY);

			JSONObject customer = new JSONObject();
			customer.put("name", user.getFullName());
			customer.put("email", user.getEmail());

			paymentLinkRequest.put("customer", customer);

			JSONObject notify = new JSONObject();
			notify.put("email", true);

			paymentLinkRequest.put("notify", notify);
			paymentLinkRequest.put("reminder_enable", true);

			paymentLinkRequest.put("callback_url", frontendUrl + "/wallet");

			paymentLinkRequest.put("callback_method", "get");

			PaymentLink paymentLink = razorpay.paymentLink.create(paymentLinkRequest);

			PaymentResponse response = new PaymentResponse();
			response.setPayment_url(paymentLink.get("short_url"));

			return response;

		} catch (RazorpayException e) {

			log.error("Razorpay payment link creation failed", e);

			throw new IllegalStateException("Unable to create Razorpay payment link", e);
		}
	}

	@Override
	public PaymentResponse createPayUPaymentLink(UserEntity user, Long amount, Long orderId) {

		validateAmount(amount);

		if (user == null || orderId == null) {
			throw new IllegalArgumentException("User and order ID are required");
		}

		String invoiceNumber = "TRD" + orderId;

		JSONObject customer = new JSONObject();
		customer.put("name", user.getFullName());
		customer.put("email", user.getEmail());

		JSONObject request = new JSONObject();

		request.put("subAmount", amount);
		request.put("description", "Trading Application Wallet Deposit");
		request.put("source", "API");
		request.put("invoiceNumber", invoiceNumber);
		request.put("currency", CURRENCY);
		request.put("maxPaymentsAllowed", 1);
		request.put("isAmountFilledByCustomer", false);
		request.put("isPartialPaymentAllowed", false);
		request.put("viaEmail", false);
		request.put("viaSms", false);

//		request.put("successURL", frontendUrl + "/wallet?order_id=" + orderId);
		request.put("successURL", "https://test-payment-middleware.payu.in/simulatorResponse");

//		request.put("failureURL", frontendUrl + "/payment/cancel?order_id=" + orderId);
		request.put("failureURL", "https://test-payment-middleware.payu.in/simulatorResponse");

		request.put("customer", customer);

		JsonNode response = restClient.post().uri(payuPaymentBaseUrl + "/payment-links")
				.contentType(APPLICATION_JSON).header("Authorization", "Bearer " + getPayUAccessToken())
				.header("merchantId", payuMerchantId).body(request.toString()).retrieve().body(JsonNode.class);

		if (response == null || response.path("status").asInt(-1) != 0) {
			String message = response == null ? "Empty response from PayU" : response.path("message").stringValue("PayU payment link creation failed");
			throw new IllegalStateException(message);
		}

		String paymentUrl = response.path("result").path("paymentLink").stringValue();

		if (!StringUtils.hasText(paymentUrl)) {
			throw new IllegalStateException("PayU payment URL not received");
		}

		PaymentResponse paymentResponse = new PaymentResponse();
		paymentResponse.setPayment_url(paymentUrl);

		return paymentResponse;
	}

	private synchronized String getPayUAccessToken() {

		if (StringUtils.hasText(accessToken) && tokenExpiry != null
				&& Instant.now().plusSeconds(60).isBefore(tokenExpiry)) {
			return accessToken;
		}

		MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();

		formData.add("client_id", payuClientId);
		formData.add("client_secret", payuClientSecret);
		formData.add("grant_type", "client_credentials");
		formData.add("scope", payuScope);

		JsonNode response = restClient.post().uri(payuAuthBaseUrl + "/oauth/token").contentType(APPLICATION_FORM_URLENCODED).body(formData).retrieve().body(JsonNode.class);

		if (response == null || !StringUtils.hasText(response.path("access_token").stringValue())) {

			throw new IllegalStateException("Unable to generate PayU access token");
		}

		accessToken = response.path("access_token").stringValue();

		long expiresIn = response.path("expires_in").asLong(3600);

		tokenExpiry = Instant.now().plusSeconds(expiresIn);

		return accessToken;
	}

	private void validateAmount(Long amount) {

		if (amount == null || amount <= 0) {
			throw new IllegalArgumentException("Amount must be greater than zero");
		}
	}

	private long convertToPaise(Long amount) {
		return Math.multiplyExact(amount, PAISE_MULTIPLIER);
	}
}