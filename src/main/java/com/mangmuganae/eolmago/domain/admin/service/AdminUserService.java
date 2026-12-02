package com.mangmuganae.eolmago.domain.admin.service;

import com.mangmuganae.eolmago.domain.admin.dto.AdminUserListResponseDto;
import com.mangmuganae.eolmago.domain.admin.dto.AdminUserPreviewResponseDto;
import com.mangmuganae.eolmago.domain.admin.dto.AdminUserRoleUpdateRequestDto;
import com.mangmuganae.eolmago.domain.admin.dto.AdminUserSearchRequestDto;
import com.mangmuganae.eolmago.domain.admin.exception.AdminUserRoleRequiredException;
import com.mangmuganae.eolmago.domain.user.entity.Role;
import com.mangmuganae.eolmago.domain.user.entity.User;
import com.mangmuganae.eolmago.domain.user.repository.UserRepository;
import com.mangmuganae.eolmago.global.exception.ErrorCode;
import com.mangmuganae.eolmago.global.security.exception.UserNotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminUserService {

  private final UserRepository userRepository;

  /**
   * 어드민 회원 목록을 조회합니다. 닉네임으로 검색할 수 있습니다.
   * 정렬은 쿼리에서 어드민 우선 + 최근 가입순으로 처리하므로 Pageable 에는 정렬을 넣지 않습니다.
   */
  @Transactional(readOnly = true)
  public AdminUserListResponseDto search(AdminUserSearchRequestDto adminUserSearchRequestDto) {

    Page<User> userPage = userRepository.searchForAdmin(
        adminUserSearchRequestDto.getKeyword(),
        Role.ADMIN,
        PageRequest.of(adminUserSearchRequestDto.getPage(), adminUserSearchRequestDto.getSize())
    );

    List<AdminUserPreviewResponseDto> users = userPage.getContent().stream()
        .map(AdminUserPreviewResponseDto::of)
        .toList();

    return AdminUserListResponseDto.of(userPage, users);
  }

  /**
   * 회원의 권한을 변경합니다. 운영자가 어드민 권한을 부여하거나 회수할 때 사용합니다.
   */
  @Transactional
  public AdminUserPreviewResponseDto updateRole(Long userId,
      AdminUserRoleUpdateRequestDto adminUserRoleUpdateRequestDto) {

    Role role = adminUserRoleUpdateRequestDto.getRole();

    if (role == null) {
      throw new AdminUserRoleRequiredException(ErrorCode.MISSING_REQUIRED_FIELD);
    }

    User user = userRepository.findById(userId).orElseThrow(
        () -> new UserNotFoundException(ErrorCode.USER_NOT_FOUND)
    );

    user.updateRole(role);

    return AdminUserPreviewResponseDto.of(user);
  }

}
