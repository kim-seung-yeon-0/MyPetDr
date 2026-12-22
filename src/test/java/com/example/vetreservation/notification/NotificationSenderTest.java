package com.example.vetreservation.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import com.example.vetreservation.reservation.ReservationResponse;
import com.example.vetreservation.reservation.ReservationStatus;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class NotificationSenderTest {

    ReservationChangedEvent event = new ReservationChangedEvent(new ReservationResponse(
            1L, "김보호", "초코", "김민수",
            LocalDateTime.of(2026, 12, 21, 10, 0), ReservationStatus.RESERVED, "기침"));

    @Test
    void 알림_서버에_예약_내용과_열쇠를_보낸다() throws Exception {
        AtomicReference<String> receivedBody = new AtomicReference<>();
        AtomicReference<String> receivedKey = new AtomicReference<>();

        // 시험용 가짜 알림 서버
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/notifications", exchange -> {
            receivedKey.set(exchange.getRequestHeaders().getFirst("X-API-KEY"));
            receivedBody.set(new String(
                    exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            exchange.sendResponseHeaders(201, -1);
            exchange.close();
        });
        server.start();

        try {
            String url = "http://localhost:" + server.getAddress().getPort();
            new NotificationSender(url, "test-key").send(event);
        } finally {
            server.stop(0);
        }

        assertThat(receivedKey.get()).isEqualTo("test-key");
        assertThat(receivedBody.get()).contains("초코", "RESERVED", "2026-12-21T10:00:00");
    }

    @Test
    void 알림_서버가_꺼져_있어도_에러가_나지_않는다() {
        NotificationSender sender = new NotificationSender("http://localhost:1", "test-key");

        assertThatCode(() -> sender.send(event)).doesNotThrowAnyException();
    }
}
