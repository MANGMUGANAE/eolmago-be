package com.mangmuganae.eolmago.domain.dealpost.config;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 퀘이사존 핫딜 목록을 돌며 아직 등록되지 않은 글만 등록합니다. 중복 판별은 상품명으로만 합니다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DealPostCrawlService {

  /** 한 번 돌 때 등록할 최대 글 수. 첫 실행에서 한꺼번에 몰리는 것을 막습니다. */
  private static final int MAX_UPLOAD_PER_RUN = 20;

  private final QuasarzoneClient quasarzoneClient;
  private final DealPostCrawlQueryRepository dealPostCrawlQueryRepository;
  private final DealPostCrawlRegistrar dealPostCrawlRegistrar;

  public void crawl() {

    log.info("퀘이사존 핫딜 수집을 시작합니다.");

    List<QuasarzoneListItemDto> items = quasarzoneClient.fetchLatestList();

    if (items.isEmpty()) {
      log.warn("퀘이사존 핫딜 목록이 비어 있습니다. (목록 조회 실패 또는 파싱 실패)");
      return;
    }

    int uploaded = 0;
    int skipped = 0;

    for (QuasarzoneListItemDto item : items) {

      if (uploaded >= MAX_UPLOAD_PER_RUN) {
        break;
      }

      // 이미 올라간 상품명이면 상세 페이지를 열지 않습니다.
      if (dealPostCrawlQueryRepository.existsByProductName(item.productName())) {
        skipped++;
        continue;
      }

      try {
        QuasarzoneDealPostDto crawled = quasarzoneClient.fetchDealPost(item);

        if (crawled != null && dealPostCrawlRegistrar.register(crawled)) {
          uploaded++;
          log.info("핫딜 등록: sourceId={} name={}", item.sourceId(), item.productName());
        }
      } catch (Exception e) {
        log.warn("퀘이사존 핫딜 등록 실패. sourceId={}", item.sourceId(), e);
      }
    }

    log.info("퀘이사존 핫딜 수집 완료. 목록 {}건, 신규 등록 {}건, 중복 건너뜀 {}건",
        items.size(), uploaded, skipped);
  }

}
