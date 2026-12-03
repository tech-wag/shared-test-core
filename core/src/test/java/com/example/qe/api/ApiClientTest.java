package com.example.qe.api;

import com.example.qe.core.ModuleNotEnabledException;
import com.example.qe.core.Modules;
import org.junit.jupiter.api.Test;

import java.net.URI;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ApiClientTest {
    @Test
    void requiresTheApiModule() {
        URI base = URI.create("http://127.0.0.1:1");
        assertThrows(ModuleNotEnabledException.class, () -> new ApiClient(base, Modules.parse("ui")));
        assertDoesNotThrow(() -> new ApiClient(base, Modules.parse("api")));
    }
}
