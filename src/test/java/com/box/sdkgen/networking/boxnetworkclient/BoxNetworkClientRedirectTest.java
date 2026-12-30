package com.box.sdkgen.networking.boxnetworkclient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.box.sdkgen.networking.fetchoptions.FetchOptions;
import com.box.sdkgen.networking.fetchoptions.ResponseFormat;
import com.box.sdkgen.networking.fetchresponse.FetchResponse;
import com.box.sdkgen.networking.network.NetworkSession;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import okhttp3.ConnectionSpec;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(value = 30, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
public class BoxNetworkClientRedirectTest {

  private static final String DOWNLOAD_PATH = "/download?signature=abc";

  private final BoxNetworkClient client =
      new BoxNetworkClient(
          BoxNetworkClient.getDefaultOkHttpClientBuilder()
              .connectionSpecs(Collections.singletonList(ConnectionSpec.CLEARTEXT))
              .build());
  private final List<RecordedRequest> apiRequests =
      Collections.synchronizedList(new ArrayList<>());
  private final List<RecordedRequest> cdnRequests =
      Collections.synchronizedList(new ArrayList<>());
  private HttpServer apiServer;
  private HttpServer cdnServer;
  private volatile String redirectLocation;

  @BeforeEach
  public void startServers() throws IOException {
    apiServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    cdnServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    apiServer.createContext(
        "/",
        exchange -> {
          apiRequests.add(new RecordedRequest(exchange.getRequestURI().toString(), exchange));
          if (exchange.getRequestURI().getPath().equals("/download")) {
            respondPartialContent(exchange);
            return;
          }
          exchange.getResponseHeaders().add("Location", redirectLocation);
          exchange.sendResponseHeaders(302, -1);
          exchange.close();
        });
    cdnServer.createContext(
        "/",
        exchange -> {
          cdnRequests.add(new RecordedRequest(exchange.getRequestURI().toString(), exchange));
          respondPartialContent(exchange);
        });
    apiServer.start();
    cdnServer.start();
  }

  @AfterEach
  public void stopServers() {
    apiServer.stop(0);
    cdnServer.stop(0);
  }

  @Test
  public void testRedirectToOtherOriginForwardsRangeButNotSensitiveHeaders() {
    redirectLocation = baseUrl(cdnServer) + DOWNLOAD_PATH;

    FetchResponse response = client.fetch(downloadOptions());

    assertEquals(206, response.getStatus());
    assertEquals(1, apiRequests.size());
    assertEquals("bytes=0-3", apiRequests.get(0).headers.getFirst("Range"));
    assertEquals("shared_link=secret", apiRequests.get(0).headers.getFirst("BoxApi"));

    assertEquals(1, cdnRequests.size());
    RecordedRequest redirected = cdnRequests.get(0);
    assertEquals("bytes=0-3", redirected.headers.getFirst("Range"));
    assertNull(redirected.headers.getFirst("BoxApi"));
    assertNull(redirected.headers.getFirst("Cookie"));
    // Original query params must not be re-appended to the pre-signed Location URL.
    assertEquals(DOWNLOAD_PATH, redirected.uri);
  }

  @Test
  public void testRedirectToSameOriginForwardsAllHeaders() {
    redirectLocation = baseUrl(apiServer) + DOWNLOAD_PATH;

    FetchResponse response = client.fetch(downloadOptions());

    assertEquals(206, response.getStatus());
    assertEquals(2, apiRequests.size());
    RecordedRequest redirected = apiRequests.get(1);
    assertEquals("bytes=0-3", redirected.headers.getFirst("Range"));
    assertEquals("shared_link=secret", redirected.headers.getFirst("BoxApi"));
    assertEquals("session=secret", redirected.headers.getFirst("Cookie"));
    assertEquals(DOWNLOAD_PATH, redirected.uri);
  }

  private FetchOptions downloadOptions() {
    Map<String, String> headers = new LinkedHashMap<>();
    headers.put("Range", "bytes=0-3");
    headers.put("BoxApi", "shared_link=secret");
    headers.put("Cookie", "session=secret");
    Map<String, String> params = new LinkedHashMap<>();
    params.put("version", "1");
    return new FetchOptions.Builder(baseUrl(apiServer) + "/files/1/content", "GET")
        .headers(headers)
        .params(params)
        .responseFormat(ResponseFormat.BINARY)
        .networkSession(new NetworkSession())
        .build();
  }

  private static String baseUrl(HttpServer server) {
    return "http://127.0.0.1:" + server.getAddress().getPort();
  }

  private static void respondPartialContent(com.sun.net.httpserver.HttpExchange exchange)
      throws IOException {
    byte[] body = "0123".getBytes(StandardCharsets.UTF_8);
    exchange.sendResponseHeaders(206, body.length);
    try (OutputStream os = exchange.getResponseBody()) {
      os.write(body);
    }
  }

  private static final class RecordedRequest {
    private final String uri;
    private final Headers headers;

    private RecordedRequest(String uri, com.sun.net.httpserver.HttpExchange exchange) {
      this.uri = uri;
      this.headers = new Headers();
      this.headers.putAll(exchange.getRequestHeaders());
    }
  }
}
