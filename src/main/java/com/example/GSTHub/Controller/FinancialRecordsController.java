package com.example.GSTHub.Controller;

import com.example.GSTHub.DTO.ApiDtos.*;
import com.example.GSTHub.Model.*;
import com.example.GSTHub.Repository.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1")
public class FinancialRecordsController {
    private final PaymentRepository payments;
    private final DocumentRepository documents;
    private final ClientRepository clients;
    private final UserRepository users;
    private final ClientRegistrationRepository registrations;
    private final ComplianceObligationRepository obligations;

    public FinancialRecordsController(PaymentRepository payments, DocumentRepository documents, ClientRepository clients,
                                      UserRepository users, ClientRegistrationRepository registrations,
                                      ComplianceObligationRepository obligations) {
        this.payments=payments; this.documents=documents; this.clients=clients; this.users=users;
        this.registrations=registrations; this.obligations=obligations;
    }

    @PostMapping("/payments")
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody PaymentRequest x) {
        Payment p=new Payment(); p.setClient(clients.findById(x.clientId()).orElseThrow(()->new com.example.GSTHub.Service.ResourceNotFoundException("Client not found")));
        p.setRecordedBy(users.findById(x.recordedByUserId()).orElseThrow(()->new com.example.GSTHub.Service.ResourceNotFoundException("Recorder not found")));
        p.setReceivedDate(x.receivedDate()); p.setAmount(x.amount()); p.setPaymentMode(x.paymentMode().toUpperCase());
        p.setReferenceNumber(x.referenceNumber()); p.setNotes(x.notes()); p.setCreatedAt(LocalDateTime.now());
        return ResponseEntity.status(201).body(paymentView(payments.save(p)));
    }
    @GetMapping("/payments")
    public PageResponse<PaymentResponse> listPayments(@RequestParam(required=false) Long clientId,@PageableDefault(size=20,sort="id") Pageable page) {
        return PageResponse.from((clientId==null?payments.findAll(page):payments.findByClientId(clientId,page)).map(FinancialRecordsController::paymentView));
    }
    @GetMapping("/payments/{id}")
    public PaymentResponse getPayment(@PathVariable Long id) { return paymentView(payments.findById(id).orElseThrow(()->new com.example.GSTHub.Service.ResourceNotFoundException("Payment not found"))); }

    @PostMapping("/documents")
    public ResponseEntity<DocumentResponse> createDocument(@Valid @RequestBody DocumentRequestDto x) {
        Document d=new Document(); d.setClient(clients.findById(x.clientId()).orElseThrow(()->new com.example.GSTHub.Service.ResourceNotFoundException("Client not found")));
        d.setUploadedBy(users.findById(x.uploadedByUserId()).orElseThrow(()->new com.example.GSTHub.Service.ResourceNotFoundException("Uploader not found")));
        if(x.registrationId()!=null) d.setRegistration(registrations.findById(x.registrationId()).orElseThrow(()->new com.example.GSTHub.Service.ResourceNotFoundException("Registration not found")));
        if(x.obligationId()!=null) d.setObligation(obligations.findById(x.obligationId()).orElseThrow(()->new com.example.GSTHub.Service.ResourceNotFoundException("Obligation not found")));
        d.setDocumentType(x.documentType().toUpperCase()); d.setOriginalFilename(x.originalFilename()); d.setStorageKey(x.storageKey());
        d.setMimeType(x.mimeType()); d.setFileSize(x.fileSize()); d.setChecksumSha256(x.checksumSha256()); d.setTaxPeriod(x.taxPeriod());
        d.setVerificationStatus(x.verificationStatus().toUpperCase()); d.setCreatedAt(LocalDateTime.now());
        return ResponseEntity.status(201).body(documentView(documents.save(d)));
    }
    @GetMapping("/documents")
    public PageResponse<DocumentResponse> listDocuments(@RequestParam(required=false) Long clientId,@RequestParam(required=false) Long obligationId,
        @RequestParam(required=false) String verificationStatus,@PageableDefault(size=20,sort="id") Pageable page) {
        var result=clientId!=null?documents.findByClientId(clientId,page):obligationId!=null?documents.findByObligationId(obligationId,page):verificationStatus!=null?documents.findByVerificationStatus(verificationStatus.toUpperCase(),page):documents.findAll(page);
        return PageResponse.from(result.map(FinancialRecordsController::documentView));
    }
    @GetMapping("/documents/{id}")
    public DocumentResponse getDocument(@PathVariable Long id) { return documentView(documents.findById(id).orElseThrow(()->new com.example.GSTHub.Service.ResourceNotFoundException("Document not found"))); }

    private static PaymentResponse paymentView(Payment p) { return new PaymentResponse(p.getId(),p.getClient().getId(),p.getClient().getBusinessName(),p.getReceivedDate(),p.getAmount(),p.getPaymentMode(),p.getReferenceNumber(),p.getNotes(),p.getRecordedBy().getId(),p.getCreatedAt()); }
    private static DocumentResponse documentView(Document d) { return new DocumentResponse(d.getId(),d.getClient().getId(),d.getRegistration()==null?null:d.getRegistration().getId(),d.getObligation()==null?null:d.getObligation().getId(),d.getUploadedBy().getId(),d.getDocumentType(),d.getOriginalFilename(),d.getStorageKey(),d.getMimeType(),d.getFileSize(),d.getChecksumSha256(),d.getTaxPeriod(),d.getVerificationStatus(),d.getCreatedAt()); }
}
