package com.example.GSTHub.Service;

import com.example.GSTHub.DTO.ApiDtos.*;
import com.example.GSTHub.Model.*;
import com.example.GSTHub.Repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service @Transactional
public class TaxAndAccountingServiceImpl implements TaxAndAccountingService {
    private final ItrRecordRepository itr; private final TdsRecordRepository tds; private final AccountingEntryRepository accounting; private final ClientRepository clients;
    public TaxAndAccountingServiceImpl(ItrRecordRepository itr,TdsRecordRepository tds,AccountingEntryRepository accounting,ClientRepository clients) { this.itr=itr; this.tds=tds; this.accounting=accounting; this.clients=clients; }
    @Transactional(readOnly=true) public Page<TaxRecordResponse> itrList(Long c,String y,String s,Pageable p) { return itr.filter(c,y,s,p).map(TaxAndAccountingServiceImpl::itrView); }
    @Transactional(readOnly=true) public TaxRecordResponse itrGet(Long id) { return itrView(itr.findById(id).orElseThrow(()->new ResourceNotFoundException("ITR record not found"))); }
    public TaxRecordResponse itrCreate(ItrRequest x) { if(itr.existsByClientIdAndFinancialYearAndReturnType(x.clientId(),x.financialYear(),x.returnType())) throw new ConflictException("ITR record already exists for client, year and return type"); ItrRecord r=new ItrRecord(); itrSet(r,x); r.setCreatedAt(LocalDateTime.now()); r.setUpdatedAt(r.getCreatedAt()); return itrView(itr.save(r)); }
    public TaxRecordResponse itrUpdate(Long id,ItrRequest x) { ItrRecord r=itr.findById(id).orElseThrow(()->new ResourceNotFoundException("ITR record not found")); itrSet(r,x); r.setUpdatedAt(LocalDateTime.now()); return itrView(r); }
    public void itrDelete(Long id) { itr.delete(itr.findById(id).orElseThrow(()->new ResourceNotFoundException("ITR record not found"))); }
    private void itrSet(ItrRecord r,ItrRequest x) { r.setClient(client(x.clientId())); r.setFinancialYear(x.financialYear()); r.setAssessmentYear(x.assessmentYear()); r.setReturnType(x.returnType().toUpperCase()); r.setStatus(x.status().toUpperCase()); r.setAcknowledgementReference(x.acknowledgementReference()); r.setFiledAt(x.filedAt()); r.setRemarks(x.remarks()); }
    @Transactional(readOnly=true) public Page<TaxRecordResponse> tdsList(Long c,String y,String s,Pageable p) { return tds.filter(c,y,s,p).map(TaxAndAccountingServiceImpl::tdsView); }
    @Transactional(readOnly=true) public TaxRecordResponse tdsGet(Long id) { return tdsView(tds.findById(id).orElseThrow(()->new ResourceNotFoundException("TDS record not found"))); }
    public TaxRecordResponse tdsCreate(TdsRequest x) { if(tds.existsByClientIdAndFinancialYearAndQuarterAndFormType(x.clientId(),x.financialYear(),x.quarter(),x.formType())) throw new ConflictException("TDS record already exists for client and period"); TdsRecord r=new TdsRecord(); tdsSet(r,x); r.setCreatedAt(LocalDateTime.now()); r.setUpdatedAt(r.getCreatedAt()); return tdsView(tds.save(r)); }
    public TaxRecordResponse tdsUpdate(Long id,TdsRequest x) { TdsRecord r=tds.findById(id).orElseThrow(()->new ResourceNotFoundException("TDS record not found")); tdsSet(r,x); r.setUpdatedAt(LocalDateTime.now()); return tdsView(r); }
    public void tdsDelete(Long id) { tds.delete(tds.findById(id).orElseThrow(()->new ResourceNotFoundException("TDS record not found"))); }
    private void tdsSet(TdsRecord r,TdsRequest x) { r.setClient(client(x.clientId())); r.setFinancialYear(x.financialYear()); r.setQuarter(x.quarter().toUpperCase()); r.setFormType(x.formType().toUpperCase()); r.setStatus(x.status().toUpperCase()); r.setAcknowledgementReference(x.acknowledgementReference()); r.setFiledAt(x.filedAt()); r.setRemarks(x.remarks()); }
    @Transactional(readOnly=true) public Page<AccountingResponse> accountingList(Long c,java.time.LocalDate from,java.time.LocalDate to,String type,Pageable p) { if(from!=null&&to!=null&&to.isBefore(from)) throw new IllegalArgumentException("to must not be before from"); return accounting.filter(c,from,to,type,p).map(TaxAndAccountingServiceImpl::accountingView); }
    @Transactional(readOnly=true) public AccountingResponse accountingGet(Long id) { return accountingView(accounting.findById(id).orElseThrow(()->new ResourceNotFoundException("Accounting entry not found"))); }
    public AccountingResponse accountingCreate(AccountingRequest x) { AccountingEntry a=new AccountingEntry(); accountingSet(a,x); a.setCreatedAt(LocalDateTime.now()); a.setUpdatedAt(a.getCreatedAt()); return accountingView(accounting.save(a)); }
    public AccountingResponse accountingUpdate(Long id,AccountingRequest x) { AccountingEntry a=accounting.findById(id).orElseThrow(()->new ResourceNotFoundException("Accounting entry not found")); accountingSet(a,x); a.setUpdatedAt(LocalDateTime.now()); return accountingView(a); }
    public void accountingDelete(Long id) { accounting.delete(accounting.findById(id).orElseThrow(()->new ResourceNotFoundException("Accounting entry not found"))); }
    private void accountingSet(AccountingEntry a,AccountingRequest x) {
        boolean debit=x.debit().compareTo(BigDecimal.ZERO)>0, credit=x.credit().compareTo(BigDecimal.ZERO)>0;
        if(debit==credit) throw new IllegalArgumentException("Exactly one of debit or credit must be greater than zero");
        a.setClient(client(x.clientId())); a.setTransactionDate(x.transactionDate()); a.setTransactionType(x.transactionType().toUpperCase()); a.setDescription(x.description()); a.setReferenceNumber(x.referenceNumber()); a.setDebit(x.debit()); a.setCredit(x.credit());
    }
    private Client client(Long id) { return clients.findById(id).orElseThrow(()->new ResourceNotFoundException("Client " + id + " not found")); }
    private static TaxRecordResponse itrView(ItrRecord r) { return new TaxRecordResponse(r.getId(),r.getClient().getId(),r.getClient().getBusinessName(),r.getFinancialYear(),r.getAssessmentYear(),null,null,r.getReturnType(),r.getStatus(),r.getAcknowledgementReference(),r.getFiledAt(),r.getRemarks(),r.getCreatedAt(),r.getUpdatedAt()); }
    private static TaxRecordResponse tdsView(TdsRecord r) { return new TaxRecordResponse(r.getId(),r.getClient().getId(),r.getClient().getBusinessName(),r.getFinancialYear(),null,r.getQuarter(),r.getFormType(),null,r.getStatus(),r.getAcknowledgementReference(),r.getFiledAt(),r.getRemarks(),r.getCreatedAt(),r.getUpdatedAt()); }
    private static AccountingResponse accountingView(AccountingEntry a) { return new AccountingResponse(a.getId(),a.getClient().getId(),a.getClient().getBusinessName(),a.getTransactionDate(),a.getTransactionType(),a.getDescription(),a.getReferenceNumber(),a.getDebit(),a.getCredit(),a.getCreatedAt(),a.getUpdatedAt()); }
}
