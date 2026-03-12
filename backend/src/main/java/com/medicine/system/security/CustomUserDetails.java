package com.medicine.system.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

public class CustomUserDetails extends User {
    private Long merchantId;

    public CustomUserDetails(String username, String password, Collection<? extends GrantedAuthority> authorities, Long merchantId) {
        super(username, password, authorities);
        this.merchantId = merchantId;
    }

    public Long getMerchantId() {
        return merchantId;
    }
}
