package com.aivle.bookapp.domain;

import com.aivle.bookapp.global.entity.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.Objects;

@Entity
@Table(name = "books")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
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

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;


    public Book(String title, String author , String content , String coverImageUrl , User user){
        this.title = title;
        this.author = author;
        this.content = content;
        this.coverImageUrl = coverImageUrl;
        this.user = user;
    }

    public void update(String title, String author, String content, String coverImageUrl) {
        if (title != null) this.title = title;
        if (author != null) this.author = author;
        if (content != null) this.content = content;
        if (coverImageUrl != null) this.coverImageUrl = coverImageUrl;
    }

    public boolean isEditableBy(User loginUser) {
        if (loginUser.getRole() == Role.ADMIN) {
            return true;                                   // 관리자는 전부 가능
        }
        return user != null                                // 등록자 없는 책은 관리자만
                && Objects.equals(user.getId(), loginUser.getId());   // 본인 책인가
    }
}

