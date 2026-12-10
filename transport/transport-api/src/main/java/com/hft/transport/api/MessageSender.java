package com.hft.transport.api;

public interface MessageSender extends AutoCloseable {
    long send(DirectBuffer buffer, int offset, int length);

    @Override
    void close();
}
