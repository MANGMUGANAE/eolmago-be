package com.mangmuganae.eolmago.domain.admin.controller;

import com.mangmuganae.eolmago.infra.impersonator.ImpersonatorUtil;
import com.mangmuganae.eolmago.infra.mall.dto.MallProductDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ApiTestController {

  private final ImpersonatorUtil impersonatorUtil;

  @GetMapping("/test/request")
  public String impersonatorRequestUrl(@RequestParam String url) {
    return impersonatorUtil.requestUrl(url);
  }
}
