package com.zehao.transaction.model;

import com.zehao.transaction.model.config.TransactionCategory;
import com.zehao.transaction.model.config.TransactionType;
import com.zehao.transaction.utils.TransactionIdGenerator;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Transaction {
    private String id;
    private BigDecimal amount;
    private String type;
    private String category;
    private String description;
    private LocalDateTime timestamp;

    // 用于创建交易
    public Transaction(BigDecimal amount, String type, String description, String category) {
        if (TransactionType.isInvalidType(type)) {
            throw new IllegalArgumentException("Invalid type");
        }
        if (TransactionCategory.isInvalidCategory(category)) {
            throw new IllegalArgumentException("Invalid category");
        }
        this.id = TransactionIdGenerator.generateId();
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.description = description;
        this.timestamp = LocalDateTime.now();
    }

    // 用于更新交易
    public Transaction(String id, BigDecimal amount, String type, String description, String category) {
        if (TransactionType.isInvalidType(type)) {
            throw new IllegalArgumentException("Invalid type");
        }
        if (TransactionCategory.isInvalidCategory(category)) {
            throw new IllegalArgumentException("Invalid category");
        }
        this.id = id;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.description = description;
        this.timestamp = LocalDateTime.now();
    }
}