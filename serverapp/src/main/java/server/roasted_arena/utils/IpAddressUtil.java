package server.roasted_arena.utils;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;

/**
 * Utility class for extracting client IP address from HTTP requests
 * Handles various proxy and load balancer scenarios
 */
public class IpAddressUtil {

    private static final String[] IP_HEADER_CANDIDATES = {
        "X-Forwarded-For",
        "Proxy-Client-IP",
        "WL-Proxy-Client-IP",
        "HTTP_X_FORWARDED_FOR",
        "HTTP_X_FORWARDED",
        "HTTP_X_CLUSTER_CLIENT_IP",
        "HTTP_CLIENT_IP",
        "HTTP_FORWARDED_FOR",
        "HTTP_FORWARDED",
        "HTTP_VIA",
        "REMOTE_ADDR",
        "X-Real-IP"
    };

    private IpAddressUtil() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Extract the client IP address from HTTP request
     * Checks various headers used by proxies and load balancers
     * 
     * @param request The HTTP servlet request
     * @return The client IP address, or "unknown" if not found
     */
    public static String getClientIpAddress(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }

        for (String header : IP_HEADER_CANDIDATES) {
            String ip = request.getHeader(header);
            if (isValidIp(ip)) {
                if (ip.contains(",")) {
                    ip = ip.split(",")[0].trim();
                }
                return ip;
            }
        }

        String remoteAddr = request.getRemoteAddr();
        return StringUtils.hasText(remoteAddr) ? remoteAddr : "unknown";
    }

    /**
     * Check if IP address string is valid
     * 
     * @param ip The IP address string to validate
     * @return true if valid, false otherwise
     */
    private static boolean isValidIp(String ip) {
        if (!StringUtils.hasText(ip)) {
            return false;
        }

        String lowerIp = ip.toLowerCase();
        if (lowerIp.equals("unknown") || 
            lowerIp.equals("localhost") ||
            lowerIp.equals("127.0.0.1") ||
            lowerIp.equals("0:0:0:0:0:0:0:1") ||
            lowerIp.equals("::1")) {
            return false;
        }

        return true;
    }
}

