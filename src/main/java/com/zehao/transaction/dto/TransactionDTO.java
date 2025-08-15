package com.zehao.transaction.dto;


import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransactionDTO {
    @NotNull(message = "Missing: amount")
    @DecimalMin(value = "0.01", message = "amount must greater than or equal to 0.01")
    private BigDecimal amount;

    @NotNull(message = "Missing: type")
    private String type;

    @Size(max = 50, message = "category length is too long, it must less than or equal to 50 chars")
    @NotNull(message = "Missing: category")
    private String category;

    @Size(max = 255, message = "description length is too long, it must less than or equal to 255 chars")
    private String description;

}
