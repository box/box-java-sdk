package com.box.sdkgen.networking.boxnetworkclient;

import static com.box.sdkgen.box.BoxConstants.USER_AGENT_HEADER;
import static com.box.sdkgen.box.BoxConstants.X_BOX_UA_HEADER;
import static com.box.sdkgen.internal.utils.UtilsManager.readByteStream;
import static com.box.sdkgen.serialization.json.JsonManager.jsonToSerializedData;
import static com.box.sdkgen.serialization.json.JsonManager.sdToJson;
import static com.box.sdkgen.serialization.json.JsonManager.sdToUrlParams;
import static java.util.Collections.singletonList;
import static okhttp3.ConnectionSpec.MODERN_TLS;

import com.box.sdkgen.box.errors.BoxAPIError;
import com.box.sdkgen.box.errors.BoxSDKError;
import com.box.sdkgen.internal.logging.DataSanitizer;
import com.box.sdkgen.networking.fetchoptions.FetchOptions;
import com.box.sdkgen.networking.fetchoptions.MultipartItem;
import com.box.sdkgen.networking.fetchoptions.ResponseFormat;
import com.box.sdkgen.networking.fetchresponse.FetchResponse;
import com.box.sdkgen.networking.inputstreamrequestbody.InputStreamRequestBody;
import com.box.sdkgen.networking.network.NetworkSession;
import com.box.sdkgen.networking.networkclient.NetworkClient;
import com.box.sdkgen.networking.proxyconfig.ProxyConfig;
import com.box.sdkgen.networking.timeoutconfig.TimeoutConfig;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.ProtocolException;
import java.net.Proxy;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import okhttp3.Call;
import okhttp3.Credentials;
import okhttp3.Headers;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class BoxNetworkClient implements NetworkClient {

  private static final int BASE_TIMEOUT = 1;
  private static final double RANDOM_FACTOR = 0.5;
  private static final int DEFAULT_HTTP_PORT = 80;
  private static final int DEFAULT_HTTPS_PORT = 443;
  private static final Set<String> SENSITIVE_REDIRECT_HEADERS =
      new HashSet<>(Arrays.asList("authorization", "boxapi", "cookie", "proxy-authorization"));

  protected OkHttpClient httpClient;

  public BoxNetworkClient(OkHttpClient httpClient) {
    this.httpClient = httpClient;
  }

  public BoxNetworkClient() {
    httpClient = getDefaultOkHttpClientBuilder().build();
  }

  public OkHttpClient getHttpClient() {
    return httpClient;
  }

  public BoxNetworkClient withProxy(ProxyConfig config) {
    URI uri = URI.create(config.getUrl());
    String host = Objects.requireNonNull(uri.getHost(), "Invalid Proxy URL");

    String scheme =
        Optional.ofNullable(uri.getScheme())
            .filter(schema -> schema.startsWith("http"))
            .orElseThrow(() -> new IllegalArgumentException("Invalid Proxy URL: " + uri));

    int port =
        (uri.getPort() != -1)
            ? uri.getPort()
            : ("https".equalsIgnoreCase(scheme) ? DEFAULT_HTTPS_PORT : DEFAULT_HTTP_PORT);

    OkHttpClient.Builder clientBuilder =
        httpClient
            .newBuilder()
            .proxy(new Proxy(Proxy.Type.HTTP, new InetSocketAddress(host, port)));

    String username = config.getUsername();
    String password = config.getPassword();
    if (username != null && !username.trim().isEmpty() && password != null) {
      String basic = Credentials.basic(username, password, StandardCharsets.UTF_8);
      clientBuilder.proxyAuthenticator(
          (route, resp) -> {
            if (basic.equals(resp.request().header("Proxy-Authorization"))) {
              throw new ProxyAuthenticationException();
            }
            return resp.request().newBuilder().header("Proxy-Authorization", basic).build();
          });
    }
    return new BoxNetworkClient(clientBuilder.build());
  }

  public BoxNetworkClient withTimeoutConfig(TimeoutConfig config) {
    if (config == null) {
      throw new IllegalArgumentException("TimeoutConfig cannot be null");
    }

    OkHttpClient.Builder clientBuilder = httpClient.newBuilder();

    Long connectionTimeoutMs = config.getConnectionTimeoutMs();
    if (connectionTimeoutMs != null) {
      if (connectionTimeoutMs < 0) {
        throw new IllegalArgumentException("connectionTimeoutMs cannot be negative");
      }
      clientBuilder.connectTimeout(connectionTimeoutMs.longValue(), TimeUnit.MILLISECONDS);
    }

    Long readTimeoutMs = config.getReadTimeoutMs();
    if (readTimeoutMs != null) {
      if (readTimeoutMs < 0) {
        throw new IllegalArgumentException("readTimeoutMs cannot be negative");
      }
      clientBuilder.readTimeout(readTimeoutMs.longValue(), TimeUnit.MILLISECONDS);
    }

    Long requestTimeoutMs = config.getRequestTimeoutMs();
    if (requestTimeoutMs != null) {
      if (requestTimeoutMs < 0) {
        throw new IllegalArgumentException("requestTimeoutMs cannot be negative");
      }
      clientBuilder.callTimeout(requestTimeoutMs.longValue(), TimeUnit.MILLISECONDS);
    }
    return new BoxNetworkClient(clientBuilder.build());
  }

  public FetchResponse fetch(FetchOptions options) {
    try {
      return fetchWithRetries(options);
    } finally {
      closeFileStreams(options);
    }
  }

  private FetchResponse fetchWithRetries(FetchOptions options) {
    NetworkSession networkSession =
        options.getNetworkSession() == null ? new NetworkSession() : options.getNetworkSession();

    boolean authenticationNeeded = false;
    Request request;
    RequestBody body = null;
    FetchResponse fetchResponse = new FetchResponse.Builder(0, new TreeMap<>()).build();
    Exception exceptionThrown = null;

    int attemptNumber = 1;
    int numberOfRetriesOnException = 0;
    int attemptForRetry = 0;
    boolean shouldRetry = false;

    while (true) {
      boolean isFirstAttempt = attemptNumber == 1 && numberOfRetriesOnException == 0;
      FetchOptions fetchOptions = applyInterceptors(options, networkSession);
      if (fetchOptions.getDataFactory() != null
          && (!isFirstAttempt || fetchOptions.getData() == null)) {
        fetchOptions = withData(fetchOptions, fetchOptions.getDataFactory().create());
      }

      if (isFirstAttempt || !containsFileStream(fetchOptions)) {
        body = prepareRequestBody(fetchOptions);
      }
      request = prepareRequest(fetchOptions, body, authenticationNeeded, networkSession);

      Response response = null;
      String rawResponseBody = null;

      try {
        response = executeOnClient(request);

        Map<String, String> headersMap =
            response.headers().toMultimap().entrySet().stream()
                .collect(
                    Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().get(0),
                        (existing, replacement) -> existing,
                        () -> new TreeMap<>(String.CASE_INSENSITIVE_ORDER)));

        String responseUrl =
            response.networkResponse() != null
                ? response.networkResponse().request().url().toString()
                : response.request().url().toString();

        attemptForRetry = attemptNumber;

        if (Objects.equals(
            fetchOptions.getResponseFormat().getEnumValue(), ResponseFormat.BINARY)) {
          fetchResponse =
              new FetchResponse.Builder(response.code(), headersMap)
                  .content(response.body().byteStream())
                  .url(responseUrl)
                  .build();
        } else {
          rawResponseBody = response.body() != null ? response.body().string() : null;
          fetchResponse =
              new FetchResponse.Builder(response.code(), headersMap)
                  .data(readJsonFromRawBody(rawResponseBody))
                  .url(responseUrl)
                  .build();
        }

        fetchResponse =
            networkSession.getInterceptors().stream()
                .reduce(
                    fetchResponse,
                    (modifiedResponse, interceptor) -> interceptor.afterRequest(modifiedResponse),
                    (o1, o2) -> o2);

      } catch (ProxyAuthenticationException e) {
        throw new BoxSDKError(e.getMessage(), e);
      } catch (Exception e) {
        exceptionThrown = e;
        numberOfRetriesOnException++;
        attemptForRetry = numberOfRetriesOnException;
        fetchResponse = new FetchResponse.Builder(0, new TreeMap<>()).build();
        rawResponseBody = null;
        if (response != null) {
          response.close();
        }
      }

      shouldRetry =
          networkSession
              .getRetryStrategy()
              .shouldRetry(fetchOptions, fetchResponse, attemptForRetry);
      boolean isRetryable = canBeResent(body);

      if (shouldRetry && isRetryable) {
        double retryDelay =
            networkSession
                .getRetryStrategy()
                .retryAfter(fetchOptions, fetchResponse, attemptForRetry);
        if (retryDelay > 0) {
          try {
            TimeUnit.SECONDS.sleep((long) retryDelay);
          } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new BoxSDKError("Retry interrupted", ie);
          }
        }
        attemptNumber++;
        continue;
      }

      if (fetchResponse.getStatus() >= 300
          && fetchResponse.getStatus() < 400
          && fetchOptions.followRedirects) {
        if (!fetchResponse.getHeaders().containsKey("Location")) {
          throw new BoxSDKError(
              "Redirect response missing Location header for " + fetchOptions.getUrl());
        }
        URI originalUri = URI.create(fetchOptions.getUrl());
        URI redirectUri = URI.create(fetchResponse.getHeaders().get("Location"));
        boolean sameOrigin =
            originalUri.getHost().equals(redirectUri.getHost())
                && originalUri.getPort() == redirectUri.getPort()
                && originalUri.getScheme().equals(redirectUri.getScheme());
        return fetch(
            new FetchOptions.Builder(fetchResponse.getHeaders().get("Location"), "GET")
                .responseFormat(fetchOptions.getResponseFormat())
                .headers(
                    sameOrigin
                        ? fetchOptions.getHeaders()
                        : withoutSensitiveHeaders(fetchOptions.getHeaders()))
                .auth(sameOrigin ? fetchOptions.getAuth() : null)
                .networkSession(networkSession)
                .build());
      }

      if (fetchResponse.getStatus() >= 200 && fetchResponse.getStatus() < 400) {
        return fetchResponse;
      }

      throwOnUnsuccessfulResponse(
          request,
          fetchResponse,
          rawResponseBody,
          exceptionThrown,
          fetchOptions.getContentType(),
          networkSession.getDataSanitizer());
    }
  }

  private static Map<String, String> withoutSensitiveHeaders(Map<String, String> headers) {
    if (headers == null) {
      return null;
    }
    return headers.entrySet().stream()
        .filter(
            entry -> !SENSITIVE_REDIRECT_HEADERS.contains(entry.getKey().toLowerCase(Locale.ROOT)))
        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
  }

  private static FetchOptions applyInterceptors(
      FetchOptions options, NetworkSession networkSession) {
    return networkSession.getInterceptors().stream()
        .reduce(
            options,
            (modifiedOptions, interceptor) -> interceptor.beforeRequest(modifiedOptions),
            (o1, o2) -> o2);
  }

  private static FetchOptions withData(FetchOptions options, JsonNode data) {
    return new FetchOptions.Builder(options.getUrl(), options.getMethod())
        .params(options.getParams())
        .headers(options.getHeaders())
        .data(data)
        .dataFactory(options.getDataFactory())
        .fileStream(options.getFileStream())
        .multipartData(options.getMultipartData())
        .contentType(options.getContentType())
        .responseFormat(options.getResponseFormat())
        .auth(options.getAuth())
        .networkSession(options.getNetworkSession())
        .followRedirects(options.getFollowRedirects())
        .build();
  }

  private static Request prepareRequest(
      FetchOptions options,
      RequestBody body,
      boolean reauthenticate,
      NetworkSession networkSession) {
    Request.Builder requestBuilder = new Request.Builder().url(options.getUrl());
    Headers headers = prepareHeaders(options, reauthenticate, networkSession);
    HttpUrl url = prepareUrl(options);

    requestBuilder.headers(headers);
    requestBuilder.url(url);
    requestBuilder.method(options.getMethod().toUpperCase(Locale.ROOT), body);
    return requestBuilder.build();
  }

  private static Headers prepareHeaders(
      FetchOptions options, boolean reauthenticate, NetworkSession networkSession) {
    Headers.Builder headersBuilder = new Headers.Builder();

    networkSession.getAdditionalHeaders().forEach(headersBuilder::add);

    if (options.getHeaders() != null) {
      options.getHeaders().forEach(headersBuilder::add);
    }
    if (options.getAuth() != null) {
      if (reauthenticate) {
        options.getAuth().refreshToken(networkSession);
      }
      headersBuilder.add(
          "Authorization", options.getAuth().retrieveAuthorizationHeader(networkSession));
    }
    headersBuilder.add("User-Agent", USER_AGENT_HEADER);
    headersBuilder.add("X-Box-UA", X_BOX_UA_HEADER);
    return headersBuilder.build();
  }

  private static HttpUrl prepareUrl(FetchOptions options) {

    HttpUrl baseUrl = HttpUrl.parse(options.getUrl());
    if (baseUrl == null) {
      throw new IllegalArgumentException("Invalid URL " + options.getUrl());
    }
    HttpUrl.Builder urlBuilder = baseUrl.newBuilder();
    if (options.getParams() != null) {
      options.getParams().forEach(urlBuilder::addQueryParameter);
    }
    return urlBuilder.build();
  }

  private static RequestBody prepareRequestBody(FetchOptions options) {
    if (options.getMethod().equalsIgnoreCase("GET")) {
      return null;
    }
    String contentType = options.getContentType();
    MediaType mediaType = MediaType.parse(contentType);
    switch (contentType) {
      case "application/json":
      case "application/json-patch+json":
        return options.getData() != null
            ? RequestBody.create(sdToJson(options.getData()), mediaType)
            : RequestBody.create("", mediaType);
      case "application/x-www-form-urlencoded":
        return options.getData() != null
            ? RequestBody.create(sdToUrlParams(options.getData()), mediaType)
            : RequestBody.create("", mediaType);
      case "multipart/form-data":
        MultipartBody.Builder bodyBuilder = new MultipartBody.Builder().setType(MultipartBody.FORM);
        for (MultipartItem part : options.multipartData) {
          if (part.getData() != null) {
            bodyBuilder.addFormDataPart(part.getPartName(), sdToJson(part.getData()));
          } else {
            bodyBuilder.addFormDataPart(
                part.getPartName(),
                part.getFileName() != null ? part.getFileName() : "file",
                createMultipartRequestBody(part));
          }
        }
        return bodyBuilder.build();
      case "application/octet-stream":
        return RequestBody.create(readByteStream(options.getFileStream()), mediaType);
      default:
        throw new IllegalArgumentException("Unsupported content type " + contentType);
    }
  }

  protected Call createNewCall(Request request) {
    return this.httpClient.newCall(request);
  }

  private Response executeOnClient(Request request) throws IOException {
    return createNewCall(request).execute();
  }

  private static JsonNode readJsonFromRawBody(String rawResponseBody) {
    if (rawResponseBody == null) {
      return null;
    }

    try {
      return jsonToSerializedData(rawResponseBody);
    } catch (Exception e) {
      return null;
    }
  }

  private static void throwOnUnsuccessfulResponse(
      Request request,
      FetchResponse fetchResponse,
      String rawResponseBody,
      Exception exceptionThrown,
      String contentType,
      DataSanitizer dataSanitizer) {
    if (fetchResponse.getStatus() == 0 && exceptionThrown != null) {
      throw new BoxSDKError(exceptionThrown.getMessage(), exceptionThrown);
    }
    try {
      throw BoxAPIError.fromAPICall(
          request, fetchResponse, rawResponseBody, dataSanitizer, contentType);
    } finally {
      try {
        if (fetchResponse.getContent() != null) {
          fetchResponse.getContent().close();
        }
      } catch (IOException ignored) {
      }
    }
  }

  private static int getRetryAfterTimeInSeconds(int attemptNumber, String retryAfterHeader) {

    if (retryAfterHeader != null) {
      return Integer.parseInt(retryAfterHeader);
    }

    double minWindow = 1 - RANDOM_FACTOR;
    double maxWindow = 1 + RANDOM_FACTOR;
    double jitter = (Math.random() * (maxWindow - minWindow)) + minWindow;
    return (int) (Math.pow(2, attemptNumber) * BASE_TIMEOUT * jitter);
  }

  /**
   * Returns whether the request body reads a file stream. Such a body is built once and reused on
   * retries, because rebuilding it would read the stream from where the previous attempt stopped.
   */
  private static boolean containsFileStream(FetchOptions options) {
    return options.getFileStream() != null
        || (options.getMultipartData() != null
            && options.getMultipartData().stream().anyMatch(part -> part.getFileStream() != null));
  }

  private static void closeFileStreams(FetchOptions options) {
    if (options.getFileStream() != null) {
      closeQuietly(options.getFileStream());
    }
    if (options.getMultipartData() != null) {
      options.getMultipartData().stream()
          .map(MultipartItem::getFileStream)
          .filter(Objects::nonNull)
          .forEach(BoxNetworkClient::closeQuietly);
    }
  }

  /** A failure to close a stream must not replace the result or the error of the request. */
  private static void closeQuietly(InputStream stream) {
    try {
      stream.close();
    } catch (IOException ignored) {
    }
  }

  private static boolean canBeResent(RequestBody body) {
    if (body instanceof MultipartBody) {
      return ((MultipartBody) body).parts().stream().allMatch(part -> canBeResent(part.body()));
    }
    return !(body instanceof InputStreamRequestBody)
        || ((InputStreamRequestBody) body).canBeResent();
  }

  public static RequestBody createMultipartRequestBody(MultipartItem part) {
    MediaType contentType =
        MediaType.parse(part.contentType != null ? part.contentType : "application/octet-stream");
    return new InputStreamRequestBody(part.getFileStream(), contentType);
  }

  /**
   * Raised when the proxy rejects credentials that were already sent. Resending them cannot succeed
   * and may count towards proxy account lockout, so it must bypass the retry strategy. Extends
   * {@link ProtocolException} so OkHttp does not retry it on another route either.
   */
  private static final class ProxyAuthenticationException extends ProtocolException {
    ProxyAuthenticationException() {
      super(
          "Proxy authentication failed: the proxy rejected the configured credentials (HTTP 407)");
    }
  }

  public static OkHttpClient.Builder getDefaultOkHttpClientBuilder() {
    return new OkHttpClient.Builder()
        .followSslRedirects(true)
        .followRedirects(false)
        .connectionSpecs(singletonList(MODERN_TLS))
        .retryOnConnectionFailure(false);
  }
}
