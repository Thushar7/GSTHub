package com.example.GSTHub.controller;

import com.example.GSTHub.Model.Role;
import com.example.GSTHub.Model.User;
import com.example.GSTHub.Repository.RoleRepository;
import com.example.GSTHub.Repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class AllApisIntegrationTest {
    ObjectMapper json = new ObjectMapper().findAndRegisterModules();
    @Autowired RoleRepository roles;
    @Autowired UserRepository users;
    @LocalServerPort int port;
    private String apiEmail;
    private RestClient client() { return RestClient.builder().baseUrl("http://localhost:"+port).defaultHeaders(h -> h.setBasicAuth(apiEmail, "api-test-password")).build(); }

    @Test
    void exerciseAllApiRoutes() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Role testRole = new Role(); testRole.setName("API-TEST-" + suffix);
        testRole = roles.save(testRole);
        long roleId = testRole.getId();
        apiEmail = "api-auth-" + suffix + "@example.test";
        User apiUser = new User(); apiUser.setRole(testRole); apiUser.setName("API Auth"); apiUser.setEmail(apiEmail);
        apiUser.setPasswordHash(new BCryptPasswordEncoder().encode("api-test-password")); apiUser.setActive(true);
        apiUser.setCreatedAt(LocalDateTime.now()); apiUser.setUpdatedAt(apiUser.getCreatedAt()); users.save(apiUser);

        String pan = "ABCDE" + String.format("%04d", Math.abs(suffix.hashCode() % 10000)) + "F";
        JsonNode client = post("/api/v1/clients", "{\"clientCode\":\"API-"+suffix+"\",\"businessName\":\"API Test Client\",\"pan\":\""+pan+"\",\"email\":\"client-"+suffix+"@example.test\",\"status\":\"ACTIVE\"}", 201);
        long clientId = client.get("id").asLong();
        get("/api/v1/clients", 200); get("/api/v1/clients/"+clientId, 200);
        put("/api/v1/clients/"+clientId, "{\"clientCode\":\"API-"+suffix+"\",\"businessName\":\"API Test Client Updated\",\"pan\":\""+pan+"\",\"status\":\"ACTIVE\"}", 200);

        JsonNode staff = post("/api/v1/staff", "{\"roleId\":"+roleId+",\"name\":\"API Tester\",\"email\":\"staff-"+suffix+"@example.test\",\"password\":\"LongTestPassword123\",\"active\":true}", 201);
        long staffId = staff.get("id").asLong();
        get("/api/v1/staff", 200); get("/api/v1/staff/"+staffId, 200);
        put("/api/v1/staff/"+staffId, "{\"roleId\":"+roleId+",\"name\":\"API Tester Updated\",\"email\":\"staff-"+suffix+"@example.test\",\"active\":true}", 200);
        post("/api/v1/staff/assignments", "{\"clientId\":"+clientId+",\"staffId\":"+staffId+",\"assignedByUserId\":"+staffId+"}", 201);
        get("/api/v1/staff/"+staffId+"/assignments", 200);

        String gstin = "29" + pan + "1Z5";
        JsonNode registration = post("/api/v1/gst-registrations", "{\"clientId\":"+clientId+",\"gstin\":\""+gstin+"\",\"stateCode\":\"29\",\"registrationType\":\"REGULAR\",\"registrationStatus\":\"ACTIVE\"}", 201);
        long registrationId = registration.get("id").asLong();
        get("/api/v1/gst-registrations", 200); get("/api/v1/gst-registrations?clientId="+clientId, 200);
        get("/api/v1/gst-registrations/client/"+clientId, 200); get("/api/v1/gst-registrations/"+registrationId, 200);
        patch("/api/v1/gst-registrations/"+registrationId+"/status", "{\"registrationStatus\":\"SUSPENDED\"}", 200);

        JsonNode payment=post("/api/v1/payments","{\"clientId\":"+clientId+",\"receivedDate\":\"2026-12-18\",\"amount\":500,\"paymentMode\":\"UPI\",\"referenceNumber\":\"PAY-"+suffix+"\",\"recordedByUserId\":"+staffId+"}",201);
        get("/api/v1/payments",200); get("/api/v1/payments?clientId="+clientId,200); get("/api/v1/payments/"+payment.get("id").asLong(),200);
        JsonNode document=post("/api/v1/documents","{\"clientId\":"+clientId+",\"registrationId\":"+registrationId+",\"uploadedByUserId\":"+staffId+",\"documentType\":\"GST_RETURN\",\"originalFilename\":\"return.pdf\",\"storageKey\":\"test/"+suffix+"/return.pdf\",\"mimeType\":\"application/pdf\",\"fileSize\":1024,\"verificationStatus\":\"PENDING\"}",201);
        get("/api/v1/documents",200); get("/api/v1/documents?clientId="+clientId,200); get("/api/v1/documents?verificationStatus=PENDING",200);
        get("/api/v1/documents/"+document.get("id").asLong(),200);

        String filing = "{\"clientId\":"+clientId+",\"registrationId\":"+registrationId+",\"assignedToUserId\":"+staffId+",\"financialYear\":\"2026-27\",\"periodStart\":\"2026-04-01\",\"periodEnd\":\"2026-04-30\",\"dueDate\":\"2026-05-20\",\"returnType\":\"GSTR-3B\",\"status\":\"PENDING\"}";
        JsonNode filingResponse = post("/api/v1/gst-filings", filing, 201); long filingId = filingResponse.get("id").asLong();
        get("/api/v1/gst-filings", 200); get("/api/v1/gst-filings?clientId="+clientId+"&financialYear=2026-27&period=2026-04&returnType=GSTR-3B", 200);
        get("/api/v1/gst-filings/client/"+clientId, 200); get("/api/v1/gst-filings/"+filingId, 200);
        put("/api/v1/gst-filings/"+filingId, filing, 200); patch("/api/v1/gst-filings/"+filingId+"/status", "{\"status\":\"FILED\",\"acknowledgementReference\":\"ACK-"+suffix+"\"}", 200);

        JsonNode reconciliation = post("/api/v1/itc-reconciliations", "{\"clientId\":"+clientId+",\"registrationId\":"+registrationId+",\"createdByUserId\":"+staffId+",\"periodStart\":\"2026-04-01\",\"periodEnd\":\"2026-04-30\"}", 201);
        long reconciliationId = reconciliation.get("id").asLong();
        get("/api/v1/itc-reconciliations", 200); get("/api/v1/itc-reconciliations?clientId="+clientId, 200);
        get("/api/v1/itc-reconciliations/client/"+clientId, 200); get("/api/v1/itc-reconciliations/"+reconciliationId, 200);
        patch("/api/v1/itc-reconciliations/"+reconciliationId+"/status", "{\"status\":\"IN_PROGRESS\"}", 200);
        post("/api/v1/itc-reconciliations/"+reconciliationId+"/items", "{\"invoiceNumber\":\"INV-"+suffix+"\",\"matchStatus\":\"PENDING\"}", 201);
        get("/api/v1/itc-reconciliations/"+reconciliationId+"/items", 200);
        get("/api/v1/itc-reconciliations/"+reconciliationId+"/items?status=PENDING", 200);

        JsonNode followUp = post("/api/v1/follow-ups", "{\"clientId\":"+clientId+",\"assignedToUserId\":"+staffId+",\"channel\":\"EMAIL\",\"reason\":\"API test\",\"followUpAt\":\""+LocalDateTime.now().plusDays(1)+"\",\"status\":\"PENDING\"}", 201);
        long followUpId = followUp.get("id").asLong();
        get("/api/v1/follow-ups", 200); get("/api/v1/follow-ups?clientId="+clientId, 200);
        get("/api/v1/follow-ups?staffId="+staffId, 200); get("/api/v1/follow-ups?status=PENDING", 200);
        get("/api/v1/follow-ups?overdue=true", 200); get("/api/v1/follow-ups/client/"+clientId, 200);
        get("/api/v1/follow-ups/staff/"+staffId, 200); get("/api/v1/follow-ups/"+followUpId, 200);
        put("/api/v1/follow-ups/"+followUpId, "{\"clientId\":"+clientId+",\"assignedToUserId\":"+staffId+",\"channel\":\"EMAIL\",\"reason\":\"Updated API test\",\"followUpAt\":\""+LocalDateTime.now().plusDays(1)+"\",\"status\":\"PENDING\"}", 200);
        patch("/api/v1/follow-ups/"+followUpId+"/complete", "{\"outcome\":\"Done\"}", 200);

        post("/api/v1/itr", "{\"clientId\":"+clientId+",\"financialYear\":\"2026-27\",\"assessmentYear\":\"2027-28\",\"returnType\":\"ITR-1\",\"status\":\"PENDING\"}", 201);
        get("/api/v1/itr", 200); get("/api/v1/itr?clientId="+clientId+"&financialYear=2026-27&status=PENDING", 200);

        post("/api/v1/tds", "{\"clientId\":"+clientId+",\"financialYear\":\"2026-27\",\"quarter\":\"Q1\",\"formType\":\"24Q\",\"status\":\"PENDING\"}", 201);
        get("/api/v1/tds", 200); get("/api/v1/tds?clientId="+clientId+"&financialYear=2026-27&status=PENDING", 200);

        JsonNode itr = post("/api/v1/itr", "{\"clientId\":"+clientId+",\"financialYear\":\"2025-26\",\"assessmentYear\":\"2026-27\",\"returnType\":\"ITR-2\",\"status\":\"PENDING\"}", 201);
        long itrId=itr.get("id").asLong(); get("/api/v1/itr/"+itrId,200);
        put("/api/v1/itr/"+itrId,"{\"clientId\":"+clientId+",\"financialYear\":\"2025-26\",\"assessmentYear\":\"2026-27\",\"returnType\":\"ITR-2\",\"status\":\"FILED\"}",200);
        delete("/api/v1/itr/"+itrId,204);

        JsonNode tds=post("/api/v1/tds","{\"clientId\":"+clientId+",\"financialYear\":\"2025-26\",\"quarter\":\"Q2\",\"formType\":\"26Q\",\"status\":\"PENDING\"}",201);
        long tdsId=tds.get("id").asLong(); get("/api/v1/tds/"+tdsId,200);
        put("/api/v1/tds/"+tdsId,"{\"clientId\":"+clientId+",\"financialYear\":\"2025-26\",\"quarter\":\"Q2\",\"formType\":\"26Q\",\"status\":\"FILED\"}",200);
        delete("/api/v1/tds/"+tdsId,204);

        JsonNode accounting=post("/api/v1/accounting","{\"clientId\":"+clientId+",\"transactionDate\":\""+LocalDate.now()+"\",\"transactionType\":\"SALE\",\"description\":\"API test transaction\",\"debit\":0,\"credit\":100}",201);
        long accountingId=accounting.get("id").asLong(); get("/api/v1/accounting",200); get("/api/v1/accounting?clientId="+clientId,200);
        get("/api/v1/accounting/client/"+clientId,200); get("/api/v1/accounting/"+accountingId,200);
        put("/api/v1/accounting/"+accountingId,"{\"clientId\":"+clientId+",\"transactionDate\":\""+LocalDate.now()+"\",\"transactionType\":\"SALE\",\"description\":\"Updated API test transaction\",\"debit\":0,\"credit\":120}",200);
        delete("/api/v1/accounting/"+accountingId,204);

        JsonNode docs=json.readTree(getBody("/v3/api-docs",200));
        if(!docs.path("paths").has("/api/v1/clients")) throw new AssertionError("OpenAPI spec is missing client routes");
        get("/swagger-ui/index.html",200);

        delete("/api/v1/staff/"+staffId,204);
        delete("/api/v1/clients/"+clientId,409);
    }

    private JsonNode post(String path,String body,int status) throws Exception {
        Response result=client().post().uri(path).contentType(org.springframework.http.MediaType.APPLICATION_JSON).body(body).exchange((req,res)->new Response(res.getStatusCode().value(),res.bodyTo(String.class)));
        assertStatus("POST",path,status,result.status());
        return result.body()==null||result.body().isBlank()?json.createObjectNode():json.readTree(result.body());
    }
    private JsonNode put(String path,String body,int status) throws Exception {
        Response result=client().put().uri(path).contentType(org.springframework.http.MediaType.APPLICATION_JSON).body(body).exchange((req,res)->new Response(res.getStatusCode().value(),res.bodyTo(String.class)));
        assertStatus("PUT",path,status,result.status());
        return result.body()==null||result.body().isBlank()?json.createObjectNode():json.readTree(result.body());
    }
    private JsonNode patch(String path,String body,int status) throws Exception {
        Response result=client().patch().uri(path).contentType(org.springframework.http.MediaType.APPLICATION_JSON).body(body).exchange((req,res)->new Response(res.getStatusCode().value(),res.bodyTo(String.class)));
        assertStatus("PATCH",path,status,result.status());
        return result.body()==null||result.body().isBlank()?json.createObjectNode():json.readTree(result.body());
    }
    private void get(String path,int status) { getBody(path,status); }
    private String getBody(String path,int status) { Response response=client().get().uri(path).exchange((req,res)->new Response(res.getStatusCode().value(),res.bodyTo(String.class))); assertStatus("GET",path,status,response.status()); return response.body(); }
    private void delete(String path,int status) { int actual=client().delete().uri(path).exchange((req,res)->res.getStatusCode().value()); assertStatus("DELETE",path,status,actual); }
    private void assertStatus(String method,String path,int expected,int actual) { if(expected!=actual) throw new AssertionError(method+" "+path+" expected "+expected+" got "+actual); }
    private record Response(int status,String body) {}
}
