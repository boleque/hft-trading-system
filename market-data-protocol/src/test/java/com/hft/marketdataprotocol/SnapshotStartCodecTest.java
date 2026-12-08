package com.hft.marketdataprotocol;

import java.util.Arrays;
import java.util.HexFormat;

import org.agrona.concurrent.UnsafeBuffer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.hft.marketdataprotocol.sbe.MessageHeaderDecoder;
import com.hft.marketdataprotocol.sbe.MessageHeaderEncoder;
import com.hft.marketdataprotocol.sbe.SnapshotStartDecoder;
import com.hft.marketdataprotocol.sbe.SnapshotStartEncoder;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SnapshotStartCodecTest {

    private static final long INSTRUMENT_ID = 0x0102030405060708L;
    private static final long SEQUENCE_NUMBER = 0x1112131415161718L;
    private static final long EXPECTED_ORDER_COUNT = 0x2122232425262728L;
    private static final int MESSAGE_LENGTH = 32;
    private static final byte SENTINEL = (byte) 0x5A;

    // Header (block length 24, template 4, schema 1, version 0), followed by three int64 fields.
    private static final byte[] MESSAGE = HexFormat.of().parseHex(
            "1800040001000000"
            + "0807060504030201"
            + "1817161514131211"
            + "2827262524232221");

    @ParameterizedTest
    @ValueSource(ints = {0, 13})
    void shouldRoundTripAllFieldsAtBufferOffset(int offset) {
        byte[] bytes = new byte[offset + MESSAGE_LENGTH + 1];
        Arrays.fill(bytes, SENTINEL);
        UnsafeBuffer buffer = new UnsafeBuffer(bytes);

        SnapshotStartEncoder encoder = encode(buffer, offset);

        assertEquals(MESSAGE_LENGTH, MessageHeaderEncoder.ENCODED_LENGTH + encoder.encodedLength());
        assertDecodedMessage(buffer, offset);
        assertEquals(SENTINEL, bytes[offset + MESSAGE_LENGTH]);
        for (int i = 0; i < offset; i++) {
            assertEquals(SENTINEL, bytes[i], "Bytes before the message must remain unchanged");
        }
    }

    @Test
    void shouldEncodeKnownLittleEndianWireFormat() {
        byte[] bytes = new byte[MESSAGE_LENGTH];

        encode(new UnsafeBuffer(bytes), 0);

        assertArrayEquals(MESSAGE, bytes);
    }

    @Test
    void shouldDecodeKnownWireMessage() {
        assertDecodedMessage(new UnsafeBuffer(MESSAGE.clone()), 0);
    }

    @Test
    void shouldRoundTripEmptySnapshotOrderCount() {
        UnsafeBuffer buffer = new UnsafeBuffer(new byte[MESSAGE_LENGTH]);
        encode(buffer, 0).expectedOrderCount(0L);

        MessageHeaderDecoder header = new MessageHeaderDecoder().wrap(buffer, 0);
        SnapshotStartDecoder decoder = new SnapshotStartDecoder().wrap(
                buffer, header.encodedLength(), header.blockLength(), header.version());

        assertAll(
                () -> assertEquals(INSTRUMENT_ID, decoder.instrumentId()),
                () -> assertEquals(SEQUENCE_NUMBER, decoder.sequenceNumber()),
                () -> assertEquals(0L, decoder.expectedOrderCount())
        );
    }

    private SnapshotStartEncoder encode(UnsafeBuffer buffer, int offset) {
        return new SnapshotStartEncoder()
                .wrapAndApplyHeader(buffer, offset, new MessageHeaderEncoder())
                .instrumentId(INSTRUMENT_ID)
                .sequenceNumber(SEQUENCE_NUMBER)
                .expectedOrderCount(EXPECTED_ORDER_COUNT);
    }

    private void assertDecodedMessage(UnsafeBuffer buffer, int offset) {
        MessageHeaderDecoder header = new MessageHeaderDecoder().wrap(buffer, offset);
        SnapshotStartDecoder decoder = new SnapshotStartDecoder().wrap(
                buffer, offset + header.encodedLength(), header.blockLength(), header.version());
        assertAll(
                () -> assertEquals(8, header.encodedLength()),
                () -> assertEquals(24, header.blockLength()),
                () -> assertEquals(4, header.templateId()),
                () -> assertEquals(1, header.schemaId()),
                () -> assertEquals(0, header.version()),
                () -> assertEquals(INSTRUMENT_ID, decoder.instrumentId()),
                () -> assertEquals(SEQUENCE_NUMBER, decoder.sequenceNumber()),
                () -> assertEquals(EXPECTED_ORDER_COUNT, decoder.expectedOrderCount())
        );
    }
}
