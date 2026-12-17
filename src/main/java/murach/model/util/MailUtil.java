package murach.model.util;

import jakarta.mail.MessagingException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class MailUtil {

    public static void sendMail(String to, String from, String subject,
                                String body, boolean bodyIsHtml)
            throws MessagingException {

        String apiKey = System.getenv("RESEND_API_KEY");
        if (apiKey == null) {
            throw new MessagingException("Thiếu biến môi trường RESEND_API_KEY.");
        }

        String safeSubject = escapeJson(subject);
        String safeBody = escapeJson(body);
        String contentKey = bodyIsHtml ? "html" : "text";

        String jsonPayload = "{"
                + "\"from\":\"onboarding@resend.dev\","
                + "\"to\":[\"" + to + "\"],"
                + "\"subject\":\"" + safeSubject + "\","
                + "\"" + contentKey + "\":\"" + safeBody + "\""
                + "}";

        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.resend.com/emails"))
                    .timeout(Duration.ofSeconds(10))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new MessagingException("Resend API lỗi (" + response.statusCode() + "): " + response.body());
            }
        } catch (MessagingException e) {
            throw e;
        } catch (Exception e) {
            throw new MessagingException("Lỗi khi gửi email qua Resend: " + e.getMessage(), e);
        }
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }
}