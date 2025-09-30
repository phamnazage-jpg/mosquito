package com.mosquito.project.service;

public interface DelayProvider {
    void delayMillis(long millis) throws InterruptedException;
}

