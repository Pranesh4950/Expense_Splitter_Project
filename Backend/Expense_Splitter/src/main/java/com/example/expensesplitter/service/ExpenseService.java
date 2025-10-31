package com.example.expensesplitter.service;

import com.example.expensesplitter.entity.Expense;
import com.example.expensesplitter.repository.ExpenseRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public Expense create(Expense expense) {
        if (expense.getAmount() <= 0) {
            throw new IllegalArgumentException("Amount must be > 0");
        }
        if (expense.getParticipantUserIds() == null || expense.getParticipantUserIds().isEmpty()) {
            throw new IllegalArgumentException("Participants cannot be empty");
        }
        expense.setCreatedAt(Instant.now());
        return expenseRepository.save(expense);
    }

    public List<Expense> listAll() {
        return expenseRepository.findAll();
    }

    public Optional<Expense> findById(String id) {
        return expenseRepository.findById(id);
    }

    public Expense update(String id, Expense updated) {
        var existing = expenseRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Expense not found"));
        existing.setDescription(updated.getDescription());
        existing.setAmount(updated.getAmount());
        existing.setPaidByUserId(updated.getPaidByUserId());
        existing.setParticipantUserIds(updated.getParticipantUserIds());
        return expenseRepository.save(existing);
    }

    public void delete(String id) {
        expenseRepository.deleteById(id);
    }
}
