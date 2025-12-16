package com.mimhus.order_module.domain.model;

import com.mimhus.order_module.domain.enums.PosterType;
import com.mimhus.shared_kernel.domain.id.UserId;
import lombok.Getter;

import java.util.Objects;

@Getter
public class Poster {
    private final UserId posterId;
    private final PosterType type;
    private final String name;

    private Poster(UserId posterId, PosterType type, String name) {
        if (posterId == null) {
            throw new IllegalArgumentException("PosterId cannot be null");
        }
        if (type == null) {
            throw new IllegalArgumentException("PosterType cannot be null");
        }
        this.posterId = posterId;
        this.type = type;
        this.name = name;
    }

    public static Poster of(UserId posterId, PosterType type, String name) {
        return new Poster(posterId, type, name);
    }

    public boolean isTypeStudent() {
        return type == PosterType.STUDENT;
    }

    public boolean isTypeCompany() {
        return type == PosterType.COMPANY;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Poster poster)) return false;
        return Objects.equals(posterId, poster.posterId) &&
               type == poster.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(posterId, type);
    }
}