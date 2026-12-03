package com.example.qe.core;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The capabilities a team project has switched on.
 *
 * <p>Teams list the modules they use in {@code stc.modules}, for example
 * {@code stc.modules=api,telemetry}. Using a capability that is not listed fails
 * fast with a message that says how to enable it, so a project never pulls in or
 * runs a capability by accident.
 */
public final class Modules {
    public static final String API = "api";
    public static final String UI = "ui";
    public static final String ACCESSIBILITY = "a11y";
    public static final String TELEMETRY = "telemetry";

    public static final Set<String> KNOWN = Set.of(API, UI, ACCESSIBILITY, TELEMETRY);

    private final Set<String> enabled;

    public Modules(Set<String> enabled) {
        for (String module : enabled) {
            if (!KNOWN.contains(module)) {
                throw new IllegalArgumentException(
                        "Unknown module '" + module + "' in stc.modules. Known modules: " + KNOWN);
            }
        }
        this.enabled = Collections.unmodifiableSet(new LinkedHashSet<>(enabled));
    }

    public static Modules fromConfig() {
        return parse(CoreConfig.get().value("stc.modules", ""));
    }

    public static Modules parse(String list) {
        Set<String> names = Arrays.stream(list.split(","))
                .map(name -> name.trim().toLowerCase(Locale.ROOT))
                .filter(name -> !name.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
        return new Modules(names);
    }

    public boolean isEnabled(String module) {
        return enabled.contains(module);
    }

    public void require(String module) {
        if (!isEnabled(module)) {
            throw new ModuleNotEnabledException(module);
        }
    }

    public Set<String> enabled() {
        return enabled;
    }
}
