package com.example.GSTHub.Controller;
import com.example.GSTHub.DTO.ApiDtos.*;
import com.example.GSTHub.Service.OperationsService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/gst-registrations")
public class GstRegistrationController {
    private final OperationsService service;
    public GstRegistrationController(OperationsService service) { this.service=service; }
    @PostMapping public ResponseEntity<RegistrationResponse> create(@Valid @RequestBody RegistrationRequest x) { return ResponseEntity.status(201).body(service.createRegistration(x)); }
    @GetMapping public PageResponse<RegistrationResponse> list(@RequestParam(required=false) Long clientId,@PageableDefault(size=20,sort="id") Pageable p) { return PageResponse.from(service.registrations(clientId,p)); }
    @GetMapping("/client/{clientId}") public PageResponse<RegistrationResponse> byClient(@PathVariable Long clientId,@PageableDefault(size=20,sort="id") Pageable p) { return PageResponse.from(service.registrations(clientId,p)); }
    @GetMapping("/{id}") public RegistrationResponse get(@PathVariable Long id) { return service.registration(id); }
    @PatchMapping("/{id}/status") public RegistrationResponse status(@PathVariable Long id,@Valid @RequestBody RegistrationStatusRequest x) { return service.updateRegistration(id,x); }
}
