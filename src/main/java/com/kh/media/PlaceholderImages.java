package com.kh.media;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.imageio.ImageIO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import edumgt.common.util.UploadPaths;

/**
 * The course/book images referenced by the seed data only exist on the old production server.
 * At startup, any referenced image missing from the upload folder is generated (gradient + title),
 * under the same file name, so lists and detail screens show a real picture. Existing files are never touched.
 */
@Component
public class PlaceholderImages {

    private static final Logger log = LoggerFactory.getLogger(PlaceholderImages.class);

    /** Gradient pairs, picked by title hash so each item keeps its own look. */
    private static final Color[][] PALETTES = {
            { new Color(0x4f46e5), new Color(0x06b6d4) },
            { new Color(0x7c3aed), new Color(0xec4899) },
            { new Color(0x0ea5e9), new Color(0x22c55e) },
            { new Color(0xf97316), new Color(0xeab308) },
            { new Color(0x0f766e), new Color(0x2563eb) },
            { new Color(0xbe123c), new Color(0x7c3aed) },
    };

    private final JdbcTemplate jdbc;

    public PlaceholderImages(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void generateMissing() {
        int made = 0;
        made += generate("SELECT lecname AS title, lecimg_R AS img FROM wiz_lecture", "data/lecimg", 800, 500, "강좌");
        made += generate("SELECT prdname AS title, prdimg_R AS img FROM wiz_product "
                + "UNION ALL SELECT prdname, prdimg_G FROM wiz_product", "data/prdimg", 600, 800, "교재");
        if (made > 0) {
            log.info("Generated {} placeholder images for course/book records whose files are missing", made);
        }
    }

    private int generate(String sql, String folder, int width, int height, String kind) {
        List<Map<String, Object>> rows;
        try {
            rows = jdbc.queryForList(sql);
        } catch (Exception e) {
            log.warn("Placeholder images skipped for {}: {}", folder, e.getMessage());
            return 0;
        }
        File dir = new File(UploadPaths.adminDir(), folder);
        dir.mkdirs();
        int made = 0;
        for (Map<String, Object> row : rows) {
            String img = row.get("img") == null ? "" : row.get("img").toString().trim();
            String format = formatOf(img);
            if (format == null || img.contains("/") || img.contains("\\")) {
                continue;
            }
            File target = new File(dir, img);
            if (target.exists()) {
                continue;
            }
            String title = row.get("title") == null ? kind : row.get("title").toString();
            try {
                ImageIO.write(draw(title, kind, width, height), format, target);
                made++;
            } catch (IOException | RuntimeException e) {
                log.warn("Could not generate placeholder {}: {}", target, e.getMessage());
            }
        }
        return made;
    }

    private static String formatOf(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            return "jpg";
        }
        return lower.endsWith(".png") ? "png" : null;
    }

    static BufferedImage draw(String title, String kind, int w, int h) {
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color[] p = PALETTES[Math.floorMod(title.hashCode(), PALETTES.length)];
            g.setPaint(new GradientPaint(0, 0, p[0], w, h, p[1]));
            g.fillRect(0, 0, w, h);

            // soft decorative circles
            g.setColor(new Color(255, 255, 255, 28));
            g.fillOval(w - h / 2, -h / 4, h, h);
            g.fillOval(-h / 3, h - h / 3, (int) (h * 0.7), (int) (h * 0.7));

            int pad = Math.round(w * 0.08f);
            // kind badge
            Font badgeFont = new Font("NanumGothic", Font.BOLD, Math.max(14, w / 32));
            g.setFont(badgeFont);
            FontMetrics bm = g.getFontMetrics();
            int bw = bm.stringWidth(kind) + 24;
            int bh = bm.getHeight() + 8;
            g.setColor(new Color(255, 255, 255, 60));
            g.fill(new RoundRectangle2D.Float(pad, pad, bw, bh, bh, bh));
            g.setColor(Color.WHITE);
            g.drawString(kind, pad + 12, pad + 4 + bm.getAscent());

            // title, wrapped
            Font titleFont = new Font("NanumGothic", Font.BOLD, Math.max(24, w / 14));
            g.setFont(titleFont);
            FontMetrics tm = g.getFontMetrics();
            List<String> lines = wrap(title, tm, w - pad * 2, 3);
            int lineH = (int) (tm.getHeight() * 1.05);
            int y = h - pad - lineH * lines.size() + tm.getAscent();
            for (String line : lines) {
                g.drawString(line, pad, y);
                y += lineH;
            }

            // brand
            Font brandFont = new Font("NanumGothic", Font.BOLD, Math.max(12, w / 40));
            g.setFont(brandFont);
            g.setColor(new Color(255, 255, 255, 190));
            String brand = "AI LMS";
            g.drawString(brand, w - pad - g.getFontMetrics().stringWidth(brand), pad + g.getFontMetrics().getAscent());
        } finally {
            g.dispose();
        }
        return image;
    }

    private static List<String> wrap(String text, FontMetrics fm, int maxWidth, int maxLines) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.trim().split("\\s+")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (fm.stringWidth(candidate) <= maxWidth || line.length() == 0) {
                line.setLength(0);
                line.append(candidate);
            } else {
                lines.add(line.toString());
                line.setLength(0);
                line.append(word);
            }
        }
        if (line.length() > 0) {
            lines.add(line.toString());
        }
        if (lines.size() > maxLines) {
            List<String> cut = new ArrayList<>(lines.subList(0, maxLines));
            cut.set(maxLines - 1, cut.get(maxLines - 1) + "…");
            return cut;
        }
        return lines;
    }
}
