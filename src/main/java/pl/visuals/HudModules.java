package pl.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import pl.visuals.gui.VisualsScreen;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

public class HudModules {
    private static class Popup {
        long start;
        float value;
        int dx;
    }

    private static final List<Popup> popups = new ArrayList<>();
    private static float islandW = 60f;
    private static long lastNs = 0;

    public static void addDamage(float v) {
        Popup p = new Popup();
        p.start = System.currentTimeMillis();
        p.value = v;
        p.dx = (int) ((Math.random() - 0.5) * 44);
        popups.add(p);
        if (popups.size() > 12) popups.remove(0);
    }

    private static void panel(DrawContext ctx, int x, int y, int w, int h) {
        int bg = VisualsConfig.argb("#000000", VisualsConfig.hudBgAlpha(), 0);
        RenderUtil.roundRect(ctx, x, y, w, h, VisualsConfig.hudRadius(), bg);
    }

    public static void render(DrawContext ctx, MinecraftClient mc, VisualsConfig cfg, int w, int h, long now) {
        if (mc.currentScreen instanceof VisualsScreen) return;
        TextRenderer tr = mc.textRenderer;

        long ns = System.nanoTime();
        float dt = lastNs == 0 ? 0f : Math.min(0.1f, (ns - lastNs) / 1_000_000_000f);
        lastNs = ns;
        int accent = 0xFF000000 | VisualsConfig.hudAccent();

        // watermark
        VisualsConfig.Watermark wm = cfg.watermark;
        if (wm.enabled) {
            String t = wm.text;
            if (wm.showFps) t += "  " + mc.getCurrentFps() + " FPS";
            int tw = tr.getWidth(t);
            int px = Math.max(0, Math.min(w * wm.xPercent / 100, w - tw - 14));
            int py = Math.max(0, Math.min(h * wm.yPercent / 100, h - 14));
            panel(ctx, px, py, tw + 14, 14);
            ctx.fill(px + 1, py + 3, px + 3, py + 11, accent);
            ctx.drawText(tr, t, px + 7, py + 3, 0xFFFFFFFF, true);
        }

        // dynamic island
        VisualsConfig.Island isl = cfg.island;
        if (isl.enabled) {
            boolean comboActive = HitEffects.combo > 0 && now - HitEffects.comboMs < cfg.combo.timeoutMs;
            LivingEntity t = HitEffects.lastTarget;
            String text;
            int color = 0xFFFFFFFF;
            if (comboActive) {
                text = "Combo " + HitEffects.combo + "x";
                color = accent;
            } else if (t != null && t.isAlive() && now - HitEffects.lastTargetMs < 3000) {
                text = t.getName().getString() + "  " + Math.round(t.getHealth()) + " HP";
            } else {
                StringBuilder sb = new StringBuilder();
                if (isl.showFps) sb.append(mc.getCurrentFps()).append(" FPS");
                if (isl.showPing) {
                    int ping = -1;
                    if (mc.getNetworkHandler() != null && mc.player != null) {
                        PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                        if (e != null) ping = e.getLatency();
                    }
                    if (sb.length() > 0) sb.append("  |  ");
                    sb.append(ping >= 0 ? ping + " ms" : "-- ms");
                }
                text = sb.length() == 0 ? "Hit Visuals" : sb.toString();
            }
            float target = tr.getWidth(text) + 22;
            islandW += (target - islandW) * Math.min(1f, dt * 12f);
            int iw = Math.round(islandW);
            int ix = (w - iw) / 2;
            RenderUtil.roundRect(ctx, ix, 5, iw, 16, 8, 0xE6000000);
            ctx.drawText(tr, text, (w - tr.getWidth(text)) / 2, 9, color, true);
        }

        // potions
        VisualsConfig.Potions pc = cfg.potions;
        if (pc.enabled && mc.player != null) {
            List<StatusEffectInstance> list = new ArrayList<>(mc.player.getStatusEffects());
            if (!list.isEmpty()) {
                list.sort((a, b) -> Integer.compare(b.getDuration(), a.getDuration()));
                List<String> lines = new ArrayList<>();
                int maxW = 0;
                for (StatusEffectInstance e : list) {
                    String name = e.getEffectType().value().getName().getString();
                    if (e.getAmplifier() > 0) name += " " + (e.getAmplifier() + 1);
                    String dur;
                    if (e.getDuration() < 0) {
                        dur = "inf";
                    } else {
                        int s = e.getDuration() / 20;
                        dur = String.format(Locale.ROOT, "%d:%02d", s / 60, s % 60);
                    }
                    String line = name + "  " + dur;
                    lines.add(line);
                    maxW = Math.max(maxW, tr.getWidth(line));
                }
                int pw = maxW + 12;
                int px = pc.right ? w - pw - 6 : 6;
                int py = h * pc.yPercent / 100;
                for (String line : lines) {
                    panel(ctx, px, py, pw, 12);
                    ctx.fill(px + 1, py + 2, px + 3, py + 10, accent);
                    ctx.drawText(tr, line, px + 7, py + 2, 0xFFFFFFFF, true);
                    py += 14;
                }
            }
        }

        // combo counter
        VisualsConfig.Combo cc = cfg.combo;
        if (cc.enabled && HitEffects.combo > 0) {
            long since = now - HitEffects.comboMs;
            long remaining = cc.timeoutMs - since;
            if (remaining > 0) {
                float pop = since < 150 ? 1f + 0.4f * (1f - since / 150f) : 1f;
                float scale = Math.max(0.3f, cc.scale / 100f) * pop;
                int alpha = remaining < 400 ? (int) (255 * remaining / 400f) : 255;
                String t = HitEffects.combo + "x";
                MatrixStack m = ctx.getMatrices();
                m.push();
                m.translate(w * cc.xPercent / 100f, h * cc.yPercent / 100f, 0);
                m.scale(scale, scale, 1f);
                ctx.drawText(tr, t, -tr.getWidth(t) / 2, 0, VisualsConfig.argb(cc.color, alpha, 0xFFFFFF), true);
                m.pop();
            }
        }

        // damage numbers
        VisualsConfig.DamageNumbers dn = cfg.damageNumbers;
        if (dn.enabled) {
            Iterator<Popup> it = popups.iterator();
            while (it.hasNext()) {
                Popup p = it.next();
                long el = now - p.start;
                if (el >= dn.durationMs) {
                    it.remove();
                    continue;
                }
                float f = el / (float) dn.durationMs;
                int a = (int) (255 * (1f - f));
                int y = h / 2 - 16 - Math.round(dn.rise * f);
                String s = (!dn.decimals || p.value >= 10)
                        ? String.valueOf(Math.round(p.value))
                        : String.format(Locale.ROOT, "%.1f", p.value);
                ctx.drawText(tr, s, w / 2 + p.dx - tr.getWidth(s) / 2, y,
                        VisualsConfig.argb(dn.color, a, 0xFFD84D), true);
            }
        } else if (!popups.isEmpty()) {
            popups.clear();
        }

        // cooldown ring
        VisualsConfig.CooldownRing cr = cfg.cooldownRing;
        if (cr.enabled && mc.player != null && mc.currentScreen == null
                && mc.options.getPerspective().isFirstPerson()) {
            float prog = mc.player.getAttackCooldownProgress(0f);
            if (!(cr.hideWhenReady && prog >= 0.999f)) {
                int steps = 48;
                int n = (int) (prog * steps);
                int t = Math.max(1, cr.thickness);
                int col = VisualsConfig.argb(cr.color, 255, 0x4F8DFF);
                for (int i = 0; i < n; i++) {
                    double ang = -Math.PI / 2 + i * Math.PI * 2 / steps;
                    int x = w / 2 + (int) Math.round(Math.cos(ang) * cr.radius) - t / 2;
                    int y = h / 2 + (int) Math.round(Math.sin(ang) * cr.radius) - t / 2;
                    ctx.fill(x, y, x + t, y + t, col);
                }
            }
        }
    }
}
