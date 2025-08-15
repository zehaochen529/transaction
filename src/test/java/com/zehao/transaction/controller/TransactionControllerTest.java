package com.zehao.transaction.controller;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.zehao.transaction.dto.TransactionDTO;
import com.zehao.transaction.dto.TransactionResponse;
import com.zehao.transaction.model.Transaction;
import com.zehao.transaction.query.ExtendParams;
import com.zehao.transaction.service.TransactionService;
import com.zehao.transaction.utils.PageResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 使用Mockito扩展
@ExtendWith(MockitoExtension.class)
class TransactionControllerTest {

    private MockMvc mockMvc;

    @Mock
    private TransactionService transactionService;

    @InjectMocks
    private TransactionController transactionController;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String testId = UUID.randomUUID().toString();

    private static final int THREAD_COUNT = 100;
    private static final int OPERATIONS_PER_THREAD = 100;
    private static final int TOTAL_OPERATIONS = THREAD_COUNT * OPERATIONS_PER_THREAD;


    @BeforeEach
    void setup() {
        // 手动构建MockMvc
        mockMvc = MockMvcBuilders.standaloneSetup(transactionController).build();
    }

    @Test
    void fullLoadTest() throws Exception {
        // 配置模拟行为
        configureMockBehavior();

        // 准备线程池和计数器
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(TOTAL_OPERATIONS);

        // 记录开始时间
        long startTime = System.currentTimeMillis();

        // 提交任务
        for (int i = 0; i < THREAD_COUNT; i++) {
            executor.submit(() -> {
                for (int j = 0; j < OPERATIONS_PER_THREAD; j++) {
                    try {
                        performRandomOperation();
                        successCount.incrementAndGet();
                    } catch (Exception e) {
                        errorCount.incrementAndGet();
                    } finally {
                        latch.countDown();
                    }
                }
            });
        }

        // 等待所有操作完成
        latch.await(60, TimeUnit.SECONDS);
        executor.shutdown();

        // 计算统计信息
        long duration = System.currentTimeMillis() - startTime;
        double tps = (successCount.get() * 1000.0) / duration;

        System.out.println("\n========== 压测结果 ==========");
        System.out.printf("总请求数: %d\n", TOTAL_OPERATIONS);
        System.out.printf("成功请求: %d\n", successCount.get());
        System.out.printf("失败请求: %d\n", errorCount.get());
        System.out.printf("总耗时: %d ms\n", duration);
        System.out.printf("TPS: %.2f\n", tps);
        System.out.println("============================");

    }

    private void configureMockBehavior() throws Exception {
        // 创建操作
        when(transactionService.createTransaction(any(Transaction.class))).thenAnswer((Answer<Transaction>) inv -> {
            Transaction tx = inv.getArgument(0);
            tx.setId(UUID.randomUUID().toString());
            return tx;
        });

        // 更新操作
        when(transactionService.updateTransaction(anyString(), any(Transaction.class))).thenAnswer(inv -> {
            Transaction tx = inv.getArgument(1);
            return tx;
        });

        // 删除操作
        doNothing().when(transactionService).deleteTransaction(anyString());

        // 查询操作
        when(transactionService.getTransaction(anyString())).thenAnswer(inv -> {
            String id = inv.getArgument(0);
            return new Transaction(
                    id,
                    BigDecimal.valueOf(100),
                    "INCOME",
                    "Test Transaction",
                    "Salary"
            );
        });

        ExtendParams extendParams = new ExtendParams();
        extendParams.setType("INCOME");
        extendParams.setCategory("Salary");
        // 分页查询
        when(transactionService.getAllTransactions(0, 10, extendParams)).
            thenReturn(
                new PageResult<>(
                    List.of(
                        new Transaction(BigDecimal.valueOf(100), "INCOME", "Test 1", "Salary"),
                        new Transaction(BigDecimal.valueOf(200), "INCOME", "Test 2", "Others"),
                        new Transaction(BigDecimal.valueOf(300), "INCOME", "Test 3", "Salary")
                    ), 3));

    }

    private void performRandomOperation() throws Exception {
        int operation = ThreadLocalRandom.current().nextInt(5);
        String id = UUID.randomUUID().toString();

        switch (operation) {
            case 0: // 创建交易
                createTransaction();
                break;
            case 1: // 更新交易
                updateTransaction(id);
                break;
            case 2: // 删除交易
                deleteTransaction(id);
                break;
            case 3: // 查询单条
                getTransaction(id);
                break;
            case 4: // 分页查询
                getAllTransactions();
                break;
        }
    }

    private void createTransaction() throws Exception {
        TransactionDTO dto = new TransactionDTO();
        dto.setAmount(BigDecimal.valueOf(ThreadLocalRandom.current().nextDouble(100, 1000)));
        dto.setType("INCOME");
        dto.setDescription("Load Test Transaction");
        dto.setCategory("Salary");

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());
    }

    private void updateTransaction(String id) throws Exception {
        TransactionDTO dto = new TransactionDTO();
        dto.setAmount(BigDecimal.valueOf(ThreadLocalRandom.current().nextDouble(500, 1000)));
        dto.setType("EXPENSE");
        dto.setDescription("Updated Transaction");
        dto.setCategory("Salary");

        mockMvc.perform(put("/api/transactions/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    private void deleteTransaction(String id) throws Exception {
        mockMvc.perform(delete("/api/transactions/" + id))
                .andExpect(status().isNoContent());
    }

    private void getTransaction(String id) throws Exception {
        mockMvc.perform(get("/api/transactions/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists());
    }

    private void getAllTransactions() throws Exception {
        mockMvc.perform(get("/api/transactions?page=1&size=10&extendParams.type=INCOME&extendParams.category=Salary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.list").isArray());
    }

    @Test
    void createTransaction_ValidInput_ReturnsCreated() throws Exception {
        TransactionDTO dto = new TransactionDTO();
        dto.setAmount(BigDecimal.valueOf(100.00));
        dto.setType("INCOME");
        dto.setDescription("Salary");
        dto.setCategory("Salary");

        Transaction transaction = new Transaction(
                dto.getAmount(),
                dto.getType(),
                dto.getDescription(),
                dto.getCategory()
        );
        transaction.setId(testId);

        TransactionResponse response = new TransactionResponse(
                testId,
                dto.getAmount(),
                dto.getType(),
                dto.getDescription(),
                dto.getCategory(),
                LocalDateTime.now()
        );

        // 修复：使用具体的Transaction对象
        when(transactionService.createTransaction(any(Transaction.class))).thenReturn(transaction);

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(testId))
                .andExpect(jsonPath("$.amount").value(100.00))
                .andExpect(jsonPath("$.type").value("INCOME"));
    }

    @Test
    void getTransaction_WhenExists_ReturnsOk() throws Exception {
        Transaction transaction = new Transaction(
                BigDecimal.valueOf(150.00),
                "EXPENSE",
                "Shopping",
                "Shopping"
        );
        transaction.setId(testId);

        when(transactionService.getTransaction(testId)).thenReturn(transaction);

        mockMvc.perform(get("/api/transactions/" + testId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testId))
                .andExpect(jsonPath("$.type").value("EXPENSE"));
    }

    @Test
    void getAllTransactions_ReturnsPaginated() throws Exception {
        Transaction transaction = new Transaction(
                BigDecimal.valueOf(200.00),
                "INCOME",
                "Bonus",
                "Bonus"
        );
        transaction.setId(testId);

        // 创建分页响应
        PageResult<Transaction> page = new PageResult<>(
                Collections.singletonList(transaction),
                1
        );

        when(transactionService.getAllTransactions(0, 10, null)).thenReturn(page);

        mockMvc.perform(get("/api/transactions")
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.list[0].id").value(testId))
                .andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void deleteTransaction_WhenExists_ReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/transactions/" + testId))
                .andExpect(status().isNoContent());
    }
}