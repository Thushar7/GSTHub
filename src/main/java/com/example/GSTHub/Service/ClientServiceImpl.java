package com.example.GSTHub.Service;

import com.example.GSTHub.DTO.ApiDtos.*;
import com.example.GSTHub.Model.Client;
import com.example.GSTHub.Repository.ClientRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service @Transactional
public class ClientServiceImpl implements ClientService {
    private final ClientRepository clients;
    public ClientServiceImpl(ClientRepository clients) { this.clients = clients; }
    @Transactional(readOnly=true) public Page<ClientResponse> list(String status, String q, Pageable p) {
        Page<Client> result = q != null && !q.isBlank() ? clients.search(q.trim(), p) :
                status != null ? clients.findByStatusIgnoreCase(status, p) : clients.findAll(p);
        return result.map(ClientServiceImpl::view);
    }
    @Transactional(readOnly=true) public ClientResponse get(Long id) { return view(client(id)); }
    public ClientResponse create(ClientRequest in) {
        if (clients.existsByClientCode(in.clientCode())) throw new ConflictException("Client code already exists");
        Client c = new Client(); apply(c, in); c.setCreatedAt(LocalDateTime.now()); c.setUpdatedAt(c.getCreatedAt());
        return view(clients.save(c));
    }
    public ClientResponse update(Long id, ClientRequest in) {
        Client c = client(id);
        if (!c.getClientCode().equals(in.clientCode()) && clients.existsByClientCode(in.clientCode())) throw new ConflictException("Client code already exists");
        apply(c, in); c.setUpdatedAt(LocalDateTime.now()); return view(clients.save(c));
    }
    public void delete(Long id) { clients.delete(client(id)); }
    private Client client(Long id) { return clients.findById(id).orElseThrow(() -> new ResourceNotFoundException("Client " + id + " not found")); }
    private static void apply(Client c, ClientRequest x) {
        c.setClientCode(x.clientCode().trim()); c.setBusinessName(x.businessName().trim()); c.setTradeName(x.tradeName());
        c.setPan(x.pan()); c.setContactPerson(x.contactPerson()); c.setPhone(x.phone()); c.setEmail(x.email());
        c.setAddress(x.address()); c.setState(x.state()); c.setStatus(x.status().trim().toUpperCase());
    }
    public static ClientResponse view(Client c) { return new ClientResponse(c.getId(), c.getClientCode(), c.getBusinessName(), c.getTradeName(), c.getPan(), c.getContactPerson(), c.getPhone(), c.getEmail(), c.getAddress(), c.getState(), c.getStatus(), c.getCreatedAt(), c.getUpdatedAt()); }
}
