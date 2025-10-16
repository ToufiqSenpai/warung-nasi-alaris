package com.pbo.tugasbesar.services;

import com.pbo.tugasbesar.dtos.transaction.CreateTransactionDto;
import com.pbo.tugasbesar.dtos.transaction.TransactionDto;
import com.pbo.tugasbesar.dtos.transaction.TransactionItemDto;
import com.pbo.tugasbesar.entities.Transaction;
import com.pbo.tugasbesar.entities.TransactionItem;
import com.pbo.tugasbesar.mappers.TransactionItemMapper;
import com.pbo.tugasbesar.mappers.TransactionMapper;
import com.pbo.tugasbesar.repositories.MenuRepository;
import com.pbo.tugasbesar.repositories.TransactionItemRepository;
import com.pbo.tugasbesar.repositories.TransactionRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Transactional
@Validated
public class TransactionServiceImpl implements TransactionService {
    private final TransactionMapper transactionMapper;
    private final TransactionRepository transactionRepository;
    private final TransactionItemRepository transactionItemRepository;
    private final TransactionItemMapper transactionItemMapper;
    private final MenuRepository menuRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public TransactionServiceImpl(TransactionMapper transactionMapper, TransactionRepository transactionRepository,
                                  TransactionItemRepository transactionItemRepository, TransactionItemMapper transactionItemMapper,
                                  MenuRepository menuRepository) {
        this.transactionMapper = transactionMapper;
        this.transactionRepository = transactionRepository;
        this.transactionItemRepository = transactionItemRepository;
        this.transactionItemMapper = transactionItemMapper;
        this.menuRepository = menuRepository;
    }

    @Override
    @Transactional
    public TransactionDto createTransaction(CreateTransactionDto transactionDto) {
        try {
            // Create transaction entity
            Transaction transaction = this.transactionMapper.toEntity(transactionDto);

            // Map transaction items
            List<TransactionItem> transactionItems = this.transactionMapper.toEntityList(transactionDto.getItems());

            // Validate stock before processing
            for (TransactionItem item : transactionItems) {
                if (item.getMenu() != null) {
                    int currentStock = item.getMenu().getStock();
                    if (currentStock < item.getQuantity()) {
                        throw new IllegalStateException("Insufficient stock for menu: " + item.getMenu().getName() +
                            ". Available: " + currentStock + ", Required: " + item.getQuantity());
                    }
                }
            }

            // Process each item and establish relationships
            for (TransactionItem item : transactionItems) {
                // Calculate subtotal
                item.calculateSubtotal();

                // Set transaction reference
                item.setTransaction(transaction);

                // Handle menu stock reduction
                if (item.getMenu() != null) {
                    int currentStock = item.getMenu().getStock();
                    int newStock = currentStock - item.getQuantity();
                    item.getMenu().setStock(newStock);
                    // Save menu within the same transaction
                    menuRepository.save(item.getMenu());
                }
            }

            // Set items to transaction
            transaction.setItems(transactionItems);

            // Save transaction (this will cascade to save items due to CascadeType.ALL)
            Transaction savedTransaction = this.transactionRepository.save(transaction);

            // Flush to ensure all changes are persisted
            entityManager.flush();

            return this.transactionMapper.toDto(savedTransaction);

        } catch (Exception e) {
            // Log the error for debugging
            System.err.println("Error creating transaction: " + e.getMessage());
            e.printStackTrace();

            // Re-throw as runtime exception to trigger rollback
            throw new RuntimeException("Failed to create transaction: " + e.getMessage(), e);
        }
    }

    @Override
    public List<TransactionDto> getAllTransactions() throws Exception {
        List<Transaction> transactions = transactionRepository.findAll();

        return this.transactionMapper.toDtoList(transactions);
    }

    @Override
    public List<TransactionDto> getTransactionsByDateRange(LocalDateTime startOfDay, LocalDateTime endOfDay) throws Exception {
        List<Transaction> transactions = transactionRepository.findByDateRange(startOfDay, endOfDay);
        return transactionMapper.toDtoList(transactions);
    }

    @Override
    public List<TransactionItemDto> getAllTransactionItems() throws Exception {
        List<TransactionItem> transactionItems = transactionItemRepository.findAll();
        return this.transactionItemMapper.toDtoList(transactionItems);
    }

    @Override
    public List<TransactionDto> getTransactionsByYear(int year) throws Exception {
        List<Transaction> transactions = transactionRepository.findByYear(year);
        return this.transactionMapper.toDtoList(transactions);
    }
}
