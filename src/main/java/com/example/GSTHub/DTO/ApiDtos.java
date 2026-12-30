package com.example.GSTHub.DTO;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class ApiDtos {
    private ApiDtos() {}
    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
        public static <T> PageResponse<T> from(org.springframework.data.domain.Page<T> p) {
            return new PageResponse<>(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
        }
    }
    public record ClientRequest(@NotBlank @Size(max=50) String clientCode, @NotBlank @Size(max=200) String businessName,
        @Size(max=200) String tradeName, @Pattern(regexp="^[A-Z]{5}[0-9]{4}[A-Z]$|^$") String pan,
        @Size(max=150) String contactPerson, @Size(max=30) String phone, @Email @Size(max=254) String email,
        String address, @Size(max=100) String state, @NotBlank @Size(max=30) String status) {}
    public record ClientResponse(Long id, String clientCode, String businessName, String tradeName, String pan,
        String contactPerson, String phone, String email, String address, String state, String status,
        LocalDateTime createdAt, LocalDateTime updatedAt) {}
    public record StaffRequest(@NotNull Long roleId, @NotBlank @Size(max=150) String name, @NotBlank @Email @Size(max=254) String email,
        @NotBlank @Size(min=12,max=100) String password, @Size(max=30) String phone, Boolean active) {}
    public record StaffUpdateRequest(@NotNull Long roleId, @NotBlank @Size(max=150) String name,
        @NotBlank @Email @Size(max=254) String email, @Size(max=30) String phone, Boolean active) {}
    public record StaffResponse(Long id, Long roleId, String roleName, String name, String email, String phone,
        Boolean active, LocalDateTime createdAt, LocalDateTime updatedAt) {}
    public record AssignmentRequest(@NotNull Long clientId, @NotNull Long staffId, @NotNull Long assignedByUserId) {}
    public record AssignmentResponse(Long id, Long clientId, String clientName, Long staffId, String staffName,
        Long assignedByUserId, LocalDate startDate, LocalDate endDate, Boolean active) {}
    public record FilingRequest(@NotNull Long clientId, Long registrationId, Long assignedToUserId,
        @NotBlank @Size(max=20) String financialYear, @NotNull LocalDate periodStart, @NotNull LocalDate periodEnd,
        @NotNull LocalDate dueDate, @NotBlank @Pattern(regexp="GSTR-1|GSTR-3B") String returnType,
        @NotBlank @Size(max=30) String status, @Size(max=30) String reviewStatus, String acknowledgementReference, String remarks) {}
    public record FilingStatusRequest(@NotBlank @Size(max=30) String status, String acknowledgementReference) {}
    public record FilingResponse(Long id, Long clientId, String clientName, Long registrationId, Long assignedToUserId,
        String serviceCode, String financialYear, LocalDate periodStart, LocalDate periodEnd, LocalDate dueDate,
        String status, String reviewStatus, LocalDateTime filedAt, String acknowledgementReference, String remarks,
        LocalDateTime createdAt, LocalDateTime updatedAt) {}
    public record ReconciliationRequest(@NotNull Long clientId, @NotNull Long registrationId, @NotNull Long createdByUserId,
        @NotNull LocalDate periodStart, @NotNull LocalDate periodEnd, String status) {}
    public record ReconciliationStatusRequest(@NotBlank @Size(max=30) String status) {}
    public record ItcItemRequest(@Size(max=100) String invoiceNumber, @Size(max=15) String supplierGstin, LocalDate invoiceDate,
        @PositiveOrZero BigDecimal purchaseTaxableValue, @PositiveOrZero BigDecimal portalTaxableValue,
        @PositiveOrZero BigDecimal purchaseTaxAmount, @PositiveOrZero BigDecimal portalTaxAmount,
        @NotBlank @Pattern(regexp="MATCHED|MISMATCHED|PENDING") String matchStatus, String remarks) {}
    public record ReconciliationResponse(Long id, Long clientId, String clientName, Long registrationId,
        Long createdByUserId, LocalDate periodStart, LocalDate periodEnd, String status, LocalDateTime createdAt) {}
    public record ItcItemResponse(Long id, Long reconciliationRunId, String invoiceNumber, String supplierGstin,
        LocalDate invoiceDate, BigDecimal purchaseTaxableValue, BigDecimal portalTaxableValue,
        BigDecimal purchaseTaxAmount, BigDecimal portalTaxAmount, String matchStatus, String remarks) {}
    public record FollowUpRequest(@NotNull Long clientId, Long obligationId, Long assignedToUserId,
        @NotBlank @Size(max=30) String channel, @NotBlank @Size(max=255) String reason, String notes,
        @NotNull LocalDateTime followUpAt, String outcome, LocalDateTime nextFollowUpAt,
        @NotBlank @Size(max=30) String status) {}
    public record FollowUpCompleteRequest(String outcome, LocalDateTime nextFollowUpAt) {}
    public record FollowUpResponse(Long id, Long clientId, String clientName, Long obligationId, Long assignedToUserId,
        String assignedToName, String channel, String reason, String notes, LocalDateTime followUpAt,
        String outcome, LocalDateTime nextFollowUpAt, String status, LocalDateTime createdAt) {}
    public record RegistrationRequest(@NotNull Long clientId, @NotBlank @Pattern(regexp="^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$") String gstin,
        @NotBlank @Pattern(regexp="^[0-9]{2}$") String stateCode, @NotBlank @Size(max=50) String registrationType,
        LocalDate registrationDate, @NotBlank @Size(max=30) String registrationStatus) {}
    public record RegistrationStatusRequest(@NotBlank @Size(max=30) String registrationStatus) {}
    public record RegistrationResponse(Long id, Long clientId, String clientName, String gstin, String stateCode,
        String registrationType, LocalDate registrationDate, String registrationStatus) {}
    public record ItrRequest(@NotNull Long clientId, @NotBlank @Size(max=20) String financialYear,
        @NotBlank @Size(max=20) String assessmentYear, @NotBlank @Size(max=30) String returnType,
        @NotBlank @Size(max=30) String status, String acknowledgementReference, LocalDateTime filedAt, String remarks) {}
    public record TdsRequest(@NotNull Long clientId, @NotBlank @Size(max=20) String financialYear,
        @NotBlank @Pattern(regexp="Q[1-4]") String quarter, @NotBlank @Size(max=20) String formType,
        @NotBlank @Size(max=30) String status, String acknowledgementReference, LocalDateTime filedAt, String remarks) {}
    public record TaxRecordResponse(Long id, Long clientId, String clientName, String financialYear,
        String assessmentYear, String quarter, String formType, String returnType, String status,
        String acknowledgementReference, LocalDateTime filedAt, String remarks, LocalDateTime createdAt, LocalDateTime updatedAt) {}
    public record AccountingRequest(@NotNull Long clientId, @NotNull LocalDate transactionDate,
        @NotBlank @Size(max=30) String transactionType, @NotBlank @Size(max=500) String description,
        @Size(max=150) String referenceNumber, @NotNull @PositiveOrZero BigDecimal debit,
        @NotNull @PositiveOrZero BigDecimal credit) {}
    public record AccountingResponse(Long id, Long clientId, String clientName, LocalDate transactionDate,
        String transactionType, String description, String referenceNumber, BigDecimal debit, BigDecimal credit,
        LocalDateTime createdAt, LocalDateTime updatedAt) {}
    public record ApiError(LocalDateTime timestamp, int status, String error, String message, String path) {}
    public record PaymentRequest(@NotNull Long clientId, @NotNull LocalDate receivedDate, @NotNull @Positive BigDecimal amount,
        @NotBlank @Size(max=30) String paymentMode, @Size(max=150) String referenceNumber, String notes, @NotNull Long recordedByUserId) {}
    public record PaymentResponse(Long id, Long clientId, String clientName, LocalDate receivedDate, BigDecimal amount,
        String paymentMode, String referenceNumber, String notes, Long recordedByUserId, LocalDateTime createdAt) {}
    public record DocumentRequestDto(@NotNull Long clientId, Long registrationId, Long obligationId, @NotNull Long uploadedByUserId,
        @NotBlank @Size(max=50) String documentType, @NotBlank @Size(max=255) String originalFilename,
        @NotBlank @Size(max=1024) String storageKey, @Size(max=150) String mimeType, @PositiveOrZero Long fileSize,
        @Size(max=64) String checksumSha256, @Size(max=30) String taxPeriod, @NotBlank @Size(max=30) String verificationStatus) {}
    public record DocumentResponse(Long id, Long clientId, Long registrationId, Long obligationId, Long uploadedByUserId,
        String documentType, String originalFilename, String storageKey, String mimeType, Long fileSize,
        String checksumSha256, String taxPeriod, String verificationStatus, LocalDateTime createdAt) {}
}
