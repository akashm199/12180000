package io.github.akashm199.shayaribanner.service;

import io.github.akashm199.shayaribanner.api.BannerRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BannerImageServiceTest {

    @TempDir
    Path outputDirectory;

    @Test
    void createsPortraitPngInConfiguredDirectory() throws Exception {
        BannerImageService service = new BannerImageService(outputDirectory);
        BannerRequest request = new BannerRequest(
                "Khamoshi",
                List.of("Kuch baatein khamoshi mein bhi kahi jaati hain",
                        "Dil ki dhadkan sunne wale samajh jaate hain"),
                "midnight"
        );

        GeneratedBanner banner = service.generateAndSave(request);

        Path savedFile = outputDirectory.resolve(banner.fileName());
        assertTrue(Files.exists(savedFile));
        assertTrue(banner.fileName().startsWith("khamoshi-"));
        var image = ImageIO.read(new ByteArrayInputStream(Files.readAllBytes(savedFile)));
        assertEquals(1080, image.getWidth());
        assertEquals(1920, image.getHeight());
        assertTrue(Files.size(savedFile) > 0);
    }
}
