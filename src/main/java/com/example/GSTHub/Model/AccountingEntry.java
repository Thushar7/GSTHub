package com.example.GSTHub.Model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity @Table(name = "accounting_entries")
@Getter @Setter @NoArgsConstructor
public class AccountingEntry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "client_id", nullable = false) private Client client;
    @Column(name = "transaction_date", nullable = false) private LocalDate transactionDate;
    @Column(name = "transaction_type", nullable = false, length = 30) private String transactionType;
    @Column(name = "description", nullable = false, length = 500) private String description;
    @Column(name = "reference_number", length = 150) private String referenceNumber;
    @Column(name = "debit", nullable = false, precision = 19, scale = 4) private BigDecimal debit;
    @Column(name = "credit", nullable = false, precision = 19, scale = 4) private BigDecimal credit;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private LocalDateTime updatedAt;
}
