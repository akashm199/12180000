package io.github.akashm199.shayaribanner.api;

import io.github.akashm199.shayaribanner.service.BannerImageService;
import io.github.akashm199.shayaribanner.service.GeneratedBanner;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.Duration;

@RestController
@RequestMapping("/api/banner")
public class BannerController {

    private final BannerImageService bannerImageService;

    public BannerController(BannerImageService bannerImageService) {
        this.bannerImageService = bannerImageService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> createBanner(@Valid @RequestBody BannerRequest request) throws IOException {
        GeneratedBanner banner = bannerImageService.generateAndSave(request);

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .cacheControl(CacheControl.maxAge(Duration.ZERO).noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(banner.fileName()).build().toString())
                .header("X-Banner-File-Name", banner.fileName())
                .body(banner.content());
    }
}
