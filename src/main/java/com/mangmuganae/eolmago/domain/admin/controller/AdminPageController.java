package com.mangmuganae.eolmago.domain.admin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 운영자가 게시 보류 핫딜을 확인하고 승인 / 삭제할 수 있는 어드민 페이지를 서빙합니다.
 * 화면은 단일 페이지이며 비즈니스 로직은 모두 /api/v1/admin 하위 API 를 호출해 처리합니다.
 */
@Controller
public class AdminPageController {

  @GetMapping("/admin")
  public String adminPage() {
    return "admin/index";
  }

}
