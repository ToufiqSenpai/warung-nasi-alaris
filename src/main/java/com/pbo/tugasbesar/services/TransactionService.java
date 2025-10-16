package com.pbo.tugasbesar.services;

import com.pbo.tugasbesar.dtos.transaction.CreateTransactionDto;
import com.pbo.tugasbesar.dtos.transaction.TransactionDto;
import com.pbo.tugasbesar.dtos.transaction.TransactionItemDto;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionService {
    TransactionDto createTransaction(@Valid CreateTransactionDto transactionDto) throws ConstraintViolationException;
    List<TransactionDto> getAllTransactions() throws Exception;
    List<TransactionDto> getTransactionsByDateRange(LocalDateTime startOfDay, LocalDateTime endOfDay) throws Exception;
    List<TransactionItemDto> getAllTransactionItems() throws Exception;
    List<TransactionDto> getTransactionsByYear(int year) throws Exception;
}
