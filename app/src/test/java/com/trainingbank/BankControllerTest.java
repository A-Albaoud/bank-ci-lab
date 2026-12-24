package com.trainingbank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BankControllerTest {
    @Autowired private MockMvc mvc;
    @Autowired private SessionService sessions;
    private String auth;

    @BeforeEach
    void setUp() throws Exception {
        mvc.perform(post("/api/test/reset")).andExpect(status().isOk());
        auth = "Bearer " + sessions.login("customer1", "1234");
    }

    @Test
    void healthIsUp() throws Exception {
        mvc.perform(get("/api/health")).andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void loginWorksWithTheRightPin() throws Exception {
        mvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"customer1\",\"pin\":\"1234\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void loginFailsWithTheWrongPin() throws Exception {
        mvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"customer1\",\"pin\":\"0000\"}"))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("BAD_CREDENTIALS"));
    }

    @Test
    void accountsNeedALogin() throws Exception {
        mvc.perform(get("/api/accounts")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/accounts").header("Authorization", auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void transferIsCreatedAndListed() throws Exception {
        mvc.perform(post("/api/transfers").header("Authorization", auth).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fromAccount\":\"ACC-001\",\"toAccount\":\"ACC-002\",\"amount\":25.50}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.reference").value("TRX-000001"));
        mvc.perform(get("/api/transfers").header("Authorization", auth)).andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void textInTheAmountIsABadRequest() throws Exception {
        mvc.perform(post("/api/transfers").header("Authorization", auth).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fromAccount\":\"ACC-001\",\"toAccount\":\"ACC-002\",\"amount\":\"abc\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void profileContainsMaskedDataOnly() throws Exception {
        mvc.perform(get("/api/profile").header("Authorization", auth))
                .andExpect(jsonPath("$.nationalId").value(org.hamcrest.Matchers.matchesPattern("[12]\\*{7}\\d{2}")))
                .andExpect(jsonPath("$.iban").value(org.hamcrest.Matchers.matchesPattern("SA\\*{18}\\d{4}")));
    }
}
