package com.mangmuganae.eolmago.domain.reportpost.docs;

import com.mangmuganae.eolmago.domain.reportpost.dto.ReportPostRequestDto;
import com.mangmuganae.eolmago.domain.reportpost.dto.ReportPostResponseDto;
import com.mangmuganae.eolmago.global.common.response.ResponseDTO;
import com.mangmuganae.eolmago.global.security.core.CustomUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "신고 관련 API", description = "핫딜 글을 신고합니다.")
public interface ReportPostControllerSpecification {

  @Operation(
      summary = "핫딜 글 신고",
      description = """
          핫딜 글을 신고합니다. 신고자는 액세스 토큰으로 식별합니다.
          이미 같은 글을 신고한 적이 있으면 신고가 중복 저장되지 않으며, 이때도 200 으로 응답됩니다.

          valid 는 이번 요청으로 신고가 실제로 접수되었는지 여부입니다.
          true 면 새로 접수된 것이고, 이미 같은 글을 신고한 적이 있으면 저장하지 않고 false 가 내려갑니다.
          false 여도 에러가 아니므로 "이미 신고한 글입니다" 정도의 안내만 띄우면 됩니다.
          """,
      parameters = {
          @Parameter(in = ParameterIn.HEADER, name = "Authorization", description = "Bearer 액세스 토큰",
              required = true, example = "Bearer eyJhbGciOiJIUzI1NiJ9...")
      },
      requestBody = @RequestBody(required = true,
          content = @Content(schema = @Schema(implementation = ReportPostRequestDto.class),
              examples = @ExampleObject(
                  name = "ReportRequestExample",
                  value = """
                      {
                        "dealPostId": 1,
                        "content": "제휴 링크가 포함된 광고글입니다."
                      }
                      """
              )))
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "신고 성공 (중복 신고도 200 이며 valid 로 구분됩니다)",
          useReturnTypeSchema = true,
          content = @Content(
              examples = {
                  @ExampleObject(
                      name = "SuccessExample",
                      summary = "신고가 새로 접수된 경우",
                      value = """
                          {
                            "localDateTime": "2026-11-30T15:30:00.123",
                            "responseCode": 200,
                            "statusCode": "SUCCESS",
                            "message": "신고에 성공하였습니다.",
                            "data": {
                              "valid": true
                            }
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "DuplicatedReportExample",
                      summary = "이미 같은 글을 신고한 경우 (저장되지 않음)",
                      value = """
                          {
                            "localDateTime": "2026-11-30T15:30:00.123",
                            "responseCode": 200,
                            "statusCode": "SUCCESS",
                            "message": "신고에 성공하였습니다.",
                            "data": {
                              "valid": false
                            }
                          }
                          """
                  )
              })),
      @ApiResponse(responseCode = "401", description = "액세스 토큰이 없거나 유효하지 않음 (본문 responseCode 는 커스텀 코드 1001)",
          content = @Content(schema = @Schema(implementation = ResponseDTO.class),
              examples = @ExampleObject(
                  name = "AccessTokenInvalidExample",
                  value = """
                      {
                        "localDateTime": "2026-11-30T15:30:00.123",
                        "responseCode": 1001,
                        "statusCode": "ACCESS_TOKEN_INVALID",
                        "message": "엑세스 토큰이 유효하지 않습니다.",
                        "data": null
                      }
                      """
              ))),
      @ApiResponse(responseCode = "404", description = "신고자 또는 신고 대상 글을 찾을 수 없음",
          content = @Content(schema = @Schema(implementation = ResponseDTO.class),
              examples = {
                  @ExampleObject(
                      name = "UserNotFoundExample",
                      value = """
                          {
                            "localDateTime": "2026-11-30T15:30:00.123",
                            "responseCode": 404,
                            "statusCode": "USER_NOT_FOUND",
                            "message": "해당 사용자를 찾을 수 없습니다.",
                            "data": null
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "PostNotFoundExample",
                      value = """
                          {
                            "localDateTime": "2026-11-30T15:30:00.123",
                            "responseCode": 404,
                            "statusCode": "POST_NOT_FOUND",
                            "message": "해당 게시글을 찾을 수 없습니다.",
                            "data": null
                          }
                          """
                  )
              })),
      @ApiResponse(responseCode = "500", description = "서버 내부 오류",
          content = @Content(schema = @Schema(implementation = ResponseDTO.class),
              examples = @ExampleObject(
                  name = "InternalServerErrorExample",
                  value = """
                      {
                        "localDateTime": "2026-11-30T15:30:00.123",
                        "responseCode": 500,
                        "statusCode": "INTERNAL_SERVER_ERROR",
                        "message": "서버 내부 오류가 발생했습니다.",
                        "data": null
                      }
                      """
              )))
  })
  ResponseDTO<ReportPostResponseDto> reportPost(ReportPostRequestDto reportPostRequestDto,
      CustomUserDetails userDetails);

}
