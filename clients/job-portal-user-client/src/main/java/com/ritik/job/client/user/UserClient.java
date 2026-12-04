package com.ritik.job.client.user;

import com.ritik.job.dto.response.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "job-portal-user-service")
public interface UserClient {

  @GetMapping("/api/users/profileById/{userId}")
  UserResponse getById(@PathVariable("userId") Long userId);
}
