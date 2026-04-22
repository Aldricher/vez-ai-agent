package com.vez.vezaiagent.config;

import okhttp3.OkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.OkHttp3ClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.util.concurrent.TimeUnit;

/**
 * 确保调用模型时不会超时timeout
 */
@Configuration
public class HttpClientConfig {

    @Value("${spring.ai.dashscope.chat.options.connect-timeout:30000}")
    private int connectTimeout;

    @Value("${spring.ai.dashscope.chat.options.read-timeout:60000}")
    private int readTimeout;

    @Bean
    public OkHttpClient okHttpClient() {
        return new OkHttpClient.Builder()
                .connectTimeout(connectTimeout, TimeUnit.MILLISECONDS)
                .readTimeout(readTimeout, TimeUnit.MILLISECONDS)
                .writeTimeout(readTimeout, TimeUnit.MILLISECONDS)
                .build();
    }

    @Bean
    public RestClient.Builder restClientBuilder(OkHttpClient okHttpClient) {
        OkHttp3ClientHttpRequestFactory requestFactory = new OkHttp3ClientHttpRequestFactory(okHttpClient);
        
        return RestClient.builder()
                .requestFactory(requestFactory);
    }
}
