package vn.iotstar.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import vn.iotstar.entity.User;
import vn.iotstar.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String input) throws UsernameNotFoundException {
        String key = input == null ? "" : input.trim();
        User user = userRepository.findByUsernameOrEmail(key, key)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản: " + key));
        return CustomUserDetails.fromUser(user);
    }
}
