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
public class OperationsServiceImpl implements OperationsService {
    private final ClientRepository clients; private final ClientRegistrationRepository registrations; private final UserRepository users;
    private final FollowUpRepository followUps; private final ReconciliationRunRepository runs; private final ReconciliationItemRepository items;
    private final ComplianceObligationRepository obligations;
    public OperationsServiceImpl(ClientRepository clients, ClientRegistrationRepository registrations, UserRepository users, FollowUpRepository followUps, ReconciliationRunRepository runs, ReconciliationItemRepository items, ComplianceObligationRepository obligations) { this.clients=clients; this.registrations=registrations; this.users=users; this.followUps=followUps; this.runs=runs; this.items=items; this.obligations=obligations; }
    @Transactional(readOnly=true) public Page<RegistrationResponse> registrations(Long clientId,Pageable p) { return (clientId==null?registrations.findAll(p):registrations.findByClientId(clientId,p)).map(OperationsServiceImpl::registrationView); }
    @Transactional(readOnly=true) public RegistrationResponse registration(Long id) { return registrationView(registrations.findById(id).orElseThrow(()->new ResourceNotFoundException("GST registration not found"))); }
    public RegistrationResponse createRegistration(RegistrationRequest x) {
        if(registrations.existsByGstin(x.gstin())) throw new ConflictException("GSTIN already registered");
        Client c=client(x.clientId());
        if(!x.stateCode().equals(x.gstin().substring(0,2))) throw new IllegalArgumentException("stateCode must match the GSTIN prefix");
        if(c.getPan()!=null&&!c.getPan().equalsIgnoreCase(x.gstin().substring(2,12))) throw new IllegalArgumentException("GSTIN PAN must match the client's PAN");
        ClientRegistration r=new ClientRegistration(); r.setClient(c); r.setGstin(x.gstin()); r.setStateCode(x.stateCode()); r.setRegistrationType(x.registrationType()); r.setRegistrationDate(x.registrationDate()); r.setRegistrationStatus(x.registrationStatus().toUpperCase()); return registrationView(registrations.save(r));
    }
    public RegistrationResponse updateRegistration(Long id,RegistrationStatusRequest x) { ClientRegistration r=registrations.findById(id).orElseThrow(()->new ResourceNotFoundException("GST registration not found")); r.setRegistrationStatus(x.registrationStatus().toUpperCase()); return registrationView(r); }
    @Transactional(readOnly=true) public Page<FollowUpResponse> followUps(Long clientId,Long staffId,String status,Boolean overdue,Pageable p) {
        Page<FollowUp> page;
        if(clientId!=null) page=status==null?followUps.findByClientId(clientId,p):followUps.findByClientIdAndStatus(clientId,status.toUpperCase(),p);
        else if(staffId!=null) page=status==null?followUps.findByAssignedToId(staffId,p):followUps.findByAssignedToIdAndStatus(staffId,status.toUpperCase(),p);
        else if(Boolean.TRUE.equals(overdue)) page=followUps.findByStatusAndFollowUpAtBefore("PENDING",LocalDateTime.now(),p);
        else if(status!=null) page=followUps.findByStatus(status.toUpperCase(),p);
        else page=followUps.findAll(p);
        return page.map(OperationsServiceImpl::followUpView);
    }
    @Transactional(readOnly=true) public FollowUpResponse followUpById(Long id) { return followUpView(followUp(id)); }
    public FollowUpResponse createFollowUp(FollowUpRequest x) { FollowUp f=new FollowUp(); followUpSet(f,x); f.setCreatedAt(LocalDateTime.now()); return followUpView(followUps.save(f)); }
    public FollowUpResponse updateFollowUp(Long id,FollowUpRequest x) { FollowUp f=followUp(id); followUpSet(f,x); return followUpView(f); }
    public FollowUpResponse completeFollowUp(Long id,FollowUpCompleteRequest x) { FollowUp f=followUp(id); f.setStatus("COMPLETED"); f.setOutcome(x.outcome()); f.setNextFollowUpAt(x.nextFollowUpAt()); return followUpView(f); }
    private void followUpSet(FollowUp f,FollowUpRequest x) {
        Client c=client(x.clientId()); f.setClient(c); f.setChannel(x.channel().toUpperCase()); f.setReason(x.reason()); f.setNotes(x.notes()); f.setFollowUpAt(x.followUpAt()); f.setOutcome(x.outcome()); f.setNextFollowUpAt(x.nextFollowUpAt()); f.setStatus(x.status().toUpperCase());
        if(x.obligationId()!=null) f.setObligation(obligations.findById(x.obligationId()).orElseThrow(()->new ResourceNotFoundException("GST filing obligation not found"))); else f.setObligation(null);
        if(x.assignedToUserId()!=null) f.setAssignedTo(users.findById(x.assignedToUserId()).orElseThrow(()->new ResourceNotFoundException("Assignee not found"))); else f.setAssignedTo(null);
    }
    @Transactional(readOnly=true) public Page<ReconciliationResponse> reconciliations(Long clientId,Pageable p) { Page<ReconciliationRun> result = clientId==null?runs.findAll(p):runs.findByClientId(clientId,p); return result.map(OperationsServiceImpl::runView); }
    @Transactional(readOnly=true) public ReconciliationResponse reconciliation(Long id) { return runView(run(id)); }
    public ReconciliationResponse createRun(ReconciliationRequest x) {
        Client c=client(x.clientId()); ClientRegistration r=registrations.findById(x.registrationId()).orElseThrow(()->new ResourceNotFoundException("Registration not found"));
        if(!r.getClient().getId().equals(c.getId())) throw new IllegalArgumentException("Registration does not belong to client");
        if(x.periodEnd().isBefore(x.periodStart())) throw new IllegalArgumentException("periodEnd must not be before periodStart");
        ReconciliationRun run=new ReconciliationRun(); run.setClient(c); run.setRegistration(r); run.setCreatedBy(users.findById(x.createdByUserId()).orElseThrow(()->new ResourceNotFoundException("Creator not found"))); run.setPeriodStart(x.periodStart()); run.setPeriodEnd(x.periodEnd()); run.setStatus(x.status()==null?"PENDING":x.status().toUpperCase()); run.setCreatedAt(LocalDateTime.now()); return runView(runs.save(run));
    }
    public ReconciliationResponse updateRunStatus(Long id,ReconciliationStatusRequest x) { ReconciliationRun run=run(id); run.setStatus(x.status().toUpperCase()); return runView(run); }
    @Transactional(readOnly=true) public Page<ItcItemResponse> reconciliationItems(Long runId,String status,Pageable p) {
        Page<ReconciliationItem> page=status==null?items.findByReconciliationRunId(runId,p):items.findByReconciliationRunIdAndMatchStatus(runId,status.toUpperCase(),p); return page.map(OperationsServiceImpl::itemView);
    }
    public ItcItemResponse createItem(Long runId,ItcItemRequest x) { ReconciliationItem i=new ReconciliationItem(); i.setReconciliationRun(run(runId)); itemSet(i,x); return itemView(items.save(i)); }
    public ItcItemResponse updateItemStatus(Long itemId,String status) { if(!java.util.Set.of("MATCHED","MISMATCHED","PENDING").contains(status.toUpperCase())) throw new IllegalArgumentException("status must be MATCHED, MISMATCHED, or PENDING"); ReconciliationItem i=items.findById(itemId).orElseThrow(()->new ResourceNotFoundException("ITC item not found")); i.setMatchStatus(status.toUpperCase()); return itemView(i); }
    private Client client(Long id) { return clients.findById(id).orElseThrow(()->new ResourceNotFoundException("Client " + id + " not found")); }
    private FollowUp followUp(Long id) { return followUps.findById(id).orElseThrow(()->new ResourceNotFoundException("Follow-up " + id + " not found")); }
    private ReconciliationRun run(Long id) { return runs.findById(id).orElseThrow(()->new ResourceNotFoundException("Reconciliation not found")); }
    private void itemSet(ReconciliationItem i,ItcItemRequest x) { i.setInvoiceNumber(x.invoiceNumber()); i.setSupplierGstin(x.supplierGstin()); i.setInvoiceDate(x.invoiceDate()); i.setPurchaseTaxableValue(x.purchaseTaxableValue()); i.setPortalTaxableValue(x.portalTaxableValue()); i.setPurchaseTaxAmount(x.purchaseTaxAmount()); i.setPortalTaxAmount(x.portalTaxAmount()); i.setMatchStatus(x.matchStatus().toUpperCase()); i.setRemarks(x.remarks()); }
    public static RegistrationResponse registrationView(ClientRegistration r) { return new RegistrationResponse(r.getId(),r.getClient().getId(),r.getClient().getBusinessName(),r.getGstin(),r.getStateCode(),r.getRegistrationType(),r.getRegistrationDate(),r.getRegistrationStatus()); }
    public static FollowUpResponse followUpView(FollowUp f) { return new FollowUpResponse(f.getId(),f.getClient().getId(),f.getClient().getBusinessName(),f.getObligation()==null?null:f.getObligation().getId(),f.getAssignedTo()==null?null:f.getAssignedTo().getId(),f.getAssignedTo()==null?null:f.getAssignedTo().getName(),f.getChannel(),f.getReason(),f.getNotes(),f.getFollowUpAt(),f.getOutcome(),f.getNextFollowUpAt(),f.getStatus(),f.getCreatedAt()); }
    public static ReconciliationResponse runView(ReconciliationRun r) { return new ReconciliationResponse(r.getId(),r.getClient().getId(),r.getClient().getBusinessName(),r.getRegistration().getId(),r.getCreatedBy().getId(),r.getPeriodStart(),r.getPeriodEnd(),r.getStatus(),r.getCreatedAt()); }
    public static ItcItemResponse itemView(ReconciliationItem i) { return new ItcItemResponse(i.getId(),i.getReconciliationRun().getId(),i.getInvoiceNumber(),i.getSupplierGstin(),i.getInvoiceDate(),i.getPurchaseTaxableValue(),i.getPortalTaxableValue(),i.getPurchaseTaxAmount(),i.getPortalTaxAmount(),i.getMatchStatus(),i.getRemarks()); }
}
