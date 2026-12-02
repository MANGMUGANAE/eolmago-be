package com.mangmuganae.eolmago.domain.admin.dto;

import com.mangmuganae.eolmago.domain.user.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AdminUserRoleUpdateRequestDto {

  @Schema(description = "변경할 권한입니다. MEMBER(일반 사용자) / ADMIN(어드민) 중 하나입니다.",
      example = "ADMIN", requiredMode = Schema.RequiredMode.REQUIRED)
  private Role role;

}
