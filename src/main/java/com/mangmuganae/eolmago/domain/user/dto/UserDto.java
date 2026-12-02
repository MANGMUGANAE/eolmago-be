package com.mangmuganae.eolmago.domain.user.dto;

import com.mangmuganae.eolmago.domain.user.entity.JjandolRank;
import com.mangmuganae.eolmago.domain.user.entity.Role;
import com.mangmuganae.eolmago.domain.user.entity.User;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserDto {

  private String nickname;
  private String imageFileUrl;
  private JjandolRank jjandolRank;
  private Integer jjandolCoin;
  private Role role;


  @Builder
  private UserDto(String nickname, String imageFileUrl, JjandolRank jjandolRank,
      Integer jjandolCoin, Role role) {
    this.nickname = nickname;
    this.imageFileUrl = imageFileUrl;
    this.jjandolCoin = jjandolCoin;
    this.jjandolRank = jjandolRank;
    this.role = role;
  }

  public static UserDto createByUser(User user) {
    return UserDto.builder()
        .nickname(user.getNickname())
        .imageFileUrl(user.getFile() == null ? null : user.getFile().getImageFileUrl())
        .jjandolCoin(user.getJjandolCoin())
        .jjandolRank(user.getJjandolRank())
        .role(user.getRole())
        .build();
  }


}
