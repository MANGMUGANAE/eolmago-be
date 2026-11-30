package com.mangmuganae.eolmago.domain.reportpost.dto;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReportPostRequestDto {

  private Long dealPostId;
  private String content;

}
