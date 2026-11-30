package com.mangmuganae.eolmago.domain.dealpost.config;

import java.util.List;

/**
 * 퀘이사존 핫딜 글 한 건을 크롤링한 결과입니다.
 *
 * @param sourceId     퀘이사존 글 번호 (중복 등록 방지 키)
 * @param productName  제목에서 판매처 대괄호를 떼어낸 상품명
 * @param categoryName 퀘이사존 카테고리 라벨 (예: PC/하드웨어)
 * @param storeName    퀘이사존 판매처 라벨 (예: 지마켓)
 * @param productPrice 원화 가격. 외화 등 판별 불가 시 null
 * @param purchaseLink 구매 링크
 * @param content      본문 HTML
 * @param imageUrls    본문 이미지 URL (최대 MAX_IMAGE_COUNT 개)
 * @param ended        목록에서 종료 처리된 글인지 여부
 */
public record QuasarzoneDealPostDto(
    String sourceId,
    String productName,
    String categoryName,
    String storeName,
    Integer productPrice,
    String purchaseLink,
    String content,
    List<String> imageUrls,
    boolean ended
) {

}
