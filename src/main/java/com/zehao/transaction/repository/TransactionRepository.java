package com.zehao.transaction.repository;

import com.zehao.transaction.model.Transaction;
import com.zehao.transaction.query.ExtendParams;
import com.zehao.transaction.utils.PageResult;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

@Repository
public class TransactionRepository {
    private final Map<String, Transaction> transactionMap = new ConcurrentHashMap<>();
    private final CopyOnWriteArrayList<Transaction> transactionList = new CopyOnWriteArrayList<>();
    private final Map<String, Integer> idToIndexMap = new ConcurrentHashMap<>();
    private final ReentrantReadWriteLock indexLock = new ReentrantReadWriteLock();
    private final ReentrantReadWriteLock.WriteLock globalWriteLock = indexLock.writeLock();

    public Transaction create(Transaction transaction) {
        globalWriteLock.lock();
        try {
            String id = transaction.getId();
            transactionMap.put(id, transaction);
            int newIndex = transactionList.size();
            transactionList.add(transaction);
            idToIndexMap.put(id, newIndex);
            return transaction;
        } finally {
            globalWriteLock.unlock();
        }
    }

    public Transaction update(Transaction transaction) {
        globalWriteLock.lock();
        try {
            String id = transaction.getId();
            if (!transactionMap.containsKey(id)) return null; // 检查存在性
            transactionMap.put(id, transaction);
            Integer index = idToIndexMap.get(id);
            if (index != null) {
                transactionList.set(index, transaction);
            } else {
                for (int i = 0; i < transactionList.size(); i++) {
                    if (transactionList.get(i).getId().equals(id)) {
                        transactionList.set(i, transaction);
                        idToIndexMap.put(id, i);
                        break;
                    }
                }
            }
            return transaction;
        } finally {
            globalWriteLock.unlock();
        }
    }

    public void delete(String id) {
        globalWriteLock.lock();
        try {
            Transaction removed = transactionMap.remove(id);
            if (removed == null) return;
            Integer index = idToIndexMap.remove(id);
            if (index != null) {
                transactionList.remove(index.intValue());
                // 更新后续索引
                for (int i = index; i < transactionList.size(); i++) {
                    idToIndexMap.put(transactionList.get(i).getId(), i);
                }
            } else {
                transactionList.removeIf(t -> t.getId().equals(id));
            }
        } finally {
            globalWriteLock.unlock();
        }
    }

    public Optional<Transaction> findById(String id) {
        return Optional.ofNullable(transactionMap.get(id));
    }

    public boolean existsById(String id) {
        return transactionMap.containsKey(id);
    }

    public PageResult<Transaction> findAllAndFilter(int page, int size, ExtendParams params) {
        String type = params != null ? params.getType() : null;
        String category = params != null ? params.getCategory() : null;
                // 并行流处理提高过滤性能
        List<Transaction> filtered = transactionList.parallelStream()
                .filter(t ->
                        (type == null || type.equals(t.getType())) &&
                        (category == null || category.equals(t.getCategory()))
                )
                .collect(Collectors.toList());

        // 计算分页位置
        int start = page * size;
        if (start >= filtered.size()) {
            return new PageResult<>(Collections.emptyList(), filtered.size());
        }
        int end = Math.min(start + size, filtered.size());

        return new PageResult<>(filtered.subList(start, end), filtered.size());
    }

}