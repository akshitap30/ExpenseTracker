package com.project1.ExpenseTracker;

import com.fasterxml.jackson.databind.*;
import com.project1.ExpenseTracker.service.EmailService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.*;
import org.springframework.mock.web.MockMultipartFile;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties="file.upload-dir=target/test-receipts")
@AutoConfigureMockMvc
class ApiFlowTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @MockitoBean EmailService email;
    @Autowired org.springframework.jdbc.core.JdbcTemplate db;

    JsonNode login(String user) throws Exception {
        String body = json.writeValueAsString(java.util.Map.of("username",user,"password","test-password","email",user+"@example.invalid"));
        mvc.perform(post("/auth/register").contentType("application/json").content(body)).andExpect(status().isOk());
        return json.readTree(mvc.perform(post("/auth/login").contentType("application/json").content(body))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
    }
    ResultActions session(String path, String refresh) throws Exception {
        return mvc.perform(post("/auth/"+path).contentType("application/json")
                .content(json.writeValueAsString(java.util.Map.of("refreshToken",refresh))));
    }

    @Test void sessionsAndRoles() throws Exception {
        var pair=login("session-user");
        String raw=pair.get("refreshToken").asText();
        String next=json.readTree(session("refresh",raw).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString()).get("refreshToken").asText();
        assertNotEquals(raw,next);
        session("refresh",raw).andExpect(status().isUnauthorized());
        session("logout",next).andExpect(status().isOk());
        session("refresh",next).andExpect(status().isUnauthorized());
        mvc.perform(get("/expenses")).andExpect(status().isUnauthorized());
        mvc.perform(get("/expenses").header("Authorization","Bearer malformed")).andExpect(status().isUnauthorized());
        String token="Bearer "+pair.get("token").asText();
        mvc.perform(get("/actuator/metrics").header("Authorization",token)).andExpect(status().isForbidden());
        db.update("update users set role='ADMIN' where username=?", "session-user");
        mvc.perform(get("/actuator/metrics").header("Authorization",token)).andExpect(status().isOk());
    }
    @Test void expiredSessionsCannotRotateAndArePurgedOnLogin() throws Exception {
        var expired = login("expired-user");
        db.update("update refresh_session set expires_at=? where account_id=(select id from users where username=?)",
                java.sql.Timestamp.from(java.time.Instant.now().minusSeconds(60)), "expired-user");
        session("refresh", expired.get("refreshToken").asText()).andExpect(status().isUnauthorized());
        login("cleanup-user");
        assertEquals(0, db.queryForObject("select count(*) from refresh_session where expires_at < current_timestamp", Integer.class));
    }
    @Test void authenticatedExpenseLifecycle() throws Exception {
        String auth="Bearer "+login("ledger-user").get("token").asText();
        String other="Bearer "+login("other-user").get("token").asText();
        String body=json.writeValueAsString(java.util.Map.of("title","Train","amount",24,"category","Travel","date","2026-10-11"));
        mvc.perform(post("/expenses").header("Authorization",auth).contentType("application/json").content("{}")).andExpect(status().isBadRequest());
        String id=json.readTree(mvc.perform(post("/expenses").header("Authorization",auth).contentType("application/json").content(body))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).get("id").asText();
        String path="/expenses/"+id;
        mvc.perform(get(path).header("Authorization",other)).andExpect(status().isNotFound());
        for (String endpoint : new String[]{path,"/expenses","/expenses/page","/expenses/category?category=Travel","/expenses/search?title=Train","/expenses/summary"})
            mvc.perform(get(endpoint).header("Authorization",auth)).andExpect(status().isOk());
        mvc.perform(put(path).header("Authorization",auth).contentType("application/json").content(body)).andExpect(status().isOk());
        var file=new MockMultipartFile("file","train.pdf","application/pdf","%PDF-example".getBytes());
        mvc.perform(multipart(path+"/receipt").file(file).header("Authorization",auth)).andExpect(status().isOk());
        mvc.perform(get(path+"/receipt").header("Authorization",auth)).andExpect(status().isOk()).andExpect(content().bytes(file.getBytes()));
        mvc.perform(multipart("/api/receipts/scan").file(file).header("Authorization",auth)).andExpect(status().isBadRequest());
        mvc.perform(get("/api/ai/monthly-summary?month=2026-10").header("Authorization",auth)).andExpect(status().isOk()).andExpect(jsonPath("$.totalSpent").value(24));
        mvc.perform(delete(path).header("Authorization",auth)).andExpect(status().isOk());
        mvc.perform(get(path).header("Authorization",auth)).andExpect(status().isNotFound());
    }
}
