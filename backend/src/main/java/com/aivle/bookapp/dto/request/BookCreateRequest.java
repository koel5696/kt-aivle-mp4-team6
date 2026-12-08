package com.aivle.bookapp.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BookCreateRequest(
        @NotBlank @Size(max = 50)
        String title,

        @NotBlank @Size(max = 20)
        String author,

        @NotBlank @Size(max = 1000)
        String content,

        @Size(max = 2_000_000)
        @Pattern(regexp = "^$|^data:image/(png|jpeg|webp);base64,[A-Za-z0-9+/=]+$", message = "표지 이미지 형식이 올바르지 않습니다.")
        String coverImageUrl) {}