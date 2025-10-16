package com.pbo.tugasbesar.repositories;

import com.pbo.tugasbesar.entities.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {
    @Override
    @Query("""
        SELECT t FROM Transaction t
        JOIN FETCH t.user u
        JOIN FETCH t.items ti
        JOIN FETCH ti.menu
    """)
    List<Transaction> findAll();

    @Query("""
        SELECT t FROM Transaction t
        JOIN FETCH t.user u
        JOIN FETCH t.items ti
        JOIN FETCH ti.menu
        WHERE t.createdAt BETWEEN :startOfDay AND :endOfDay
    """)
    List<Transaction> findByDateRange(LocalDateTime startOfDay, LocalDateTime endOfDay);

    @Query("""
        SELECT t FROM Transaction t
        JOIN FETCH t.user u
        JOIN FETCH t.items ti
        JOIN FETCH ti.menu
        WHERE YEAR(t.createdAt) = :year
    """)
    List<Transaction> findByYear(int year);
}
