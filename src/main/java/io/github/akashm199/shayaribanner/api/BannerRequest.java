package io.github.akashm199.shayaribanner.api;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BannerRequest(
        @NotBlank @Size(max = 60) String title,
        @NotNull @Size(min = 2, max = 4) List<@NotBlank @Size(max = 140) String> lines,
        @Pattern(regexp = "midnight|sunset|rose|forest") String theme
) {
    @AssertTrue(message = "Shayari must contain exactly 2 or 4 lines")
    public boolean isSupportedLineCount() {
        return lines != null && (lines.size() == 2 || lines.size() == 4);
    }
}
