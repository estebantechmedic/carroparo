package com.techmedic.crashcart.cart;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CartRepository extends JpaRepository<Cart, Long> {

    List<Cart> findByLocation(String location);

    List<Cart> findByStatus(CartStatus status);

    List<Cart> findByProtocolId(Long protocolId);
}
