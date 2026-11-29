package com.example.GSTHub.Controller;
import com.example.GSTHub.DTO.ApiDtos.*;
import com.example.GSTHub.Service.TaxAndAccountingService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/itr")
public class ItrController {
    private final TaxAndAccountingService service;
    public ItrController(TaxAndAccountingService service) { this.service=service; }
    @PostMapping public ResponseEntity<TaxRecordResponse> create(@Valid @RequestBody ItrRequest x) { return ResponseEntity.status(201).body(service.itrCreate(x)); }
    @GetMapping public PageResponse<TaxRecordResponse> list(@RequestParam(required=false) Long clientId,@RequestParam(required=false) String financialYear,@RequestParam(required=false) String status,@PageableDefault(size=20,sort="id") Pageable p) { return PageResponse.from(service.itrList(clientId,financialYear,status,p)); }
    @GetMapping("/{id}") public TaxRecordResponse get(@PathVariable Long id) { return service.itrGet(id); }
    @PutMapping("/{id}") public TaxRecordResponse update(@PathVariable Long id,@Valid @RequestBody ItrRequest x) { return service.itrUpdate(id,x); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { service.itrDelete(id); return ResponseEntity.noContent().build(); }
}
