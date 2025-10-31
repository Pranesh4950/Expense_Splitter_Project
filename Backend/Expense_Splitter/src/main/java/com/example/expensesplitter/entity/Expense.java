package com.example.expensesplitter.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "expenses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Expense {
    @Id
    private String id;

    private String description;

    private double amount;

    // id of the user who paid
    private String paidByUserId;

    // list of user ids who are participants (split among them)
    private List<String> participantUserIds;

    private Instant createdAt;
}
