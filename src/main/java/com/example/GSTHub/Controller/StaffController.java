package com.example.GSTHub.Controller;
import com.example.GSTHub.DTO.ApiDtos.*;
import com.example.GSTHub.Service.StaffService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
@RestController @RequestMapping("/api/v1/staff")
public class StaffController {
    private final StaffService service;
    public StaffController(StaffService service) { this.service=service; }
    @PostMapping public ResponseEntity<StaffResponse> create(@Valid @RequestBody StaffRequest x) { StaffResponse r=service.create(x); URI u=ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(r.id()).toUri(); return ResponseEntity.created(u).body(r); }
    @GetMapping public PageResponse<StaffResponse> list(@PageableDefault(size=20,sort="id") Pageable p) { return PageResponse.from(service.list(p)); }
    @GetMapping("/{id}") public StaffResponse get(@PathVariable Long id) { return service.get(id); }
    @PutMapping("/{id}") public StaffResponse update(@PathVariable Long id,@Valid @RequestBody StaffUpdateRequest x) { return service.update(id,x); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> deactivate(@PathVariable Long id) { service.deactivate(id); return ResponseEntity.noContent().build(); }
    @PostMapping("/assignments") public ResponseEntity<AssignmentResponse> assign(@Valid @RequestBody AssignmentRequest x) { return ResponseEntity.status(201).body(service.assign(x)); }
    @GetMapping("/{id}/assignments") public PageResponse<AssignmentResponse> assignments(@PathVariable Long id,@PageableDefault(size=20,sort="id") Pageable p) { return PageResponse.from(service.byStaff(id,p)); }
}
