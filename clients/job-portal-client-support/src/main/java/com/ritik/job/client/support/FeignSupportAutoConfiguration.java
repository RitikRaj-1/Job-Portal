package com.ritik.job.client.support;

import feign.codec.ErrorDecoder;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.cloud.openfeign.FeignAutoConfiguration;
import org.springframework.context.annotation.Bean;

@AutoConfiguration(before = FeignAutoConfiguration.class)
@ConditionalOnClass(ErrorDecoder.class)
public class FeignSupportAutoConfiguration {

  @Bean
  public ErrorDecoder feignErrorDecoder() {
    return new FeignErrorDecoder();
  }
}
