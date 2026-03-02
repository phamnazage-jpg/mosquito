package com.mosquito.project.dto;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public class RevealApiKeyResponse {
    private String apiKey;
    private String message;

    public RevealApiKeyResponse(String apiKey, String message) {
        this.apiKey = apiKey;
        this.message = message;
    }

    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
