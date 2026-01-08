package com.gateway.controllers;

import com.gateway.entities.Merchant;
import com.gateway.services.MerchantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/merchants")
@CrossOrigin(origins = "*")
public class MerchantController {
    
    @Autowired
    private MerchantService merchantService;
    
    @PostMapping
    public ResponseEntity<Merchant> createMerchant(@RequestBody Merchant merchant) {
        Merchant savedMerchant = merchantService.createMerchant(merchant);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedMerchant);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Merchant> getMerchantById(@PathVariable UUID id) {
        Optional<Merchant> merchant = merchantService.getMerchantById(id);
        return merchant.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
    
    @GetMapping("/apikey/{apiKey}")
    public ResponseEntity<Merchant> getMerchantByApiKey(@PathVariable String apiKey) {
        Optional<Merchant> merchant = merchantService.getMerchantByApiKey(apiKey);
        return merchant.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Merchant> updateMerchant(@PathVariable UUID id, @RequestBody Merchant merchantDetails) {
        Merchant updatedMerchant = merchantService.updateMerchant(id, merchantDetails);
        if (updatedMerchant == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updatedMerchant);
    }
}
