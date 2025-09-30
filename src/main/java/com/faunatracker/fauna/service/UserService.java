package com.faunatracker.fauna.service;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.faunatracker.fauna.dto.UserRequestDTO;
import com.faunatracker.fauna.dto.UserResponseDTO;
import com.faunatracker.fauna.mapper.UserMapper;
import com.faunatracker.fauna.model.User;
import com.faunatracker.fauna.repository.RoleRepository;
import com.faunatracker.fauna.repository.UserRepository;
import com.faunatracker.fauna.model.Role;


/**
 * Service class for managing Users.
 * This class provides methods to interact with the UserRepository.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final RoleRepository roleRepository;

    @Autowired
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, UserMapper userMapper, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll().stream()
            .map(userMapper::toDto)
            .collect(Collectors.toList());
    }

    public UserResponseDTO saveUser(UserRequestDTO requestDto) {
        User user = userMapper.toEntity(requestDto);
        user.setPassword(passwordEncoder.encode(requestDto.getPassword()));
        
        // Asigna el rol de usuario por defecto
        Role userRole = roleRepository.findByName("ROLE_USER")
            .orElseThrow(() -> new RuntimeException("Rol ROLE_USER no encontrado"));

        user.setRoles(Set.of(userRole));
        User savedUser = userRepository.save(user);
        return userMapper.toDto(savedUser);
    }

    public Optional<UserResponseDTO> getUserById(Long id) {
        return userRepository.findById(id)
            .map(userMapper::toDto);
    }

    public boolean deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            return false;
        }
        userRepository.deleteById(id);
        return true;
    }

    public boolean existsById(Long id) {
        return userRepository.existsById(id);
    }
}