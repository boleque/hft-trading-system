package com.hft.marketdataprotocol;

import java.util.Arrays;
import java.util.HexFormat;

import org.agrona.concurrent.UnsafeBuffer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.hft.marketdataprotocol.sbe.MessageHeaderDecoder;
import com.hft.marketdataprotocol.sbe.MessageHeaderEncoder;
import com.hft.marketdataprotocol.sbe.SnapshotEndDecoder;
import com.hft.marketdataprotocol.sbe.SnapshotEndEncoder;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SnapshotEndCodecTest {

    private static final long INSTRUMENT_ID = 0x0102030405060708L;
    private static final long SEQUENCE_NUMBER = 0x1112131415161718L;
    private static final int MESSAGE_LENGTH = 24;
    private static final byte SENTINEL = (byte) 0x5A;

    // Header (block length 16, template 6, schema 1, version 0), followed by two int64 fields.
    private static final byte[] MESSAGE = HexFormat.of().parseHex(
            "1000060001000000"
            + "0807060504030201"
            + "1817161514131211");

    @ParameterizedTest
    @ValueSource(ints = {0, 13})
    void shouldRoundTripAllFieldsAtBufferOffset(int offset) {
        byte[] bytes = new byte[offset + MESSAGE_LENGTH + 1];
        Arrays.fill(bytes, SENTINEL);
        UnsafeBuffer buffer = new UnsafeBuffer(bytes);

        SnapshotEndEncoder encoder = encode(buffer, offset);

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

    private SnapshotEndEncoder encode(UnsafeBuffer buffer, int offset) {
        return new SnapshotEndEncoder()
                .wrapAndApplyHeader(buffer, offset, new MessageHeaderEncoder())
                .instrumentId(INSTRUMENT_ID)
                .sequenceNumber(SEQUENCE_NUMBER);
    }

    private void assertDecodedMessage(UnsafeBuffer buffer, int offset) {
        MessageHeaderDecoder header = new MessageHeaderDecoder().wrap(buffer, offset);
        SnapshotEndDecoder decoder = new SnapshotEndDecoder().wrap(
                buffer, offset + header.encodedLength(), header.blockLength(), header.version());
        assertAll(
                () -> assertEquals(8, header.encodedLength()),
                () -> assertEquals(16, header.blockLength()),
                () -> assertEquals(6, header.templateId()),
                () -> assertEquals(1, header.schemaId()),
                () -> assertEquals(0, header.version()),
                () -> assertEquals(INSTRUMENT_ID, decoder.instrumentId()),
                () -> assertEquals(SEQUENCE_NUMBER, decoder.sequenceNumber())
        );
    }
}
