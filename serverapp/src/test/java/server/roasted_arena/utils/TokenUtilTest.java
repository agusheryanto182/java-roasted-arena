package server.roasted_arena.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for TokenUtil.
 */
@DisplayName("TokenUtil Tests")
class TokenUtilTest {

    @Test
    @DisplayName("Should generate unique client token")
    void testGenerateClientToken() {
        String token1 = TokenUtil.generateClientToken();
        String token2 = TokenUtil.generateClientToken();
        
        assertThat(token1).isNotNull();
        assertThat(token2).isNotNull();
        
        assertThat(token1).isNotEqualTo(token2);
        
        assertThat(token1).hasSize(36);
        assertThat(token2).hasSize(36);
    }

    @Test
    @DisplayName("Should generate token with timestamp")
    void testGenerateClientTokenWithTimestamp() {
        String token = TokenUtil.generateClientTokenWithTimestamp();
        
        assertThat(token).isNotNull();
        assertThat(token.length()).isGreaterThan(36);
        assertThat(token).contains("-");
    }
}

