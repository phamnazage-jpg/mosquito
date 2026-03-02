package com.mosquito.project.config;

public class ApiVersion {
    public static final String V1 = "v1";
    public static final String HEADER_NAME = "X-API-Version";
    public static final String DEFAULT_VERSION = V1;

    private ApiVersion() {}

    public static String getDefaultVersion() {
        return DEFAULT_VERSION;
    }
}
