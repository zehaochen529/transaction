package com.zehao.transaction.service.impl;

import com.zehao.transaction.exception.TransactionNotFoundException;
import com.zehao.transaction.model.Transaction;
import com.zehao.transaction.query.ExtendParams;
import com.zehao.transaction.repository.TransactionRepository;
import com.zehao.transaction.service.TransactionService;
import com.zehao.transaction.utils.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TransactionServiceImpl implements TransactionService {
    private final TransactionRepository repository;

    @Autowired
    public TransactionServiceImpl(TransactionRepository repository) {
        this.repository = repository;

    }

    @Override
    public Transaction createTransaction(Transaction transaction) {
        Transaction created = repository.create(transaction);
        return created;
    }

    @Override
    public void deleteTransaction(String id) {
        if (!repository.existsById(id)) {
            throw new TransactionNotFoundException("Transaction not found with id: " + id);
        }
        repository.delete(id);
    }

    @Override
    public Transaction updateTransaction(String id, Transaction transaction) {
        Transaction existing = repository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found with id: " + id));

        // 更新字段
        existing.setAmount(transaction.getAmount());
        existing.setType(transaction.getType());
        existing.setDescription(transaction.getDescription());
        existing.setCategory(transaction.getCategory());

        return repository.update(existing);
    }

    @Override
    public Transaction getTransaction(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found with id: " + id));
    }

    @Override
    public PageResult<Transaction> getAllTransactions(int page, int size, ExtendParams params) {
        return repository.findAllAndFilter(page, size, params);
    }

}
