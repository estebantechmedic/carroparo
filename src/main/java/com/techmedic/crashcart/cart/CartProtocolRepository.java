package com.techmedic.crashcart.cart;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartProtocolRepository extends JpaRepository<CartProtocol, Long> {

    List<CartProtocol> findByActiveTrue();

    Optional<CartProtocol> findByName(String name);
}
