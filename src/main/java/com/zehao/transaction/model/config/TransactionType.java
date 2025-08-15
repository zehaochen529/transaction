package com.zehao.transaction.model.config;

import java.util.Set;

public class TransactionType {
    private final static Set<String> ALL_TYPES = Set.of(
            "INCOME", "EXPENSE"
    );

    public static boolean isInvalidType(String category) {
        return !ALL_TYPES.contains(category);
    }

}
