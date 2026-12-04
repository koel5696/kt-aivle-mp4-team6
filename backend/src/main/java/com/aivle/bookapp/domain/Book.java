package com.aivle.bookapp.domain;

import com.aivle.bookapp.global.entity.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "books")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Book extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    @NotBlank(message = "제목은 필수입니다.")
    private String title;

    @Column(nullable = false, length = 20)
    @NotBlank(message = "저자는 필수입니다.")
    private String author;

    @Column(nullable = false, length = 1000)
    @NotBlank(message = "내용은 필수입니다.")
    private String content;

    @Column(name = "cover_image_url", columnDefinition = "TEXT")
    private String coverImageUrl;
}