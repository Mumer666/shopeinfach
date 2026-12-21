package com.shopeinfach.cart.repository;

import com.shopeinfach.cart.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByUser_Id(Long userId);
    Optional<Cart> findByGuestToken(String guestToken);

    boolean existsByGuestToken(String guestToken);
    boolean existsByUser_Id(Long userId);

    @Modifying(
            flushAutomatically = true,
            clearAutomatically = true
    )
    @Query("delete from Cart c where c.user is null and c.guestToken is not null and c.expiryDate is not null and c.expiryDate <= :now")
    int deleteExpiredGuestCarts(@Param("now") LocalDateTime now);

}
