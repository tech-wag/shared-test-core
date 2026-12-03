package com.example.qe.a11y;

import com.deque.html.axecore.results.Results;
import com.deque.html.axecore.results.Rule;
import com.deque.html.axecore.selenium.AxeBuilder;
import com.example.qe.core.Modules;
import org.openqa.selenium.WebDriver;

import java.util.List;

/**
 * Runs axe-core against the current page and returns WCAG 2.1 Level A and AA
 * violations. Requires the {@code a11y} module.
 */
public final class AccessibilityCheck {
    private static final List<String> WCAG_21_AA = List.of("wcag2a", "wcag2aa", "wcag21a", "wcag21aa");

    private AccessibilityCheck() {
    }

    /** Returns one line per violated rule, for example "label (critical): Form elements must have labels". */
    public static List<String> wcag21aaViolations(WebDriver driver) {
        Modules.fromConfig().require(Modules.ACCESSIBILITY);
        Results results = new AxeBuilder().withTags(WCAG_21_AA).analyze(driver);
        return results.getViolations().stream()
                .map(AccessibilityCheck::describe)
                .toList();
    }

    private static String describe(Rule rule) {
        return rule.getId() + " (" + rule.getImpact() + "): " + rule.getHelp();
    }
}
