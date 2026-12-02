package com.mangmuganae.eolmago.domain.admin.dto;

import com.mangmuganae.eolmago.domain.comment.entity.Comment;
import com.mangmuganae.eolmago.domain.dealpost.dto.DealPostCommentResponseDto;
import com.mangmuganae.eolmago.domain.dealpost.entity.DealPost;
import com.mangmuganae.eolmago.domain.dealpost.entity.DealPostStatus;
import com.mangmuganae.eolmago.domain.imagefile.entity.ImageFile;
import com.mangmuganae.eolmago.domain.user.entity.JjandolRank;
import com.mangmuganae.eolmago.domain.user.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
public class AdminDealPostDetailResponseDto {

  private Long dealPostId;

  private List<String> imageFileUrlList;

  private String storeName;
  private String productName;
  private Integer productPrice;

  private String content;
  private String purchaseLink;

  private UserInfo userInfo;
  private HoldInfo holdInfo;

  private Long likeCount;
  private Long dislikeCount;
  private Long viewCount;

  private DealPostStatus dealPostStatus;
  private Boolean deleted;

  private LocalDateTime createdAt;

  private DealPostCommentResponseDto dealPostCommentResponseDto;

  @Getter
  @Builder
  @Schema(name = "AdminDealPostDetailUserInfo")
  public static class UserInfo {

    private String nickname;
    private String imageFileUrl;
    private JjandolRank jjandolRank;
  }

  @Getter
  @Builder
  @Schema(name = "AdminDealPostHoldInfo", description = """
      보류 사유는 저장되지 않으므로 내려주지 않습니다.
      대신 보류 판단에 사용된 지표와 3단계 검증 통과 여부, 보류 일시를 내려줍니다.
      """)
  public static class HoldInfo {

    private Long reportCount; //누적 신고 건수
    private Long likeCount; //추천 수
    private Long dislikeCount; //비추천 수
    private Long dealReliabilityScore; //블라인드 점수
    private Double userReliabilityScore; //업로드자 신뢰도

    private Boolean linkVerified; //1단계 : 제휴/리워드 링크 여부 검증 통과
    private Boolean reliabilityVerified; //2단계 : 업로드자 신뢰도 검증 통과
    private Boolean advertisementVerified; //3단계 : 광고글 여부 검증 통과

    private LocalDateTime heldAt; //보류 일시
  }

  @Builder
  private AdminDealPostDetailResponseDto(Long dealPostId, List<String> imageFileUrlList,
      String storeName, String productName, Integer productPrice, String content,
      String purchaseLink, UserInfo userInfo, HoldInfo holdInfo, Long likeCount, Long dislikeCount,
      Long viewCount, DealPostStatus dealPostStatus, Boolean deleted, LocalDateTime createdAt,
      DealPostCommentResponseDto dealPostCommentResponseDto) {

    this.dealPostId = dealPostId;
    this.imageFileUrlList = imageFileUrlList;
    this.storeName = storeName;
    this.productName = productName;
    this.productPrice = productPrice;
    this.content = content;
    this.purchaseLink = purchaseLink;
    this.userInfo = userInfo;
    this.holdInfo = holdInfo;
    this.likeCount = likeCount;
    this.dislikeCount = dislikeCount;
    this.viewCount = viewCount;
    this.dealPostStatus = dealPostStatus;
    this.deleted = deleted;
    this.createdAt = createdAt;
    this.dealPostCommentResponseDto = dealPostCommentResponseDto;
  }

  /**
   * 보류 일시는 따로 저장하지 않으므로 글이 올라온 시점(createdAt)을 사용합니다.
   */
  public static AdminDealPostDetailResponseDto createByDealPostAndComments(DealPost dealPost,
      List<Comment> comments, long reportCount) {

    User uploader = dealPost.getUser();

    UserInfo userInfo = uploader == null ? null : UserInfo.builder()
        .nickname(uploader.getNickname())
        .imageFileUrl(uploader.getFile() == null ? null : uploader.getFile().getImageFileUrl())
        .jjandolRank(uploader.getJjandolRank())
        .build();

    HoldInfo holdInfo = HoldInfo.builder()
        .reportCount(reportCount)
        .likeCount(dealPost.getLikeCount())
        .dislikeCount(dealPost.getDislikeCount())
        .dealReliabilityScore(dealPost.getDealReliabilityScore())
        .userReliabilityScore(uploader == null ? null : uploader.getUserReliabillityScore())
        .linkVerified(dealPost.getLinkVerified())
        .reliabilityVerified(dealPost.getReliabilityVerified())
        .advertisementVerified(dealPost.getAdvertisementVerified())
        .heldAt(dealPost.getCreatedAt())
        .build();

    return AdminDealPostDetailResponseDto.builder()
        .dealPostId(dealPost.getId())
        .imageFileUrlList(dealPost.getImageFiles().stream().map(ImageFile::getImageFileUrl).toList())
        .storeName(dealPost.getStore() == null ? null : dealPost.getStore().getStoreName())
        .productName(dealPost.getProductName())
        .productPrice(dealPost.getProductPrice())
        .content(dealPost.getContent())
        .purchaseLink(dealPost.getPurchaseLink())
        .userInfo(userInfo)
        .holdInfo(holdInfo)
        .likeCount(dealPost.getLikeCount())
        .dislikeCount(dealPost.getDislikeCount())
        .viewCount(dealPost.getViewCount())
        .dealPostStatus(dealPost.getDealPostStatus())
        .deleted(dealPost.isDeleted())
        .createdAt(dealPost.getCreatedAt())
        .dealPostCommentResponseDto(DealPostCommentResponseDto.createByComments(comments))
        .build();
  }

}
