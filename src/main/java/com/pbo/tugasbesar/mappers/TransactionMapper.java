package com.pbo.tugasbesar.mappers;

import com.pbo.tugasbesar.dtos.transaction.CreateTransactionDto;
import com.pbo.tugasbesar.dtos.transaction.CreateTransactionItemDto;
import com.pbo.tugasbesar.dtos.transaction.TransactionDto;
import com.pbo.tugasbesar.dtos.transaction.TransactionItemDto;
import com.pbo.tugasbesar.dtos.user.UserDto;
import com.pbo.tugasbesar.dtos.menu.MenuDto;
import com.pbo.tugasbesar.entities.Menu;
import com.pbo.tugasbesar.entities.Transaction;
import com.pbo.tugasbesar.entities.TransactionItem;
import com.pbo.tugasbesar.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import jakarta.persistence.EntityManager;
import java.util.List;

@Mapper(componentModel = "spring")
public abstract class   TransactionMapper {

    @Autowired
    protected EntityManager entityManager;

    // Entity to DTO mappings
    public abstract TransactionDto toDto(Transaction entity);

    public abstract TransactionItemDto toDto(TransactionItem entity);

    public abstract UserDto toDto(User entity);

    public abstract MenuDto toDto(Menu entity);

    public abstract List<TransactionDto> toDtoList(List<Transaction> entities);

    public abstract List<TransactionItemDto> toTransactionItemDtoList(List<TransactionItem> entities);

    // DTO to Entity mappings (existing)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "changeAmount", expression = "java(dto.getPaidAmount() - dto.getTotalAmount())")
    @Mapping(target = "user", source = "userId", qualifiedByName = "mapUser")
    public abstract Transaction toEntity(CreateTransactionDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "menu", source = "menuId", qualifiedByName = "mapMenu")
    @Mapping(target = "subtotal", expression = "java(dto.getQuantity() * dto.getPrice())")
    public abstract TransactionItem toEntity(CreateTransactionItemDto dto);

    public abstract List<TransactionItem> toEntityList(List<CreateTransactionItemDto> dtos);

    @Named("mapUser")
    protected User mapUser(String userId) {
        if (userId == null) return null;
        return entityManager.getReference(User.class, userId);
    }

    @Named("mapMenu")
    protected Menu mapMenu(String menuId) {
        if (menuId == null) return null;
        return entityManager.getReference(Menu.class, menuId);
    }
}