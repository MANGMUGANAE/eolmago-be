package com.mangmuganae.eolmago.infra.httpclient;

import java.io.IOException;
import java.time.Duration;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.springframework.stereotype.Service;

@Service
public class HttpRequestFetcher {

  private final OkHttpClient client = new OkHttpClient.Builder()
      .connectTimeout(Duration.ofSeconds(5))
      .readTimeout(Duration.ofSeconds(10))
      .followRedirects(true)
      .build();

  public String fetch(String url) {
    Request request = new Request.Builder().url(url).build();

    try (Response response = client.newCall(request).execute()) {
      ResponseBody body = response.body();
      if (!response.isSuccessful() || body == null) {
        return null;
      }
      return body.string();
    } catch (IOException | IllegalArgumentException e) {
      return null;
    }
  }

}
