package com.example.GSTHub.Service;

import com.example.GSTHub.DTO.ApiDtos.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
public interface ComplianceService {
    Page<FilingResponse> list(Long clientId,String year,String period,String status,String returnType,Pageable p);
    FilingResponse get(Long id);
    FilingResponse create(FilingRequest x);
    FilingResponse update(Long id,FilingRequest x);
    FilingResponse status(Long id,FilingStatusRequest x);
}
