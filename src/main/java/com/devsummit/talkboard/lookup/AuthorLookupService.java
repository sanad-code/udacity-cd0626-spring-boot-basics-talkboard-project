package com.devsummit.talkboard.lookup;

import com.devsummit.talkboard.user.User;
import com.devsummit.talkboard.user.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthorLookupService {

    private final UserRepository userRepository;

    public AuthorLookupService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
}
