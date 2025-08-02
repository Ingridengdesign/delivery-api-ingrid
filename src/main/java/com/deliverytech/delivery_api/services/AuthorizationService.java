package com.deliverytech.delivery_api.services;

import com.deliverytech.delivery_api.entity.Produto;
import com.deliverytech.delivery_api.entity.Restaurante;
import com.deliverytech.delivery_api.entity.Usuario;
import com.deliverytech.delivery_api.repository.ProdutoRepository;
import com.deliverytech.delivery_api.security.SecurityUtils;
import org.springframework.stereotype.Service;

@Service("authService")
public class AuthorizationService {

    private final SecurityUtils securityUtils;
    private final ProdutoRepository produtoRepository;

    public AuthorizationService(SecurityUtils securityUtils, ProdutoRepository produtoRepository) {
        this.securityUtils = securityUtils;
        this.produtoRepository = produtoRepository;
    }

    public boolean isRestauranteOwner(Long restauranteId) {
        Usuario usuarioLogado = securityUtils.getCurrentUser();
        if (usuarioLogado == null || usuarioLogado.getRestauranteId() == null) {
            return false;
        }
        return restauranteId.equals(usuarioLogado.getRestauranteId());
    }

    public boolean isProdutoOwner(Long produtoId) {
        Usuario usuarioLogado = securityUtils.getCurrentUser();
        if (usuarioLogado == null || usuarioLogado.getRestauranteId() == null) {
            return false;
        }

        return produtoRepository.findById(produtoId)
                .map(produto -> {
                    Restaurante restauranteDoProduto = produto.getRestaurante();
                    if (restauranteDoProduto == null) {
                        return false;
                    }
                    return restauranteDoProduto.getId().equals(usuarioLogado.getRestauranteId());
                })
                .orElse(false);
    }
}