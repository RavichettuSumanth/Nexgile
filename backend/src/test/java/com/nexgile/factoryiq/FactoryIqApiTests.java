package com.nexgile.factoryiq;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * End-to-end API tests: the real Spring context + the real schema.sql / sample data on an in-memory H2 database
 * (MySQL compatibility mode). They cover auth, role + customer access rules, validation, CRUD, workflows and analytics.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class FactoryIqApiTests {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    String admin, aero, medv, autoPm;

    @BeforeEach
    void logins() throws Exception {
        if (admin != null) return;
        admin = login("admin");
        aero = login("aero.customer");
        medv = login("medv.customer");
        autoPm = login("auto.pm");
    }

    // ---------------------------------------------------------------- helpers
    String login(String user) throws Exception {
        MvcResult r = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + user + "\",\"password\":\"Password@123\"}")).andExpect(status().isOk()).andReturn();
        return body(r).at("/data/token").asText();
    }

    JsonNode body(MvcResult r) throws Exception {
        return json.readTree(r.getResponse().getContentAsString());
    }

    MockHttpServletRequestBuilder as(String token, MockHttpServletRequestBuilder b) {
        return b.header("Authorization", "Bearer " + token);
    }

    JsonNode getJson(String token, String url) throws Exception {
        return body(mvc.perform(as(token, get(url))).andExpect(status().isOk()).andReturn());
    }

    JsonNode send(String token, MockHttpServletRequestBuilder b, String content, int expected) throws Exception {
        return body(mvc.perform(as(token, b).contentType(MediaType.APPLICATION_JSON).content(content)).andExpect(status().is(expected)).andReturn());
    }

    // ---------------------------------------------------------------- authentication
    @Test
    void loginReturnsTokenProfileAndModules() throws Exception {
        MvcResult r = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"aero.customer\",\"password\":\"Password@123\"}")).andExpect(status().isOk()).andReturn();
        JsonNode data = body(r).get("data");
        assertThat(data.get("token").asText()).isNotBlank();
        assertThat(data.at("/user/roleCode").asText()).isEqualTo("CUSTOMER");
        assertThat(data.at("/user/customerId").asLong()).isEqualTo(1);
        assertThat(data.get("modules").toString()).contains("projects").doesNotContain("users");
        assertThat(r.getResponse().getContentAsString()).doesNotContain("passwordHash").doesNotContain("$2a$");
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin\",\"password\":\"nope\"}")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void apiRequiresLogin() throws Exception {
        mvc.perform(get("/api/projects")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/projects").header("Authorization", "Bearer garbage")).andExpect(status().isUnauthorized());
    }

    @Test
    void registrationCreatesCustomerUserLinkedToAccount() throws Exception {
        String payload = "{\"fullName\":\"New Person\",\"username\":\"new.person\",\"email\":\"new.person@aerotech.example\",\"password\":\"Secret#1234\",\"customerCode\":\"AERO\"}";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(payload)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.user.customerId").value(1)).andExpect(jsonPath("$.data.user.roleCode").value("CUSTOMER"));
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(payload)).andExpect(status().isConflict());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(payload.replace("AERO", "NOPE").replace("new.person", "other"))).andExpect(status().isBadRequest());
    }

    // ---------------------------------------------------------------- customer segregation + roles
    @Test
    void customerSeesOnlyOwnProjects() throws Exception {
        JsonNode mine = getJson(aero, "/api/projects?size=100").at("/data/content");
        assertThat(mine.size()).isGreaterThan(0);
        mine.forEach(p -> assertThat(p.get("customerId").asLong()).isEqualTo(1));
        assertThat(getJson(admin, "/api/projects?size=100").at("/data/totalElements").asLong()).isGreaterThan(mine.size());
    }

    @Test
    void customerCannotOpenAnotherCustomersRecord() throws Exception {
        // project 5 belongs to AutoDrive (customer 3)
        mvc.perform(as(aero, get("/api/projects/5"))).andExpect(status().isNotFound());
        mvc.perform(as(autoPm, get("/api/projects/5"))).andExpect(status().isOk());
    }

    @Test
    void customerFilterCannotLeakOtherCustomersData() throws Exception {
        // asking for customerId=3 as customer 1 still returns only customer 1 rows (scope is AND-ed)
        assertThat(getJson(aero, "/api/ncr?customerId=3").at("/data/totalElements").asLong()).isZero();
    }

    @Test
    void externalUsersAreReadOnlyOutsideSelfService() throws Exception {
        send(aero, post("/api/projects"), "{\"name\":\"Hack\",\"code\":\"X\"}", 403);
        send(aero, delete("/api/projects/1"), "", 403);
        send(aero, post("/api/suppliers"), "{\"name\":\"X\",\"code\":\"X\"}", 403);
    }

    @Test
    void moduleAccessFollowsRole() throws Exception {
        mvc.perform(as(aero, get("/api/users"))).andExpect(status().isForbidden());
        String engineer = login("aero.engineer");
        mvc.perform(as(engineer, get("/api/purchase-orders"))).andExpect(status().isForbidden());   // engineering has no supply module
        mvc.perform(as(engineer, get("/api/projects"))).andExpect(status().isOk());
        mvc.perform(as(login("priya.account"), get("/api/users"))).andExpect(status().isForbidden()); // only admin manages users
        mvc.perform(as(admin, get("/api/users"))).andExpect(status().isOk());
    }

    // ---------------------------------------------------------------- validation, CRUD, errors
    @Test
    void validationErrorsAreReportedPerField() throws Exception {
        JsonNode r = send(admin, post("/api/ncr"), "{\"description\":\"no title or number\"}", 400);
        assertThat(r.get("success").asBoolean()).isFalse();
        assertThat(r.at("/data").has("title")).isTrue();
        assertThat(r.at("/data").has("ncrNumber")).isTrue();
    }

    @Test
    void crudLifecycleAndStatusHistory() throws Exception {
        JsonNode created = send(admin, post("/api/ncr"),
                "{\"ncrNumber\":\"NCR-T-1\",\"title\":\"Test NCR\",\"customerId\":1,\"severity\":\"MINOR\"}", 201);
        long id = created.at("/data/id").asLong();
        assertThat(created.at("/data/status").asText()).isEqualTo("OPEN");

        JsonNode updated = send(admin, put("/api/ncr/" + id), "{\"status\":\"IN_PROGRESS\",\"rootCause\":\"Because\"}", 200);
        assertThat(updated.at("/data/status").asText()).isEqualTo("IN_PROGRESS");
        assertThat(updated.at("/data/title").asText()).isEqualTo("Test NCR");          // partial update keeps other fields

        JsonNode history = getJson(admin, "/api/status-history?entityType=Ncr&entityId=" + id);
        assertThat(history.at("/data/totalElements").asLong()).isEqualTo(2);           // created + status change
        assertThat(getJson(aero, "/api/ncr/" + id).at("/data/title").asText()).isEqualTo("Test NCR");

        mvc.perform(as(admin, delete("/api/ncr/" + id))).andExpect(status().isOk());
        mvc.perform(as(admin, get("/api/ncr/" + id))).andExpect(status().isNotFound());
    }

    @Test
    void searchSortAndPagingWork() throws Exception {
        JsonNode page = getJson(admin, "/api/ncr?size=3&page=0&sort=ncrNumber,asc");
        assertThat(page.at("/data/content").size()).isEqualTo(3);
        assertThat(page.at("/data/totalPages").asInt()).isGreaterThan(1);
        assertThat(getJson(admin, "/api/ncr?q=bridges").at("/data/totalElements").asLong()).isGreaterThan(0);
        assertThat(getJson(admin, "/api/ncr?status=OPEN,IN_PROGRESS").at("/data/totalElements").asLong()).isGreaterThan(0);
        mvc.perform(as(admin, get("/api/ncr?sort=doesNotExist,asc"))).andExpect(status().isBadRequest());
    }

    @Test
    void foreignKeyViolationGivesConflict() throws Exception {
        send(admin, delete("/api/customers/1"), "", 409);   // customer 1 is referenced by many rows
    }

    // ---------------------------------------------------------------- workflows
    @Test
    void rmaSelfServiceAndAdvanceWorkflow() throws Exception {
        // customer raises an RMA and tries to cheat on status/customer
        JsonNode created = send(medv, post("/api/rma"),
                "{\"product\":\"Monitor Main Board\",\"serialNumber\":\"S1\",\"reasonCode\":\"WARRANTY\",\"status\":\"CLOSED\",\"customerId\":1}", 201);
        long id = created.at("/data/id").asLong();
        assertThat(created.at("/data/status").asText()).isEqualTo("REQUESTED");
        assertThat(created.at("/data/customerId").asLong()).isEqualTo(2);
        assertThat(created.at("/data/rmaNumber").asText()).startsWith("RMA-");

        send(medv, post("/api/rma/" + id + "/advance"), "", 403);                        // customers cannot advance
        JsonNode a1 = send(admin, post("/api/rma/" + id + "/advance"), "", 200);
        assertThat(a1.at("/data/status").asText()).isEqualTo("APPROVED");
        assertThat(a1.at("/data/labelCode").asText()).startsWith("LBL-");
        send(admin, post("/api/rma/" + id + "/advance"), "", 200);                       // IN_TRANSIT
        JsonNode a3 = send(admin, post("/api/rma/" + id + "/advance"), "", 200);         // RECEIVED
        assertThat(a3.at("/data/triageRoute").asText()).isEqualTo("Warranty desk");
        send(admin, post("/api/rma/" + id + "/advance"), "", 200);                       // IN_REPAIR -> repair case opened
        assertThat(getJson(admin, "/api/repairs?rmaId=" + id).at("/data/totalElements").asLong()).isEqualTo(1);
    }

    @Test
    void approvalDecisionUpdatesTheDocument() throws Exception {
        // approval 1 = FDR test plan (document 5), approver role CUSTOMER, customer 1
        send(medv, post("/api/approvals/1/decide"), "{\"decision\":\"APPROVED\"}", 404);   // other customer cannot even see it
        JsonNode r = send(aero, post("/api/approvals/1/decide"), "{\"decision\":\"APPROVED\",\"note\":\"ok\"}", 200);
        assertThat(r.at("/data/status").asText()).isEqualTo("APPROVED");
        assertThat(getJson(admin, "/api/documents/5").at("/data/status").asText()).isEqualTo("APPROVED");
        send(aero, post("/api/approvals/1/decide"), "{\"decision\":\"REJECTED\"}", 409);   // cannot decide twice
        send(aero, post("/api/approvals/4/decide"), "{\"decision\":\"MAYBE\"}", 400);
    }

    @Test
    void customersCannotSelfApproveWorkflowRecords() throws Exception {
        send(aero, put("/api/approvals/4"), "{\"status\":\"APPROVED\"}", 403);
        send(aero, post("/api/approvals"), "{\"entityType\":\"DOCUMENT\",\"title\":\"x\",\"status\":\"APPROVED\"}", 403);
        send(aero, put("/api/documents/5"), "{\"status\":\"APPROVED\"}", 403);
        send(medv, put("/api/warranty/2"), "{\"status\":\"APPROVED\"}", 403);
        JsonNode claim = send(medv, post("/api/warranty"), "{\"claimNumber\":\"WC-T-1\",\"status\":\"APPROVED\"}", 201);
        assertThat(claim.at("/data/status").asText()).isEqualTo("SUBMITTED");
    }

    @Test
    void internalKnowledgeArticlesAreHiddenFromCustomers() throws Exception {
        JsonNode mine = getJson(aero, "/api/knowledge?size=100").at("/data/content");
        assertThat(mine.size()).isGreaterThan(0);
        mine.forEach(a -> assertThat(a.get("audience").asText()).isEqualTo("EXTERNAL"));
        mvc.perform(as(aero, get("/api/knowledge/6"))).andExpect(status().isNotFound());       // article 6 is INTERNAL
        assertThat(getJson(admin, "/api/knowledge?size=100").at("/data/totalElements").asLong()).isEqualTo(14);
    }

    @Test
    void documentUploadVersionAndDownload() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "spec.txt", "text/plain", "hello".getBytes());
        MvcResult up = mvc.perform(as(aero, multipart("/api/documents/upload").file(file).param("title", "My spec").param("category", "SPEC")))
                .andExpect(status().isOk()).andReturn();
        long id = body(up).at("/data/id").asLong();
        assertThat(body(up).at("/data/customerId").asLong()).isEqualTo(1);

        MockMultipartFile v2 = new MockMultipartFile("file", "spec2.txt", "text/plain", "hello v2".getBytes());
        MvcResult nv = mvc.perform(as(aero, multipart("/api/documents/" + id + "/new-version").file(v2).param("changeSummary", "typo")))
                .andExpect(status().isOk()).andReturn();
        assertThat(body(nv).at("/data/version").asText()).isEqualTo("1.1");
        assertThat(getJson(aero, "/api/revisions?documentId=" + id).at("/data/totalElements").asLong()).isEqualTo(2);

        mvc.perform(as(aero, get("/api/documents/" + id + "/download"))).andExpect(status().isOk()).andExpect(content().string("hello v2"));
        mvc.perform(as(medv, get("/api/documents/" + id + "/download"))).andExpect(status().isNotFound());   // other customer
        mvc.perform(as(aero, get("/api/documents/1/download"))).andExpect(status().isOk());                  // seeded record -> sample text
    }

    @Test
    void bundleIsAZip() throws Exception {
        MvcResult r = mvc.perform(as(admin, get("/api/documents/bundle?scope=AUDIT"))).andExpect(status().isOk()).andReturn();
        assertThat(r.getResponse().getContentType()).contains("zip");
        assertThat(r.getResponse().getContentAsByteArray().length).isGreaterThan(50);
        mvc.perform(as(admin, get("/api/documents/bundle?scope=NOPE"))).andExpect(status().isBadRequest());
    }

    // ---------------------------------------------------------------- analytics
    @Test
    void dashboardIsComputedFromSeededData() throws Exception {
        JsonNode adminKpis = getJson(admin, "/api/dashboard").at("/data/kpis");
        assertThat(adminKpis.get("totalPrograms").asInt()).isEqualTo(9);
        assertThat(adminKpis.get("totalWorkOrders").asInt()).isEqualTo(14);
        JsonNode aeroKpis = getJson(aero, "/api/dashboard").at("/data/kpis");
        assertThat(aeroKpis.get("totalPrograms").asInt()).isEqualTo(2);                // customer-scoped
        assertThat(getJson(admin, "/api/dashboard").at("/data/defectPareto").size()).isGreaterThan(0);
    }

    @Test
    void productionOverviewHidesLineDetailFromCustomers() throws Exception {
        assertThat(getJson(admin, "/api/production/overview").at("/data/lines").size()).isGreaterThan(0);
        assertThat(getJson(autoPm, "/api/production/overview").at("/data/lines").size()).isZero();
        assertThat(getJson(autoPm, "/api/production/overview?siteId=4").at("/data/kpis/actual").asInt()).isGreaterThan(0);
    }

    @Test
    void spcDetectsOutOfControlPoints() throws Exception {
        JsonNode spc = getJson(admin, "/api/quality/spc?characteristic=Solder paste thickness (um)").get("data");
        assertThat(spc.get("n").asInt()).isEqualTo(30);
        assertThat(spc.get("outOfControlCount").asInt()).isGreaterThan(0);
        assertThat(spc.get("ucl").asDouble()).isGreaterThan(spc.get("mean").asDouble());
        assertThat(spc.has("cpk")).isTrue();
    }

    @Test
    void insightsFlagDeliveryQualityAndSupplyRisks() throws Exception {
        JsonNode list = getJson(admin, "/api/analytics/insights").get("data");
        String all = list.toString();
        assertThat(all).contains("DELIVERY").contains("QUALITY").contains("SUPPLY");
        assertThat(list.get(0).get("severity").asText()).isEqualTo("HIGH");
    }

    @Test
    void globalSearchFindsAcrossModulesButRespectsScope() throws Exception {
        assertThat(getJson(admin, "/api/search?q=radar").at("/data/Projects").size()).isGreaterThan(0);
        assertThat(getJson(aero, "/api/search?q=radar").at("/data/Projects").size()).isZero();   // radar belongs to AutoDrive
        assertThat(getJson(admin, "/api/search?q=RAD-MMIC").at("/data/Parts").size()).isGreaterThan(0);
    }

    // ---------------------------------------------------------------- notifications, reports, integrations
    @Test
    void notificationsReadUnreadAndScan() throws Exception {
        JsonNode unread = getJson(autoPm, "/api/notifications?unread=true").at("/data/content");
        assertThat(unread.size()).isGreaterThan(0);
        unread.forEach(n -> assertThat(n.get("customerId").asLong()).isEqualTo(3));
        long before = getJson(autoPm, "/api/notifications/unread-count").at("/data/count").asLong();
        long id = unread.get(0).get("id").asLong();
        mvc.perform(as(autoPm, put("/api/notifications/" + id + "/read"))).andExpect(status().isOk());
        assertThat(getJson(autoPm, "/api/notifications/unread-count").at("/data/count").asLong()).isEqualTo(before - 1);
        send(autoPm, post("/api/notifications/scan"), "", 403);
        send(admin, post("/api/notifications/scan"), "", 200);
    }

    @Test
    void eventTriggersCreateNotifications() throws Exception {
        long before = getJson(medv, "/api/notifications?size=1").at("/data/totalElements").asLong();
        send(admin, post("/api/ncr"), "{\"ncrNumber\":\"NCR-T-9\",\"title\":\"Critical leak\",\"customerId\":2,\"severity\":\"CRITICAL\"}", 201);
        assertThat(getJson(medv, "/api/notifications?size=1").at("/data/totalElements").asLong()).isEqualTo(before + 1);
    }

    @Test
    void csvExportAndImportRoundTrip() throws Exception {
        MvcResult export = mvc.perform(as(admin, get("/api/reports/export?resource=suppliers"))).andExpect(status().isOk()).andReturn();
        String csv = export.getResponse().getContentAsString();
        assertThat(csv).contains("Silicon Source Ltd").contains("onTimePct");

        String upload = "name,code,country,rating\nCSV Import Co,SUP-CSV,India,77\n,SUP-BAD,India,1\n";
        MockMultipartFile f = new MockMultipartFile("file", "s.csv", "text/csv", upload.getBytes());
        MvcResult r = mvc.perform(as(admin, multipart("/api/reports/import").file(f).param("resource", "suppliers"))).andExpect(status().isOk()).andReturn();
        assertThat(body(r).at("/data/created").asInt()).isEqualTo(1);
        assertThat(body(r).at("/data/failed").asInt()).isEqualTo(1);                      // missing name -> validation error row
        mvc.perform(as(aero, multipart("/api/reports/import").file(f).param("resource", "suppliers"))).andExpect(status().isForbidden());
    }

    @Test
    void savedReportsCanBeSharedByLinkWithoutLogin() throws Exception {
        JsonNode saved = send(autoPm, post("/api/reports/saved"), "{\"name\":\"My NCRs\",\"resource\":\"ncr\",\"filtersJson\":\"{}\"}", 200);
        long id = saved.at("/data/id").asLong();
        String token = send(autoPm, post("/api/reports/saved/" + id + "/share"), "", 200).at("/data/token").asText();
        MvcResult shared = mvc.perform(get("/api/reports/shared/" + token)).andExpect(status().isOk()).andReturn();   // no auth header
        JsonNode rows = body(shared).at("/data/rows");
        assertThat(rows.size()).isGreaterThan(0);
        rows.forEach(n -> assertThat(n.get("customerId").asLong()).isEqualTo(3));           // still limited to the owner's customer
        mvc.perform(get("/api/reports/shared/not-a-token")).andExpect(status().isNotFound());
    }

    @Test
    void integrationsAreHonestAboutBeingDemoAdapters() throws Exception {
        JsonNode list = getJson(admin, "/api/integrations").get("data");
        assertThat(list.size()).isEqualTo(5);
        list.forEach(i -> {
            assertThat(i.get("connected").asBoolean()).isFalse();
            assertThat(i.get("mode").asText()).isEqualTo("LOCAL_CSV");
        });
    }

    @Test
    void userManagementCreatesAndValidatesUsers() throws Exception {
        String ok = "{\"username\":\"new.engineer\",\"email\":\"ne@x.example\",\"fullName\":\"New Eng\",\"password\":\"Passw0rd!!\",\"roleId\":3,\"customerId\":1}";
        JsonNode created = send(admin, post("/api/users"), ok, 201);
        assertThat(created.at("/data/roleCode").asText()).isEqualTo("ENGINEERING");
        assertThat(created.toString()).doesNotContain("passwordHash");
        send(admin, post("/api/users"), ok, 409);                                                // duplicate
        send(admin, post("/api/users"), ok.replace("new.engineer", "n2").replace("ne@x", "n2@x").replace("\"customerId\":1", "\"customerId\":null"), 400);  // external needs customer
        send(admin, post("/api/users"), ok.replace("Passw0rd!!", "short").replace("new.engineer", "n3"), 400);
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"new.engineer\",\"password\":\"Passw0rd!!\"}")).andExpect(status().isOk());
    }
}
