package ru.netology.cloudstorage.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.netology.cloudstorage.entity.UserEntity;
import ru.netology.cloudstorage.exception.UserNotFoundException;
import ru.netology.cloudstorage.repository.UserRepository;

import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserEntity user = userRepository.findByLogin(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return User.builder()
                .username(user.getLogin())
                .password(user.getPassword())
                .disabled(!user.isEnabled())
                .authorities(new ArrayList<>())
                .build();
    }

    public UserEntity getUserByLogin(String login) {
        return userRepository.findByLogin(login)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + login));
    }

    public UserEntity getUserByUsername(String username) {
        return getUserByLogin(username); // Алиас для consistency
    }

    public UserEntity createUser(String login, String password) {
        UserEntity user = UserEntity.builder()
                .login(login)
                .password(passwordEncoder.encode(password))
                .enabled(true)
                .build();

        return userRepository.save(user);
    }

    public boolean userExists(String login) {
        return userRepository.existsByLogin(login);
    }
}