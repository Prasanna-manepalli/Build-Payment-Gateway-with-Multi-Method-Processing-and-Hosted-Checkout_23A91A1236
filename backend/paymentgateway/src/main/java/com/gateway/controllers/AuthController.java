package com.gateway.controllers;

import com.gateway.dto.AuthRequest;
import com.gateway.entities.Merchant;
import com.gateway.services.AuthenticationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
    private AuthenticationService authenticationService;
    
    @PostMapping("/validate")
    public ResponseEntity<?> validateCredentials(@RequestBody AuthRequest authRequest) {
        Merchant merchant = authenticationService.authenticateMerchant(authRequest);
        
        if (merchant == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("{\"error\": \"Invalid API credentials\"}");
        }
        
        return ResponseEntity.ok(new AuthResponse(
            merchant.getId().toString(),
            merchant.getName(),
            merchant.getEmail(),
            "Authenticated successfully"
        ));
    }
    
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@RequestHeader("X-API-Key") String apiKey) {
        Merchant merchant = authenticationService.getMerchantByApiKey(apiKey).orElse(null);
        
        if (merchant == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }
        
        return ResponseEntity.ok(merchant);
    }
}

class AuthResponse {
    private String merchantId;
    private String name;
    private String email;
    private String message;
    
    public AuthResponse(String merchantId, String name, String email, String message) {
        this.merchantId = merchantId;
        this.name = name;
        this.email = email;
        this.message = message;
    }
    
    public String getMerchantId() { return merchantId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getMessage() { return message; }
}
