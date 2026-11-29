package com.example.GSTHub.Model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "tds_records", uniqueConstraints = @UniqueConstraint(name = "uk_tds_records_client_period", columnNames = {"client_id", "financial_year", "quarter", "form_type"}))
@Getter @Setter @NoArgsConstructor
public class TdsRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "client_id", nullable = false) private Client client;
    @Column(name = "financial_year", nullable = false, length = 20) private String financialYear;
    @Column(name = "quarter", nullable = false, length = 2) private String quarter;
    @Column(name = "form_type", nullable = false, length = 20) private String formType;
    @Column(name = "status", nullable = false, length = 30) private String status;
    @Column(name = "acknowledgement_reference", length = 150) private String acknowledgementReference;
    @Column(name = "filed_at") private LocalDateTime filedAt;
    @Column(name = "remarks", columnDefinition = "text") private String remarks;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private LocalDateTime updatedAt;
}
