package com.ishant.profiledemo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Starts the whole app with the "dev" profile and checks that H2 is really the database in use. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class DevProfileTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void infoEndpoint_reportsDevProfileAndH2() throws Exception {
        mvc.perform(get("/api/info"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.activeProfiles[0]").value("dev"))
           .andExpect(jsonPath("$.environmentLabel").value("DEVELOPMENT"))
           .andExpect(jsonPath("$.database").value("H2"))
           .andExpect(jsonPath("$.jdbcUrl", startsWith("jdbc:h2:mem:notes_dev")));
    }

    @Test
    void devProfile_seedsSampleNotes() throws Exception {
        mvc.perform(get("/api/notes"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(3)));
    }

    @Test
    void canCreateNote() throws Exception {
        mvc.perform(post("/api/notes").contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"From test\",\"content\":\"hello\"}"))
           .andExpect(status().isCreated())
           .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void blankTitleIsRejected() throws Exception {
        mvc.perform(post("/api/notes").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"\"}"))
           .andExpect(status().isBadRequest());
    }
}
