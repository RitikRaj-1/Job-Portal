package com.ritik.job.dto.response;

import com.ritik.job.domain.SocialPlatform;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class SocialLinkResponse {
  private SocialPlatform platform;
  private String url;
}
