package com.hft.marketdataprotocol;

import java.util.Arrays;
import java.util.HexFormat;

import org.agrona.concurrent.UnsafeBuffer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.hft.marketdataprotocol.sbe.MessageHeaderDecoder;
import com.hft.marketdataprotocol.sbe.MessageHeaderEncoder;
import com.hft.marketdataprotocol.sbe.OrderAddDecoder;
import com.hft.marketdataprotocol.sbe.OrderAddEncoder;
import com.hft.marketdataprotocol.sbe.Side;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderAddCodecTest {

    private static final long INSTRUMENT_ID = 0x0102030405060708L;
    private static final long SEQUENCE_NUMBER = 0x1112131415161718L;
    private static final long ORDER_ID = 0x2122232425262728L;
    private static final long PRICE = 0x3132333435363738L;
    private static final long QUANTITY = 0x4142434445464748L;
    private static final int MESSAGE_LENGTH = 49;
    private static final byte SENTINEL = (byte) 0x5A;

    // Header (block length 41, template 1, schema 1, version 0), followed by the six fields.
    private static final byte[] ASK_MESSAGE = HexFormat.of().parseHex(
            "2900010001000000"
            + "0807060504030201"
            + "1817161514131211"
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
        OrderAddEncoder encoder = encode(buffer, offset, side);

        MessageHeaderDecoder header = new MessageHeaderDecoder().wrap(buffer, offset);
        OrderAddDecoder decoder = new OrderAddDecoder().wrap(
                buffer, offset + header.encodedLength(), header.blockLength(), header.version());

        assertAll(
                () -> assertEquals(8, header.encodedLength()),
                () -> assertEquals(41, header.blockLength()),
                () -> assertEquals(1, header.templateId()),
                () -> assertEquals(1, header.schemaId()),
                () -> assertEquals(0, header.version()),
                () -> assertEquals(MESSAGE_LENGTH, header.encodedLength() + encoder.encodedLength()),
                () -> assertEquals(INSTRUMENT_ID, decoder.instrumentId()),
                () -> assertEquals(SEQUENCE_NUMBER, decoder.sequenceNumber()),
                () -> assertEquals(ORDER_ID, decoder.orderId()),
                () -> assertEquals(side, decoder.side()),
                () -> assertEquals(PRICE, decoder.price()),
                () -> assertEquals(QUANTITY, decoder.quantity()),
                () -> assertEquals(SENTINEL, bytes[offset + MESSAGE_LENGTH])
        );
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
        UnsafeBuffer buffer = new UnsafeBuffer(ASK_MESSAGE.clone());
        MessageHeaderDecoder header = new MessageHeaderDecoder().wrap(buffer, 0);
        OrderAddDecoder decoder = new OrderAddDecoder().wrap(
                buffer, header.encodedLength(), header.blockLength(), header.version());

        assertAll(
                () -> assertEquals(INSTRUMENT_ID, decoder.instrumentId()),
                () -> assertEquals(SEQUENCE_NUMBER, decoder.sequenceNumber()),
                () -> assertEquals(ORDER_ID, decoder.orderId()),
                () -> assertEquals(Side.ASK, decoder.side()),
                () -> assertEquals(PRICE, decoder.price()),
                () -> assertEquals(QUANTITY, decoder.quantity())
        );
    }

    @Test
    void shouldRejectUnknownSideValue() {
        UnsafeBuffer buffer = new UnsafeBuffer(ASK_MESSAGE.clone());
        buffer.putByte(8 + 24, (byte) 2);
        OrderAddDecoder decoder = new OrderAddDecoder().wrap(buffer, 8, 41, 0);

        assertThrows(IllegalArgumentException.class, decoder::side);
    }

    @Test
    void shouldReuseCodecsForConsecutiveMessages() {
        UnsafeBuffer buffer = new UnsafeBuffer(new byte[MESSAGE_LENGTH * 2]);
        OrderAddEncoder encoder = encode(buffer, 0, Side.BID);
        encoder.wrapAndApplyHeader(buffer, MESSAGE_LENGTH, new MessageHeaderEncoder())
                .instrumentId(INSTRUMENT_ID + 1)
                .sequenceNumber(SEQUENCE_NUMBER + 1)
                .orderId(ORDER_ID + 1)
                .side(Side.ASK)
                .price(PRICE + 1)
                .quantity(QUANTITY + 1);

        MessageHeaderDecoder header = new MessageHeaderDecoder().wrap(buffer, 0);
        OrderAddDecoder decoder = new OrderAddDecoder().wrap(
                buffer, header.encodedLength(), header.blockLength(), header.version());
        assertAll(
                () -> assertEquals(INSTRUMENT_ID, decoder.instrumentId()),
                () -> assertEquals(SEQUENCE_NUMBER, decoder.sequenceNumber()),
                () -> assertEquals(ORDER_ID, decoder.orderId()),
                () -> assertEquals(Side.BID, decoder.side()),
                () -> assertEquals(PRICE, decoder.price()),
                () -> assertEquals(QUANTITY, decoder.quantity())
        );

        header.wrap(buffer, MESSAGE_LENGTH);
        decoder.wrap(buffer, MESSAGE_LENGTH + header.encodedLength(), header.blockLength(), header.version());
        assertAll(
                () -> assertEquals(INSTRUMENT_ID + 1, decoder.instrumentId()),
                () -> assertEquals(SEQUENCE_NUMBER + 1, decoder.sequenceNumber()),
                () -> assertEquals(ORDER_ID + 1, decoder.orderId()),
                () -> assertEquals(Side.ASK, decoder.side()),
                () -> assertEquals(PRICE + 1, decoder.price()),
                () -> assertEquals(QUANTITY + 1, decoder.quantity())
        );
    }

    private OrderAddEncoder encode(UnsafeBuffer buffer, int offset, Side side) {
        return new OrderAddEncoder()
                .wrapAndApplyHeader(buffer, offset, new MessageHeaderEncoder())
                .instrumentId(INSTRUMENT_ID)
                .sequenceNumber(SEQUENCE_NUMBER)
                .orderId(ORDER_ID)
                .side(side)
                .price(PRICE)
                .quantity(QUANTITY);
    }
}
