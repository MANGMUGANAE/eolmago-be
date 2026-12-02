package com.mangmuganae.eolmago.domain.admin.docs;

import com.mangmuganae.eolmago.domain.admin.dto.AdminDealPostApprovalResponseDto;
import com.mangmuganae.eolmago.domain.admin.dto.AdminDealPostDetailResponseDto;
import com.mangmuganae.eolmago.domain.admin.dto.AdminDealPostListResponseDto;
import com.mangmuganae.eolmago.domain.admin.dto.AdminDealPostSearchRequestDto;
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

@Tag(name = "어드민 핫딜 관리 API", description = """
    운영자가 게시 보류된 핫딜을 확인하고 승인하거나 삭제합니다.
    모든 API 는 ADMIN 권한을 가진 사용자만 호출할 수 있습니다.
    """)
public interface AdminDealPostControllerSpecification {

  @Operation(
      summary = "게시 보류 핫딜 목록 조회",
      description = """
          어드민 게시 보류 핫딜 목록을 탭별로 조회합니다.

          tab 은 PENDING(검토 대기) / APPROVED(승인됨) / DELETED(삭제됨) 중 하나이며 기본값은 PENDING 입니다.
          PENDING 은 HOLD 상태, APPROVED 는 ACTIVE 상태, DELETED 는 운영자가 삭제한 글입니다.

          목록은 최신순으로 내려갑니다.
          tabCount 에는 요청한 탭과 상관없이 세 탭의 건수가 모두 담기므로 탭 숫자를 그대로 사용할 수 있습니다.

          보류 사유는 저장되지 않으므로 내려주지 않습니다.
          대신 보류 판단에 사용된 누적 신고 건수(reportCount), 비추천 수(dislikeCount),
          핫딜 신뢰도 지수(dealReliabilityScore), 보류 일시(heldAt)를 내려줍니다.
          """,
      parameters = {
          @Parameter(in = ParameterIn.HEADER, name = "Authorization", description = "Bearer 액세스 토큰",
              required = true, example = "Bearer eyJhbGciOiJIUzI1NiJ9...")
      })
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "목록 조회 성공",
          useReturnTypeSchema = true,
          content = @Content(
              examples = @ExampleObject(
                  name = "PendingListExample",
                  summary = "검토 대기 탭을 조회한 경우",
                  value = """
                      {
                        "localDateTime": "2026-11-23T14:20:00.123",
                        "responseCode": 200,
                        "statusCode": "SUCCESS",
                        "message": "게시 보류 핫딜 목록 조회에 성공하였습니다.",
                        "data": {
                          "dealPosts": [
                            {
                              "dealPostId": 1,
                              "storeName": "쿠팡",
                              "productName": "다이슨 V12 무선청소기 정품",
                              "productPrice": 299000,
                              "likeCount": 2,
                              "dislikeCount": 0,
                              "viewCount": 87,
                              "commentCount": 31,
                              "reportCount": 2,
                              "dealReliabilityScore": 24,
                              "dealPostStatus": "HOLD",
                              "deleted": false,
                              "thumbnailImageUrl": "https://.../thumbnail.png",
                              "heldAt": "2026-11-23T14:20:00"
                            }
                          ],
                          "tabCount": {
                            "pending": 4,
                            "approved": 12,
                            "deleted": 5
                          },
                          "page": 0,
                          "size": 20,
                          "totalElements": 4,
                          "totalPages": 1,
                          "hasNext": false
                        }
                      }
                      """
              ))),
      @ApiResponse(responseCode = "400", description = "tab 값이 올바르지 않음",
          content = @Content(schema = @Schema(implementation = ResponseDTO.class),
              examples = @ExampleObject(
                  name = "InvalidTabExample",
                  value = """
                      {
                        "localDateTime": "2026-11-23T14:20:00.123",
                        "responseCode": 400,
                        "statusCode": "INVALID_REQUEST",
                        "message": "요청이 올바르지 않습니다.",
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
              )))
  })
  ResponseDTO<AdminDealPostListResponseDto> search(
      AdminDealPostSearchRequestDto adminDealPostSearchRequestDto);

  @Operation(
      summary = "보류 핫딜 상세 조회",
      description = """
          보류된 핫딜 하나의 상세 내용을 조회합니다. 삭제된 글도 조회할 수 있습니다.

          보류 사유는 저장되지 않으므로 내려주지 않습니다.
          holdInfo 에 보류 판단에 사용된 누적 신고 건수, 추천 / 비추천 수,
          핫딜 신뢰도 지수, 업로드자 신뢰도 지수, 보류 일시가 담깁니다.
          """,
      parameters = {
          @Parameter(in = ParameterIn.HEADER, name = "Authorization", description = "Bearer 액세스 토큰",
              required = true, example = "Bearer eyJhbGciOiJIUzI1NiJ9..."),
          @Parameter(in = ParameterIn.PATH, name = "dealPostId", description = "조회할 핫딜 글 ID",
              required = true, example = "1")
      })
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "상세 조회 성공",
          useReturnTypeSchema = true,
          content = @Content(
              examples = @ExampleObject(
                  name = "DetailExample",
                  value = """
                      {
                        "localDateTime": "2026-11-23T14:20:00.123",
                        "responseCode": 200,
                        "statusCode": "SUCCESS",
                        "message": "게시 보류 핫딜 상세 조회에 성공하였습니다.",
                        "data": {
                          "dealPostId": 1,
                          "imageFileUrlList": ["https://.../1.png"],
                          "storeName": "쿠팡",
                          "productName": "다이슨 V12 무선청소기 정품",
                          "productPrice": 299000,
                          "content": "지금 바로 아래 링크로 구매하시면 추가 쿠폰 지급!",
                          "purchaseLink": "https://coupang.com/vp/products/123",
                          "userInfo": {
                            "nickname": "짠돌이자취러",
                            "imageFileUrl": null,
                            "jjandolRank": "BEGINNER"
                          },
                          "holdInfo": {
                            "reportCount": 2,
                            "likeCount": 2,
                            "dislikeCount": 0,
                            "dealReliabilityScore": 24,
                            "userReliabilityScore": 0.3,
                            "heldAt": "2026-11-23T14:20:00"
                          },
                          "likeCount": 2,
                          "dislikeCount": 0,
                          "viewCount": 1204,
                          "dealPostStatus": "HOLD",
                          "deleted": false,
                          "createdAt": "2026-11-23T14:20:00",
                          "dealPostCommentResponseDto": {
                            "comments": [],
                            "commentCount": 0
                          }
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
              ))),
      @ApiResponse(responseCode = "404", description = "핫딜 글을 찾을 수 없음",
          content = @Content(schema = @Schema(implementation = ResponseDTO.class),
              examples = @ExampleObject(
                  name = "PostNotFoundExample",
                  value = """
                      {
                        "localDateTime": "2026-11-23T14:20:00.123",
                        "responseCode": 404,
                        "statusCode": "POST_NOT_FOUND",
                        "message": "해당 게시글을 찾을 수 없습니다.",
                        "data": null
                      }
                      """
              )))
  })
  ResponseDTO<AdminDealPostDetailResponseDto> getDealPostDetailById(Long dealPostId);

  @Operation(
      summary = "보류 핫딜 승인",
      description = """
          보류된 핫딜을 승인해 홈 피드에 노출되도록 합니다.

          승인하면 아래가 함께 처리됩니다.
          - 해당 글의 신고 내역을 모두 삭제합니다.
          - 추천 수와 비추천 수를 0 으로 초기화합니다.
          - 핫딜 상태를 ACTIVE 로 바꿉니다.
          - 핫딜 신뢰도 지수를 0 으로 초기화합니다.
          """,
      parameters = {
          @Parameter(in = ParameterIn.HEADER, name = "Authorization", description = "Bearer 액세스 토큰",
              required = true, example = "Bearer eyJhbGciOiJIUzI1NiJ9..."),
          @Parameter(in = ParameterIn.PATH, name = "dealPostId", description = "승인할 핫딜 글 ID",
              required = true, example = "1")
      })
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "승인 성공",
          useReturnTypeSchema = true,
          content = @Content(
              examples = @ExampleObject(
                  name = "ApprovedExample",
                  value = """
                      {
                        "localDateTime": "2026-11-23T14:20:00.123",
                        "responseCode": 200,
                        "statusCode": "SUCCESS",
                        "message": "핫딜을 승인했어요",
                        "data": {
                          "dealPostId": 1,
                          "dealPostStatus": "ACTIVE",
                          "likeCount": 0,
                          "dislikeCount": 0,
                          "dealReliabilityScore": 0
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
              ))),
      @ApiResponse(responseCode = "404", description = "핫딜 글을 찾을 수 없음",
          content = @Content(schema = @Schema(implementation = ResponseDTO.class),
              examples = @ExampleObject(
                  name = "PostNotFoundExample",
                  value = """
                      {
                        "localDateTime": "2026-11-23T14:20:00.123",
                        "responseCode": 404,
                        "statusCode": "POST_NOT_FOUND",
                        "message": "해당 게시글을 찾을 수 없습니다.",
                        "data": null
                      }
                      """
              )))
  })
  ResponseDTO<AdminDealPostApprovalResponseDto> approve(Long dealPostId);

  @Operation(
      summary = "보류 핫딜 삭제",
      description = """
          보류된 핫딜을 삭제합니다. 글은 소프트 삭제되어 삭제됨 탭에서 확인할 수 있습니다.
          """,
      parameters = {
          @Parameter(in = ParameterIn.HEADER, name = "Authorization", description = "Bearer 액세스 토큰",
              required = true, example = "Bearer eyJhbGciOiJIUzI1NiJ9..."),
          @Parameter(in = ParameterIn.PATH, name = "dealPostId", description = "삭제할 핫딜 글 ID",
              required = true, example = "1")
      })
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "삭제 성공",
          useReturnTypeSchema = true,
          content = @Content(
              examples = @ExampleObject(
                  name = "DeletedExample",
                  value = """
                      {
                        "localDateTime": "2026-11-23T14:20:00.123",
                        "responseCode": 200,
                        "statusCode": "SUCCESS",
                        "message": "핫딜을 삭제했어요",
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
      @ApiResponse(responseCode = "404", description = "핫딜 글을 찾을 수 없음",
          content = @Content(schema = @Schema(implementation = ResponseDTO.class),
              examples = @ExampleObject(
                  name = "PostNotFoundExample",
                  value = """
                      {
                        "localDateTime": "2026-11-23T14:20:00.123",
                        "responseCode": 404,
                        "statusCode": "POST_NOT_FOUND",
                        "message": "해당 게시글을 찾을 수 없습니다.",
                        "data": null
                      }
                      """
              )))
  })
  ResponseDTO<?> delete(Long dealPostId);

}
