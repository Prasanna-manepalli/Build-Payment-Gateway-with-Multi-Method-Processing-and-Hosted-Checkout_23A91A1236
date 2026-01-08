package com.gateway.controllers;

import com.gateway.models.Merchant;
import com.gateway.models.Order;
import com.gateway.repositories.MerchantRepository;
import com.gateway.repositories.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class OrderController {

    private final MerchantRepository merchantRepository;
    private final OrderRepository orderRepository;

    public OrderController(MerchantRepository merchantRepository,
                           OrderRepository orderRepository) {
        this.merchantRepository = merchantRepository;
        this.orderRepository = orderRepository;
    }

    // ---------- Helpers ----------

    private Optional<Merchant> authenticateMerchant(String apiKey, String apiSecret) {
        if (apiKey == null || apiSecret == null) {
            return Optional.empty();
        }
        return merchantRepository.findByApiKeyAndApiSecret(apiKey, apiSecret);
    }

    private String generateOrderId() {
        // order_ + 16 chars
        String random = UUID.randomUUID().toString().replace("-", "");
        return "order_" + random.substring(0, 16);
    }

    private Map<String, Object> notFoundError(String message) {
        Map<String, Object> error = new HashMap<>();
        error.put("code", "NOT_FOUND_ERROR");
        error.put("description", message);
        Map<String, Object> wrapper = new HashMap<>();
        wrapper.put("error", error);
        return wrapper;
    }

    private Map<String, Object> authError() {
        Map<String, Object> error = new HashMap<>();
        error.put("code", "AUTHENTICATION_ERROR");
        error.put("description", "Invalid API key or secret");
        Map<String, Object> wrapper = new HashMap<>();
        wrapper.put("error", error);
        return wrapper;
    }

    private Map<String, Object> validationError(String message) {
        Map<String, Object> error = new HashMap<>();
        error.put("code", "VALIDATION_ERROR");
        error.put("description", message);
        Map<String, Object> wrapper = new HashMap<>();
        wrapper.put("error", error);
        return wrapper;
    }

    // ---------- Create Order ----------

    @PostMapping("/orders")
    public ResponseEntity<?> createOrder(
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey,
            @RequestHeader(value = "X-Api-Secret", required = false) String apiSecret,
            @RequestBody Map<String, Object> body
    ) {
        Optional<Merchant> merchantOpt = authenticateMerchant(apiKey, apiSecret);
        if (merchantOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(authError());
        }

        Object amountObj = body.get("amount");
        if (amountObj == null) {
            return ResponseEntity.badRequest()
                    .body(validationError("amount is required"));
        }

        long amount;
        try {
            amount = Long.parseLong(amountObj.toString());
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest()
                    .body(validationError("amount must be a number"));
        }

        if (amount < 100) {
            return ResponseEntity.badRequest()
                    .body(validationError("amount must be at least 100"));
        }

        String currency = body.getOrDefault("currency", "INR").toString();
        String receipt = body.getOrDefault("receipt", "").toString();

        Merchant merchant = merchantOpt.get();

        Order order = new Order();
        order.setId(generateOrderId());
        order.setMerchant(merchant);
        order.setAmount(amount);
        order.setCurrency(currency);
        order.setReceipt(receipt);
        order.setStatus("created");
        order.setCreatedAt(OffsetDateTime.now());
        order.setUpdatedAt(OffsetDateTime.now());

        orderRepository.save(order);

        Map<String, Object> response = new HashMap<>();
        response.put("id", order.getId());
        response.put("amount", order.getAmount());
        response.put("currency", order.getCurrency());
        response.put("status", order.getStatus());
        response.put("receipt", order.getReceipt());
        response.put("created_at", order.getCreatedAt());
        response.put("merchant_id", merchant.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ---------- Get Order (authenticated) ----------

    @GetMapping("/orders/{orderId}")
    public ResponseEntity<?> getOrder(
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey,
            @RequestHeader(value = "X-Api-Secret", required = false) String apiSecret,
            @PathVariable String orderId
    ) {
        Optional<Merchant> merchantOpt = authenticateMerchant(apiKey, apiSecret);
        if (merchantOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(authError());
        }

        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(notFoundError("Order not found"));
        }

        Order order = orderOpt.get();
        if (!order.getMerchant().getId().equals(merchantOpt.get().getId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(notFoundError("Order not found"));
        }

        Map<String, Object> response = new HashMap<>();
        response.put("id", order.getId());
        response.put("amount", order.getAmount());
        response.put("currency", order.getCurrency());
        response.put("status", order.getStatus());
        response.put("receipt", order.getReceipt());
        response.put("created_at", order.getCreatedAt());
        response.put("merchant_id", order.getMerchant().getId());

        return ResponseEntity.ok(response);
    }

    // ---------- Get Order (public) ----------

    @GetMapping("/orders/{orderId}/public")
    public ResponseEntity<?> getOrderPublic(@PathVariable String orderId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(notFoundError("Order not found"));
        }

        Order order = orderOpt.get();

        Map<String, Object> response = new HashMap<>();
        response.put("id", order.getId());
        response.put("amount", order.getAmount());
        response.put("currency", order.getCurrency());
        response.put("status", order.getStatus());
        response.put("created_at", order.getCreatedAt());

        return ResponseEntity.ok(response);
    }
}
