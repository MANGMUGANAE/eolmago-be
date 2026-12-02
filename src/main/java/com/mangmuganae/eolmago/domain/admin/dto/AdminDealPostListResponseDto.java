package com.mangmuganae.eolmago.domain.admin.dto;

import java.util.List;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.domain.Page;

@Getter
public class AdminDealPostListResponseDto {

  private List<AdminDealPostPreviewResponseDto> dealPosts;

  private TabCount tabCount;

  private int page;
  private int size;
  private long totalElements;
  private int totalPages;
  private boolean hasNext;

  @Getter
  @Builder
  public static class TabCount {

    private long pending; //검토 대기
    private long approved; //승인됨
    private long deleted; //삭제됨
  }

  @Builder
  private AdminDealPostListResponseDto(List<AdminDealPostPreviewResponseDto> dealPosts,
      TabCount tabCount, int page, int size, long totalElements, int totalPages, boolean hasNext) {

    this.dealPosts = dealPosts;
    this.tabCount = tabCount;
    this.page = page;
    this.size = size;
    this.totalElements = totalElements;
    this.totalPages = totalPages;
    this.hasNext = hasNext;
  }

  public static AdminDealPostListResponseDto of(Page<?> page,
      List<AdminDealPostPreviewResponseDto> dealPosts, TabCount tabCount) {

    return AdminDealPostListResponseDto.builder()
        .dealPosts(dealPosts)
        .tabCount(tabCount)
        .page(page.getNumber())
        .size(page.getSize())
        .totalElements(page.getTotalElements())
        .totalPages(page.getTotalPages())
        .hasNext(page.hasNext())
        .build();
  }

}
