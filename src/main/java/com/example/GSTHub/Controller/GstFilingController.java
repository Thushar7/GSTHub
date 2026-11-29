package com.example.GSTHub.Controller;
import com.example.GSTHub.DTO.ApiDtos.*;
import com.example.GSTHub.Service.ComplianceService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/gst-filings")
public class GstFilingController {
    private final ComplianceService service;
    public GstFilingController(ComplianceService service) { this.service=service; }
    @PostMapping public ResponseEntity<FilingResponse> create(@Valid @RequestBody FilingRequest x) { return ResponseEntity.status(201).body(service.create(x)); }
    @GetMapping public PageResponse<FilingResponse> list(@RequestParam(required=false) Long clientId,@RequestParam(required=false) String financialYear,@RequestParam(required=false) String period,@RequestParam(required=false) String status,@RequestParam(required=false) String returnType,@PageableDefault(size=20,sort="id") Pageable p) { return PageResponse.from(service.list(clientId,financialYear,period,status,returnType,p)); }
    @GetMapping("/client/{clientId}") public PageResponse<FilingResponse> byClient(@PathVariable Long clientId,@PageableDefault(size=20,sort="id") Pageable p) { return PageResponse.from(service.list(clientId,null,null,null,null,p)); }
    @GetMapping("/{id}") public FilingResponse get(@PathVariable Long id) { return service.get(id); }
    @PutMapping("/{id}") public FilingResponse update(@PathVariable Long id,@Valid @RequestBody FilingRequest x) { return service.update(id,x); }
    @PatchMapping("/{id}/status") public FilingResponse status(@PathVariable Long id,@Valid @RequestBody FilingStatusRequest x) { return service.status(id,x); }
}
