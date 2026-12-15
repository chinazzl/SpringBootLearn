package org.template.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**********************************
 * @author zhang zhao lin
 * @date 2026年12月15日 10:59
 * @Description:
 **********************************/
@Configuration
public class RestClientTemplate {

    @Bean
    public RestClient restClient(RestClient.Builder builder) {
        return builder
                .defaultHeaders(header -> {
                    header.setContentType(MediaType.APPLICATION_JSON);
                    header.setAccept(List.of(MediaType.ALL));
                    header.setConnection("Keep-Alive");
                    header.setAcceptCharset(List.of(StandardCharsets.UTF_8));
                })
                .build();
    }
}
