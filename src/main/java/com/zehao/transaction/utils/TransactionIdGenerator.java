package com.zehao.transaction.utils;

import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;


/**
 * 银行交易ID生成器
 * 格式：[银行代码][日期][序列号]
 * 示例：HSBC-20250815-0000000000001
 */
@EnableScheduling
public class TransactionIdGenerator {
    // 日期格式
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd");

    // 按银行和日期存储序列号
    private static final Map<String, AtomicLong> sequenceMap =
            new ConcurrentHashMap<>();

    /**
     * 生成交易ID
     * @return 交易ID字符串
     */
    public static String generateId() {

        String bankCode = "HSBC";

        // 当前日期
        String dateString = LocalDate.now().format(DATE_FORMAT);

        // 生成序列号key
        String sequenceKey = bankCode + "-" + dateString;

        // 获取或创建序列号计数器
        AtomicLong sequence = sequenceMap.computeIfAbsent(
                sequenceKey, k -> new AtomicLong(0)
        );

        // 生成序列号（13位数字，假设每天有万亿数量级的交易）
        long seqNumber = sequence.incrementAndGet();
        String sequenceString = String.format("%013d", seqNumber);

        return String.format("%s-%s-%s", bankCode, dateString, sequenceString);
    }

    // 每日清理旧序列号
    @Scheduled(cron = "0 0 0 * * ?")
    public void cleanUpOldEntries() {
        String today = LocalDate.now().format(DATE_FORMAT);
        sequenceMap.keySet().removeIf(key -> !key.endsWith(today));
    }
}