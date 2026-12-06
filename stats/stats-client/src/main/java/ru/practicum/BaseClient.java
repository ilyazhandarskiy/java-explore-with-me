package ru.practicum;

import jakarta.annotation.Nullable;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Slf4j
public abstract class BaseClient {
    protected final RestTemplate restTemplate;

    public BaseClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    protected ResponseEntity<Object> get(String path, @Nullable Map<String, ?> params) {
        return send(HttpMethod.GET, path, params, null);
    }

    protected void post(@Nullable Object body) {
        send(HttpMethod.POST, "/hit", null, body);
    }

    private ResponseEntity<Object> send(HttpMethod method, String path,
                                        @Nullable Map<String, ?> params, @Nullable Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        if (body != null) {
            headers.setContentType(MediaType.APPLICATION_JSON);
        }

        try {
            return restTemplate.exchange(path, method, new HttpEntity<>(body, headers),
                    Object.class, params != null ? params : Map.of());
        } catch (HttpStatusCodeException e) {
            return buildErrorResponse(method, path, e);
        } catch (ResourceAccessException e) {
            log.error("{} {} unreachable: {}", method, path, e.getMessage());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
    }

    private ResponseEntity<Object> buildErrorResponse(HttpMethod method, String path,
                                                      HttpStatusCodeException e) {
        String responseBody = e.getResponseBodyAsString();

        if (e.getStatusCode().is5xxServerError()) {
            log.error("{} {} -> {} {}", method, path, e.getStatusCode(), responseBody);
        } else {
            log.warn("{} {} -> {} {}", method, path, e.getStatusCode(), responseBody);
        }

        ResponseEntity.BodyBuilder builder = ResponseEntity.status(e.getStatusCode());
        if (!StringUtils.hasLength(responseBody)) {
            return builder.build();
        }

        HttpHeaders responseHeaders = e.getResponseHeaders();
        MediaType contentType = responseHeaders != null ? responseHeaders.getContentType() : null;
        return builder.contentType(contentType != null ? contentType : MediaType.APPLICATION_JSON)
                .body(responseBody);
    }
}