package com.mangmuganae.eolmago.domain.admin.controller;


import com.mangmuganae.eolmago.infra.httpclient.HttpRequestFetcher;
import com.mangmuganae.eolmago.infra.impersonator.ImpersonatorUtil;
import com.mangmuganae.eolmago.infra.mall.MallSearchClient;
import com.mangmuganae.eolmago.infra.mall.dto.MallProductDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ApiTestController {

  private final MallSearchClient mallSearchClient;

  @GetMapping("/test/request/elevenst")
  public MallProductDto impersonatorRequestUrlElevenst(@RequestParam String keyword) {
    return mallSearchClient.searchElevenst(keyword);
  }

  @GetMapping("/test/request/coupang")
  public MallProductDto impersonatorRequestUrlCoupang(@RequestParam String keyword) {
    return mallSearchClient.searchCoupang(keyword);
  }




}
