package server.roasted_arena.utils;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Unit tests for IpAddressUtil
 */
@DisplayName("IpAddressUtil Tests")
class IpAddressUtilTest {

    @Test
    @DisplayName("Should return 'unknown' when request is null")
    void testGetClientIpAddress_NullRequest() {
        String ip = IpAddressUtil.getClientIpAddress(null);
        assertThat(ip).isEqualTo("unknown");
    }

    @Test
    @DisplayName("Should extract IP from X-Forwarded-For header")
    void testGetClientIpAddress_XForwardedFor() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        when(request.getHeader("X-Forwarded-For")).thenReturn("203.0.113.195");
        
        String ip = IpAddressUtil.getClientIpAddress(request);
        assertThat(ip).isEqualTo("203.0.113.195");
    }

    @Test
    @DisplayName("Should extract first IP from X-Forwarded-For with multiple IPs")
    void testGetClientIpAddress_XForwardedForMultiple() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        when(request.getHeader("X-Forwarded-For"))
            .thenReturn("203.0.113.195, 70.41.3.18, 150.172.238.178");
        
        String ip = IpAddressUtil.getClientIpAddress(request);
        assertThat(ip).isEqualTo("203.0.113.195");
    }

    @Test
    @DisplayName("Should extract IP from X-Real-IP header")
    void testGetClientIpAddress_XRealIP() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        when(request.getHeader("X-Real-IP")).thenReturn("198.51.100.42");
        
        String ip = IpAddressUtil.getClientIpAddress(request);
        assertThat(ip).isEqualTo("198.51.100.42");
    }

    @Test
    @DisplayName("Should fallback to RemoteAddr when headers are not present")
    void testGetClientIpAddress_RemoteAddr() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        when(request.getRemoteAddr()).thenReturn("192.168.1.100");
        
        String ip = IpAddressUtil.getClientIpAddress(request);
        assertThat(ip).isEqualTo("192.168.1.100");
    }

    @Test
    @DisplayName("Should return 'unknown' when RemoteAddr is empty")
    void testGetClientIpAddress_EmptyRemoteAddr() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        when(request.getRemoteAddr()).thenReturn("");
        
        String ip = IpAddressUtil.getClientIpAddress(request);
        assertThat(ip).isEqualTo("unknown");
    }

    @Test
    @DisplayName("Should skip 'unknown' value in headers")
    void testGetClientIpAddress_UnknownHeader() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        when(request.getHeader("X-Forwarded-For")).thenReturn("unknown");
        when(request.getHeader("X-Real-IP")).thenReturn("198.51.100.42");
        
        String ip = IpAddressUtil.getClientIpAddress(request);
        assertThat(ip).isEqualTo("198.51.100.42");
    }

    @Test
    @DisplayName("Should skip localhost addresses")
    void testGetClientIpAddress_SkipLocalhost() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        when(request.getHeader("X-Forwarded-For")).thenReturn("127.0.0.1");
        when(request.getRemoteAddr()).thenReturn("192.168.1.100");
        
        String ip = IpAddressUtil.getClientIpAddress(request);
        assertThat(ip).isEqualTo("192.168.1.100");
    }

    @Test
    @DisplayName("Should handle IPv6 address")
    void testGetClientIpAddress_IPv6() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        when(request.getHeader("X-Forwarded-For")).thenReturn("2001:0db8:85a3:0000:0000:8a2e:0370:7334");
        
        String ip = IpAddressUtil.getClientIpAddress(request);
        assertThat(ip).isEqualTo("2001:0db8:85a3:0000:0000:8a2e:0370:7334");
    }
}

