package com.example.GSTHub.Service;

import com.example.GSTHub.DTO.ApiDtos.*;
import com.example.GSTHub.Model.*;
import com.example.GSTHub.Repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service @Transactional
public class StaffServiceImpl implements StaffService {
    private final UserRepository users; private final RoleRepository roles; private final ClientRepository clients; private final ClientAssignmentRepository assignments;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    public StaffServiceImpl(UserRepository users, RoleRepository roles, ClientRepository clients, ClientAssignmentRepository assignments) { this.users=users; this.roles=roles; this.clients=clients; this.assignments=assignments; }
    @Transactional(readOnly=true) public Page<StaffResponse> list(Pageable p) { return users.findAll(p).map(StaffServiceImpl::view); }
    @Transactional(readOnly=true) public StaffResponse get(Long id) { return view(user(id)); }
    public StaffResponse create(StaffRequest x) {
        if (users.existsByEmail(x.email())) throw new ConflictException("Staff email already exists");
        User u = new User(); u.setRole(role(x.roleId())); u.setName(x.name()); u.setEmail(x.email().toLowerCase());
        u.setPasswordHash(encoder.encode(x.password())); u.setPhone(x.phone()); u.setActive(x.active() == null || x.active());
        u.setCreatedAt(LocalDateTime.now()); u.setUpdatedAt(u.getCreatedAt()); return view(users.save(u));
    }
    public StaffResponse update(Long id, StaffUpdateRequest x) {
        User u = user(id); User owner = users.findByEmail(x.email()).orElse(null);
        if (owner != null && !owner.getId().equals(id)) throw new ConflictException("Staff email already exists");
        u.setRole(role(x.roleId())); u.setName(x.name()); u.setEmail(x.email().toLowerCase()); u.setPhone(x.phone());
        if (x.active() != null) u.setActive(x.active()); u.setUpdatedAt(LocalDateTime.now()); return view(users.save(u));
    }
    public void deactivate(Long id) { User u=user(id); u.setActive(false); u.setUpdatedAt(LocalDateTime.now()); }
    public AssignmentResponse assign(AssignmentRequest x) {
        Client c=clients.findById(x.clientId()).orElseThrow(()->new ResourceNotFoundException("Client not found"));
        User u=user(x.staffId()), by=user(x.assignedByUserId());
        if (!Boolean.TRUE.equals(u.getActive())) throw new ConflictException("Inactive staff cannot be assigned clients");
        ClientAssignment a=new ClientAssignment(); a.setClient(c); a.setUser(u); a.setAssignedBy(by); a.setStartDate(LocalDate.now()); a.setActive(true);
        return assignmentView(assignments.save(a));
    }
    @Transactional(readOnly=true) public Page<AssignmentResponse> byStaff(Long id, Pageable p) { return assignments.findByUserIdAndActiveTrue(id,p).map(StaffServiceImpl::assignmentView); }
    private User user(Long id) { return users.findById(id).orElseThrow(()->new ResourceNotFoundException("Staff user " + id + " not found")); }
    private Role role(Long id) { return roles.findById(id).orElseThrow(()->new ResourceNotFoundException("Role " + id + " not found")); }
    public static StaffResponse view(User u) { return new StaffResponse(u.getId(),u.getRole().getId(),u.getRole().getName(),u.getName(),u.getEmail(),u.getPhone(),u.getActive(),u.getCreatedAt(),u.getUpdatedAt()); }
    public static AssignmentResponse assignmentView(ClientAssignment a) { return new AssignmentResponse(a.getId(),a.getClient().getId(),a.getClient().getBusinessName(),a.getUser().getId(),a.getUser().getName(),a.getAssignedBy().getId(),a.getStartDate(),a.getEndDate(),a.getActive()); }
}
