package com.trading.service.serviceImpl;



import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import static com.stripe.param.checkout.SessionCreateParams.Mode.PAYMENT;
import static com.stripe.param.checkout.SessionCreateParams.PaymentMethodType.CARD;
import static com.trading.enums.PaymentMethod.RAZORPAY;
import static com.trading.enums.PaymentMethod.STRIPE;
import static com.trading.enums.PaymentOrderStatus.FAILED;
import static com.trading.enums.PaymentOrderStatus.PENDING;
import static com.trading.enums.PaymentOrderStatus.SUCCESS;

import com.razorpay.Payment;
import com.razorpay.PaymentLink;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import com.trading.entity.PaymentOrderEntity;
import com.trading.entity.UserEntity;
import com.trading.enums.PaymentMethod;
import com.trading.models.response.PaymentResponse;
import com.trading.repository.PaymentOrderRepository;
import com.trading.service.PaymentService;

import jakarta.annotation.PostConstruct;

@Service
public class PaymentServiceImpl implements PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);

    private static final String CURRENCY = "INR";
    private static final long PAISE_MULTIPLIER = 100L;

    private final PaymentOrderRepository paymentOrderRepository;

    @Value("${spring.stripe.api.key}")
    private String stripeSecretKey;

    @Value("${spring.razorpay.api.key}")
    private String apiKey;

    @Value("${spring.razorpay.api.secret}")
    private String razorPaySecretKey;

    @Value("${spring.app.frontend-url}")
    private String frontendUrl;

    public PaymentServiceImpl(PaymentOrderRepository paymentOrderRepository) {
        this.paymentOrderRepository = paymentOrderRepository;
    }

    @PostConstruct
    public void initializeStripe() {
        Stripe.apiKey = stripeSecretKey;
    }


    @Override
    @Transactional
    public PaymentOrderEntity createOrder( UserEntity user, Long amount, PaymentMethod paymentMethod) {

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

    // GET PAYMENT ORDER BY ID

    @Override
    @Transactional(readOnly = true)
    public PaymentOrderEntity getpaymentOrderById(Long id)
            throws Exception {

        if (id == null) {
            throw new IllegalArgumentException("Payment order ID is required");
        }

        return paymentOrderRepository.findById(id) .orElseThrow(() -> new Exception("Payment order not found"));
    }

    // PROCEED PAYMENT ORDER

    @Override
    @Transactional
    public Boolean ProceedPaymentOrder( PaymentOrderEntity paymentOrder, String paymentId) throws Exception {

        if (paymentOrder == null || !StringUtils.hasText(paymentId)) {
            throw new IllegalArgumentException( "Payment order and payment ID are required");
        }

        if (!PENDING.equals(paymentOrder.getStatus())) {
            return SUCCESS.equals(paymentOrder.getStatus());
        }

        boolean isPaymentSuccessful;

        try {

            if (RAZORPAY.equals(paymentOrder.getPaymentMethod())) {
                isPaymentSuccessful = verifyRazorpayPayment(paymentOrder, paymentId);
            } else if (STRIPE.equals(paymentOrder.getPaymentMethod())) {
                isPaymentSuccessful = verifyStripePayment(paymentOrder, paymentId);
            } else {
                throw new IllegalArgumentException("Unsupported payment method");
            }

            paymentOrder.setStatus(isPaymentSuccessful ? SUCCESS : FAILED);

            paymentOrderRepository.save(paymentOrder);

            return isPaymentSuccessful;

        } catch (RazorpayException | StripeException e) {
            log.error( "Payment verification failed for order: {}", paymentOrder.getId(), e);
            throw new IllegalStateException("Payment verification failed", e);
        }
    }

    // RAZORPAY PAYMENT VERIFICATION

    private boolean verifyRazorpayPayment( PaymentOrderEntity paymentOrder, String paymentId) throws RazorpayException {

        RazorpayClient razorpay = new RazorpayClient(apiKey, razorPaySecretKey);

        Payment payment = razorpay.payments.fetch(paymentId);

        Integer amount = payment.get("amount");
        String status = payment.get("status");
        String currency = payment.get("currency");

        long expectedAmount = convertToPaise(paymentOrder.getAmount());

        return "captured".equalsIgnoreCase(status) && amount != null && amount.longValue() == expectedAmount && CURRENCY.equalsIgnoreCase(currency);
    }

    // STRIPE PAYMENT VERIFICATION

    private boolean verifyStripePayment( PaymentOrderEntity paymentOrder, String paymentId) throws StripeException {

        Session session = Session.retrieve(paymentId);

        Long amount = session.getAmountTotal();

        long expectedAmount = convertToPaise(paymentOrder.getAmount());

        return "paid".equalsIgnoreCase(session.getPaymentStatus()) && amount != null && amount.longValue() == expectedAmount && CURRENCY.equalsIgnoreCase(session.getCurrency());
    }

    // CREATE RAZORPAY PAYMENT LINK

    @Override
    public PaymentResponse createRazorpayPaymentLink( UserEntity user, Long amount) throws Exception {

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

            paymentLinkRequest.put( "callback_url", frontendUrl + "/wallet");

            paymentLinkRequest.put("callback_method", "get");

            PaymentLink paymentLink = razorpay.paymentLink.create(paymentLinkRequest);

            PaymentResponse response = new PaymentResponse();

            response.setPayment_url( paymentLink.get("short_url"));

            return response;

        } catch (RazorpayException e) {

            log.error("Razorpay payment link creation failed", e);

            throw new RazorpayException(e.getMessage());
        }
    }

    // CREATE STRIPE PAYMENT LINK

    @Override
    public PaymentResponse createStripePaymentLink( UserEntity user, Long amount, Long orderId) {

        validateAmount(amount);

        if (user == null || orderId == null) {
            throw new IllegalArgumentException("User and order ID are required");
        }

        try {

            SessionCreateParams params = SessionCreateParams.builder()
                    .addPaymentMethodType(CARD)
                    .setMode(PAYMENT)
                    .setSuccessUrl( frontendUrl + "/wallet?order_id=" + orderId + "&session_id={CHECKOUT_SESSION_ID}")
                    .setCancelUrl( frontendUrl + "/payment/cancel?order_id=" + orderId)
                    .setCustomerEmail(user.getEmail())
                    .addLineItem(SessionCreateParams.LineItem.builder()
                            .setQuantity(1L) 
                            .setPriceData( SessionCreateParams.LineItem.PriceData
                                            .builder() 
                                            .setCurrency("inr")
                                            .setUnitAmount(convertToPaise(amount))
                                            .setProductData(SessionCreateParams.LineItem
                                                            .PriceData.ProductData
                                                            .builder()
                                                            .setName("Top up wallet")
                                                            .build())
                                            .build())
                            .build())
                    .build();
            Session session = Session.create(params);

            PaymentResponse response = new PaymentResponse();

            response.setPayment_url(session.getUrl());

            return response;

        } catch (StripeException e) {

            log.error("Stripe payment session creation failed", e);

            throw new IllegalStateException("Unable to create Stripe payment session", e);
        }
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