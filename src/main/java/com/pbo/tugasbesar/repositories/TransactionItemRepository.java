package com.pbo.tugasbesar.repositories;

import com.pbo.tugasbesar.entities.TransactionItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionItemRepository extends JpaRepository<TransactionItem, String> {
    @Query("""
            SELECT ti FROM TransactionItem ti
            JOIN FETCH ti.menu m
    """)
    List<TransactionItem> findAll();
}
