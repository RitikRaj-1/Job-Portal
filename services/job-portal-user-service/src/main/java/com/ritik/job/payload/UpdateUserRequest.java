package com.ritik.job.payload;

import lombok.Data;

@Data
public class UpdateUserRequest {

  private String fullName;

  private String profileImage;

  private String phone;
}
