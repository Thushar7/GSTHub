package com.example.GSTHub.Service;

import com.example.GSTHub.DTO.ApiDtos.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
public interface ClientService {
    Page<ClientResponse> list(String status, String q, Pageable p);
    ClientResponse get(Long id);
    ClientResponse create(ClientRequest in);
    ClientResponse update(Long id, ClientRequest in);
    void delete(Long id);
}
