package com.malrang.careertinder.domain.user;

import com.malrang.careertinder.domain.user.dto.UpdateUserRequest;
import com.malrang.careertinder.domain.user.dto.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "회원")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "내 정보")
    @GetMapping("/me")
    public UserResponse getMe(@Parameter(hidden = true) @AuthenticationPrincipal Long userId) {
        return userService.getMe(userId);
    }

    @Operation(summary = "내 정보 수정 (이름)")
    @PatchMapping("/me")
    public UserResponse updateMe(@Parameter(hidden = true) @AuthenticationPrincipal Long userId,
                                 @Valid @RequestBody UpdateUserRequest request) {
        return userService.updateMe(userId, request);
    }
}
