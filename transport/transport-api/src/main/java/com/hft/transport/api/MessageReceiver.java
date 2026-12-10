package com.hft.transport.api;

public interface MessageReceiver extends AutoCloseable {
    int poll(MessageHandler handler, int messageLimit);

    @Override
    void close();
}
