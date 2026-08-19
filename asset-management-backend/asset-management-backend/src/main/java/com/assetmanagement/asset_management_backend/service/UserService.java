package com.assetmanagement.asset_management_backend.service;

import com.assetmanagement.asset_management_backend.entity.User;
import com.assetmanagement.asset_management_backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    // Create User
    public User saveUser(User user) {
        return repository.save(user);
    }

    // Get All Users
    public List<User> getAllUsers() {
        return repository.findAll();
    }

    // Get User By ID
    public Optional<User> getUserById(Integer id) {
        return repository.findById(id);
    }

    // Update User
    public User updateUser(Integer id, User updatedUser) {

        User user = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setFirstName(updatedUser.getFirstName());
        user.setLastName(updatedUser.getLastName());
        user.setEmail(updatedUser.getEmail());
        user.setMobile(updatedUser.getMobile());
        user.setDepartment(updatedUser.getDepartment());
        user.setDesignation(updatedUser.getDesignation());
        user.setStatus(updatedUser.getStatus());

        return repository.save(user);
    }

    // Delete User
    public void deleteUser(Integer id) {
        repository.deleteById(id);
    }
}