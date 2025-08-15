package com.zehao.transaction.controller;

import com.zehao.transaction.dto.TransactionDTO;
import com.zehao.transaction.dto.TransactionResponse;
import com.zehao.transaction.model.Transaction;
import com.zehao.transaction.service.TransactionService;
import com.zehao.transaction.utils.PageRequest;
import com.zehao.transaction.utils.PageResult;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> createTransaction(
            @Valid @RequestBody TransactionDTO transactionDTO) {

        Transaction transaction = new Transaction(
                transactionDTO.getAmount(),
                transactionDTO.getType(),
                transactionDTO.getDescription(),
                transactionDTO.getCategory());

        Transaction created = transactionService.createTransaction(transaction);
        return new ResponseEntity<>(mapToResponse(created), HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable String id) {
        transactionService.deleteTransaction(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponse> updateTransaction(
            @PathVariable String id,
            @Valid @RequestBody TransactionDTO transactionDTO) {

        Transaction transaction = new Transaction(
                id,
                transactionDTO.getAmount(),
                transactionDTO.getType(),
                transactionDTO.getDescription(),
                transactionDTO.getCategory());

        Transaction updated = transactionService.updateTransaction(id, transaction);
        return ResponseEntity.ok(mapToResponse(updated));
    }

    @GetMapping
    public ResponseEntity<PageResult<TransactionResponse>> getAllTransactions(@Valid PageRequest request) {

        PageResult<Transaction> transactions = transactionService.getAllTransactions(request.getPage() - 1, request.getSize(), request.getExtendParams());

        List<TransactionResponse> responseList = transactions.getList().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        PageResult<TransactionResponse> pageResponse = new PageResult<>(
                responseList,
                transactions.getTotal());

        return ResponseEntity.ok(pageResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> getTransaction(@PathVariable String id) {
        Transaction transaction = transactionService.getTransaction(id);
        return ResponseEntity.ok(mapToResponse(transaction));
    }

    private TransactionResponse mapToResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getAmount(),
                transaction.getType(),
                transaction.getDescription(),
                transaction.getCategory(),
                transaction.getTimestamp());
    }
}
