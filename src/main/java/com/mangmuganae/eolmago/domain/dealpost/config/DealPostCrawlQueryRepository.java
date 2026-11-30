package com.mangmuganae.eolmago.domain.dealpost.config;

import com.mangmuganae.eolmago.domain.dealpost.entity.DealPost;
import org.springframework.data.repository.Repository;

/**
 * 수집한 글이 이미 등록되어 있는지 상품명으로만 확인합니다. 조회 전용이므로 Repository 만 상속합니다.
 */
public interface DealPostCrawlQueryRepository extends Repository<DealPost, Long> {

  boolean existsByProductName(String productName);

}
