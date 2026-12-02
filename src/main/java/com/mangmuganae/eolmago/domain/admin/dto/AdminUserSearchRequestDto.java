package com.mangmuganae.eolmago.domain.admin.dto;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter //쿼리 파라미터 바인딩(@ParameterObject)은 setter 를 사용합니다.
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AdminUserSearchRequestDto {

  private static final int DEFAULT_PAGE = 0;
  private static final int DEFAULT_SIZE = 20;
  private static final int MAX_SIZE = 50;

  //닉네임 검색어입니다. 보내지 않으면 전체 회원을 조회합니다.
  private String keyword;

  private Integer page;
  private Integer size;

  public String getKeyword() {
    return (keyword == null || keyword.isBlank()) ? null : keyword.trim();
  }

  public int getPage() {
    return (page == null || page < 0) ? DEFAULT_PAGE : page;
  }

  public int getSize() {
    if (size == null || size < 1) {
      return DEFAULT_SIZE;
    }

    return Math.min(size, MAX_SIZE);
  }

}
