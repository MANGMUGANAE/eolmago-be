package com.mangmuganae.eolmago.domain.admin.docs;

import com.mangmuganae.eolmago.domain.admin.dto.AdminUserListResponseDto;
import com.mangmuganae.eolmago.domain.admin.dto.AdminUserPreviewResponseDto;
import com.mangmuganae.eolmago.domain.admin.dto.AdminUserRoleUpdateRequestDto;
import com.mangmuganae.eolmago.domain.admin.dto.AdminUserSearchRequestDto;
import com.mangmuganae.eolmago.global.common.response.ResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "어드민 회원 관리 API", description = """
    운영자가 회원 목록과 신뢰도를 확인하고 어드민 권한을 부여하거나 회수합니다.
    모든 API 는 ADMIN 권한을 가진 사용자만 호출할 수 있습니다.
    """)
public interface AdminUserControllerSpecification {

  @Operation(
      summary = "회원 목록 조회",
      description = """
          회원 목록을 최근 가입순으로 조회합니다. keyword 를 보내면 닉네임으로 검색합니다.
          탈퇴한 회원은 조회되지 않습니다.

          userReliabilityScore 는 사용자 신뢰도 지수이며 값이 낮을수록 신뢰하기 어려운 회원입니다.
          """,
      parameters = {
          @Parameter(in = ParameterIn.HEADER, name = "Authorization", description = "Bearer 액세스 토큰",
              required = true, example = "Bearer eyJhbGciOiJIUzI1NiJ9...")
      })
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "회원 목록 조회 성공",
          useReturnTypeSchema = true,
          content = @Content(
              examples = @ExampleObject(
                  name = "UserListExample",
                  value = """
                      {
                        "localDateTime": "2026-11-23T14:20:00.123",
                        "responseCode": 200,
                        "statusCode": "SUCCESS",
                        "message": "회원 목록 조회에 성공하였습니다.",
                        "data": {
                          "users": [
                            {
                              "userId": 1,
                              "uuid": "0e1a2b3c-4d5e-6f70-8192-a3b4c5d6e7f8",
                              "nickname": "짠돌이자취러",
                              "imageFileUrl": null,
                              "jjandolRank": "BEGINNER",
                              "role": "MEMBER",
                              "userReliabilityScore": 0.3,
                              "reportedCount": 2,
                              "jjandolCoin": 120,
                              "createdAt": "2026-11-01T09:12:00"
                            }
                          ],
                          "page": 0,
                          "size": 20,
                          "totalElements": 1,
                          "totalPages": 1,
                          "hasNext": false
                        }
                      }
                      """
              ))),
      @ApiResponse(responseCode = "401", description = "액세스 토큰이 없거나 유효하지 않음 (본문 responseCode 는 커스텀 코드 1001)",
          content = @Content(schema = @Schema(implementation = ResponseDTO.class),
              examples = @ExampleObject(
                  name = "AccessTokenInvalidExample",
                  value = """
                      {
                        "localDateTime": "2026-11-23T14:20:00.123",
                        "responseCode": 1001,
                        "statusCode": "ACCESS_TOKEN_INVALID",
                        "message": "엑세스 토큰이 유효하지 않습니다.",
                        "data": null
                      }
                      """
              ))),
      @ApiResponse(responseCode = "403", description = "ADMIN 권한이 없음",
          content = @Content(schema = @Schema(implementation = ResponseDTO.class),
              examples = @ExampleObject(
                  name = "AccessDeniedExample",
                  value = """
                      {
                        "localDateTime": "2026-11-23T14:20:00.123",
                        "responseCode": 403,
                        "statusCode": "ACCESS_DENIED",
                        "message": "이 기능에 접근할 수 없습니다.",
                        "data": null
                      }
                      """
              )))
  })
  ResponseDTO<AdminUserListResponseDto> search(AdminUserSearchRequestDto adminUserSearchRequestDto);

  @Operation(
      summary = "회원 권한 변경",
      description = """
          회원의 권한을 변경합니다. role 에 ADMIN 을 보내면 어드민 권한을 부여하고,
          MEMBER 를 보내면 일반 사용자로 되돌립니다.
          """,
      parameters = {
          @Parameter(in = ParameterIn.HEADER, name = "Authorization", description = "Bearer 액세스 토큰",
              required = true, example = "Bearer eyJhbGciOiJIUzI1NiJ9..."),
          @Parameter(in = ParameterIn.PATH, name = "userId", description = "권한을 변경할 회원 ID",
              required = true, example = "1")
      })
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "권한 변경 성공",
          useReturnTypeSchema = true,
          content = @Content(
              examples = @ExampleObject(
                  name = "RoleUpdatedExample",
                  value = """
                      {
                        "localDateTime": "2026-11-23T14:20:00.123",
                        "responseCode": 200,
                        "statusCode": "SUCCESS",
                        "message": "회원 권한을 변경하였습니다.",
                        "data": {
                          "userId": 1,
                          "uuid": "0e1a2b3c-4d5e-6f70-8192-a3b4c5d6e7f8",
                          "nickname": "짠돌이자취러",
                          "imageFileUrl": null,
                          "jjandolRank": "BEGINNER",
                          "role": "ADMIN",
                          "userReliabilityScore": 0.3,
                          "reportedCount": 2,
                          "jjandolCoin": 120,
                          "createdAt": "2026-11-01T09:12:00"
                        }
                      }
                      """
              ))),
      @ApiResponse(responseCode = "400", description = "role 을 보내지 않음",
          content = @Content(schema = @Schema(implementation = ResponseDTO.class),
              examples = @ExampleObject(
                  name = "RoleRequiredExample",
                  value = """
                      {
                        "localDateTime": "2026-11-23T14:20:00.123",
                        "responseCode": 400,
                        "statusCode": "MISSING_REQUIRED_FIELD",
                        "message": "필수 입력값이 누락되었습니다.",
                        "data": null
                      }
                      """
              ))),
      @ApiResponse(responseCode = "401", description = "액세스 토큰이 없거나 유효하지 않음 (본문 responseCode 는 커스텀 코드 1001)",
          content = @Content(schema = @Schema(implementation = ResponseDTO.class),
              examples = @ExampleObject(
                  name = "AccessTokenInvalidExample",
                  value = """
                      {
                        "localDateTime": "2026-11-23T14:20:00.123",
                        "responseCode": 1001,
                        "statusCode": "ACCESS_TOKEN_INVALID",
                        "message": "엑세스 토큰이 유효하지 않습니다.",
                        "data": null
                      }
                      """
              ))),
      @ApiResponse(responseCode = "403", description = "ADMIN 권한이 없음",
          content = @Content(schema = @Schema(implementation = ResponseDTO.class),
              examples = @ExampleObject(
                  name = "AccessDeniedExample",
                  value = """
                      {
                        "localDateTime": "2026-11-23T14:20:00.123",
                        "responseCode": 403,
                        "statusCode": "ACCESS_DENIED",
                        "message": "이 기능에 접근할 수 없습니다.",
                        "data": null
                      }
                      """
              ))),
      @ApiResponse(responseCode = "404", description = "회원을 찾을 수 없음",
          content = @Content(schema = @Schema(implementation = ResponseDTO.class),
              examples = @ExampleObject(
                  name = "UserNotFoundExample",
                  value = """
                      {
                        "localDateTime": "2026-11-23T14:20:00.123",
                        "responseCode": 404,
                        "statusCode": "USER_NOT_FOUND",
                        "message": "해당 사용자를 찾을 수 없습니다.",
                        "data": null
                      }
                      """
              )))
  })
  ResponseDTO<AdminUserPreviewResponseDto> updateRole(Long userId,
      AdminUserRoleUpdateRequestDto adminUserRoleUpdateRequestDto);

}
