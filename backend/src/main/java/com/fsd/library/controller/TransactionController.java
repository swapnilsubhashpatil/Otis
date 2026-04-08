package com.fsd.library.controller;

import com.fsd.library.dto.request.TransactionRequest;
import com.fsd.library.dto.response.ApiResponse;
import com.fsd.library.dto.response.TransactionResponse;
import com.fsd.library.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/pay")
    public ResponseEntity<ApiResponse<TransactionResponse>> pay(@Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Payment successful", transactionService.pay(request)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> myTransactions() {
        return ResponseEntity.ok(ApiResponse.ok("Transaction history", transactionService.myTransactions()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransaction(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Transaction details", transactionService.getMyTransaction(id)));
    }
}
