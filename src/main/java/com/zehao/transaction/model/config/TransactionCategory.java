package com.zehao.transaction.model.config;

import java.util.ArrayList;
import java.util.Set;

public class TransactionCategory {
    private final static Set<String> ALL_CATEGORIES = Set.of(
            "Salary", "Bonus", "Catering", "Shopping",
            "Transportation", "Entertainment", "Medical", "Others"
    );

    public static boolean isInvalidCategory(String category) {
        return !ALL_CATEGORIES.contains(category);
    }

    public static ArrayList<String> getCategories() {
        return new ArrayList<>(ALL_CATEGORIES);
    }

}
