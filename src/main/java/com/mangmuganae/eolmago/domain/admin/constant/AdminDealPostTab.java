package com.mangmuganae.eolmago.domain.admin.constant;

import com.mangmuganae.eolmago.domain.admin.exception.InvalidAdminDealPostTabException;
import com.mangmuganae.eolmago.domain.dealpost.entity.DealPostStatus;
import com.mangmuganae.eolmago.global.exception.ErrorCode;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = """
    어드민 게시 보류 핫딜 목록의 탭입니다.
    - PENDING : 검토 대기 (HOLD 상태의 글)
    - APPROVED : 승인됨 (ACTIVE 상태의 글)
    - DELETED : 삭제됨 (운영자가 삭제한 글)
    """)
public enum AdminDealPostTab {

  PENDING(DealPostStatus.HOLD), //검토 대기
  APPROVED(DealPostStatus.ACTIVE), //승인됨
  DELETED(null); //삭제됨 (소프트 삭제된 글이므로 상태로 구분하지 않습니다)

  private final DealPostStatus dealPostStatus;

  AdminDealPostTab(DealPostStatus dealPostStatus) {
    this.dealPostStatus = dealPostStatus;
  }

  public DealPostStatus getDealPostStatus() {
    return dealPostStatus;
  }

  /**
   * 요청 파라미터 문자열을 탭으로 변환합니다. 대소문자는 구분하지 않습니다.
   * 값이 없으면 기본값인 검토 대기이고, 정의되지 않은 값이면 400 으로 응답됩니다.
   */
  public static AdminDealPostTab from(String value) {

    if (value == null || value.isBlank()) {
      return PENDING;
    }

    for (AdminDealPostTab tab : values()) {
      if (tab.name().equalsIgnoreCase(value.trim())) {
        return tab;
      }
    }

    throw new InvalidAdminDealPostTabException(ErrorCode.INVALID_REQUEST);
  }

}
