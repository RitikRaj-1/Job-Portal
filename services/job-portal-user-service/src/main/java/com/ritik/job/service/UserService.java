package com.ritik.job.service;

import com.ritik.job.dto.response.UserResponse;
import com.ritik.job.modal.User;
import com.ritik.job.payload.UpdateUserRequest;

import java.util.List;

public interface UserService {

  User getUserByEmail(String email) throws Exception;

  User getUserById(Long id) throws Exception;

  List<User> fetchAllUsers() throws Exception;

  UserResponse updateUser(String email, UpdateUserRequest request) throws Exception;

  //Admin actions
  UserResponse suspendUser(Long id) throws Exception;

  UserResponse activateUser(Long id) throws Exception;

  UserResponse deleteUser(Long id) throws Exception;
}
