package com.mangmuganae.eolmago.domain.admin.dto;

import java.util.List;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.domain.Page;

@Getter
public class AdminUserListResponseDto {

  private List<AdminUserPreviewResponseDto> users;

  private int page;
  private int size;
  private long totalElements;
  private int totalPages;
  private boolean hasNext;

  @Builder
  private AdminUserListResponseDto(List<AdminUserPreviewResponseDto> users, int page, int size,
      long totalElements, int totalPages, boolean hasNext) {

    this.users = users;
    this.page = page;
    this.size = size;
    this.totalElements = totalElements;
    this.totalPages = totalPages;
    this.hasNext = hasNext;
  }

  public static AdminUserListResponseDto of(Page<?> page,
      List<AdminUserPreviewResponseDto> users) {

    return AdminUserListResponseDto.builder()
        .users(users)
        .page(page.getNumber())
        .size(page.getSize())
        .totalElements(page.getTotalElements())
        .totalPages(page.getTotalPages())
        .hasNext(page.hasNext())
        .build();
  }

}
