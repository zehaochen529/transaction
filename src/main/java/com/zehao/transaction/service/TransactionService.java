package com.zehao.transaction.service;

import com.zehao.transaction.model.Transaction;
import com.zehao.transaction.query.ExtendParams;
import com.zehao.transaction.utils.PageResult;

public interface TransactionService {
    Transaction createTransaction(Transaction transaction);
    void deleteTransaction(String id);
    Transaction updateTransaction(String id, Transaction transaction);
    Transaction getTransaction(String id);
    PageResult<Transaction> getAllTransactions(int page, int size, ExtendParams extendParams);
}
