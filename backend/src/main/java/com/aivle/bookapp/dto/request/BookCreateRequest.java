package com.aivle.bookapp.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BookCreateRequest(
        @NotBlank @Size(max = 50)
        String title,

        @NotBlank @Size(max = 20)
        String author,

        @NotBlank @Size(max = 1000)
        String content,

        String coverImageUrl) {}