package com.example.GSTHub.Controller;
import com.example.GSTHub.DTO.ApiDtos.*;
import com.example.GSTHub.Service.OperationsService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/follow-ups")
public class FollowUpController {
    private final OperationsService service;
    public FollowUpController(OperationsService service) { this.service=service; }
    @PostMapping public ResponseEntity<FollowUpResponse> create(@Valid @RequestBody FollowUpRequest x) { return ResponseEntity.status(201).body(service.createFollowUp(x)); }
    @GetMapping public PageResponse<FollowUpResponse> list(@RequestParam(required=false) Long clientId,@RequestParam(required=false) Long staffId,@RequestParam(required=false) String status,@RequestParam(required=false) Boolean overdue,@PageableDefault(size=20,sort="id") Pageable p) { return PageResponse.from(service.followUps(clientId,staffId,status,overdue,p)); }
    @GetMapping("/client/{clientId}") public PageResponse<FollowUpResponse> byClient(@PathVariable Long clientId,@PageableDefault(size=20,sort="id") Pageable p) { return PageResponse.from(service.followUps(clientId,null,null,null,p)); }
    @GetMapping("/staff/{staffId}") public PageResponse<FollowUpResponse> byStaff(@PathVariable Long staffId,@PageableDefault(size=20,sort="id") Pageable p) { return PageResponse.from(service.followUps(null,staffId,null,null,p)); }
    @GetMapping("/{id}") public FollowUpResponse get(@PathVariable Long id) { return service.followUpById(id); }
    @PutMapping("/{id}") public FollowUpResponse update(@PathVariable Long id,@Valid @RequestBody FollowUpRequest x) { return service.updateFollowUp(id,x); }
    @PatchMapping("/{id}/complete") public FollowUpResponse complete(@PathVariable Long id,@Valid @RequestBody(required=false) FollowUpCompleteRequest x) { return service.completeFollowUp(id,x==null?new FollowUpCompleteRequest(null,null):x); }
}
