package pl.visuals;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

import java.util.Locale;

public class TargetHudRenderer {
    public static final int W = 120;
    public static final int H = 36;

    public static void draw(DrawContext ctx, TextRenderer tr, int x, int y, float scale,
                            VisualsConfig.TargetHud c, String name,
                            float health, float maxHealth, float absorption, int armor) {
        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(scale, scale, 1f);

        int bg = VisualsConfig.argb(c.backgroundColor, c.backgroundAlpha, 0);
        int text = 0xFF000000 | VisualsConfig.rgb(c.textColor, 0xFFFFFF);

        ctx.fill(0, 0, W, H, bg);

        if (c.showName) {
            ctx.drawText(tr, name, 5, 4, text, true);
        }

        float frac = maxHealth <= 0 ? 0 : Math.max(0f, Math.min(1f, health / maxHealth));
        int barX = 5, barY = 16, barW = W - 10, barH = 6;
        ctx.fill(barX, barY, barX + barW, barY + barH, 0xFF202020);
        int barRgb = c.gradientBar
                ? VisualsConfig.hsvToRgb(frac * 0.33f, 1f, 1f)
                : VisualsConfig.rgb(c.barColor, 0x55FF55);
        int fillW = Math.round(barW * frac);
        if (fillW > 0) ctx.fill(barX, barY, barX + fillW, barY + barH, 0xFF000000 | barRgb);

        if (c.showHealthText) {
            String hp = String.format(Locale.ROOT, "%.1f / %.0f", health, maxHealth);
            if (absorption > 0) hp += " +" + Math.round(absorption);
            ctx.drawText(tr, hp, 5, 25, text, true);
        }
        if (c.showArmor) {
            String ar = "Armor " + armor;
            ctx.drawText(tr, ar, W - 5 - tr.getWidth(ar), 25, text, true);
        }
        m.pop();
    }
}
