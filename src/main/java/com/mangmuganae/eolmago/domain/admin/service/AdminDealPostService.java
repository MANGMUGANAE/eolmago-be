package com.mangmuganae.eolmago.domain.admin.service;

import com.mangmuganae.eolmago.domain.admin.constant.AdminDealPostTab;
import com.mangmuganae.eolmago.domain.admin.dto.AdminDealPostApprovalResponseDto;
import com.mangmuganae.eolmago.domain.admin.dto.AdminDealPostDetailResponseDto;
import com.mangmuganae.eolmago.domain.admin.dto.AdminDealPostListResponseDto;
import com.mangmuganae.eolmago.domain.admin.dto.AdminDealPostPreviewResponseDto;
import com.mangmuganae.eolmago.domain.admin.dto.AdminDealPostSearchRequestDto;
import com.mangmuganae.eolmago.domain.comment.entity.Comment;
import com.mangmuganae.eolmago.domain.comment.repository.CommentRepository;
import com.mangmuganae.eolmago.domain.dealpost.entity.DealPost;
import com.mangmuganae.eolmago.domain.dealpost.entity.DealPostStatus;
import com.mangmuganae.eolmago.domain.dealpost.exception.DealPostNotFoundException;
import com.mangmuganae.eolmago.domain.dealpost.repository.DealPostRepository;
import com.mangmuganae.eolmago.domain.imagefile.entity.ImageFile;
import com.mangmuganae.eolmago.domain.imagefile.repository.ImageFileRepository;
import com.mangmuganae.eolmago.domain.reportpost.repository.ReportPostRepository;
import com.mangmuganae.eolmago.domain.reportpost.repository.ReportPostRepository.DealPostReportCount;
import com.mangmuganae.eolmago.global.exception.ErrorCode;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminDealPostService {

  //승인 시 초기화되는 핫딜 신뢰도 점수입니다.
  private static final long APPROVED_DEAL_RELIABILITY_SCORE = 0L;

  private final DealPostRepository dealPostRepository;
  private final ReportPostRepository reportPostRepository;
  private final ImageFileRepository imageFileRepository;
  private final CommentRepository commentRepository;

  /**
   * 어드민 게시 보류 핫딜 목록을 탭별로 조회합니다.
   * 탭에 상관없이 세 탭의 건수를 함께 내려 목록 상단의 탭 숫자를 채울 수 있게 합니다.
   */
  @Transactional(readOnly = true)
  public AdminDealPostListResponseDto search(
      AdminDealPostSearchRequestDto adminDealPostSearchRequestDto) {

    AdminDealPostTab tab = adminDealPostSearchRequestDto.getTab();

    PageRequest pageRequest = PageRequest.of(
        adminDealPostSearchRequestDto.getPage(),
        adminDealPostSearchRequestDto.getSize(),
        Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id"))
    );

    Page<DealPost> dealPostPage = tab == AdminDealPostTab.DELETED
        ? dealPostRepository.findAllDeletedForAdmin(pageRequest)
        : dealPostRepository.findAllByStatusForAdmin(tab.getDealPostStatus(), pageRequest);

    List<Long> dealPostIds = dealPostPage.getContent().stream().map(DealPost::getId).toList();

    Map<Long, String> thumbnailImageUrls = thumbnailImageUrlsOf(dealPostIds);
    Map<Long, Long> reportCounts = reportCountsOf(dealPostIds);

    List<AdminDealPostPreviewResponseDto> dealPosts = dealPostPage.getContent().stream()
        .map(dealPost -> AdminDealPostPreviewResponseDto.of(
            dealPost,
            thumbnailImageUrls.get(dealPost.getId()),
            reportCounts.getOrDefault(dealPost.getId(), 0L)
        ))
        .toList();

    return AdminDealPostListResponseDto.of(dealPostPage, dealPosts, tabCount());
  }

  /**
   * 보류 핫딜 상세를 조회합니다. 삭제된 글도 삭제됨 탭에서 확인할 수 있어야 하므로 함께 조회됩니다.
   */
  @Transactional(readOnly = true)
  public AdminDealPostDetailResponseDto getDealPostDetailById(Long dealPostId) {

    DealPost dealPost = findDealPost(dealPostId);

    List<Comment> comments = commentRepository.findByDealPost(dealPost);

    return AdminDealPostDetailResponseDto.createByDealPostAndComments(
        dealPost,
        comments,
        reportPostRepository.findReportPostCountByDealPost(dealPost)
    );
  }

  /**
   * 보류된 핫딜을 승인합니다.
   * 승인된 글은 보류 판단에 사용된 기록을 지우고 다시 시작하므로
   * 신고 내역을 모두 삭제하고 추천 / 비추천 수와 핫딜 신뢰도 점수를 0 으로 초기화한 뒤 ACTIVE 로 바꿉니다.
   */
  @Transactional
  public AdminDealPostApprovalResponseDto approve(Long dealPostId) {

    DealPost dealPost = findDealPost(dealPostId);

    reportPostRepository.deleteAllByDealPost(dealPost);

    dealPost.initLikeReaction();
    dealPost.initDislikeReaction();
    dealPost.updateDealPostStatus(DealPostStatus.ACTIVE);
    dealPost.updateDealReliabilityScore(APPROVED_DEAL_RELIABILITY_SCORE);

    return AdminDealPostApprovalResponseDto.of(dealPost);
  }

  /**
   * 보류된 핫딜을 삭제합니다. 글은 소프트 삭제되어 삭제됨 탭에서 확인할 수 있습니다.
   */
  @Transactional
  public void delete(Long dealPostId) {

    DealPost dealPost = findDealPost(dealPostId);

    dealPost.delete();
  }

  private AdminDealPostListResponseDto.TabCount tabCount() {

    return AdminDealPostListResponseDto.TabCount.builder()
        .pending(dealPostRepository.countByStatusForAdmin(DealPostStatus.HOLD))
        .approved(dealPostRepository.countByStatusForAdmin(DealPostStatus.ACTIVE))
        .deleted(dealPostRepository.countDeletedForAdmin())
        .build();
  }

  /**
   * 조회된 글들의 썸네일을 한 번에 가져와 글 ID 로 찾을 수 있게 만듭니다.
   */
  private Map<Long, String> thumbnailImageUrlsOf(Collection<Long> dealPostIds) {

    if (dealPostIds.isEmpty()) {
      return Map.of();
    }

    return imageFileRepository.findFirstImageFilesByDealPostIds(dealPostIds).stream()
        .collect(Collectors.toMap(
            imageFile -> imageFile.getDealPost().getId(),
            ImageFile::getImageFileUrl
        ));
  }

  /**
   * 조회된 글들의 누적 신고 건수를 한 번에 가져와 글 ID 로 찾을 수 있게 만듭니다.
   */
  private Map<Long, Long> reportCountsOf(Collection<Long> dealPostIds) {

    if (dealPostIds.isEmpty()) {
      return Map.of();
    }

    return reportPostRepository.countByDealPostIds(dealPostIds).stream()
        .collect(Collectors.toMap(
            DealPostReportCount::getDealPostId,
            DealPostReportCount::getReportCount
        ));
  }

  private DealPost findDealPost(Long dealPostId) {

    return dealPostRepository.findById(dealPostId).orElseThrow(
        () -> new DealPostNotFoundException(ErrorCode.POST_NOT_FOUND)
    );
  }

}
