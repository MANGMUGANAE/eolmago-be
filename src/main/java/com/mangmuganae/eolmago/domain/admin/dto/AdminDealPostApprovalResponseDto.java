package com.mangmuganae.eolmago.domain.admin.dto;

import com.mangmuganae.eolmago.domain.dealpost.entity.DealPost;
import com.mangmuganae.eolmago.domain.dealpost.entity.DealPostStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
public class AdminDealPostApprovalResponseDto {

  private Long dealPostId;

  private DealPostStatus dealPostStatus;

  private Long likeCount;
  private Long dislikeCount;
  private Long dealReliabilityScore;

  @Builder
  private AdminDealPostApprovalResponseDto(Long dealPostId, DealPostStatus dealPostStatus,
      Long likeCount, Long dislikeCount, Long dealReliabilityScore) {

    this.dealPostId = dealPostId;
    this.dealPostStatus = dealPostStatus;
    this.likeCount = likeCount;
    this.dislikeCount = dislikeCount;
    this.dealReliabilityScore = dealReliabilityScore;
  }

  public static AdminDealPostApprovalResponseDto of(DealPost dealPost) {

    return AdminDealPostApprovalResponseDto.builder()
        .dealPostId(dealPost.getId())
        .dealPostStatus(dealPost.getDealPostStatus())
        .likeCount(dealPost.getLikeCount())
        .dislikeCount(dealPost.getDislikeCount())
        .dealReliabilityScore(dealPost.getDealReliabilityScore())
        .build();
  }

}
