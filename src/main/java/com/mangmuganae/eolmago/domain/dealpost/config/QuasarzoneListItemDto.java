package com.mangmuganae.eolmago.domain.dealpost.config;

/**
 * 핫딜 목록 한 행에서 읽어낸 값입니다. 상세 페이지를 열기 전에 중복 여부를 걸러내는 데 씁니다.
 *
 * @param sourceId     퀘이사존 글 번호
 * @param productName  제목에서 판매처 대괄호를 떼어낸 상품명
 * @param categoryName 퀘이사존 카테고리 라벨 (예: PC/하드웨어)
 * @param ended        종료 처리된 글인지 여부
 */
public record QuasarzoneListItemDto(
    String sourceId,
    String productName,
    String categoryName,
    boolean ended
) {

}
