package com.example.GSTHub.Controller;
import com.example.GSTHub.DTO.ApiDtos.*;
import com.example.GSTHub.Service.ClientService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
@RestController @RequestMapping("/api/v1/clients")
public class ClientController {
    private final ClientService service;
    public ClientController(ClientService service) { this.service=service; }
    @PostMapping public ResponseEntity<ClientResponse> create(@Valid @RequestBody ClientRequest request) { ClientResponse r=service.create(request); URI u=ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(r.id()).toUri(); return ResponseEntity.created(u).body(r); }
    @GetMapping public PageResponse<ClientResponse> list(@RequestParam(required=false) String q,@RequestParam(required=false) String status,@PageableDefault(size=20,sort="id") Pageable p) { return PageResponse.from(service.list(status,q,p)); }
    @GetMapping("/{id}") public ClientResponse get(@PathVariable Long id) { return service.get(id); }
    @PutMapping("/{id}") public ClientResponse update(@PathVariable Long id,@Valid @RequestBody ClientRequest request) { return service.update(id,request); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { service.delete(id); return ResponseEntity.noContent().build(); }
}
