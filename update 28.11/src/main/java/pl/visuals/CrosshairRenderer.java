package pl.visuals;

import net.minecraft.client.gui.DrawContext;

public class CrosshairRenderer {

    public static void draw(DrawContext ctx, int cx, int cy, VisualsConfig.Crosshair c, float spread, boolean onTarget) {
        int a = Math.max(0, Math.min(255, c.alpha));
        int rgb = VisualsConfig.rgb(onTarget && c.colorOnTarget ? c.targetColor : c.color, 0xFFFFFF);
        int col = (a << 24) | rgb;
        int outl = (a << 24) | VisualsConfig.rgb(c.outlineColor, 0);
        int t = Math.max(1, c.thickness);
        int half = t / 2;
        int gap = c.gap + Math.round(spread);
        int size = Math.max(1, c.size);

        int l = cx - half;       // lewa krawedz srodkowego pixela
        int tp = cy - half;      // gorna krawedz
        int r = l + t;
        int b = tp + t;

        String style = c.style == null ? "cross" : c.style;
        for (int pass = 0; pass < 2; pass++) {
            boolean outlinePass = pass == 0;
            if (outlinePass && !c.outline) continue;
            int color = outlinePass ? outl : col;
            int e = outlinePass ? 1 : 0;

            switch (style) {
                case "dot":
                    box(ctx, l, tp, r, b, e, color);
                    break;
                case "circle": {
                    int rad = gap + size;
                    int steps = Math.max(24, rad * 8);
                    for (int i = 0; i < steps; i++) {
                        double ang = i * Math.PI * 2 / steps;
                        int x = cx + (int) Math.round(Math.cos(ang) * rad) - half;
                        int y = cy + (int) Math.round(Math.sin(ang) * rad) - half;
                        box(ctx, x, y, x + t, y + t, e, color);
                    }
                    break;
                }
                case "square": {
                    int rad = gap + size;
                    box(ctx, cx - rad, cy - rad, cx + rad + t, cy - rad + t, e, color);
                    box(ctx, cx - rad, cy + rad, cx + rad + t, cy + rad + t, e, color);
                    box(ctx, cx - rad, cy - rad, cx - rad + t, cy + rad + t, e, color);
                    box(ctx, cx + rad, cy - rad, cx + rad + t, cy + rad + t, e, color);
                    break;
                }
                case "cross_dot":
                    box(ctx, l, tp, r, b, e, color);
                    arms(ctx, l, tp, r, b, gap, size, e, color);
                    break;
                default:
                    arms(ctx, l, tp, r, b, gap, size, e, color);
                    break;
            }
        }
    }

    private static void arms(DrawContext ctx, int l, int tp, int r, int b, int gap, int size, int e, int color) {
        box(ctx, r + gap, tp, r + gap + size, b, e, color);       // prawo
        box(ctx, l - gap - size, tp, l - gap, b, e, color);       // lewo
        box(ctx, l, b + gap, r, b + gap + size, e, color);        // dol
        box(ctx, l, tp - gap - size, r, tp - gap, e, color);      // gora
    }

    private static void box(DrawContext ctx, int x1, int y1, int x2, int y2, int e, int color) {
        ctx.fill(x1 - e, y1 - e, x2 + e, y2 + e, color);
    }
}
