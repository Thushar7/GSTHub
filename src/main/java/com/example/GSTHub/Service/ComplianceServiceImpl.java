package com.example.GSTHub.Service;

import com.example.GSTHub.DTO.ApiDtos.*;
import com.example.GSTHub.Model.*;
import com.example.GSTHub.Repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service @Transactional
public class ComplianceServiceImpl implements ComplianceService {
    private final ComplianceObligationRepository obligations; private final ClientRepository clients; private final ClientRegistrationRepository registrations;
    private final UserRepository users; private final ServiceTypeRepository types;
    public ComplianceServiceImpl(ComplianceObligationRepository obligations, ClientRepository clients, ClientRegistrationRepository registrations, UserRepository users, ServiceTypeRepository types) { this.obligations=obligations; this.clients=clients; this.registrations=registrations; this.users=users; this.types=types; }
    @Transactional(readOnly=true) public Page<FilingResponse> list(Long clientId,String year,String period,String status,String returnType,Pageable p) {
        java.time.LocalDate from=null,to=null;
        if (period!=null&&!period.isBlank()) { try { java.time.YearMonth ym=java.time.YearMonth.parse(period); from=ym.atDay(1); to=ym.atEndOfMonth(); } catch(Exception e) { throw new IllegalArgumentException("period must use YYYY-MM"); } }
        String code=returnType==null?null:returnType.replace("-", "");
        return obligations.filter(clientId,year,status,code,from,to,p).map(ComplianceServiceImpl::view);
    }
    @Transactional(readOnly=true) public FilingResponse get(Long id) { return view(obligation(id)); }
    public FilingResponse create(FilingRequest x) {
        if (x.periodEnd().isBefore(x.periodStart())) throw new IllegalArgumentException("periodEnd must not be before periodStart");
        ComplianceObligation o=new ComplianceObligation(); set(o,x); o.setCreatedAt(LocalDateTime.now()); o.setUpdatedAt(o.getCreatedAt()); return view(obligations.save(o));
    }
    public FilingResponse update(Long id,FilingRequest x) { ComplianceObligation o=obligation(id); set(o,x); o.setUpdatedAt(LocalDateTime.now()); return view(o); }
    public FilingResponse status(Long id,FilingStatusRequest x) { ComplianceObligation o=obligation(id); o.setStatus(x.status().toUpperCase()); if ("FILED".equalsIgnoreCase(x.status())) o.setFiledAt(LocalDateTime.now()); o.setAcknowledgementReference(x.acknowledgementReference()); o.setUpdatedAt(LocalDateTime.now()); return view(o); }
    private void set(ComplianceObligation o,FilingRequest x) {
        Client c=clients.findById(x.clientId()).orElseThrow(()->new ResourceNotFoundException("Client not found"));
        ServiceType t=types.findByCode(x.returnType().replace("-", "")).orElseThrow(()->new ResourceNotFoundException("Service type " + x.returnType() + " not configured"));
        o.setClient(c); o.setServiceType(t); o.setFinancialYear(x.financialYear()); o.setPeriodStart(x.periodStart()); o.setPeriodEnd(x.periodEnd()); o.setDueDate(x.dueDate()); o.setStatus(x.status().toUpperCase()); o.setReviewStatus(x.reviewStatus()); o.setRemarks(x.remarks()); o.setAcknowledgementReference(x.acknowledgementReference());
        if (x.registrationId()!=null) { ClientRegistration r=registrations.findById(x.registrationId()).orElseThrow(()->new ResourceNotFoundException("Registration not found")); if(!r.getClient().getId().equals(c.getId())) throw new IllegalArgumentException("Registration does not belong to client"); o.setRegistration(r); } else o.setRegistration(null);
        if(x.assignedToUserId()!=null) o.setAssignedTo(users.findById(x.assignedToUserId()).orElseThrow(()->new ResourceNotFoundException("Assignee not found"))); else o.setAssignedTo(null);
        if("FILED".equalsIgnoreCase(x.status())) o.setFiledAt(LocalDateTime.now());
    }
    private ComplianceObligation obligation(Long id) { return obligations.findById(id).orElseThrow(()->new ResourceNotFoundException("GST filing " + id + " not found")); }
    public static FilingResponse view(ComplianceObligation o) { return new FilingResponse(o.getId(),o.getClient().getId(),o.getClient().getBusinessName(),o.getRegistration()==null?null:o.getRegistration().getId(),o.getAssignedTo()==null?null:o.getAssignedTo().getId(),o.getServiceType().getCode(),o.getFinancialYear(),o.getPeriodStart(),o.getPeriodEnd(),o.getDueDate(),o.getStatus(),o.getReviewStatus(),o.getFiledAt(),o.getAcknowledgementReference(),o.getRemarks(),o.getCreatedAt(),o.getUpdatedAt()); }
}
