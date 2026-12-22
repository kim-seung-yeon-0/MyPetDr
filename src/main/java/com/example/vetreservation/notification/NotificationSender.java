package com.example.vetreservation.notification;

import java.net.http.HttpClient;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

// 예약이 저장된 뒤에 알림 서버(Node)로 REST 요청을 보낸다
@Slf4j
@Component
public class NotificationSender {

    private final boolean enabled;
    private final RestClient restClient;

    public NotificationSender(@Value("${app.notification.url:}") String url,
                              @Value("${app.notification.key:}") String key) {
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(2)) // 2초 안에 연결이 안 되면 포기
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(2)); // 2초 안에 답이 없으면 포기

        this.enabled = !url.isBlank();
        this.restClient = RestClient.builder()
                .baseUrl(url)
                .defaultHeader("X-API-KEY", key)
                .requestFactory(requestFactory)
                .build();
    }

    // DB 저장이 확정된 다음에 실행된다
    @TransactionalEventListener
    public void send(ReservationChangedEvent event) {
        if (!enabled) {
            return;
        }
        try {
            restClient.post()
                    .uri("/notifications")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(event.reservation())
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            // 알림이 실패해도 예약은 그대로 둔다
            log.warn("알림을 보내지 못했습니다. 예약 번호: {}", event.reservation().id());
        }
    }
}
