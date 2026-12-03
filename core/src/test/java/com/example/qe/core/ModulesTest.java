package com.example.qe.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModulesTest {
    @Test
    void parsesCommaSeparatedListIgnoringCaseAndSpaces() {
        Modules modules = Modules.parse(" API, telemetry ,");
        assertTrue(modules.isEnabled(Modules.API));
        assertTrue(modules.isEnabled(Modules.TELEMETRY));
        assertFalse(modules.isEnabled(Modules.UI));
        assertEquals(2, modules.enabled().size());
    }

    @Test
    void requireFailsWithGuidanceWhenModuleIsNotEnabled() {
        Modules modules = Modules.parse("api");
        assertDoesNotThrow(() -> modules.require(Modules.API));
        ModuleNotEnabledException exception =
                assertThrows(ModuleNotEnabledException.class, () -> modules.require(Modules.UI));
        assertTrue(exception.getMessage().contains("stc.modules"));
    }

    @Test
    void rejectsUnknownModuleNames() {
        assertThrows(IllegalArgumentException.class, () -> Modules.parse("api,mainframe-typo"));
    }

    @Test
    void emptyListEnablesNothing() {
        assertTrue(Modules.parse("").enabled().isEmpty());
    }
}
