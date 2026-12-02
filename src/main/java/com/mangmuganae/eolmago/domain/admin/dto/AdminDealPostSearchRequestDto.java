package com.mangmuganae.eolmago.domain.admin.dto;

import com.mangmuganae.eolmago.domain.admin.constant.AdminDealPostTab;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter //쿼리 파라미터 바인딩(@ParameterObject)은 setter 를 사용합니다.
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AdminDealPostSearchRequestDto {

  private static final int DEFAULT_PAGE = 0;
  private static final int DEFAULT_SIZE = 20;
  private static final int MAX_SIZE = 50;

  //PENDING / APPROVED / DELETED 중 하나입니다. 대소문자는 구분하지 않습니다.
  private String tab;

  private Integer page;
  private Integer size;

  /**
   * 조회할 탭을 꺼냅니다. 보내지 않으면 검토 대기이고, 정의되지 않은 값이면 400 으로 응답됩니다.
   */
  public AdminDealPostTab getTab() {
    return AdminDealPostTab.from(tab);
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
