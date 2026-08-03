package com.devsummit.talkboard.user;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<TalkBoardUserDetails> currentDetails() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return Optional.empty();
        }
        if (auth.getPrincipal() instanceof TalkBoardUserDetails details) {
            return Optional.of(details);
        }
        return Optional.empty();
    }

    public Optional<User> currentUser() {
        return currentDetails()
                .flatMap(d -> userRepository.findByUsername(d.getUsername()));
    }

    public Optional<Long> currentUserId() {
        return currentDetails().map(TalkBoardUserDetails::getId);
    }
}
