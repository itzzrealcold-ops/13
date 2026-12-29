package de.coldessential;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** Nur Animationen auf durchsichtigem Fenster */
public class Backgrounds {
    public static final String[] NAMES = {"Ohne", "Sakura", "Silvester", "Schnee", "Sterne", "Aurora", "Galaxie", "Regen", "Glühwürmchen", "Unterwasser", "Herzen", "Konfetti", "Himmelslaternen", "Gewitter", "Warp", "Herbstlaub", "Datenregen"};

    public static void window(DrawContext c, int width, int height, int theme) {
        int l = 8, t = 4, w = width - 16, h = height - 8;
        c.fill(l - 1, t - 1, l + w + 1, t, 0xC07FD4FF);
        c.fill(l - 1, t + h, l + w + 1, t + h + 1, 0xC07FD4FF);
        c.fill(l - 1, t, l, t + h, 0xC07FD4FF);
        c.fill(l + w, t, l + w + 1, t + h, 0xC07FD4FF);
        c.fill(l, t, l + w, t + h, 0x50080C14);
        c.enableScissor(l, t, l + w, t + h);
        c.getMatrices().pushMatrix();
        c.getMatrices().translate((float) l, (float) t);
        draw(c, w, h, theme, System.currentTimeMillis() % 1_000_000 / 1000.0);
        c.getMatrices().popMatrix();
        c.disableScissor();
    }

    private static Identifier tex(String name) {
        return Identifier.of("coldessential", "textures/" + name + ".png");
    }

    // Weiches Bild um den Mittelpunkt, gedreht und flach gedrückt
    private static void sprite(DrawContext c, String name, int x, int y, int size, float squash, float angle, int color) {
        var m = c.getMatrices();
        m.pushMatrix();
        m.translate((float) x, (float) y);
        m.scale(1f, squash);
        m.rotate(angle);
        c.drawTexture(RenderPipelines.GUI_TEXTURED, tex(name), -size / 2, -size / 2, 0f, 0f, size, size, size, size, color);
        m.popMatrix();
    }

    private static int rnd(int i, int max) {
        return Math.floorMod((i * 0x9E3779B9) >>> 7, Math.max(1, max));
    }

    private static int a(double alpha, int rgb) {
        return ((int) Math.max(0, Math.min(255, alpha)) << 24) | rgb;
    }

    // Weicher runder Punkt mit Leuchtrand
    private static void dot(DrawContext c, int x, int y, int r, int rgb, int alpha) {
        c.fill(x - r - 1, y - r + 1, x + r + 1, y + r - 1, a(alpha / 5.0, rgb));
        c.fill(x - r + 1, y - r - 1, x + r - 1, y + r + 1, a(alpha / 5.0, rgb));
        c.fill(x - r, y - r + 1, x + r, y + r - 1, a(alpha * 0.6, rgb));
        c.fill(x - r + 1, y - r, x + r - 1, y + r, a(alpha, rgb));
    }

    private static void draw(DrawContext c, int w, int h, int theme, double t) {
        switch (theme) {
            case 1 -> {
                for (int i = 0; i < 55; i++) {
                    int z = 1 + i % 3, y = (int) ((rnd(i, h) + t * (9 + z * 9)) % (h + 30)) - 15;
                    int x = (int) ((rnd(i + 99, w) + t * z * 8 + Math.sin(t * 1.3 + i) * 12) % w);
                    float flip = 0.3f + 0.7f * (float) Math.abs(Math.sin(t * 1.8 + i));
                    sprite(c, "petal", x, y, 4 + z * 3, flip, (float) (t * (0.4 + i % 4 * 0.2) + i), a(100 + z * 50, 0xFFFFFF));
                }
            }
            case 2 -> {
                int[] col = {0xFF6666, 0xFFC0F0, 0x66FFAA, 0x66CCFF, 0xCC88FF};
                for (int i = 0; i < 6; i++) {
                    double p = (t * 0.3 + i * 0.41) % 1.0;
                    int x = 30 + rnd(i * 31 + 5, w - 60), peak = 30 + rnd(i, h / 3);
                    if (p < 0.45) {
                        double q = 1 - p / 0.45;
                        int y = peak + (int) ((h - peak) * q * q);
                        for (int k = 0; k < 14; k++) c.fill(x, y + k * 2, x + 1, y + k * 2 + 2, a(255 - k * 18, 0xFFD090));
                    } else {
                        double e = (p - 0.45) / 0.55, g = 1 - Math.pow(1 - e, 3);
                        sprite(c, "glow", x, peak, 120, 1f, 0, a(90 * (1 - e), col[i % 5]));
                        for (int k = 0; k < 60; k++) {
                            double an = k * 0.1047, r = g * (30 + rnd(k + i * 60, 40));
                            for (int tail = 0; tail < 4; tail++) {
                                double s = r * (1 - tail * 0.07);
                                int px = x + (int) (Math.cos(an) * s), py = peak + (int) (Math.sin(an) * s + e * e * 35);
                                c.fill(px, py, px + 1, py + 1, a(255 * (1 - e) / (tail + 1), col[i % 5]));
                            }
                        }
                    }
                }
            }
            case 3 -> {
                for (int i = 0; i < 120; i++) {
                    int z = 1 + (i % 11 == 0 ? 2 : i % 4 == 0 ? 1 : 0);
                    int y = (int) ((rnd(i, h) + t * (9 + z * 11)) % (h + 16)) - 8;
                    int x = rnd(i + 99, w) + (int) (Math.sin(t * 0.7 + i) * 9);
                    sprite(c, z == 3 ? "flake" : "glow", x, y, z == 3 ? 11 : 2 + z * 2, 1f, z == 3 ? (float) (t * 0.5 + i) : 0, a(110 + z * 48, 0xFFFFFF));
                }
            }
            case 4 -> {
                for (int i = 0; i < 80; i++)
                    sprite(c, i % 9 == 0 ? "star" : "glow", rnd(i + 7, w), rnd(i + 333, h), i % 9 == 0 ? 14 : 3 + i % 3, 1f, 0,
                            a(140 + 110 * Math.sin(t * (1 + i % 3) + i), 0xE8F0FF));
            }
            case 5 -> {
                int[] col = {0x40FFB0, 0x40C8FF, 0xA060FF};
                for (int i = 0; i < 3; i++) {
                    int x = -40 + (int) (Math.sin(t * 0.25 + i * 2) * 36), y = 4 + i * 34 + (int) (Math.sin(t * 0.4 + i) * 8);
                    c.drawTexture(RenderPipelines.GUI_TEXTURED, tex("aurora"), x, y, 0f, 0f, w + 80, 140, w + 80, 140, a(190, col[i]));
                }
            }
            case 6 -> {
                sprite(c, "galaxy", w / 2, h / 2, 250, 0.62f, (float) (t * 0.08), 0xE0FFFFFF);
            }
            case 7 -> {
                for (int i = 0; i < 160; i++) {
                    int z = 1 + i % 3, y = (int) ((rnd(i, h) + t * (120 + z * 50)) % h), x = rnd(i + 99, w);
                    c.fillGradient(x, y, x + 1, y + 4 + z * 3, 0x00A0C8FF, a(60 + z * 40, 0xC8E0FF));
                }
            }
            case 8 -> {
                for (int i = 0; i < 36; i++) {
                    int x = rnd(i, w) + (int) (Math.sin(t * 0.7 + i) * 18), y = rnd(i + 77, h) + (int) (Math.cos(t * 0.5 + i * 2) * 12);
                    double p = 0.5 + 0.5 * Math.sin(t * 2 + i);
                    sprite(c, "glow", x, y, 14, 1f, 0, a(110 * p, 0xA8FF60));
                    sprite(c, "glow", x, y, 4, 1f, 0, a(120 + 135 * p, 0xF0FFC0));
                }
            }
            case 9 -> {
                for (int i = 0; i < 40; i++) {
                    int r = 4 + i % 5 * 3, y = h + 10 - (int) ((rnd(i, h) + t * (14 + r)) % (h + 20));
                    sprite(c, "bubble", rnd(i + 5, w) + (int) (Math.sin(t + i) * 5), y, r, 1f, 0, 0xD0D0F4FF);
                }
            }
            case 10 -> {
                for (int i = 0; i < 30; i++) {
                    int s = 2 + i % 3, y = h + 12 - (int) ((rnd(i, h) + t * (12 + s * 5)) % (h + 24));
                    int x = rnd(i + 5, w) + (int) (Math.sin(t + i) * 7), col = a(120 + s * 30, i % 2 == 0 ? 0xFF5C8A : 0xFFA0C0);
                    c.fill(x - s * 2, y, x, y + s, col);
                    c.fill(x + 1, y, x + 1 + s * 2, y + s, col);
                    for (int k = 0; k <= s * 2; k++) c.fill(x - s * 2 + k, y + s + k, x + 1 + s * 2 - k, y + s + k + 1, col);
                }
            }
            case 11 -> {
                int[] col = {0xFF5060, 0xFFD040, 0x40E080, 0x40B0FF, 0xC070FF};
                for (int i = 0; i < 100; i++) {
                    int y = (int) ((rnd(i, h) + t * (25 + i % 40)) % (h + 8)) - 4, x = rnd(i + 99, w) + (int) (Math.sin(t * 2 + i) * 8);
                    c.fill(x, y, x + 1 + (int) (Math.abs(Math.sin(t * 4 + i)) * 3), y + 3, a(220, col[i % 5]));
                }
            }
            case 12 -> {
                for (int i = 0; i < 22; i++) {
                    int z = 1 + i % 3, y = h + 20 - (int) ((rnd(i, h) + t * (6 + z * 4)) % (h + 40));
                    int x = rnd(i + 5, w) + (int) (Math.sin(t * 0.5 + i) * 10);
                    sprite(c, "glow", x, y + z * 3, z * 16, 1f, 0, a(120, 0xFF9030));
                    c.fill(x - z * 2, y, x + z * 2, y + z * 6, a(120 + z * 40, 0xFFB050));
                    c.fill(x - z, y + z * 2, x + z, y + z * 5, a(220, 0xFFF0B0));
                }
            }
            case 13 -> {
                for (int i = 0; i < 100; i++) {
                    int y = (int) ((rnd(i, h) + t * (180 + i % 60)) % h), x = rnd(i + 99, w);
                    c.fillGradient(x, y, x + 1, y + 9, 0x00A0C8FF, 0x90C8E0FF);
                }
                double p = t % 3.5;
                if (p < 0.35) {
                    int x = rnd((int) (t / 3.5), w), seed = (int) (t / 3.5);
                    c.fill(0, 0, w, h, a(50 * (1 - p / 0.35), 0xE0E8FF));
                    for (int y = 0; y < h * 2 / 3; y += 6) {
                        x += rnd(seed * 100 + y, 13) - 6;
                        c.fill(x - 1, y, x + 2, y + 7, 0x6090B0FF);
                        c.fill(x, y, x + 1, y + 7, 0xFFFFFFFF);
                    }
                }
            }
            case 14 -> {
                for (int i = 0; i < 160; i++) {
                    double an = rnd(i, 6283) / 1000.0, p = (t * (0.25 + i % 7 * 0.04) + i * 0.013) % 1.0, r = p * p * w * 0.65;
                    for (int k = 0; k < 6; k++) {
                        double rr = r * (1 - k * 0.025);
                        int x = w / 2 + (int) (Math.cos(an) * rr), y = h / 2 + (int) (Math.sin(an) * rr);
                        c.fill(x, y, x + 1, y + 1, a(255 * p / (1 + k * 0.6), 0xD0E4FF));
                    }
                }
            }
            case 15 -> {
                int[] col = {0xD8601C, 0xC03818, 0xE8A020, 0x8A4A18};
                for (int i = 0; i < 45; i++) {
                    int z = 1 + i % 3, y = (int) ((rnd(i, h) + t * (12 + z * 8)) % (h + 30)) - 15;
                    int x = (int) ((rnd(i + 99, w) + t * z * 9 + Math.sin(t + i) * 18) % w);
                    float flip = 0.25f + 0.75f * (float) Math.abs(Math.sin(t * 1.6 + i));
                    sprite(c, "petal", x, y, 6 + z * 4, flip, (float) (t * (0.6 + i % 3 * 0.3) + i), a(120 + z * 45, col[i % 4]));
                }
            }
            case 16 -> {
                for (int i = 0; i < w / 9; i++) {
                    int head = (int) ((rnd(i, h * 2) + t * (30 + rnd(i + 7, 50))) % (h * 2));
                    for (int k = 0; k < 14; k++)
                        c.drawText(net.minecraft.client.MinecraftClient.getInstance().textRenderer,
                                String.valueOf(rnd(i * 31 + (head / 9 - k) + (int) (t * 3), 10)), i * 9, head / 9 * 9 - k * 9,
                                a(230 - k * 16, k == 0 ? 0xE0FFE8 : 0x30E070), false);
                }
            }
            default -> { }
        }
    }
}
