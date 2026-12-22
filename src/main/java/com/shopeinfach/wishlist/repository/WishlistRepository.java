package com.shopeinfach.wishlist.repository;

import com.shopeinfach.wishlist.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WishlistRepository extends JpaRepository<Wishlist,Long> {

    Optional<Wishlist> findByUser_Id(Long user_id);
    boolean existsByUser_Id(Long user_id);
}
