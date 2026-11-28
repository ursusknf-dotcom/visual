package pl.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;

public class HitHud {
    private static float spread = 0f;
    private static LivingEntity shown;
    private static float shownHealth;
    private static long lastNs = 0;

    public static void render(DrawContext ctx) {
        VisualsConfig cfg = VisualsConfig.get();
        if (!cfg.enabled) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        long now = System.currentTimeMillis();
        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();

        flash(ctx, cfg.screenFlash.enabled, cfg.screenFlash.color, cfg.screenFlash.alpha,
                cfg.screenFlash.durationMs, now - HitEffects.hitFlashMs, w, h);
        if (cfg.kill.enabled) {
            flash(ctx, cfg.kill.flashEnabled, cfg.kill.flashColor, cfg.kill.flashAlpha,
                    cfg.kill.flashDurationMs, now - HitEffects.killFlashMs, w, h);
        }

        renderCrosshair(ctx, mc, cfg, w, h);

        if (cfg.hitMarker.enabled) {
            String color = HitEffects.markerKill ? cfg.kill.markerColor : cfg.hitMarker.color;
            drawMarker(ctx, w / 2, h / 2, now - HitEffects.lastHitMs, cfg.hitMarker, color);
        }

        renderTarget(ctx, mc, cfg, w, h, now);
        HudModules.render(ctx, mc, cfg, w, h, now);
    }

    private static void flash(DrawContext ctx, boolean on, String color, int alpha, int dur,
                              long elapsed, int w, int h) {
        if (!on || elapsed < 0 || elapsed >= dur) return;
        float p = elapsed / (float) dur;
        int a = (int) (alpha * (1f - p) * (1f - p));
        if (a > 0) ctx.fill(0, 0, w, h, VisualsConfig.argb(color, a, 0xFF0000));
    }

    public static void drawMarker(DrawContext ctx, int cx, int cy, long elapsed,
                                  VisualsConfig.HitMarker m, String colorHex) {
        if (elapsed < 0 || elapsed >= m.durationMs) return;
        float p = elapsed / (float) m.durationMs;
        int a = (int) (m.alpha * (1f - p));
        if (a <= 0) return;
        int color = VisualsConfig.argb(colorHex, a, 0xFFFFFF);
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

    private static void renderCrosshair(DrawContext ctx, MinecraftClient mc, VisualsConfig cfg, int w, int h) {
        VisualsConfig.Crosshair c = cfg.crosshair;
        if (!c.enabled || mc.currentScreen != null || mc.player == null) return;
        if (!mc.options.getPerspective().isFirstPerson()) return;

        float target = 0f;
        if (c.dynamic) {
            double v = mc.player.getVelocity().horizontalLength();
            boolean air = !mc.player.isOnGround();
            target = (float) (c.dynamicAmount * Math.min(1.0, v / 0.2 + (air ? 0.6 : 0.0)));
        }
        spread += (target - spread) * 0.2f;

        boolean onTarget = mc.targetedEntity != null;
        CrosshairRenderer.draw(ctx, w / 2, h / 2, c, spread, onTarget);
    }

    private static void renderTarget(DrawContext ctx, MinecraftClient mc, VisualsConfig cfg,
                                     int w, int h, long now) {
        VisualsConfig.TargetHud c = cfg.targetHud;
        if (!c.enabled || mc.currentScreen != null) return;

        LivingEntity t = null;
        LivingEntity last = HitEffects.lastTarget;
        if (last != null && now - HitEffects.lastTargetMs < c.timeoutMs && last.isAlive()) {
            t = last;
        } else if (c.showOnLook && mc.targetedEntity instanceof LivingEntity le && le.isAlive()) {
            t = le;
        }
        if (t == null) {
            shown = null;
            return;
        }

        long ns = System.nanoTime();
        float dt = lastNs == 0 ? 0f : Math.min(0.1f, (ns - lastNs) / 1_000_000_000f);
        lastNs = ns;

        if (t != shown || !c.animateBar) {
            shown = t;
            shownHealth = t.getHealth();
        } else {
            shownHealth += (t.getHealth() - shownHealth) * Math.min(1f, dt * 10f);
        }

        float scale = Math.max(0.3f, c.scale / 100f);
        int x = Math.round(w * c.xPercent / 100f);
        int y = Math.round(h * c.yPercent / 100f);
        x = Math.max(0, Math.min(x, Math.round(w - TargetHudRenderer.W * scale)));
        y = Math.max(0, Math.min(y, Math.round(h - TargetHudRenderer.H * scale)));

        TargetHudRenderer.draw(ctx, mc.textRenderer, x, y, scale, c,
                t.getName().getString(), shownHealth, t.getMaxHealth(),
                t.getAbsorptionAmount(), t.getArmor());
    }
}
