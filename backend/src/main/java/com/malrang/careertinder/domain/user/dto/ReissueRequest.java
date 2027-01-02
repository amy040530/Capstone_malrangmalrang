package com.malrang.careertinder.domain.user.dto;

import jakarta.validation.constraints.NotBlank;

public record ReissueRequest(
        @NotBlank(message = "refreshToken을 입력해 주세요.")
        String refreshToken
) {
}
