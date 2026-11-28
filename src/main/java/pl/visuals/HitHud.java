package pl.visuals;

import net.minecraft.client.gui.DrawContext;

public class HitHud {
    public static void render(DrawContext ctx) {
        VisualsConfig cfg = VisualsConfig.get();
        if (!cfg.enabled) return;

        long elapsed = System.currentTimeMillis() - HitEffects.lastHitMs;
        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();

        // --- flash ekranu ---
        VisualsConfig.ScreenFlash f = cfg.screenFlash;
        if (f.enabled && elapsed < f.durationMs) {
            float p = elapsed / (float) f.durationMs;
            int a = (int) (f.alpha * (1f - p) * (1f - p));
            if (a > 0) {
                ctx.fill(0, 0, w, h, VisualsConfig.argb(f.color, a, 0xFF0000));
            }
        }

        // --- hitmarker (animowany: rozjezdza sie i zanika) ---
        VisualsConfig.HitMarker m = cfg.hitMarker;
        if (m.enabled && elapsed < m.durationMs) {
            float p = elapsed / (float) m.durationMs;
            int a = (int) (m.alpha * (1f - p));
            if (a <= 0) return;
            int color = VisualsConfig.argb(m.color, a, 0xFFFFFF);
            int cx = w / 2;
            int cy = h / 2;
            int gap = m.gap + Math.round(m.expand * p);
            int t = Math.max(1, m.thickness);
            int[][] dirs = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
            for (int[] d : dirs) {
                for (int i = 0; i < m.size; i++) {
                    int x = cx + d[0] * (gap + i);
                    int y = cy + d[1] * (gap + i);
                    ctx.fill(x, y, x + t, y + t, color);
                }
            }
        }
    }
}
