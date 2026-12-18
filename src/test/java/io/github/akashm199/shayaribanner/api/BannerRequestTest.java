package io.github.akashm199.shayaribanner.api;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BannerRequestTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void rejectsBlankAndOverlongLines() {
        BannerRequest blankLine = new BannerRequest("Khamoshi", List.of(" ", "Valid line"), "midnight");
        assertFalse(validator.validate(blankLine).isEmpty());

        BannerRequest overlongLine = new BannerRequest("Khamoshi", List.of("a".repeat(141), "Valid line"), "midnight");
        assertFalse(validator.validate(overlongLine).isEmpty());
    }

    @Test
    void acceptsTwoNonBlankLinesWithinLimit() {
        BannerRequest request = new BannerRequest("Khamoshi", List.of("First line", "Second line"), "midnight");
        assertTrue(validator.validate(request).isEmpty());
    }
}
