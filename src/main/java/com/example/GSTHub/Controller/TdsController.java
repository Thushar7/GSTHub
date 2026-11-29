package com.example.GSTHub.Controller;
import com.example.GSTHub.DTO.ApiDtos.*;
import com.example.GSTHub.Service.TaxAndAccountingService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/tds")
public class TdsController {
    private final TaxAndAccountingService service;
    public TdsController(TaxAndAccountingService service) { this.service=service; }
    @PostMapping public ResponseEntity<TaxRecordResponse> create(@Valid @RequestBody TdsRequest x) { return ResponseEntity.status(201).body(service.tdsCreate(x)); }
    @GetMapping public PageResponse<TaxRecordResponse> list(@RequestParam(required=false) Long clientId,@RequestParam(required=false) String financialYear,@RequestParam(required=false) String status,@PageableDefault(size=20,sort="id") Pageable p) { return PageResponse.from(service.tdsList(clientId,financialYear,status,p)); }
    @GetMapping("/{id}") public TaxRecordResponse get(@PathVariable Long id) { return service.tdsGet(id); }
    @PutMapping("/{id}") public TaxRecordResponse update(@PathVariable Long id,@Valid @RequestBody TdsRequest x) { return service.tdsUpdate(id,x); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { service.tdsDelete(id); return ResponseEntity.noContent().build(); }
}
