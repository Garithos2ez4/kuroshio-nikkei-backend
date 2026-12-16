package com.cibertec.nikkei.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Servicio JWT HS256 basado exclusivamente en APIs estándar de Java 21
 * para firmar y validar tokens stateless sin conflictos de serialización.
 */
@Service
public class JwtService {

    private static final System.Logger LOGGER = System.getLogger(JwtService.class.getName());
    private static final String HEADER_JSON = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
    private static final Pattern SUB_PATTERN = Pattern.compile("\"sub\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern EXP_PATTERN = Pattern.compile("\"exp\"\\s*:\\s*(\\d+)");

    private final byte[] secretBytes;
    private final long expirationMs;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms:86400000}") long expirationMs) {
        if (expirationMs <= 0) {
            throw new IllegalArgumentException("La duración JWT debe ser positiva");
        }
        if (secret == null || secret.isBlank()) {
            this.secretBytes = new byte[32];
            new SecureRandom().nextBytes(this.secretBytes);
            LOGGER.log(System.Logger.Level.WARNING,
                    "JWT_SECRET no configurado: se utiliza una clave aleatoria temporal. "
                            + "Las sesiones anteriores caducarán al reiniciar. Configure una clave estable para despliegues.");
        } else {
            this.secretBytes = secret.getBytes(StandardCharsets.UTF_8);
            if (secretBytes.length < 32) {
                throw new IllegalArgumentException("JWT_SECRET debe tener al menos 32 bytes; "
                        + "elimine la variable para usar una clave temporal local");
            }
        }
        this.expirationMs = expirationMs;
    }

    public String generateToken(String email, String rol) {
        long nowSeconds = Instant.now().getEpochSecond();
        long expSeconds = Instant.now().plusMillis(expirationMs).getEpochSecond();

        String payloadJson = String.format(
                "{\"sub\":\"%s\",\"rol\":\"%s\",\"iat\":%d,\"exp\":%d}",
                escapeJson(email),
                escapeJson(rol),
                nowSeconds,
                expSeconds
        );

        String encodedHeader = base64UrlEncode(HEADER_JSON.getBytes(StandardCharsets.UTF_8));
        String encodedPayload = base64UrlEncode(payloadJson.getBytes(StandardCharsets.UTF_8));
        String unsignedToken = encodedHeader + "." + encodedPayload;
        String signature = sign(unsignedToken);

        return unsignedToken + "." + signature;
    }

    public Optional<String> extractValidSubject(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return Optional.empty();
        }

        String unsignedToken = parts[0] + "." + parts[1];
        String expectedSignature = sign(unsignedToken);
        if (!MessageDigest.isEqual(
                expectedSignature.getBytes(StandardCharsets.UTF_8),
                parts[2].getBytes(StandardCharsets.UTF_8))) {
            return Optional.empty();
        }

        try {
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            Matcher expMatcher = EXP_PATTERN.matcher(payload);
            if (!expMatcher.find()) {
                return Optional.empty();
            }
            long expSeconds = Long.parseLong(expMatcher.group(1));
            if (Instant.now().getEpochSecond() >= expSeconds) {
                return Optional.empty();
            }

            Matcher subMatcher = SUB_PATTERN.matcher(payload);
            return subMatcher.find() ? Optional.of(subMatcher.group(1)) : Optional.empty();
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(secretBytes, "HmacSHA256");
            mac.init(keySpec);
            byte[] signatureBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return base64UrlEncode(signatureBytes);
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo firmar el token JWT", ex);
        }
    }

    private String base64UrlEncode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
