package com.example.GSTHub.Controller;
import com.example.GSTHub.DTO.ApiDtos.*;
import com.example.GSTHub.Service.OperationsService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.validation.annotation.Validated;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController @Validated @RequestMapping("/api/v1/itc-reconciliations")
public class ItcReconciliationController {
    private final OperationsService service;
    public ItcReconciliationController(OperationsService service) { this.service=service; }
    @PostMapping public ResponseEntity<ReconciliationResponse> create(@Valid @RequestBody ReconciliationRequest x) { return ResponseEntity.status(201).body(service.createRun(x)); }
    @GetMapping public PageResponse<ReconciliationResponse> list(@RequestParam(required=false) Long clientId,@PageableDefault(size=20,sort="id") Pageable p) { return PageResponse.from(service.reconciliations(clientId,p)); }
    @GetMapping("/client/{clientId}") public PageResponse<ReconciliationResponse> history(@PathVariable Long clientId,@PageableDefault(size=20,sort="id") Pageable p) { return PageResponse.from(service.reconciliations(clientId,p)); }
    @GetMapping("/{id}") public ReconciliationResponse get(@PathVariable Long id) { return service.reconciliation(id); }
    @PatchMapping("/{id}/status") public ReconciliationResponse status(@PathVariable Long id,@Valid @RequestBody ReconciliationStatusRequest x) { return service.updateRunStatus(id,x); }
    @GetMapping("/{id}/items") public PageResponse<ItcItemResponse> items(@PathVariable Long id,@RequestParam(required=false) String status,@PageableDefault(size=50,sort="id") Pageable p) { return PageResponse.from(service.reconciliationItems(id,status,p)); }
    @PostMapping("/{id}/items") public ResponseEntity<ItcItemResponse> addItem(@PathVariable Long id,@Valid @RequestBody ItcItemRequest x) { return ResponseEntity.status(201).body(service.createItem(id,x)); }
    @PatchMapping("/items/{itemId}/status") public ItcItemResponse itemStatus(@PathVariable Long itemId,@RequestParam @jakarta.validation.constraints.Pattern(regexp="MATCHED|MISMATCHED|PENDING") String status) { return service.updateItemStatus(itemId,status); }
}
