package com.example.GSTHub.Service;

import com.example.GSTHub.DTO.ApiDtos.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
public interface TaxAndAccountingService {
    Page<TaxRecordResponse> itrList(Long c,String y,String s,Pageable p);
    TaxRecordResponse itrGet(Long id);
    TaxRecordResponse itrCreate(ItrRequest x);
    TaxRecordResponse itrUpdate(Long id,ItrRequest x);
    void itrDelete(Long id);
    Page<TaxRecordResponse> tdsList(Long c,String y,String s,Pageable p);
    TaxRecordResponse tdsGet(Long id);
    TaxRecordResponse tdsCreate(TdsRequest x);
    TaxRecordResponse tdsUpdate(Long id,TdsRequest x);
    void tdsDelete(Long id);
    Page<AccountingResponse> accountingList(Long c,java.time.LocalDate from,java.time.LocalDate to,String type,Pageable p);
    AccountingResponse accountingGet(Long id);
    AccountingResponse accountingCreate(AccountingRequest x);
    AccountingResponse accountingUpdate(Long id,AccountingRequest x);
    void accountingDelete(Long id);
}
