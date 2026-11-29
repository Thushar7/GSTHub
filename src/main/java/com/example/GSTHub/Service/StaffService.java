package com.example.GSTHub.Service;

import com.example.GSTHub.DTO.ApiDtos.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
public interface StaffService {
    Page<StaffResponse> list(Pageable p);
    StaffResponse get(Long id);
    StaffResponse create(StaffRequest x);
    StaffResponse update(Long id, StaffUpdateRequest x);
    void deactivate(Long id);
    AssignmentResponse assign(AssignmentRequest x);
    Page<AssignmentResponse> byStaff(Long id, Pageable p);
}
