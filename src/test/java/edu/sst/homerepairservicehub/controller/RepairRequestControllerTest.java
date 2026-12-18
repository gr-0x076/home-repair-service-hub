package edu.sst.homerepairservicehub.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class RepairRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private void createSampleProfiles() throws Exception {
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Sam Patel",
                                  "email": "sam@example.test",
                                  "description": "Customer in North District",
                                  "tags": ["north-district"]
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Maya Rao",
                                  "email": "maya@example.test",
                                  "description": "Customer in East District",
                                  "tags": ["east-district"]
                                }
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void createSearchAndFindByOwnerWalkthrough() throws Exception {
        createSampleProfiles();

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Leaking kitchen tap",
                                  "description": "Kitchen tap leaks at the base",
                                  "tags": ["plumbing"],
                                  "ownerId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Leaking kitchen tap"))
                .andExpect(jsonPath("$.description").value("Kitchen tap leaks at the base"))
                .andExpect(jsonPath("$.tags", contains("plumbing")))
                .andExpect(jsonPath("$.ownerId").value(1))
                .andExpect(jsonPath("$.ownerName").value("Sam Patel"));

        mockMvc.perform(get("/api/listings/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Leaking kitchen tap"));

        mockMvc.perform(get("/api/listings/search").param("tag", "PlUmBiNg"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1));

        mockMvc.perform(get("/api/listings/search").param("tag", "plumb"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(get("/api/listings/by-owner/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].ownerId").value(1));

        mockMvc.perform(get("/api/listings/by-owner/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(get("/api/listings/by-owner/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void replacePatchAndErrorStatusCodesWorkAsExpected() throws Exception {
        createSampleProfiles();

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Leaking kitchen tap",
                                  "description": "Kitchen tap leaks at the base",
                                  "tags": ["plumbing"],
                                  "ownerId": 999
                                }
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "",
                                  "description": "Missing title",
                                  "tags": ["plumbing"],
                                  "ownerId": 1
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Leaking kitchen tap",
                                  "description": "Kitchen tap leaks at the base",
                                  "tags": ["plumbing"],
                                  "ownerId": 1
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/api/listings/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Leaking kitchen mixer tap"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Leaking kitchen mixer tap"))
                .andExpect(jsonPath("$.description").value("Kitchen tap leaks at the base"))
                .andExpect(jsonPath("$.tags", contains("plumbing")))
                .andExpect(jsonPath("$.ownerId").value(1));

        mockMvc.perform(patch("/api/listings/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": null
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/listings/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tags": null
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tags.length()").value(0));

        mockMvc.perform(put("/api/listings/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Leaking bathroom tap",
                                  "description": "Replaced full state",
                                  "tags": ["plumbing", "bathroom"],
                                  "ownerId": 2
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.ownerId").value(2))
                .andExpect(jsonPath("$.ownerName").value("Maya Rao"))
                .andExpect(jsonPath("$.tags", contains("plumbing", "bathroom")));

        mockMvc.perform(get("/api/listings/999"))
                .andExpect(status().isNotFound());
    }
}
