package com.unipacifico._3market.repository;

import com.unipacifico._3market.model.Cart;
import com.unipacifico._3market.model.CartItem;
import com.unipacifico._3market.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);
}