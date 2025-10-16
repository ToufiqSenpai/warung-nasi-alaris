package com.pbo.tugasbesar.mappers;

import com.pbo.tugasbesar.dtos.transaction.TransactionItemDto;
import com.pbo.tugasbesar.entities.TransactionItem;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public abstract class TransactionItemMapper {
    public abstract List<TransactionItemDto> toDtoList(List<TransactionItem> transactionItem);
}
