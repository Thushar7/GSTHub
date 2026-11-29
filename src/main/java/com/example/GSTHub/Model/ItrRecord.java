package com.example.GSTHub.Model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "itr_records", uniqueConstraints = @UniqueConstraint(name = "uk_itr_records_client_year_type", columnNames = {"client_id", "financial_year", "return_type"}))
@Getter @Setter @NoArgsConstructor
public class ItrRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "client_id", nullable = false) private Client client;
    @Column(name = "financial_year", nullable = false, length = 20) private String financialYear;
    @Column(name = "assessment_year", nullable = false, length = 20) private String assessmentYear;
    @Column(name = "return_type", nullable = false, length = 30) private String returnType;
    @Column(name = "status", nullable = false, length = 30) private String status;
    @Column(name = "acknowledgement_reference", length = 150) private String acknowledgementReference;
    @Column(name = "filed_at") private LocalDateTime filedAt;
    @Column(name = "remarks", columnDefinition = "text") private String remarks;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private LocalDateTime updatedAt;
}
