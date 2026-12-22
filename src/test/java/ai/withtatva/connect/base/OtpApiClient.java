package ai.withtatva.connect.base;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Retrieves the pending login OTP created by the UI request. */
public final class OtpApiClient {
    private static final Pattern PHONE_OTP = Pattern.compile(
            "\\\"phone(?:Number)?\\\"\\s*:\\s*\\\"%s\\\".*?\\\"otp\\\"\\s*:\\s*\\\"(\\d{6})\\\"",
            Pattern.DOTALL);

    private OtpApiClient() {}

    public static String fetchPendingOtp(String phoneNumber) {
        String endpoint = required("tatva.otp.api.url");
        String header = required("tatva.otp.api.header");
        String token = required("tatva.otp.api.token");
        long pollSeconds = Long.parseLong(valueOrDefault("tatva.otp.poll.seconds", "30"));
        Pattern recordPattern = Pattern.compile(String.format(PHONE_OTP.pattern(), Pattern.quote(phoneNumber)),
                Pattern.DOTALL);
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        long deadline = System.nanoTime() + Duration.ofSeconds(pollSeconds).toNanos();

        while (System.nanoTime() < deadline) {
            try {
                HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint))
                        .timeout(Duration.ofSeconds(15))
                        .header(header, token)
                        .header("Accept", "application/json")
                        .GET()
                        .build();
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() / 100 != 2) {
                    throw new IllegalStateException("OTP API returned HTTP " + response.statusCode());
                }
                Matcher matcher = recordPattern.matcher(response.body());
                if (matcher.find()) return matcher.group(1);
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while waiting for OTP", e);
            } catch (Exception e) {
                throw new IllegalStateException("Could not retrieve OTP from " + endpoint, e);
            }
        }
        throw new IllegalStateException("No pending OTP found for phone " + phoneNumber
                + " within " + pollSeconds + " seconds");
    }

    private static String required(String key) {
        String value = Config.get(key);
        if (value == null || value.isBlank() || value.startsWith("replace-with-")) {
            throw new IllegalArgumentException("Missing configuration: " + key
                    + " (set " + key.replace('.', '_').toUpperCase() + ")");
        }
        return value;
    }

    private static String valueOrDefault(String key, String fallback) {
        String value = Config.get(key);
        return value == null || value.isBlank() ? fallback : value;
    }
}
