package com.example.expensesplitter.repository;

import com.example.expensesplitter.entity.Expense;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ExpenseRepository extends MongoRepository<Expense, String> {
    List<Expense> findByPaidByUserId(String userId);
    List<Expense> findByParticipantUserIdsContaining(String userId);
}
