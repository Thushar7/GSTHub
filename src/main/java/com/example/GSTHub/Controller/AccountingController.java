package com.example.GSTHub.Controller;
import com.example.GSTHub.DTO.ApiDtos.*;
import com.example.GSTHub.Service.TaxAndAccountingService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
@RestController @RequestMapping("/api/v1/accounting")
public class AccountingController {
    private final TaxAndAccountingService service;
    public AccountingController(TaxAndAccountingService service) { this.service=service; }
    @PostMapping public ResponseEntity<AccountingResponse> create(@Valid @RequestBody AccountingRequest x) { return ResponseEntity.status(201).body(service.accountingCreate(x)); }
    @GetMapping public PageResponse<AccountingResponse> list(@RequestParam(required=false) Long clientId,@RequestParam(required=false) LocalDate from,@RequestParam(required=false) LocalDate to,@RequestParam(required=false) String transactionType,@PageableDefault(size=50,sort="transactionDate") Pageable p) { return PageResponse.from(service.accountingList(clientId,from,to,transactionType,p)); }
    @GetMapping("/client/{clientId}") public PageResponse<AccountingResponse> byClient(@PathVariable Long clientId,@PageableDefault(size=50,sort="transactionDate") Pageable p) { return PageResponse.from(service.accountingList(clientId,null,null,null,p)); }
    @GetMapping("/{id}") public AccountingResponse get(@PathVariable Long id) { return service.accountingGet(id); }
    @PutMapping("/{id}") public AccountingResponse update(@PathVariable Long id,@Valid @RequestBody AccountingRequest x) { return service.accountingUpdate(id,x); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { service.accountingDelete(id); return ResponseEntity.noContent().build(); }
}
