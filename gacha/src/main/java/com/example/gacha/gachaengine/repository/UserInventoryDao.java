package com.example.gacha.gachaengine.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.gacha.gachaengine.entity.UserInventory;

@Repository
public interface UserInventoryDao extends JpaRepository<UserInventory, Long> {

    Optional<UserInventory> findByUserCodeAndItemId(String userCode, Long itemId);

    Page<UserInventory> findByUserCode(String userCode, Pageable pageable);

    Page<UserInventory> findByUserCodeAndActiveTrue(String userCode, Pageable pageable);

    @Query("SELECT SUM(i.quantity) FROM UserInventory i WHERE i.userCode = ?1")
    Integer getTotalItemCount(String userCode);

    @Query("SELECT COUNT(i) FROM UserInventory i WHERE i.userCode = ?1 AND i.quantity > 0")
    long countItemTypesOwned(String userCode);
}
