package com.mimhus.shared_kernel.infrastructure.helper;

import com.mimhus.shared_kernel.domain.id.ValueId;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class IdMapper {

    private IdMapper() {

    }

    public static <T> List<UUID> toUUIDList (List<? extends ValueId> ids) {
        return ids.stream()
                .map(id -> UUID.fromString(id.value()))
                .collect(Collectors.toList());
    }
}
