package server.roasted_arena.utils;
import java.time.Instant;
import java.util.UUID;

/**
 * Utility class for generating client tokens
 * Used for session management and tracking
 */
public class TokenUtil {

    private TokenUtil() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Generate a random unique client token
     * Uses UUID for guaranteed uniqueness
     * 
     * @return A unique token string (36 characters)
     */
    public static String generateClientToken() {
        return UUID.randomUUID().toString();
    }

    /**
     * Generate a token with timestamp for guaranteed uniqueness
     * Combines UUID with current timestamp
     * 
     * @return A unique token string with timestamp
     */
    public static String generateClientTokenWithTimestamp() {
        String uuid = UUID.randomUUID().toString();
        long timestamp = Instant.now().toEpochMilli();
        return uuid + "-" + timestamp;
    }
}

