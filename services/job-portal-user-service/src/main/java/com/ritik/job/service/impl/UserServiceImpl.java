package com.ritik.job.service.impl;

import com.ritik.job.domain.UserStatus;
import com.ritik.job.dto.response.UserResponse;
import com.ritik.job.mapper.UserMapper;
import com.ritik.job.modal.User;
import com.ritik.job.payload.UpdateUserRequest;
import com.ritik.job.repository.UserRepository;
import com.ritik.job.service.UserService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

  private final UserRepository userRepository;
  private final UserMapper userMapper;

  public UserServiceImpl(UserRepository userRepository, UserMapper userMapper) {
    this.userRepository = userRepository;
    this.userMapper = userMapper;
  }

  @Override
  public User getUserByEmail(String email) throws Exception {
    User user = userRepository.findByEmail(email);
    if(user == null) {
      throw new Exception("User not found");
    }
    return user;
  }

  @Override
  public User getUserById(Long id) throws Exception {
    Optional<User> user = userRepository.findById(id);
    if(user.isEmpty()) {
      throw new Exception("User not found");
    }
    return user.get();
  }

  @Override
  public List<User> fetchAllUsers() throws Exception {
    List<User> users = userRepository.findByStatusActive(UserStatus.ACTIVE);
    if(users.isEmpty()) {
      throw new Exception("No users found");
    }
    return users;
  }

  @Override
  public UserResponse updateUser(String email, UpdateUserRequest request) throws Exception {
    User user = getUserByEmail(email);

    if(request.getFullName() != null) {
      user.setFullName(request.getFullName());
    }
    if(request.getPhone() != null) {
      user.setPhone(request.getPhone());
    }
    if(request.getProfileImage() != null) {
      user.setProfileImage(request.getProfileImage());
    }

    return UserMapper.toDto(userRepository.save(user));
  }

  @Override
  public UserResponse suspendUser(Long id) throws Exception {
    User user = getUserById(id);
    user.setStatus(UserStatus.SUSPENDED);
    user.setSuspendedAt(LocalDateTime.now());
    return UserMapper.toDto(userRepository.save(user));
  }

  @Override
  public UserResponse activateUser(Long id) throws Exception {
    User user = getUserById(id);
    user.setStatus(UserStatus.ACTIVE);
    user.setSuspendedAt(null);
    return UserMapper.toDto(userRepository.save(user));
  }

  @Override
  public UserResponse deleteUser(Long id) throws Exception {
    User user = getUserById(id);
    user.setDeletedAt(LocalDateTime.now());
    user.setStatus(UserStatus.DELETED);
    return UserMapper.toDto(userRepository.save(user));
  }
}
