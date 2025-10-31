package com.example.expensesplitter.dto;

import lombok.Data;

import java.util.List;

@Data
public class ExpenseRequest {
    private String description;
    private double amount;
    private String paidByUserId;
    private List<String> participantUserIds;
}
