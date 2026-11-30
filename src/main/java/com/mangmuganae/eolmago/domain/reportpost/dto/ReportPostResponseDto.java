package com.mangmuganae.eolmago.domain.reportpost.dto;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReportPostResponseDto {

  private Boolean valid;


  @Builder
  private ReportPostResponseDto(Boolean valid) {
    this.valid = valid;
  }

  public static ReportPostResponseDto of(Boolean valid) {
    return ReportPostResponseDto.builder()
        .valid(valid)
        .build();
  }

}
