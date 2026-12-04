package com.ritik.job.mapper;

import com.ritik.job.dto.response.UserResponse;
import com.ritik.job.modal.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserMapper {

  public static UserResponse toDto(User user) {
    UserResponse dto = new UserResponse();
    dto.setEmail(user.getEmail());
    dto.setFullName(user.getFullName());
    dto.setPhone(user.getPhone());
    dto.setRole(user.getRole());
    dto.setId(user.getId());
    dto.setCreatedAt(user.getCreatedAt());
    dto.setLastLogin(user.getLastLogin());
    dto.setProfileImage(user.getProfileImage());
    dto.setStatus(user.getStatus());

    return dto;
  }

  public static List<UserResponse> toDtoList(List<User> userList) {
    return userList.stream().map(UserMapper::toDto).toList();
  }
}
