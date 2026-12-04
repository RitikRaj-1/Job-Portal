package com.ritik.job.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class PersonalInfoResponse {

  private String firstName;

  private String lastName;

  private String headLine;

  private String email;

  private String phone;

  private String city;

  private String country;

  private String linkedinUrl;

  private String githubUrl;

  private String portfolioUrl;

  private String websiteUrl;
}
