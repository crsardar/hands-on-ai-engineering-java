package com.crsardar.ai.java.ai.config;

import lombok.extern.slf4j.Slf4j;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okio.Buffer;

import java.io.IOException;

/**
 * OkHttp interceptor that logs the raw HTTP JSON exchanged with the LLM provider:
 * the final request body (messages, tools, response_format / JSON schema, options)
 * and the raw response body.
 *
 * <p>Registered on the OpenAI SDK client via
 * {@code OpenAiChatModel.builder().httpClientBuilderCustomizer(b -> b.interceptor(...))}.
 * The Authorization header is never logged.
 */
@Slf4j
public class LlmHttpLoggingInterceptor implements Interceptor {

    /** Max response bytes to log; peeking never consumes the real body. */
    private static final long MAX_RESPONSE_BYTES = 1024 * 1024;

    private final String name;

    public LlmHttpLoggingInterceptor(String name) {
        this.name = name;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {

        Request request = chain.request();

        if (!log.isDebugEnabled()) {
            return chain.proceed(request);
        }

        RequestBody body = request.body();
        if (body != null) {
            // The SDK's body can be one-shot: read it once, log it, and re-attach a copy.
            Buffer buffer = new Buffer();
            body.writeTo(buffer);
            byte[] bytes = buffer.readByteArray();
            MediaType contentType = body.contentType();

            log.debug("\n===== [{}] HTTP REQUEST =====\n{} {}\n{}",
                    name, request.method(), request.url(), new String(bytes, java.nio.charset.StandardCharsets.UTF_8));

            request = request.newBuilder()
                    .method(request.method(), RequestBody.create(bytes, contentType))
                    .build();
        } else {
            log.debug("\n===== [{}] HTTP REQUEST =====\n{} {}", name, request.method(), request.url());
        }

        long start = System.nanoTime();
        Response response = chain.proceed(request);
        long tookMs = (System.nanoTime() - start) / 1_000_000;

        String responseType = response.header("Content-Type", "");
        if (responseType != null && responseType.contains("text/event-stream")) {
            // Don't peek streaming responses: it would block until the stream ends.
            log.debug("\n===== [{}] HTTP RESPONSE ({} ms) =====\n{} (streaming body not logged)",
                    name, tookMs, response.code());
        } else {
            log.debug("\n===== [{}] HTTP RESPONSE ({} ms) =====\n{}\n{}",
                    name, tookMs, response.code(), response.peekBody(MAX_RESPONSE_BYTES).string());
        }

        return response;
    }
}
