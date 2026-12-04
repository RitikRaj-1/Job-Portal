package com.ritik.job.controller;

import com.ritik.job.dto.response.UserResponse;
import com.ritik.job.mapper.UserMapper;
import com.ritik.job.payload.UpdateUserRequest;
import com.ritik.job.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

  private final UserService userService;

  public UserController(UserService userService) {
    this.userService = userService;
  }

  @GetMapping
  public ResponseEntity<List<UserResponse>> getUsers() throws Exception {
    return ResponseEntity.ok(UserMapper.toDtoList(userService.fetchAllUsers()));
  }

  @GetMapping("/profile")
  public ResponseEntity<UserResponse> getProfile(@RequestHeader("X-User-Email") String email) throws Exception {
    return ResponseEntity.ok(UserMapper.toDto(userService.getUserByEmail(email)));
  }

  @PutMapping("/profile")
  public ResponseEntity<UserResponse> updateProfile(@RequestHeader("X-User-Email") String email, @RequestBody UpdateUserRequest request) throws Exception {
    return ResponseEntity.ok(userService.updateUser(email, request));
  }

  @GetMapping("/profileById/{userId}")
  public ResponseEntity<UserResponse> getProfileById(@PathVariable Long userId) throws Exception {
    return ResponseEntity.ok(UserMapper.toDto(userService.getUserById(userId)));
  }

  @PatchMapping("/{userId}/suspend")
  public ResponseEntity<UserResponse> suspendUser(@PathVariable Long userId) throws Exception {
    return ResponseEntity.ok(userService.suspendUser(userId));
  }

  @PatchMapping("/{userId}/activate")
  public ResponseEntity<UserResponse> activateUser(@PathVariable Long userId) throws Exception {
    return ResponseEntity.ok(userService.activateUser(userId));
  }

  @DeleteMapping("/{userId}/delete")
  public ResponseEntity<UserResponse> deleteUser(@PathVariable Long userId) throws Exception {
    return ResponseEntity.ok(userService.deleteUser(userId));
  }
}
