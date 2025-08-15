package com.zehao.transaction.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionResponse {
    private String id;
    private BigDecimal amount;
    private String type;
    private String description;
    private String category;
    private LocalDateTime timestamp;

    public TransactionResponse(String id, BigDecimal amount, String type,
                               String description, String category, LocalDateTime timestamp) {
        this.id = id;
        this.amount = amount;
        this.type = type;
        this.description = description;
        this.category = category;
        this.timestamp = timestamp;
    }
}