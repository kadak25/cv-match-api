package com.cvmatch.api.common;

import java.util.UUID;

public final class Uuid {
    private Uuid() {}

    public static UUID newUuid() {
        return UUID.randomUUID();
    }
}
