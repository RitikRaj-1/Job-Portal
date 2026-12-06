package com.ritik.job.config;

import io.github.bucket4j.distributed.ExpirationAfterWriteStrategy;
import io.github.bucket4j.distributed.proxy.AsyncProxyManager;
import io.github.bucket4j.redis.lettuce.cas.LettuceBasedProxyManager;
import io.lettuce.core.RedisClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Configuration
public class RateLimitConfig {

  @Bean
  public AsyncProxyManager<String> redisProxyManager(
    @Value("${rate-limit.redis-uri}") String redisUri
  ) {
    RedisClient client = RedisClient.create(redisUri);
    return LettuceBasedProxyManager.builderFor(client)
      .withExpirationStrategy(ExpirationAfterWriteStrategy.basedOnTimeForRefillingBucketUpToMax(Duration.ofMinutes(1)))
      .build()
      .<String>withMapper(key -> key.getBytes(StandardCharsets.UTF_8))
      .asAsync();
  }
}
