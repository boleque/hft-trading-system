package com.hft.marketdataprotocol;

import java.util.Arrays;
import java.util.HexFormat;

import org.agrona.concurrent.UnsafeBuffer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.hft.marketdataprotocol.sbe.MessageHeaderDecoder;
import com.hft.marketdataprotocol.sbe.MessageHeaderEncoder;
import com.hft.marketdataprotocol.sbe.Side;
import com.hft.marketdataprotocol.sbe.SnapshotOrderDecoder;
import com.hft.marketdataprotocol.sbe.SnapshotOrderEncoder;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SnapshotOrderCodecTest {

    private static final long INSTRUMENT_ID = 0x0102030405060708L;
    private static final long ORDER_ID = 0x2122232425262728L;
    private static final long PRICE = 0x3132333435363738L;
    private static final long QUANTITY = 0x4142434445464748L;
    private static final int MESSAGE_LENGTH = 41;
    private static final byte SENTINEL = (byte) 0x5A;

    // Header (block length 33, template 5, schema 1, version 0), followed by the five fields.
    private static final byte[] ASK_MESSAGE = HexFormat.of().parseHex(
            "2100050001000000"
            + "0807060504030201"
            + "2827262524232221"
            + "01"
            + "3837363534333231"
            + "4847464544434241");

    @ParameterizedTest
    @CsvSource({"BID, 0", "ASK, 0", "BID, 13", "ASK, 13"})
    void shouldRoundTripAllFieldsAtBufferOffset(Side side, int offset) {
        byte[] bytes = new byte[offset + MESSAGE_LENGTH + 1];
        Arrays.fill(bytes, SENTINEL);
        UnsafeBuffer buffer = new UnsafeBuffer(bytes);

        SnapshotOrderEncoder encoder = encode(buffer, offset, side);

        assertEquals(MESSAGE_LENGTH, MessageHeaderEncoder.ENCODED_LENGTH + encoder.encodedLength());
        assertDecodedMessage(buffer, offset, side);
        assertEquals(SENTINEL, bytes[offset + MESSAGE_LENGTH]);
        for (int i = 0; i < offset; i++) {
            assertEquals(SENTINEL, bytes[i], "Bytes before the message must remain unchanged");
        }
    }

    @Test
    void shouldEncodeKnownLittleEndianWireFormat() {
        byte[] bytes = new byte[MESSAGE_LENGTH];

        encode(new UnsafeBuffer(bytes), 0, Side.ASK);

        assertArrayEquals(ASK_MESSAGE, bytes);
    }

    @Test
    void shouldDecodeKnownWireMessage() {
        assertDecodedMessage(new UnsafeBuffer(ASK_MESSAGE.clone()), 0, Side.ASK);
    }

    @Test
    void shouldRejectUnknownSideValue() {
        UnsafeBuffer buffer = new UnsafeBuffer(ASK_MESSAGE.clone());
        buffer.putByte(8 + 16, (byte) 2);
        SnapshotOrderDecoder decoder = new SnapshotOrderDecoder().wrap(buffer, 8, 33, 0);

        assertThrows(IllegalArgumentException.class, decoder::side);
    }

    private SnapshotOrderEncoder encode(UnsafeBuffer buffer, int offset, Side side) {
        return new SnapshotOrderEncoder()
                .wrapAndApplyHeader(buffer, offset, new MessageHeaderEncoder())
                .instrumentId(INSTRUMENT_ID)
                .orderId(ORDER_ID)
                .side(side)
                .price(PRICE)
                .quantity(QUANTITY);
    }

    private void assertDecodedMessage(UnsafeBuffer buffer, int offset, Side side) {
        MessageHeaderDecoder header = new MessageHeaderDecoder().wrap(buffer, offset);
        SnapshotOrderDecoder decoder = new SnapshotOrderDecoder().wrap(
                buffer, offset + header.encodedLength(), header.blockLength(), header.version());
        assertAll(
                () -> assertEquals(8, header.encodedLength()),
                () -> assertEquals(33, header.blockLength()),
                () -> assertEquals(5, header.templateId()),
                () -> assertEquals(1, header.schemaId()),
                () -> assertEquals(0, header.version()),
                () -> assertEquals(INSTRUMENT_ID, decoder.instrumentId()),
                () -> assertEquals(ORDER_ID, decoder.orderId()),
                () -> assertEquals(side, decoder.side()),
                () -> assertEquals(PRICE, decoder.price()),
                () -> assertEquals(QUANTITY, decoder.quantity())
        );
    }
}
