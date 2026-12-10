package com.hft.transport.api;

@FunctionalInterface
public interface MessageHandler {
    void onMessage(DirectBuffer buffer, int offset, int length);   
}
