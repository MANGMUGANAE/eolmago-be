package com.mangmuganae.eolmago.domain.admin.controller;

import com.mangmuganae.eolmago.domain.admin.docs.AdminUserControllerSpecification;
import com.mangmuganae.eolmago.domain.admin.dto.AdminUserListResponseDto;
import com.mangmuganae.eolmago.domain.admin.dto.AdminUserPreviewResponseDto;
import com.mangmuganae.eolmago.domain.admin.dto.AdminUserRoleUpdateRequestDto;
import com.mangmuganae.eolmago.domain.admin.dto.AdminUserSearchRequestDto;
import com.mangmuganae.eolmago.domain.admin.service.AdminUserService;
import com.mangmuganae.eolmago.global.common.response.ResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/users")
public class AdminUserController implements AdminUserControllerSpecification {

  private final AdminUserService adminUserService;

  @Override
  @GetMapping
  public ResponseDTO<AdminUserListResponseDto> search(
      @ParameterObject AdminUserSearchRequestDto adminUserSearchRequestDto) {

    AdminUserListResponseDto adminUserListResponseDto = adminUserService
        .search(adminUserSearchRequestDto);

    return ResponseDTO.of(adminUserListResponseDto, "회원 목록 조회에 성공하였습니다.");
  }

  @Override
  @PatchMapping("/{userId}/role")
  public ResponseDTO<AdminUserPreviewResponseDto> updateRole(
      @PathVariable Long userId,
      @RequestBody AdminUserRoleUpdateRequestDto adminUserRoleUpdateRequestDto) {

    AdminUserPreviewResponseDto adminUserPreviewResponseDto = adminUserService
        .updateRole(userId, adminUserRoleUpdateRequestDto);

    return ResponseDTO.of(adminUserPreviewResponseDto, "회원 권한을 변경하였습니다.");
  }

}
