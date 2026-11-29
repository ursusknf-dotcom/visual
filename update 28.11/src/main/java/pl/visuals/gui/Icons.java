package pl.visuals.gui;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import pl.visuals.RenderUtil;

public class Icons {

    private static void big(DrawContext c, TextRenderer tr, String s, int cx, int cy, float scale, int col) {
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(cx, cy, 0);
        m.scale(scale, scale, 1f);
        c.drawText(tr, s, -tr.getWidth(s) / 2, -4, col, false);
        m.pop();
    }

    private static void dots(DrawContext c, int cx, int cy, int col) {
        c.fill(cx - 10, cy + 2, cx - 8, cy + 4, col);
        c.fill(cx - 4, cy - 6, cx - 1, cy - 3, col);
        c.fill(cx + 2, cy + 3, cx + 4, cy + 5, col);
        c.fill(cx + 6, cy - 4, cx + 9, cy - 1, col);
        c.fill(cx - 1, cy + 6, cx + 1, cy + 8, col);
        c.fill(cx + 9, cy + 5, cx + 11, cy + 7, col);
    }

    public static void draw(DrawContext c, TextRenderer tr, ModuleDef m, int cx, int cy, int col) {
        switch (m.id) {
            case "crosshair" -> {
                c.fill(cx - 1, cy - 12, cx + 1, cy - 5, col);
                c.fill(cx - 1, cy + 5, cx + 1, cy + 12, col);
                c.fill(cx - 12, cy - 1, cx - 5, cy + 1, col);
                c.fill(cx + 5, cy - 1, cx + 12, cy + 1, col);
            }
            case "hitmarker" -> {
                for (int i = 3; i <= 8; i++) {
                    c.fill(cx + i, cy + i, cx + i + 2, cy + i + 2, col);
                    c.fill(cx - i - 2, cy + i, cx - i, cy + i + 2, col);
                    c.fill(cx + i, cy - i - 2, cx + i + 2, cy - i, col);
                    c.fill(cx - i - 2, cy - i - 2, cx - i, cy - i, col);
                }
            }
            case "killeffect" -> {
                for (int i = -8; i <= 8; i++) {
                    c.fill(cx + i, cy + i, cx + i + 2, cy + i + 2, col);
                    c.fill(cx + i, cy - i - 2, cx + i + 2, cy - i, col);
                }
            }
            case "cooldownring" -> RenderUtil.ring(c, cx, cy, 11, 11, 24, 2, col);
            case "combo" -> big(c, tr, "3x", cx, cy, 2f, col);
            case "damage" -> big(c, tr, "-5", cx, cy, 2f, col);
            case "targethud" -> {
                c.fill(cx - 14, cy - 8, cx + 14, cy - 6, col);
                c.fill(cx - 14, cy - 2, cx + 14, cy + 3, 0xFF2B2F3B);
                c.fill(cx - 14, cy - 2, cx + 4, cy + 3, col);
                c.fill(cx - 14, cy + 6, cx - 2, cy + 8, col);
            }
            case "watermark" -> {
                RenderUtil.roundRect(c, cx - 15, cy - 5, 30, 10, 4, 0xFF2B2F3B);
                c.fill(cx - 13, cy - 3, cx - 11, cy + 3, col);
                c.fill(cx - 8, cy - 1, cx + 11, cy + 1, col);
            }
            case "island" -> RenderUtil.roundRect(c, cx - 16, cy - 5, 32, 10, 5, col);
            case "potions" -> {
                c.fill(cx - 2, cy - 11, cx + 2, cy - 4, col);
                c.fill(cx - 5, cy - 4, cx + 5, cy, col);
                RenderUtil.roundRect(c, cx - 8, cy, 16, 11, 4, col);
            }
            case "hitcolor" -> {
                RenderUtil.roundRect(c, cx - 10, cy - 10, 20, 20, 5, col);
                RenderUtil.roundRect(c, cx - 5, cy - 5, 10, 10, 3, 0xFF1A1D26);
            }
            case "screenflash" -> {
                RenderUtil.roundRect(c, cx - 13, cy - 9, 26, 18, 4, col);
                RenderUtil.roundRect(c, cx - 9, cy - 5, 18, 10, 2, 0xFF1A1D26);
            }
            case "hitsounds" -> {
                c.fill(cx - 10, cy - 3, cx - 5, cy + 3, col);
                c.fill(cx - 5, cy - 5, cx - 3, cy + 5, col);
                c.fill(cx - 3, cy - 7, cx - 1, cy + 7, col);
                c.fill(cx + 3, cy - 4, cx + 4, cy + 4, col);
                c.fill(cx + 7, cy - 7, cx + 8, cy + 7, col);
            }
            case "hitparticles", "jumpparticles", "ambient" -> dots(c, cx, cy, col);
            case "targetesp" -> {
                c.fill(cx - 10, cy - 10, cx + 10, cy - 8, col);
                c.fill(cx - 10, cy + 8, cx + 10, cy + 10, col);
                c.fill(cx - 10, cy - 10, cx - 8, cy + 10, col);
                c.fill(cx + 8, cy - 10, cx + 10, cy + 10, col);
                c.fill(cx - 3, cy - 3, cx + 3, cy + 3, col);
            }
            case "fullbright" -> {
                RenderUtil.roundRect(c, cx - 6, cy - 6, 12, 12, 6, col);
                c.fill(cx - 1, cy - 12, cx + 1, cy - 9, col);
                c.fill(cx - 1, cy + 9, cx + 1, cy + 12, col);
                c.fill(cx - 12, cy - 1, cx - 9, cy + 1, col);
                c.fill(cx + 9, cy - 1, cx + 12, cy + 1, col);
            }
            case "hurtcam" -> {
                RenderUtil.roundRect(c, cx - 11, cy - 6, 22, 15, 3, col);
                c.fill(cx - 4, cy - 9, cx + 4, cy - 6, col);
                RenderUtil.roundRect(c, cx - 5, cy - 3, 10, 10, 5, 0xFF1A1D26);
            }
            case "trails" -> {
                c.fill(cx + 8, cy - 2, cx + 12, cy + 2, col);
                c.fill(cx + 1, cy - 1, cx + 4, cy + 2, col);
                c.fill(cx - 5, cy, cx - 3, cy + 2, col);
                c.fill(cx - 10, cy, cx - 9, cy + 1, col);
            }
            case "halo" -> {
                RenderUtil.ring(c, cx, cy - 6, 10, 3.5, 20, 2, col);
                RenderUtil.roundRect(c, cx - 4, cy + 1, 8, 8, 4, col);
            }
            case "jumpcircles" -> {
                RenderUtil.ring(c, cx, cy + 4, 12, 4, 24, 2, col);
                RenderUtil.ring(c, cx, cy + 4, 6, 2, 14, 2, col);
                c.fill(cx - 1, cy - 8, cx + 1, cy - 4, col);
            }
            case "hudstyle" -> {
                RenderUtil.roundRect(c, cx - 11, cy - 8, 9, 9, 3, col);
                RenderUtil.roundRect(c, cx + 2, cy - 8, 9, 9, 3, col);
                RenderUtil.roundRect(c, cx - 11, cy + 3, 22, 6, 3, col);
            }
            case "clickgui" -> {
                RenderUtil.roundRect(c, cx - 10, cy - 10, 9, 9, 2, col);
                RenderUtil.roundRect(c, cx + 1, cy - 10, 9, 9, 2, col);
                RenderUtil.roundRect(c, cx - 10, cy + 1, 9, 9, 2, col);
                RenderUtil.roundRect(c, cx + 1, cy + 1, 9, 9, 2, col);
            }
            case "config" -> {
                c.fill(cx - 11, cy - 7, cx + 11, cy - 5, col);
                c.fill(cx - 11, cy + 5, cx + 11, cy + 7, col);
                RenderUtil.roundRect(c, cx - 6, cy - 9, 5, 6, 2, col);
                RenderUtil.roundRect(c, cx + 3, cy + 3, 5, 6, 2, col);
            }
            default -> big(c, tr, m.name.substring(0, 1), cx, cy, 2f, col);
        }
    }
}
