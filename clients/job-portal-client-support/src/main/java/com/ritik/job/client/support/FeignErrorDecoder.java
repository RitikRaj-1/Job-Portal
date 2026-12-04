package com.ritik.job.client.support;

import feign.Response;
import feign.Util;
import feign.codec.ErrorDecoder;

import java.nio.charset.StandardCharsets;

public class FeignErrorDecoder implements ErrorDecoder {

  @Override
  public Exception decode(String methodKey, Response response) {
    String body = "";
    try {
      if (response.body() != null) {
        body = Util.toString(response.body().asReader(StandardCharsets.UTF_8));
      }
    } catch (Exception ignored) {
      body = "";
    }
    if (body.length() > 500) {
      body = body.substring(0, 500);
    }
    String detail = body.isBlank()
      ? "call to " + methodKey + " failed"
      : body;
    return new DownstreamServiceException(response.status(), detail);
  }
}
