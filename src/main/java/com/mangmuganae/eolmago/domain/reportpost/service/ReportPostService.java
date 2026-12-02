package com.mangmuganae.eolmago.domain.reportpost.service;

import com.mangmuganae.eolmago.domain.dealpost.entity.DealPost;
import com.mangmuganae.eolmago.domain.dealpost.exception.DealPostNotFoundException;
import com.mangmuganae.eolmago.domain.dealpost.repository.DealPostRepository;
import com.mangmuganae.eolmago.domain.dealpost.service.DealPostService;
import com.mangmuganae.eolmago.domain.reportpost.dto.ReportPostRequestDto;
import com.mangmuganae.eolmago.domain.reportpost.dto.ReportPostResponseDto;
import com.mangmuganae.eolmago.domain.reportpost.entity.ReportPost;
import com.mangmuganae.eolmago.domain.reportpost.repository.ReportPostRepository;
import com.mangmuganae.eolmago.domain.user.entity.User;
import com.mangmuganae.eolmago.domain.user.repository.UserRepository;
import com.mangmuganae.eolmago.global.exception.ErrorCode;
import com.mangmuganae.eolmago.global.security.exception.UserNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReportPostService {

  private final ReportPostRepository reportPostRepository;
  private final UserRepository userRepository;
  private final DealPostRepository dealPostRepository;
  private final DealPostService dealPostService;

  /**
   * 핫딜 글을 신고합니다. 신고 건수는 블라인드 점수에 반영되므로 저장 후 점수를 다시 계산합니다.
   */
  @Transactional
  public ReportPostResponseDto reportPost(ReportPostRequestDto reportPostRequestDto, String uuid) {

    User user = userRepository.findByUuid(uuid).orElseThrow(
        () -> new UserNotFoundException(ErrorCode.USER_NOT_FOUND)
    );

    DealPost dealPost = dealPostRepository.findById(reportPostRequestDto.getDealPostId()).orElseThrow(
        () -> new DealPostNotFoundException(ErrorCode.POST_NOT_FOUND)
    );

    if (reportPostRepository.existsByDealPostAndUser(dealPost, user)) {
      return ReportPostResponseDto.of(false);
    }


    ReportPost reportPost = ReportPost.of(reportPostRequestDto.getContent(), user, dealPost);

    reportPostRepository.save(reportPost);

    dealPostService.applyBlindIfUnreliable(user, dealPost.getId());

    return ReportPostResponseDto.of(true);
  }
}
