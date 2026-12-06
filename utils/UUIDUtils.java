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
        if (uuidString == null) {
            throw new IllegalArgumentException("UUID must not be null.");
        }
        if (!uuidString.matches("(?i)[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")) {
            throw new IllegalArgumentException("Invalid UUID: " + uuidString);
        }
        UUID uuid;
        try {
            uuid = UUID.fromString(uuidString);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid UUID: " + uuidString, e);
        }
        ByteBuffer buffer = ByteBuffer.allocate(16);
        buffer.putLong(uuid.getMostSignificantBits());
        buffer.putLong(uuid.getLeastSignificantBits());
        return buffer.array();
    }

    public static String fromBytes(byte[] bytes) {
        if (bytes == null || bytes.length != 16) {
            throw new IllegalArgumentException("UUID must contain exactly 16 bytes.");
        }
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        return new UUID(buffer.getLong(), buffer.getLong()).toString();
    }
}
