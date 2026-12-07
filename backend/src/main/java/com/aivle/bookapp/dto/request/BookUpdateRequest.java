package com.aivle.bookapp.dto.request;


import jakarta.validation.constraints.Size;

public record BookUpdateRequest(          // 부분 수정이라 @NotBlank 없음
    @Size(max = 50)
    String title,

    @Size(max = 20)
    String author,

    @Size(max = 1000)
    String content,

    String coverImageUrl
) {}