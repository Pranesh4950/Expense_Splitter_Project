package com.example.expensesplitter.controller;

import com.example.expensesplitter.dto.ExpenseRequest;
import com.example.expensesplitter.dto.ExpenseResponse;
import com.example.expensesplitter.entity.Expense;
import com.example.expensesplitter.service.ExpenseService;
import com.example.expensesplitter.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@CrossOrigin(origins = "http://localhost:8081", allowCredentials = "true")
@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final UserService userService;

    public ExpenseController(ExpenseService expenseService, UserService userService) {
        this.expenseService = expenseService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody ExpenseRequest req) {
        try {
            Expense e = Expense.builder()
                    .description(req.getDescription())
                    .amount(req.getAmount())
                    .paidByUserId(req.getPaidByUserId())
                    .participantUserIds(req.getParticipantUserIds())
                    .build();
            Expense saved = expenseService.create(e);
            return ResponseEntity.ok(toResponse(saved));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping
    public List<ExpenseResponse> list() {
        return expenseService.listAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable String id) {
        return expenseService.findById(id).map(e -> ResponseEntity.ok(toResponse(e)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id, @RequestBody ExpenseRequest req) {
        try {
            Expense updated = Expense.builder()
                    .description(req.getDescription())
                    .amount(req.getAmount())
                    .paidByUserId(req.getPaidByUserId())
                    .participantUserIds(req.getParticipantUserIds())
                    .build();
            Expense saved = expenseService.update(id, updated);
            return ResponseEntity.ok(toResponse(saved));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        expenseService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // Summary endpoint: calculates per-user paid and owed
    @GetMapping("/summary")
    public ResponseEntity<?> summary() {
        var users = userService.listAll();
        var expenses = expenseService.listAll();

        Map<String, Double> paid = new HashMap<>();
        Map<String, Double> owed = new HashMap<>();

        for (var u : users) {
            paid.put(u.getId(), 0.0);
            owed.put(u.getId(), 0.0);
        }

        for (var e : expenses) {
            double total = e.getAmount();
            int parts = e.getParticipantUserIds().size();
            double share = total / parts;

            // paid
            paid.computeIfPresent(e.getPaidByUserId(), (k, v) -> v + total);

            // owed: each participant owes 'share'
            for (String pid : e.getParticipantUserIds()) {
                owed.computeIfPresent(pid, (k, v) -> v + share);
            }
        }

        // compute net = paid - owed
        Map<String, Double> net = new HashMap<>();
        for (var u : users) {
            double p = paid.getOrDefault(u.getId(), 0.0);
            double o = owed.getOrDefault(u.getId(), 0.0);
            net.put(u.getId(), p - o);
        }

        // build readable result with names
        List<Map<String, Object>> result = new ArrayList<>();
        for (var u : users) {
            Map<String, Object> r = new HashMap<>();
            r.put("userId", u.getId());
            r.put("name", u.getName());
            r.put("paid", paid.getOrDefault(u.getId(), 0.0));
            r.put("owed", owed.getOrDefault(u.getId(), 0.0));
            r.put("net", net.getOrDefault(u.getId(), 0.0));
            result.add(r);
        }

        return ResponseEntity.ok(result);
    }

    private ExpenseResponse toResponse(Expense e) {
        return ExpenseResponse.builder()
                .id(e.getId())
                .description(e.getDescription())
                .amount(e.getAmount())
                .paidByUserId(e.getPaidByUserId())
                .participantUserIds(e.getParticipantUserIds())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
