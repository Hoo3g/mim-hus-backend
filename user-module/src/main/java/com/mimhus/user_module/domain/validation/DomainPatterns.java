package com.mimhus.user_module.domain.validation;

import java.util.regex.Pattern;

public final class DomainPatterns {

    private DomainPatterns() {}

    public static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    public static final Pattern PHONE_PATTERN = Pattern.compile(
        "^(0|\\+84)(3|5|7|8|9)[0-9]{8}$"
    );
}
