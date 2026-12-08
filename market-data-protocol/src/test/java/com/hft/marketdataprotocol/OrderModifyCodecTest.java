package com.hft.marketdataprotocol;

import java.util.Arrays;
import java.util.HexFormat;

import org.agrona.concurrent.UnsafeBuffer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.hft.marketdataprotocol.sbe.MessageHeaderDecoder;
import com.hft.marketdataprotocol.sbe.MessageHeaderEncoder;
import com.hft.marketdataprotocol.sbe.OrderModifyDecoder;
import com.hft.marketdataprotocol.sbe.OrderModifyEncoder;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderModifyCodecTest {

    private static final long INSTRUMENT_ID = 0x0102030405060708L;
    private static final long SEQUENCE_NUMBER = 0x1112131415161718L;
    private static final long ORDER_ID = 0x2122232425262728L;
    private static final long QUANTITY = 0x4142434445464748L;
    private static final int MESSAGE_LENGTH = 40;
    private static final byte SENTINEL = (byte) 0x5A;

    // Header (block length 32, template 2, schema 1, version 0), followed by four int64 fields.
    private static final byte[] MESSAGE = HexFormat.of().parseHex(
            "2000020001000000"
            + "0807060504030201"
            + "1817161514131211"
            + "2827262524232221"
            + "4847464544434241");

    @ParameterizedTest
    @ValueSource(ints = {0, 13})
    void shouldRoundTripAllFieldsAtBufferOffset(int offset) {
        byte[] bytes = new byte[offset + MESSAGE_LENGTH + 1];
        Arrays.fill(bytes, SENTINEL);
        UnsafeBuffer buffer = new UnsafeBuffer(bytes);

        OrderModifyEncoder encoder = encode(buffer, offset);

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

    private OrderModifyEncoder encode(UnsafeBuffer buffer, int offset) {
        return new OrderModifyEncoder()
                .wrapAndApplyHeader(buffer, offset, new MessageHeaderEncoder())
                .instrumentId(INSTRUMENT_ID)
                .sequenceNumber(SEQUENCE_NUMBER)
                .orderId(ORDER_ID)
                .quantity(QUANTITY);
    }

    private void assertDecodedMessage(UnsafeBuffer buffer, int offset) {
        MessageHeaderDecoder header = new MessageHeaderDecoder().wrap(buffer, offset);
        OrderModifyDecoder decoder = new OrderModifyDecoder().wrap(
                buffer, offset + header.encodedLength(), header.blockLength(), header.version());
        assertAll(
                () -> assertEquals(8, header.encodedLength()),
                () -> assertEquals(32, header.blockLength()),
                () -> assertEquals(2, header.templateId()),
                () -> assertEquals(1, header.schemaId()),
                () -> assertEquals(0, header.version()),
                () -> assertEquals(INSTRUMENT_ID, decoder.instrumentId()),
                () -> assertEquals(SEQUENCE_NUMBER, decoder.sequenceNumber()),
                () -> assertEquals(ORDER_ID, decoder.orderId()),
                () -> assertEquals(QUANTITY, decoder.quantity())
        );
    }
}
