package com.mangmuganae.eolmago.domain.admin.dto;

import com.mangmuganae.eolmago.domain.dealpost.entity.DealPost;
import com.mangmuganae.eolmago.domain.dealpost.entity.DealPostStatus;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
public class AdminDealPostPreviewResponseDto {

  private Long dealPostId;

  private String storeName; //판매처
  private String productName; //글 제목
  private Integer productPrice; //글 가격

  private Long likeCount; //추천수
  private Long dislikeCount; //비추천수
  private Long viewCount; //조회수
  private Integer commentCount; //댓글수

  private Long reportCount; //누적 신고 건수
  private Long dealReliabilityScore; //핫딜 신뢰도 지수

  private DealPostStatus dealPostStatus;
  private Boolean deleted; //삭제된 글인지 여부

  private String thumbnailImageUrl; //가장 먼저 등록된 이미지
  private LocalDateTime heldAt; //보류 일시

  @Builder
  private AdminDealPostPreviewResponseDto(Long dealPostId, String storeName, String productName,
      Integer productPrice, Long likeCount, Long dislikeCount, Long viewCount,
      Integer commentCount, Long reportCount, Long dealReliabilityScore,
      DealPostStatus dealPostStatus, Boolean deleted, String thumbnailImageUrl,
      LocalDateTime heldAt) {

    this.dealPostId = dealPostId;
    this.storeName = storeName;
    this.productName = productName;
    this.productPrice = productPrice;
    this.likeCount = likeCount;
    this.dislikeCount = dislikeCount;
    this.viewCount = viewCount;
    this.commentCount = commentCount;
    this.reportCount = reportCount;
    this.dealReliabilityScore = dealReliabilityScore;
    this.dealPostStatus = dealPostStatus;
    this.deleted = deleted;
    this.thumbnailImageUrl = thumbnailImageUrl;
    this.heldAt = heldAt;
  }

  /**
   * 판매처를 선택하지 않고 올린 글이 있으므로 storeName 은 null 일 수 있습니다.
   * 보류 사유는 저장되지 않으므로 내려주지 않습니다.
   */
  public static AdminDealPostPreviewResponseDto of(DealPost dealPost, String thumbnailImageUrl,
      long reportCount) {

    return AdminDealPostPreviewResponseDto.builder()
        .dealPostId(dealPost.getId())
        .storeName(dealPost.getStore() == null ? null : dealPost.getStore().getStoreName())
        .productName(dealPost.getProductName())
        .productPrice(dealPost.getProductPrice())
        .likeCount(dealPost.getLikeCount())
        .dislikeCount(dealPost.getDislikeCount())
        .viewCount(dealPost.getViewCount())
        .commentCount(dealPost.getCommentCount())
        .reportCount(reportCount)
        .dealReliabilityScore(dealPost.getDealReliabilityScore())
        .dealPostStatus(dealPost.getDealPostStatus())
        .deleted(dealPost.isDeleted())
        .thumbnailImageUrl(thumbnailImageUrl)
        .heldAt(dealPost.getCreatedAt())
        .build();
  }

}
