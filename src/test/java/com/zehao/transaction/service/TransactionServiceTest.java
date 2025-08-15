package com.zehao.transaction.service;


import com.zehao.transaction.exception.TransactionNotFoundException;
import com.zehao.transaction.model.Transaction;
import com.zehao.transaction.model.config.TransactionCategory;
import com.zehao.transaction.repository.TransactionRepository;
import com.zehao.transaction.service.impl.TransactionServiceImpl;
import com.zehao.transaction.utils.TransactionIdGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository repository;

    @InjectMocks
    private TransactionServiceImpl service;

    private Transaction transaction;

    // 线程池配置
    private static final int THREAD_POOL_SIZE = 100;
    private static final int OPERATION_COUNT = 1000;
    private static final int TEST_TIMEOUT_SECONDS = 30;

    // 测试数据
    private final List<String> transactionIds = new ArrayList<>();
    private final List<Transaction> initialTransactions = new ArrayList<>();
    private final List<String> categoryList = TransactionCategory.getCategories();

    @BeforeEach
    void setUp() {
        transaction = new Transaction(
                BigDecimal.valueOf(100.00),
                "INCOME",
                "Salary",
                "Salary");

        List<String> categoryList = TransactionCategory.getCategories();

        // 初始化100个交易
        for (int i = 0; i < OPERATION_COUNT; i++) {
            Transaction tx = new Transaction(
                    BigDecimal.valueOf(100 + i),
                    i % 2 == 0 ? "INCOME" : "EXPENSE",
                    "Test Transaction " + i,
                    categoryList.get(i % categoryList.size())
            );
            tx.setId(TransactionIdGenerator.generateId());
            initialTransactions.add(tx);
            transactionIds.add(tx.getId());
        }

    }

    /**
     * 高并发创建交易测试
     * 模拟100个线程同时创建1000笔交易
     */
    @Test
    void concurrentCreateTransactions() throws Exception {
        // 准备
        AtomicInteger successCount = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(OPERATION_COUNT);
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

        // 执行
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < OPERATION_COUNT; i++) {
            int finalI = i;
            executor.execute(() -> {
                try {
                    Transaction tx = new Transaction(
                            BigDecimal.valueOf(ThreadLocalRandom.current().nextDouble(100, 10000)),
                            ThreadLocalRandom.current().nextBoolean() ? "INCOME" : "EXPENSE",
                            "Concurrent Transaction",
                            categoryList.get(finalI % categoryList.size())
                    );
                    service.createTransaction(tx);
                    successCount.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }

        // 等待完成
        assertTrue(latch.await(TEST_TIMEOUT_SECONDS, TimeUnit.SECONDS), "测试超时");
        executor.shutdown();

        // 验证
        long duration = System.currentTimeMillis() - startTime;
        System.out.printf("创建 %d 笔交易耗时: %d ms, TPS: %.2f%n",
                OPERATION_COUNT, duration, OPERATION_COUNT * 1000.0 / duration);

        assertEquals(OPERATION_COUNT, successCount.get(), "所有交易应成功创建");
        verify(repository, times(OPERATION_COUNT)).create(any(Transaction.class));
    }

    @Test
    void createTransaction_Success() {
        when(repository.create(any(Transaction.class))).thenReturn(transaction);

        Transaction created = service.createTransaction(transaction);

        assertNotNull(created);
        assertEquals("INCOME", created.getType());
        assertEquals(BigDecimal.valueOf(100.00), created.getAmount());
    }

    @Test
    void deleteTransaction_WhenExists_Success() {
        String id = TransactionIdGenerator.generateId();
        when(repository.existsById(id)).thenReturn(true);

        service.deleteTransaction(id);

        verify(repository, times(1)).delete(id);
    }

    @Test
    void deleteTransaction_WhenNotExists_ThrowsException() {
        String id = TransactionIdGenerator.generateId();
        when(repository.existsById(id)).thenReturn(false);

        assertThrows(TransactionNotFoundException.class, () -> service.deleteTransaction(id));
    }

    @Test
    void updateTransaction_WhenExists_Success() {
        String id = TransactionIdGenerator.generateId();
        transaction.setId(id);

        when(repository.findById(id)).thenReturn(Optional.of(transaction));
        when(repository.update(any(Transaction.class))).thenReturn(transaction);

        Transaction updated = service.updateTransaction(id, transaction);

        assertNotNull(updated);
        assertEquals(id, updated.getId());
    }

    @Test
    void getTransaction_WhenExists_Success() {
        String id = TransactionIdGenerator.generateId();
        when(repository.findById(id)).thenReturn(Optional.of(transaction));

        Transaction found = service.getTransaction(id);

        assertNotNull(found);
        assertEquals(transaction.getAmount(), found.getAmount());
    }

    @Test
    void getTransaction_WhenNotExists_ThrowsException() {
        String id = TransactionIdGenerator.generateId();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(TransactionNotFoundException.class, () -> service.getTransaction(id));
    }
}