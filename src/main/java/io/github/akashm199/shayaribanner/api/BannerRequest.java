package io.github.akashm199.shayaribanner.api;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BannerRequest(
        @NotBlank @Size(max = 60) String title,
        @NotNull @Size(min = 2, max = 4) List<String> lines,
        @Pattern(regexp = "midnight|sunset|rose|forest") String theme
) {
    @AssertTrue(message = "Shayari lines must contain 2 or 4 non-blank lines of at most 140 characters")
    public boolean isSupportedLines() {
        return lines != null
                && (lines.size() == 2 || lines.size() == 4)
                && lines.stream().allMatch(line -> line != null && !line.isBlank() && line.length() <= 140);
    }
}
