package com.ync.live.user;

import com.ync.live.config.AppProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// 강사 계정은 회원가입 없이 설정 파일 값으로 한 번만 만든다
@Component
@RequiredArgsConstructor
public class InstructorInitializer implements ApplicationRunner {

    private final AppProperties props;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        AppProperties.Instructor account = props.instructor();
        if (account == null || userRepository.findByEmail(account.email()).isPresent()) {
            return;
        }
        userRepository.save(User.createInstructor("강사", account.email(),
                passwordEncoder.encode(account.password())));
    }
}
