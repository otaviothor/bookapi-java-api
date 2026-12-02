package com.bookapi.main.dto.comment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Validated input for a comment on a shelf entry. */
@NoArgsConstructor
@Getter
@Setter
public class CommentCreateDto {

    @NotNull
    private Long userBookId;

    @NotBlank
    private String content;
}
