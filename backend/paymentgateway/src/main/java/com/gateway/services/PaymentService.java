// package com.gateway.services;

// import com.gateway.dto.CardDetails;
// import com.gateway.dto.PaymentRequest;
// import com.gateway.dto.PaymentResponse;
// import com.gateway.models.Order;
// import com.gateway.models.Payment;
// import com.gateway.repositories.OrderRepository;
// import com.gateway.repositories.PaymentRepository;
// import java.time.LocalDateTime;
// import java.util.Optional;
// import java.util.Random;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.stereotype.Service;

// @Service
// public class PaymentService {

//     @Autowired
//     private PaymentRepository paymentRepository;

//     @Autowired
//     private OrderRepository orderRepository;

//     @Autowired
//     private ValidationService validationService;

//     @Value("${TEST_MODE:false}")
//     private boolean testMode;

//     @Value("${TEST_PAYMENT_SUCCESS:true}")
//     private boolean testPaymentSuccess;

//     @Value("${TEST_PROCESSING_DELAY:1000}")
//     private long testProcessingDelay;

//     @Value("${UPI_SUCCESS_RATE:0.90}")
//     private double upiSuccessRate;

//     @Value("${CARD_SUCCESS_RATE:0.95}")
//     private double cardSuccessRate;

//     @Value("${PROCESSING_DELAY_MIN:5000}")
//     private long processingDelayMin;

//     @Value("${PROCESSING_DELAY_MAX:10000}")
//     private long processingDelayMax;

//     public PaymentResponse createPayment(PaymentRequest request, String merchantId) throws Exception {
//         // Verify order exists and belongs to merchant
//         Optional<Order> orderOpt = orderRepository.findById(request.getOrderId());
//         if (!orderOpt.isPresent()) {
//             throw new Exception("Order not found");
//         }
//         Order order = orderOpt.get();
//         if (!order.getMerchantId().toString().equals(merchantId)) {
//             throw new Exception("Order does not belong to this merchant");
//         }

//         // Validate payment method
//         if (!"upi".equalsIgnoreCase(request.getMethod()) && !"card".equalsIgnoreCase(request.getMethod())) {
//             throw new Exception("Invalid payment method");
//         }

//         // Generate payment ID
//         String paymentId = generatePaymentId();

//         // Create payment record
//         Payment payment = new Payment();
//         payment.setId(paymentId);
//         payment.setOrderId(request.getOrderId());
//         payment.setMerchantId(order.getMerchantId());
//         payment.setAmount(order.getAmount());
//         payment.setCurrency(order.getCurrency());
//         payment.setMethod(request.getMethod().toLowerCase());
//         payment.setStatus("processing");
//         payment.setCreatedAt(LocalDateTime.now());
//         payment.setUpdatedAt(LocalDateTime.now());

//         // Validate payment method specific fields
//         if ("upi".equalsIgnoreCase(request.getMethod())) {
//             if (request.getVpa() == null || !validationService.validateVPA(request.getVpa())) {
//                 throw new Exception("Invalid VPA format");
//             }
//             payment.setVpa(request.getVpa());
//         } else if ("card".equalsIgnoreCase(request.getMethod())) {
//             CardDetails cardDetails = request.getCard();
//             if (cardDetails == null) {
//                 throw new Exception("Card details required for card payment");
//             }
//             // Validate card
//             if (!validationService.validateCardNumber(cardDetails.getNumber())) {
//                 throw new Exception("Invalid card number");
//             }
//             if (!validationService.validateExpiry(cardDetails.getExpiryMonth(), cardDetails.getExpiryYear())) {
//                 throw new Exception("Card expired or invalid expiry date");
//             }
//             String network = validationService.detectCardNetwork(cardDetails.getNumber());
//             payment.setCardNetwork(network);
//             payment.setCardLast4(cardDetails.getNumber().replaceAll("[\\s-]", "").substring(cardDetails.getNumber().replaceAll("[\\s-]", "").length() - 4));
//         }

//         // Save initial payment record
//         payment = paymentRepository.save(payment);

//         // Process payment asynchronously or synchronously (for Deliverable 1, synchronous)
//         processPaymentSynchronously(payment);

//         return mapToResponse(payment);
//     }

//     private void processPaymentSynchronously(Payment payment) throws InterruptedException {
//         // Determine processing delay
//         long delay;
//         if (testMode) {
//             delay = testProcessingDelay;
//         } else {
//             delay = processingDelayMin + (long) (Math.random() * (processingDelayMax - processingDelayMin));
//         }

//         // Simulate bank processing
//         Thread.sleep(delay);

//         // Determine success/failure
//         boolean isSuccess;
//         if (testMode) {
//             isSuccess = testPaymentSuccess;
//         } else {
//             double successRate = "upi".equalsIgnoreCase(payment.getMethod()) ? upiSuccessRate : cardSuccessRate;
//             isSuccess = Math.random() < successRate;
//         }

//         // Update payment status
//         if (isSuccess) {
//             payment.setStatus("success");
//         } else {
//             payment.setStatus("failed");
//             payment.setErrorCode("PAYMENT_FAILED");
//             payment.setErrorDescription("Payment processing failed. Please try again.");
//         }
//         payment.setUpdatedAt(LocalDateTime.now());
//         paymentRepository.save(payment);
//     }

//     private String generatePaymentId() {
//         String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
//         StringBuilder id = new StringBuilder("pay_");
//         Random random = new Random();
//         for (int i = 0; i < 16; i++) {
//             id.append(characters.charAt(random.nextInt(characters.length())));
//         }
//         return id.toString();
//     }

//     private PaymentResponse mapToResponse(Payment payment) {
//         PaymentResponse response = new PaymentResponse();
//         response.setId(payment.getId());
//         response.setOrderId(payment.getOrderId());
//         response.setAmount(payment.getAmount());
//         response.setCurrency(payment.getCurrency());
//         response.setMethod(payment.getMethod());
//         response.setStatus(payment.getStatus());
//         response.setCreatedAt(payment.getCreatedAt().toString());
//         if (payment.getVpa() != null) {
//             response.setVpa(payment.getVpa());
//         }
//         if (payment.getCardNetwork() != null) {
//             response.setCardNetwork(payment.getCardNetwork());
//         }
//         if (payment.getCardLast4() != null) {
//             response.setCardLast4(payment.getCardLast4());
//         }
//         return response;
//     }

//     public Optional<Payment> getPayment(String paymentId) {
//         return paymentRepository.findById(paymentId);
//     }
// }
