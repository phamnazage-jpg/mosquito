package com.mosquito.project.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mosquito.project.dto.CreateApiKeyRequest;
import com.mosquito.project.exception.ActivityNotFoundException;
import com.mosquito.project.exception.ApiKeyNotFoundException;
import com.mosquito.project.service.ActivityService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ApiKeyController.class)
class ApiKeyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ActivityService activityService;

    @Test
    void whenCreateApiKey_withValidRequest_thenReturns201() throws Exception {
        CreateApiKeyRequest request = new CreateApiKeyRequest();
        request.setActivityId(1L);
        request.setName("Test Key");

        String rawApiKey = UUID.randomUUID().toString();

        given(activityService.generateApiKey(any(CreateApiKeyRequest.class))).willReturn(rawApiKey);

        mockMvc.perform(post("/api/v1/api-keys")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.apiKey").value(rawApiKey));
    }

    @Test
    void whenCreateApiKey_forNonExistentActivity_thenReturns404() throws Exception {
        CreateApiKeyRequest request = new CreateApiKeyRequest();
        request.setActivityId(999L);
        request.setName("Test Key");

        given(activityService.generateApiKey(any(CreateApiKeyRequest.class)))
            .willThrow(new ActivityNotFoundException("Activity not found"));

        mockMvc.perform(post("/api/v1/api-keys")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenRevokeApiKey_withExistingId_thenReturns204() throws Exception {
        doNothing().when(activityService).revokeApiKey(1L);

        mockMvc.perform(delete("/api/v1/api-keys/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void whenRevokeApiKey_withNonExistentId_thenReturns404() throws Exception {
        doThrow(new ApiKeyNotFoundException("API Key not found")).when(activityService).revokeApiKey(999L);

        mockMvc.perform(delete("/api/v1/api-keys/999"))
                .andExpect(status().isNotFound());
    }
}
