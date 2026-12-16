package com.nandish.jobtracker;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class JobApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createReturns201AndListReturnsIt() throws Exception {
        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"company": "BeaconFire", "roleTitle": "Junior Java Developer",
                                 "location": "Central NJ, USA", "status": "APPLIED",
                                 "remoteType": "HYBRID", "visaSponsorship": true,
                                 "currency": "USD"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.company").value("BeaconFire"));

        mockMvc.perform(get("/api/applications?company=BeaconFire"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].roleTitle").value("Junior Java Developer"));
    }

    @Test
    void missingCompanyIsRejectedWith400() throws Exception {
        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"company": "", "roleTitle": "Junior Java Developer",
                                 "status": "APPLIED"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unknownIdReturns404() throws Exception {
        mockMvc.perform(get("/api/applications/999999"))
                .andExpect(status().isNotFound());
    }
}
