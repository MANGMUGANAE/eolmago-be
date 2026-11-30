package com.mangmuganae.eolmago.domain.user.controller;

import com.mangmuganae.eolmago.domain.dealpost.dto.DealPostDto;
import com.mangmuganae.eolmago.domain.user.docs.UserControllerSpecification;
import com.mangmuganae.eolmago.domain.user.dto.SignupRequest;
import com.mangmuganae.eolmago.domain.user.dto.UserDto;
import com.mangmuganae.eolmago.domain.user.service.UserService;
import com.mangmuganae.eolmago.global.common.response.ResponseDTO;
import com.mangmuganae.eolmago.global.exception.ErrorCode;
import com.mangmuganae.eolmago.global.security.core.CustomUserDetails;
import com.mangmuganae.eolmago.global.security.exception.InvalidAccessJwtException;
import com.mangmuganae.eolmago.global.security.exception.UserNotFoundException;
import com.mangmuganae.eolmago.global.security.jwt.JwtTokenProvider;
import com.nimbusds.oauth2.sdk.dpop.verifiers.AccessTokenValidationException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController implements UserControllerSpecification {

  private final UserService userService;
  private final JwtTokenProvider jwtTokenProvider;


  @Override
  @GetMapping("/me")
  public ResponseDTO<UserDto> me(HttpServletRequest request) {

    String token = jwtTokenProvider.getTokenFromRequest(request);
    if (!jwtTokenProvider.isValidToken(token)) {
      throw new InvalidAccessJwtException(ErrorCode.ACCESS_TOKEN_INVALID);
    }

    String uuid = jwtTokenProvider.getUserUuidFromToken(token);

    UserDto userDto = userService.me(uuid);
    return ResponseDTO.of(userDto, "내 정보 조회에 성공하였습니다.");
  }

  @Override
  @PostMapping(value = "/signup", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseDTO<?> signup(
      @RequestPart("request") SignupRequest signupRequest,
      @RequestPart(value = "file", required = false) MultipartFile file,
      @AuthenticationPrincipal CustomUserDetails userDetails) {

    String uuid = userDetails.getUuid();

    userService.signup(signupRequest, file, uuid);
    return ResponseDTO.of("회원가입에 성공하였습니다.");
  }
}
