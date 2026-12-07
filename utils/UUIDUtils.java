package utils;

import java.nio.ByteBuffer;
import java.util.UUID;

public final class UUIDUtils {

    private UUIDUtils() {
    }

    public static String generateUUID() {
        return UUID.randomUUID().toString();
    }

    public static byte[] toBytes(String uuidString) {
        UUID uuid = UUID.fromString(uuidString);

        ByteBuffer buffer = ByteBuffer.allocate(16);

        buffer.putLong(uuid.getMostSignificantBits());
        buffer.putLong(uuid.getLeastSignificantBits());

        return buffer.array();
    }

    public static String fromBytes(byte[] bytes) {

        if (bytes == null || bytes.length != 16) {
            throw new IllegalArgumentException(
                "UUID must contain exactly 16 bytes"
            );
        }

        ByteBuffer buffer = ByteBuffer.wrap(bytes);

        long mostSignificant = buffer.getLong();
        long leastSignificant = buffer.getLong();

        return new UUID(
            mostSignificant,
            leastSignificant
        ).toString();
    }
}
