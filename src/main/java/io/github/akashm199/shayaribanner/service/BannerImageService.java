package io.github.akashm199.shayaribanner.service;

import io.github.akashm199.shayaribanner.api.BannerRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class BannerImageService {

    private static final int WIDTH = 1080;
    private static final int HEIGHT = 1920;
    private static final int SIDE_PADDING = 120;
    private final Path outputDirectory;

    public BannerImageService(@Value("${banner.output-directory:./generated-banners}") Path outputDirectory) {
        this.outputDirectory = outputDirectory.toAbsolutePath().normalize();
    }

    public GeneratedBanner generateAndSave(BannerRequest request) throws IOException {
        byte[] content = render(request);
        String fileName = createFileName(request.title());
        Path destination = outputDirectory.resolve(fileName).normalize();
        if (!destination.startsWith(outputDirectory)) {
            throw new IOException("Generated banner path is outside the configured output directory");
        }

        Files.createDirectories(outputDirectory);
        Files.write(destination, content);
        return new GeneratedBanner(fileName, content);
    }

    private byte[] render(BannerRequest request) throws IOException {
        Theme theme = Theme.from(request.theme());
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            graphics.setPaint(new GradientPaint(0, 0, theme.top(), WIDTH, HEIGHT, theme.bottom()));
            graphics.fillRect(0, 0, WIDTH, HEIGHT);

            drawDecorations(graphics, theme);
            drawFrame(graphics, theme);
            drawTitle(graphics, request.title(), theme);
            drawShayari(graphics, request.lines(), theme);
            drawFooter(graphics, theme);
        } finally {
            graphics.dispose();
        }

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, "png", output);
        return output.toByteArray();
    }

    private void drawDecorations(Graphics2D graphics, Theme theme) {
        graphics.setColor(theme.decoration());
        graphics.fillOval(-130, 170, 390, 390);
        graphics.fillOval(850, 1390, 330, 330);
        graphics.setColor(theme.accent());
        graphics.setStroke(new BasicStroke(3f));
        graphics.drawOval(800, 170, 150, 150);
        graphics.drawOval(130, 1510, 90, 90);
    }

    private void drawFrame(Graphics2D graphics, Theme theme) {
        graphics.setColor(theme.frame());
        graphics.setStroke(new BasicStroke(3f));
        graphics.draw(new RoundRectangle2D.Float(48, 48, WIDTH - 96, HEIGHT - 96, 42, 42));
        graphics.setStroke(new BasicStroke(1.5f));
        graphics.draw(new RoundRectangle2D.Float(68, 68, WIDTH - 136, HEIGHT - 136, 34, 34));
    }

    private void drawTitle(Graphics2D graphics, String title, Theme theme) {
        graphics.setColor(theme.accent());
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        drawCentered(graphics, "SHAYARI  /  MOMENTS", 480);

        graphics.setColor(theme.text());
        String displayTitle = title.trim().toUpperCase(Locale.ROOT);
        Font titleFont = fitFont(graphics, displayTitle, Font.SERIF, Font.BOLD, 68, WIDTH - SIDE_PADDING * 2);
        graphics.setFont(titleFont);
        drawCentered(graphics, displayTitle, 590);

        graphics.setColor(theme.accent());
        graphics.setStroke(new BasicStroke(3f));
        graphics.drawLine(420, 635, 660, 635);
    }

    private void drawShayari(Graphics2D graphics, List<String> lines, Theme theme) {
        int panelX = SIDE_PADDING;
        int panelY = 735;
        int panelWidth = WIDTH - SIDE_PADDING * 2;
        int panelHeight = 760;
        graphics.setColor(theme.panel());
        graphics.fillRoundRect(panelX, panelY, panelWidth, panelHeight, 42, 42);
        graphics.setColor(theme.panelBorder());
        graphics.setStroke(new BasicStroke(2f));
        graphics.drawRoundRect(panelX, panelY, panelWidth, panelHeight, 42, 42);

        int maxTextWidth = panelWidth - 100;
        FontRenderContext context = graphics.getFontRenderContext();
        int fontSize = 53;
        List<String> wrapped = wrapLines(lines, new Font(Font.SERIF, Font.PLAIN, fontSize), context, maxTextWidth);
        int lineHeight = 82;
        while (wrapped.size() * lineHeight > panelHeight - 130 && fontSize > 22) {
            fontSize -= 2;
            lineHeight = fontSize + 16;
            wrapped = wrapLines(lines, new Font(Font.SERIF, Font.PLAIN, fontSize), context, maxTextWidth);
        }

        graphics.setFont(new Font(Font.SERIF, Font.PLAIN, fontSize));
        graphics.setColor(theme.text());
        int totalHeight = wrapped.size() * lineHeight;
        int y = panelY + (panelHeight - totalHeight) / 2 + fontSize;
        for (String line : wrapped) {
            drawCentered(graphics, line, y);
            y += lineHeight;
        }
    }

    private List<String> wrapLines(List<String> lines, Font font, FontRenderContext context, int maxWidth) {
        List<String> wrapped = new ArrayList<>();
        for (String sourceLine : lines) {
            StringBuilder current = new StringBuilder();
            for (String word : sourceLine.trim().split("\\s+")) {
                String candidate = current.isEmpty() ? word : current + " " + word;
                if (!current.isEmpty() && font.getStringBounds(candidate, context).getWidth() > maxWidth) {
                    wrapped.add(current.toString());
                    current.setLength(0);
                }
                if (!current.isEmpty()) {
                    current.append(' ');
                }
                current.append(word);
            }
            wrapped.add(current.toString());
            wrapped.add("");
        }
        if (!wrapped.isEmpty()) {
            wrapped.remove(wrapped.size() - 1);
        }
        return wrapped;
    }

    private void drawFooter(Graphics2D graphics, Theme theme) {
        graphics.setColor(theme.accent());
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        drawCentered(graphics, "MADE WITH SHAYARI BANNER STUDIO", 1580);
    }

    private void drawCentered(Graphics2D graphics, String text, int y) {
        int x = (WIDTH - graphics.getFontMetrics().stringWidth(text)) / 2;
        graphics.drawString(text, x, y);
    }

    private Font fitFont(Graphics2D graphics, String text, String family, int style, int initialSize, int maxWidth) {
        int size = initialSize;
        Font font = new Font(family, style, size);
        while (graphics.getFontMetrics(font).stringWidth(text) > maxWidth && size > 28) {
            font = new Font(family, style, --size);
        }
        return font;
    }

    private String createFileName(String title) {
        String slug = Normalizer.normalize(title, Normalizer.Form.NFKD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        if (slug.isBlank()) {
            slug = "shayari";
        }
        if (slug.length() > 40) {
            slug = slug.substring(0, 40).replaceAll("-$", "");
        }
        return slug + "-" + UUID.randomUUID() + ".png";
    }

    private record Theme(Color top, Color bottom, Color text, Color accent, Color decoration,
                         Color panel, Color panelBorder, Color frame) {
        private static Theme from(String value) {
            if (value == null) {
                return midnight();
            }
            return switch (value) {
                case "sunset" -> new Theme(new Color(91, 39, 67), new Color(236, 117, 75),
                        new Color(255, 242, 222), new Color(255, 211, 135),
                        new Color(255, 255, 255, 16), new Color(30, 20, 32, 90),
                        new Color(255, 232, 198, 100), new Color(255, 232, 198, 150));
                case "rose" -> new Theme(new Color(79, 37, 65), new Color(180, 91, 117),
                        new Color(255, 241, 238), new Color(255, 199, 193),
                        new Color(255, 255, 255, 16), new Color(38, 21, 35, 88),
                        new Color(255, 221, 216, 100), new Color(255, 221, 216, 150));
                case "forest" -> new Theme(new Color(24, 58, 52), new Color(74, 112, 82),
                        new Color(240, 246, 220), new Color(215, 222, 157),
                        new Color(255, 255, 255, 14), new Color(10, 28, 27, 90),
                        new Color(220, 232, 189, 95), new Color(220, 232, 189, 145));
                default -> midnight();
            };
        }

        private static Theme midnight() {
            return new Theme(new Color(20, 29, 58), new Color(66, 45, 93),
                    new Color(244, 239, 255), new Color(210, 183, 255),
                    new Color(255, 255, 255, 15), new Color(12, 16, 36, 90),
                    new Color(222, 204, 255, 95), new Color(222, 204, 255, 145));
        }
    }
}
