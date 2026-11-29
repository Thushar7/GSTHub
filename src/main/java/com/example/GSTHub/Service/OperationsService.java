package com.example.GSTHub.Service;

import com.example.GSTHub.DTO.ApiDtos.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
public interface OperationsService {
    Page<RegistrationResponse> registrations(Long clientId,Pageable p);
    RegistrationResponse registration(Long id);
    RegistrationResponse createRegistration(RegistrationRequest x);
    RegistrationResponse updateRegistration(Long id,RegistrationStatusRequest x);
    Page<FollowUpResponse> followUps(Long clientId,Long staffId,String status,Boolean overdue,Pageable p);
    FollowUpResponse followUpById(Long id);
    FollowUpResponse createFollowUp(FollowUpRequest x);
    FollowUpResponse updateFollowUp(Long id,FollowUpRequest x);
    FollowUpResponse completeFollowUp(Long id,FollowUpCompleteRequest x);
    Page<ReconciliationResponse> reconciliations(Long clientId,Pageable p);
    ReconciliationResponse reconciliation(Long id);
    ReconciliationResponse createRun(ReconciliationRequest x);
    ReconciliationResponse updateRunStatus(Long id,ReconciliationStatusRequest x);
    Page<ItcItemResponse> reconciliationItems(Long runId,String status,Pageable p);
    ItcItemResponse createItem(Long runId,ItcItemRequest x);
    ItcItemResponse updateItemStatus(Long itemId,String status);
}
