package com.mangmuganae.eolmago.domain.admin.controller;


import com.mangmuganae.eolmago.infra.httpclient.HttpRequestFetcher;
import com.mangmuganae.eolmago.infra.impersonator.ImpersonatorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ApiTestController {

  private final ImpersonatorUtil impersonatorUtil;
  private final HttpRequestFetcher httpRequestFetcher;

  @GetMapping("/test/request")
  public String impersonatorRequestUrl(@RequestParam String requestUrl) {
    return httpRequestFetcher.fetch(requestUrl);
  }


}
