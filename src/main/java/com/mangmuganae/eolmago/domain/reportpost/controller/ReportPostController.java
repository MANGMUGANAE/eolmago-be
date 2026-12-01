package com.mangmuganae.eolmago.domain.reportpost.controller;

import com.mangmuganae.eolmago.domain.reportpost.docs.ReportPostControllerSpecification;
import com.mangmuganae.eolmago.domain.reportpost.dto.ReportPostRequestDto;
import com.mangmuganae.eolmago.domain.reportpost.dto.ReportPostResponseDto;
import com.mangmuganae.eolmago.domain.reportpost.service.ReportPostService;
import com.mangmuganae.eolmago.global.common.response.ResponseDTO;
import com.mangmuganae.eolmago.global.security.core.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/report-posts")
public class ReportPostController implements ReportPostControllerSpecification {

  private final ReportPostService reportPostService;

  @Override
  @PostMapping
  public ResponseDTO<ReportPostResponseDto> reportPost(@RequestBody ReportPostRequestDto reportPostRequestDto,
      @AuthenticationPrincipal CustomUserDetails userDetails) {

    ReportPostResponseDto reportPostResponseDto = reportPostService.reportPost(reportPostRequestDto, userDetails.getUuid());
    return ResponseDTO.of(reportPostResponseDto, "신고에 성공하였습니다.");

  }

}
