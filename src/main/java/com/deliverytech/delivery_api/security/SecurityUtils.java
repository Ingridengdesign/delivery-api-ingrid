package com.deliverytech.delivery_api.security;

import com.deliverytech.delivery_api.entity.Usuario;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtils {

    public Usuario getCurrentUser() {
 
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (principal instanceof Usuario) {
            return (Usuario) principal;
        }
  
        return null;
    }

    public Long getCurrentUserId() {
        Usuario currentUser = getCurrentUser();
        return (currentUser != null) ? currentUser.getId() : null;
    }
}