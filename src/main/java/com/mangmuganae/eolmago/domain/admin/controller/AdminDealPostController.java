package com.mangmuganae.eolmago.domain.admin.controller;

import com.mangmuganae.eolmago.domain.admin.docs.AdminDealPostControllerSpecification;
import com.mangmuganae.eolmago.domain.admin.dto.AdminDealPostApprovalResponseDto;
import com.mangmuganae.eolmago.domain.admin.dto.AdminDealPostDetailResponseDto;
import com.mangmuganae.eolmago.domain.admin.dto.AdminDealPostListResponseDto;
import com.mangmuganae.eolmago.domain.admin.dto.AdminDealPostSearchRequestDto;
import com.mangmuganae.eolmago.domain.admin.service.AdminDealPostService;
import com.mangmuganae.eolmago.global.common.response.ResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/deal-posts")
public class AdminDealPostController implements AdminDealPostControllerSpecification {

  private final AdminDealPostService adminDealPostService;

  @Override
  @GetMapping
  public ResponseDTO<AdminDealPostListResponseDto> search(
      @ParameterObject AdminDealPostSearchRequestDto adminDealPostSearchRequestDto) {

    AdminDealPostListResponseDto adminDealPostListResponseDto = adminDealPostService
        .search(adminDealPostSearchRequestDto);

    return ResponseDTO.of(adminDealPostListResponseDto, "게시 보류 핫딜 목록 조회에 성공하였습니다.");
  }

  @Override
  @GetMapping("/{dealPostId}")
  public ResponseDTO<AdminDealPostDetailResponseDto> getDealPostDetailById(
      @PathVariable Long dealPostId) {

    AdminDealPostDetailResponseDto adminDealPostDetailResponseDto = adminDealPostService
        .getDealPostDetailById(dealPostId);

    return ResponseDTO.of(adminDealPostDetailResponseDto, "게시 보류 핫딜 상세 조회에 성공하였습니다.");
  }

  @Override
  @PostMapping("/{dealPostId}/approval")
  public ResponseDTO<AdminDealPostApprovalResponseDto> approve(@PathVariable Long dealPostId) {

    AdminDealPostApprovalResponseDto adminDealPostApprovalResponseDto = adminDealPostService
        .approve(dealPostId);

    return ResponseDTO.of(adminDealPostApprovalResponseDto, "핫딜을 승인했어요");
  }

  @Override
  @DeleteMapping("/{dealPostId}")
  public ResponseDTO<?> delete(@PathVariable Long dealPostId) {

    adminDealPostService.delete(dealPostId);

    return ResponseDTO.of("핫딜을 삭제했어요");
  }

}
