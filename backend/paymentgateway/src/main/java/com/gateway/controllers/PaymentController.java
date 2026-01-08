// package com.gateway.controllers;

// import com.gateway.dto.ApiErrorResponse;
// import com.gateway.dto.ErrorResponse;
// import com.gateway.dto.PaymentRequest;
// import com.gateway.dto.PaymentResponse;
// import com.gateway.models.Merchant;
// import com.gateway.models.Payment;
// import com.gateway.repositories.MerchantRepository;
// import com.gateway.services.PaymentService;
// import java.util.Optional;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.http.HttpStatus;
// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.*;

// @RestController
// @RequestMapping("/api/v1")
// public class PaymentController {

//     @Autowired
//     private PaymentService paymentService;

//     @Autowired
//     private MerchantRepository merchantRepository;

//     @PostMapping("/payments")
//     public ResponseEntity<?> createPayment(
//             @RequestHeader("X-Api-Key") String apiKey,
//             @RequestHeader("X-Api-Secret") String apiSecret,
//             @RequestBody PaymentRequest request) {
//         try {
//             // Authenticate merchant
//             Optional<Merchant> merchantOpt = merchantRepository.findByApiKey(apiKey);
//             if (!merchantOpt.isPresent() || !merchantOpt.get().getApiSecret().equals(apiSecret)) {
//                 ApiErrorResponse error = new ApiErrorResponse();
//                 error.setError(new ErrorResponse("AUTHENTICATION_ERROR", "Invalid API credentials"));
//                 return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
//             }

//             Merchant merchant = merchantOpt.get();
//             PaymentResponse payment = paymentService.createPayment(request, merchant.getId().toString());
//             return new ResponseEntity<>(payment, HttpStatus.CREATED);
//         } catch (Exception e) {
//             ApiErrorResponse error = new ApiErrorResponse();
//             error.setError(new ErrorResponse("BAD_REQUEST_ERROR", e.getMessage()));
//             return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
//         }
//     }

//     @GetMapping("/payments/{payment_id}")
//     public ResponseEntity<?> getPayment(
//             @PathVariable("payment_id") String paymentId,
//             @RequestHeader("X-Api-Key") String apiKey,
//             @RequestHeader("X-Api-Secret") String apiSecret) {
//         try {
//             // Authenticate merchant
//             Optional<Merchant> merchantOpt = merchantRepository.findByApiKey(apiKey);
//             if (!merchantOpt.isPresent() || !merchantOpt.get().getApiSecret().equals(apiSecret)) {
//                 ApiErrorResponse error = new ApiErrorResponse();
//                 error.setError(new ErrorResponse("AUTHENTICATION_ERROR", "Invalid API credentials"));
//                 return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
//             }

//             Optional<Payment> paymentOpt = paymentService.getPayment(paymentId);
//             if (!paymentOpt.isPresent()) {
//                 ApiErrorResponse error = new ApiErrorResponse();
//                 error.setError(new ErrorResponse("NOT_FOUND_ERROR", "Payment not found"));
//                 return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
//             }

//             Payment payment = paymentOpt.get();
//             // Verify payment belongs to authenticated merchant
//             if (!payment.getMerchantId().toString().equals(merchantOpt.get().getId().toString())) {
//                 ApiErrorResponse error = new ApiErrorResponse();
//                 error.setError(new ErrorResponse("NOT_FOUND_ERROR", "Payment not found"));
//                 return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
//             }

//             return new ResponseEntity<>(payment, HttpStatus.OK);
//         } catch (Exception e) {
//             ApiErrorResponse error = new ApiErrorResponse();
//             error.setError(new ErrorResponse("BAD_REQUEST_ERROR", e.getMessage()));
//             return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
//         }
//     }
// }
