package com.mangmuganae.eolmago.domain.dealpost.config;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

/**
 * 퀘이사존 핫딜을 10분 ± 3분 간격으로 반복 수집합니다. 매번 간격을 다시 뽑아 요청 주기가 일정하지 않게 합니다.
 * 애플리케이션 전역 스케줄러와 섞이지 않도록 전용 스케줄러를 씁니다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DealPostCrawlScheduler {

  /** 기준 간격 10분 */
  private static final Duration BASE_INTERVAL = Duration.ofMinutes(10);

  /** 기준 간격에서 흔들리는 폭 ± 3분 */
  private static final Duration JITTER = Duration.ofMinutes(3);

  /** 기동 직후 첫 수집까지의 지연 */
  private static final Duration INITIAL_DELAY = Duration.ofSeconds(10);

  private final DealPostCrawlService dealPostCrawlService;

  private ThreadPoolTaskScheduler taskScheduler;

  @PostConstruct
  void start() {

    taskScheduler = new ThreadPoolTaskScheduler();
    taskScheduler.setPoolSize(1);
    taskScheduler.setThreadNamePrefix("dealpost-crawl-");
    taskScheduler.setWaitForTasksToCompleteOnShutdown(false);
    taskScheduler.initialize();

    log.info("퀘이사존 핫딜 수집 스케줄러를 시작합니다. 첫 실행까지 {}초", INITIAL_DELAY.toSeconds());

    taskScheduler.schedule(
        this::crawlAndReschedule,
        Instant.now().plus(INITIAL_DELAY)
    );
  }

  @PreDestroy
  void stop() {

    if (taskScheduler != null) {
      taskScheduler.shutdown();
    }
  }

  private void crawlAndReschedule() {

    try {
      dealPostCrawlService.crawl();
    } catch (Exception e) {
      log.warn("퀘이사존 핫딜 수집 중 오류가 발생했습니다.", e);
    } finally {
      Duration next = nextInterval();
      log.info("다음 퀘이사존 핫딜 수집까지 {}초", next.toSeconds());
      taskScheduler.schedule(this::crawlAndReschedule, Instant.now().plus(next));
    }
  }

  /**
   * 10분을 기준으로 ± 3분 범위에서 다음 실행 간격을 뽑습니다. (7분 ~ 13분)
   */
  private Duration nextInterval() {

    long jitterSeconds = ThreadLocalRandom.current()
        .nextLong(-JITTER.toSeconds(), JITTER.toSeconds() + 1);

    return BASE_INTERVAL.plusSeconds(jitterSeconds);
  }

}
