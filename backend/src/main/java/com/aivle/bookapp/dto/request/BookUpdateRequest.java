package com.aivle.bookapp.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 도서 부분 수정 요청. null이면 해당 필드는 바꾸지 않는다.
 * 빈 문자열·공백만 있는 값은 막는다 (@Pattern은 null을 통과시킴).
 */
public record BookUpdateRequest(
    @Pattern(regexp = "(?s).*\\S.*", message = "제목은 비울 수 없습니다.")
    @Size(max = 50)
    String title,

    @Pattern(regexp = "(?s).*\\S.*", message = "저자는 비울 수 없습니다.")
    @Size(max = 20)
    String author,

    @Pattern(regexp = "(?s).*\\S.*", message = "내용은 비울 수 없습니다.")
    @Size(max = 1000)
    String content,

    @Size(max = 2_000_000)
    @Pattern(regexp = "^$|^data:image/(png|jpeg|webp);base64,[A-Za-z0-9+/=]+$", message = "표지 이미지 형식이 올바르지 않습니다.")
    String coverImageUrl
) {}
