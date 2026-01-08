package com.gateway.services;

import com.gateway.entities.Merchant;
import com.gateway.repositories.MerchantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.UUID;

@Service
public class MerchantService {
    
    @Autowired
    private MerchantRepository merchantRepository;
    
    public Merchant createMerchant(Merchant merchant) {
        return merchantRepository.save(merchant);
    }
    
    public Optional<Merchant> getMerchantById(UUID id) {
        return merchantRepository.findById(id);
    }
    
    public Optional<Merchant> getMerchantByApiKey(String apiKey) {
        return merchantRepository.findByApiKey(apiKey);
    }
    
    public Merchant updateMerchant(UUID id, Merchant merchantDetails) {
        Optional<Merchant> optionalMerchant = merchantRepository.findById(id);
        if (optionalMerchant.isEmpty()) return null;
        
        Merchant merchant = optionalMerchant.get();
        if (merchantDetails.getName() != null) merchant.setName(merchantDetails.getName());
        if (merchantDetails.getEmail() != null) merchant.setEmail(merchantDetails.getEmail());
        if (merchantDetails.getWebhookUrl() != null) merchant.setWebhookUrl(merchantDetails.getWebhookUrl());
        if (merchantDetails.getIsActive() != null) merchant.setIsActive(merchantDetails.getIsActive());
        
        return merchantRepository.save(merchant);
    }
}
