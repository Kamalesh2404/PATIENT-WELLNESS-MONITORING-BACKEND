package com.cts.pwms_Backend.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;



public interface CustomUserDetailsService extends UserDetailsService {
    UserDetails loadUserByUsername(String username);
}
