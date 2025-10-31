package com.example.expensesplitter.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
@Builder
public class ExpenseResponse {
    private String id;
    private String description;
    private double amount;
    private String paidByUserId;
    private List<String> participantUserIds;
    private Instant createdAt;
}
