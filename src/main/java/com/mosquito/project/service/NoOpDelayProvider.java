package com.mosquito.project.service;

import org.springframework.stereotype.Component;

@Component
public class NoOpDelayProvider implements DelayProvider {
    @Override
    public void delayMillis(long millis) {
        // no-op by default to avoid blocking
    }
}

