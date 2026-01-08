package com.gateway.services;

import com.gateway.dto.AuthRequest;
import com.gateway.entities.Merchant;
import com.gateway.repositories.MerchantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class AuthenticationService {
    
    @Autowired
    private MerchantRepository merchantRepository;
    
    public boolean validateApiCredentials(String apiKey, String apiSecret) {
        if (apiKey == null || apiSecret == null) {
            return false;
        }
        
        Optional<Merchant> merchant = merchantRepository.findByApiKey(apiKey);
        
        if (merchant.isEmpty()) {
            return false;
        }
        
        Merchant m = merchant.get();
        
        if (!m.getIsActive()) {
            return false;
        }
        
        return m.getApiSecret().equals(apiSecret);
    }
    
    public Optional<Merchant> getMerchantByApiKey(String apiKey) {
        return merchantRepository.findByApiKey(apiKey);
    }
    
    public Merchant authenticateMerchant(AuthRequest authRequest) {
        if (authRequest == null || authRequest.getApiKey() == null) {
            return null;
        }
        
        if (!validateApiCredentials(authRequest.getApiKey(), authRequest.getApiSecret())) {
            return null;
        }
        
        return getMerchantByApiKey(authRequest.getApiKey()).orElse(null);
    }
}
