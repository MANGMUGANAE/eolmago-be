package com.mangmuganae.eolmago.domain.admin.dto;

import com.mangmuganae.eolmago.domain.user.entity.JjandolRank;
import com.mangmuganae.eolmago.domain.user.entity.Role;
import com.mangmuganae.eolmago.domain.user.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
public class AdminUserPreviewResponseDto {

  private Long userId;
  private String uuid;

  private String nickname;
  private String imageFileUrl;

  private JjandolRank jjandolRank;
  private Role role;

  @Schema(description = "사용자 신뢰도 지수입니다. 값이 낮을수록 신뢰하기 어려운 회원입니다.")
  private Double userReliabilityScore;

  private Integer reportedCount; //누적 신고받은 횟수
  private Integer jjandolCoin;

  private LocalDateTime createdAt; //가입 일자

  @Builder
  private AdminUserPreviewResponseDto(Long userId, String uuid, String nickname,
      String imageFileUrl, JjandolRank jjandolRank, Role role, Double userReliabilityScore,
      Integer reportedCount, Integer jjandolCoin, LocalDateTime createdAt) {

    this.userId = userId;
    this.uuid = uuid;
    this.nickname = nickname;
    this.imageFileUrl = imageFileUrl;
    this.jjandolRank = jjandolRank;
    this.role = role;
    this.userReliabilityScore = userReliabilityScore;
    this.reportedCount = reportedCount;
    this.jjandolCoin = jjandolCoin;
    this.createdAt = createdAt;
  }

  /**
   * 닉네임을 등록하기 전인 회원이 있으므로 nickname 은 null 일 수 있습니다.
   */
  public static AdminUserPreviewResponseDto of(User user) {

    return AdminUserPreviewResponseDto.builder()
        .userId(user.getId())
        .uuid(user.getUuid())
        .nickname(user.getNickname())
        .imageFileUrl(user.getFile() == null ? null : user.getFile().getImageFileUrl())
        .jjandolRank(user.getJjandolRank())
        .role(user.getRole())
        .userReliabilityScore(user.getUserReliabillityScore())
        .reportedCount(user.getReportedCount())
        .jjandolCoin(user.getJjandolCoin())
        .createdAt(user.getCreatedAt())
        .build();
  }

}
